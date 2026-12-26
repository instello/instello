package in.instello.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.upokecenter.cbor.CBORObject;
import in.instello.module.auth.otp.OtpGenerator;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import in.instello.support.PostgresTestConfiguration;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.ECPublicKey;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "instello.bootstrap.admin.email=lock@example.com",
      "spring.mail.host=localhost",
      "spring.mail.port=1025",
      "spring.data.redis.port=6379",
      "instello.auth.webauthn.origin=http://localhost:3000",
      "instello.auth.webauthn.rp-id=localhost",
      "spring.mail.username=",
      "spring.mail.password="
    })
@Import({PostgresTestConfiguration.class, ApplicationLockHttpTest.Redis.class})
class ApplicationLockHttpTest {
  @TestConfiguration(proxyBeanMethods = false)
  static class Redis {
    @Bean
    @ServiceConnection(name = "redis")
    GenericContainer<?> redisContainer() {
      return new GenericContainer<>("redis:7").withExposedPorts(6379);
    }
  }

  @LocalServerPort int port;
  @MockitoBean EmailTemplateService mail;
  @MockitoBean OtpGenerator generator;
  @Autowired UserRepository users;
  @Autowired JsonMapper json;
  @Autowired JdbcTemplate jdbc;
  private final HttpClient client =
      HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
  private String csrf = "";

  private String call(String method, String path, String body, int expected) throws Exception {
    var request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v1/" + path))
            .header("Content-Type", "application/json")
            .method(method, HttpRequest.BodyPublishers.ofString(body));
    if (!csrf.isEmpty()) request.header("X-CSRF-TOKEN", csrf);
    var response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    assertThat(response.statusCode())
        .as("%s %s %s", method, path, response.body())
        .isEqualTo(expected);
    return response.body();
  }

  @Test
  void loginLockUnlockAndLogoutWithOneCookieJar() throws Exception {
    when(generator.generate()).thenReturn("123456");
    call("GET", "auth/lock/status", "", 401);
    csrf = json.readTree(call("GET", "auth/csrf-token", "", 200)).get("token").asString();
    call("POST", "auth/otp", "{\"email\":\"lock@example.com\"}", 204);
    verify(mail, timeout(5000)).sendOtp("lock@example.com", "123456", 5);
    call("POST", "auth/verify-otp", "{\"email\":\"lock@example.com\",\"code\":\"123456\"}", 204);
    csrf = json.readTree(call("GET", "auth/csrf-token", "", 200)).get("token").asString();
    call("PATCH", "auth/lock/settings", "{\"timeoutMinutes\":0}", 400);
    call("PATCH", "auth/lock/settings", "{\"timeoutMinutes\":5}", 200);
    assertThat(
            users.findByEmailIgnoreCase("lock@example.com").orElseThrow().getLockTimeoutMinutes())
        .isEqualTo(5);
    // The earlier schema retained only the public key. Such rows cannot unlock this session.
    jdbc.update(
        "insert into webauthn_credentials (id,user_id,public_key,signature_count,version) values (?,?,?,?,?)",
        "legacy",
        users.findByEmailIgnoreCase("lock@example.com").orElseThrow().getId(),
        new byte[] {1},
        0,
        0);
    assertThat(call("GET", "auth/webauthn/registered", "", 200)).isEqualTo("false");
    var key = KeyPairGenerator.getInstance("EC");
    key.initialize(256);
    var pair = key.generateKeyPair();
    var create = json.readTree(call("POST", "auth/webauthn/registration/options", "", 200));
    assertThat(create.at("/authenticatorSelection/userVerification").asString())
        .isEqualTo("required");
    assertThat(create.at("/authenticatorSelection/authenticatorAttachment").asString())
        .isEqualTo("platform");
    call(
        "POST",
        "auth/webauthn/registration/verify",
        response(pair, create.get("challenge").asString(), true, true),
        204);
    assertThat(call("GET", "auth/webauthn/registered", "", 200)).isEqualTo("true");
    call("POST", "auth/lock", "", 200);
    assertThat(call("GET", "auth/lock/status", "", 200)).contains("\"remainingMillis\":0");
    call("GET", "users/me", "", 423);
    call("POST", "auth/lock/activity", "", 423);
    call("PATCH", "auth/lock/settings", "{\"timeoutMinutes\":10}", 423);
    csrf = json.readTree(call("GET", "auth/csrf-token", "", 200)).get("token").asString();
    call("POST", "auth/unlock/otp", "", 423);
    call("POST", "auth/webauthn/registration/options", "", 423);
    var options = json.readTree(call("POST", "auth/unlock/options", "", 200));
    assertThat(options.get("userVerification").asString()).isEqualTo("required");
    assertThat(options.get("allowCredentials").size()).isOne();
    call(
        "POST",
        "auth/unlock/verify",
        response(pair, options.get("challenge").asString(), false, false),
        400);
    call("GET", "users/me", "", 423);
    call("POST", "auth/unlock/verify", "{}", 400);
    options = json.readTree(call("POST", "auth/unlock/options", "", 200));
    var wrongAccount =
        json.readTree(response(pair, options.get("challenge").asString(), false, true));
    ((tools.jackson.databind.node.ObjectNode) wrongAccount.get("response"))
        .put("userHandle", encode(new byte[] {1, 2, 3}));
    call("POST", "auth/unlock/verify", wrongAccount.toString(), 400);
    call("GET", "users/me", "", 423);
    options = json.readTree(call("POST", "auth/unlock/options", "", 200));
    String assertion = response(pair, options.get("challenge").asString(), false, true);
    call("POST", "auth/unlock/verify", assertion, 200);
    call("GET", "users/me", "", 200);
    call("POST", "auth/lock", "", 200);
    call("POST", "auth/unlock/options", "", 200);
    call("POST", "auth/unlock/verify", assertion, 400);
    call("GET", "users/me", "", 423);
    call("POST", "auth/logout", "", 204);
    call("GET", "auth/lock/status", "", 401);
    verifyNoMoreInteractions(mail);
  }

  private static String encode(byte[] bytes) {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  /** A test-only platform authenticator with none attestation and an ES256 credential. */
  private String response(KeyPair pair, String challenge, boolean registration, boolean verified)
      throws Exception {
    byte[] client =
        json.writeValueAsBytes(
            Map.of(
                "origin",
                "http://localhost:3000",
                "challenge",
                challenge,
                "type",
                registration ? "webauthn.create" : "webauthn.get"));
    byte[] id = new byte[32];
    var sha = MessageDigest.getInstance("SHA-256");
    var data =
        ByteBuffer.allocate(512)
            .put(sha.digest("localhost".getBytes(StandardCharsets.UTF_8)))
            .put((byte) (1 | (verified ? 4 : 0) | (registration ? 64 : 0)))
            .putInt(registration ? 0 : 1);
    var result = new HashMap<String, String>();
    result.put("clientDataJSON", encode(client));
    if (registration) {
      var point = ((ECPublicKey) pair.getPublic()).getW();
      byte[] cose =
          CBORObject.NewMap()
              .Add(1, 2)
              .Add(3, -7)
              .Add(-1, 1)
              .Add(-2, coordinate(point.getAffineX()))
              .Add(-3, coordinate(point.getAffineY()))
              .EncodeToBytes();
      data.put(new byte[16]).putShort((short) id.length).put(id).put(cose);
      var attestation =
          CBORObject.NewMap()
              .Add("fmt", "none")
              .Add("attStmt", CBORObject.NewMap())
              .Add("authData", Arrays.copyOf(data.array(), data.position()));
      result.put("attestationObject", encode(attestation.EncodeToBytes()));
    } else {
      byte[] authData = Arrays.copyOf(data.array(), data.position());
      var signature = Signature.getInstance("SHA256withECDSA");
      signature.initSign(pair.getPrivate());
      signature.update(authData);
      signature.update(sha.digest(client));
      result.put("authenticatorData", encode(authData));
      result.put("signature", encode(signature.sign()));
    }
    return json.writeValueAsString(
        Map.of(
            "type",
            "public-key",
            "id",
            encode(id),
            "rawId",
            encode(id),
            "clientExtensionResults",
            Map.of(),
            "response",
            result));
  }

  private static byte[] coordinate(java.math.BigInteger value) {
    var bytes = value.toByteArray();
    var target = new byte[32];
    int size = Math.min(32, bytes.length);
    System.arraycopy(bytes, bytes.length - size, target, 32 - size, size);
    return target;
  }
}
