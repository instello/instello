package in.instello.module.auth.webauthn;

import com.webauthn4j.util.exception.WebAuthnException;
import in.instello.module.user.repository.UserRepository;
import in.instello.security.ApplicationLock;
import jakarta.servlet.http.HttpSession;
import java.time.Duration;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.webauthn.api.*;
import org.springframework.security.web.webauthn.jackson.WebauthnJacksonModule;
import org.springframework.security.web.webauthn.management.ImmutableRelyingPartyRegistrationRequest;
import org.springframework.security.web.webauthn.management.RelyingPartyPublicKey;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class WebAuthnController {
  private static final JsonMapper JSON =
      JsonMapper.builder().addModule(new WebauthnJacksonModule()).build();
  private static final Duration CHALLENGE_TTL = Duration.ofMinutes(2);
  private final ApplicationLock locks;
  private final PasskeyRepository repository;
  private final UserRepository users;
  private final StringRedisTemplate redis;

  @Value("${instello.auth.webauthn.rp-id}")
  private String rpId;

  @Value("${instello.auth.webauthn.origin}")
  private String origin;

  private enum Operation {
    REGISTER,
    UNLOCK
  }

  private record Ceremony(AccountCredentials account, ApplicationLock.Status status, String key) {}

  private Ceremony ceremony(
      HttpSession session, Authentication auth, Operation operation, boolean verify) {
    var status = locks.status(session);
    if (status.locked() != (operation == Operation.UNLOCK))
      throw new ResponseStatusException(HttpStatus.CONFLICT);
    if (operation == Operation.REGISTER) locks.requireRecentLogin(session);
    String userId = locks.userId(session);
    var keys = repository.findByUserIdAndAttestationObjectIsNotNull(userId);
    if (operation == Operation.UNLOCK && keys.isEmpty())
      throw new ResponseStatusException(HttpStatus.CONFLICT, "No passkey registered");
    String key = "webauthn:spring:" + operation + ":" + locks.binding(session, status);
    Bytes challenge = null;
    if (verify) {
      String saved = redis.opsForValue().getAndDelete(key);
      if (saved == null)
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Challenge expired");
      challenge = Bytes.fromBase64(saved);
    }
    return new Ceremony(
        AccountCredentials.create(auth, userId, keys, rpId, origin, challenge), status, key);
  }

  private static void validateCredential(PublicKeyCredential<?> credential) {
    if (credential == null
        || !PublicKeyCredentialType.PUBLIC_KEY.equals(credential.getType())
        || !credential.getRawId().toBase64UrlString().equals(credential.getId())) {
      throw new IllegalArgumentException("Invalid credential identifier or type");
    }
  }

  @GetMapping("/webauthn/registered")
  public boolean hasPasskey(HttpSession session) {
    return repository.existsByUserIdAndAttestationObjectIsNotNull(locks.userId(session));
  }

  @PostMapping("/webauthn/registration/options")
  public JsonNode registrationOptions(HttpSession session, Authentication auth) {
    var c = ceremony(session, auth, Operation.REGISTER, false);
    var options = c.account().registrationOptions();
    redis.opsForValue().set(c.key(), options.getChallenge().toBase64UrlString(), CHALLENGE_TTL);
    return JSON.valueToTree(options);
  }

  @PostMapping("/webauthn/registration/verify")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void register(HttpSession session, Authentication auth, @RequestBody JsonNode body) {
    var c = ceremony(session, auth, Operation.REGISTER, true);
    try {
      PublicKeyCredential<AuthenticatorAttestationResponse> response =
          JSON.readValue(body.toString(), new TypeReference<>() {});
      validateCredential(response);
      var record =
          c.account()
              .operations()
              .registerCredential(
                  new ImmutableRelyingPartyRegistrationRequest(
                      c.account().registrationOptions(),
                      new RelyingPartyPublicKey(response, "Instello")));
      if (locks.status(session).generation() != c.status().generation())
        throw new ResponseStatusException(HttpStatus.CONFLICT);
      repository.save(
          new Passkey(
              record.getCredentialId().toBase64UrlString(),
              users.getReferenceById(locks.userId(session)),
              record.getPublicKey().getBytes(),
              Objects.requireNonNull(record.getAttestationObject()).getBytes(),
              record.getSignatureCount()));
    } catch (JacksonException | WebAuthnException | IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration", ex);
    }
  }

  @PostMapping("/unlock/options")
  public JsonNode unlockOptions(HttpSession session, Authentication auth) {
    var c = ceremony(session, auth, Operation.UNLOCK, false);
    var options = c.account().unlockOptions();
    redis.opsForValue().set(c.key(), options.getChallenge().toBase64UrlString(), CHALLENGE_TTL);
    return JSON.valueToTree(options);
  }

  @PostMapping("/unlock/verify")
  public ApplicationLock.Status unlock(
      HttpSession session, Authentication auth, @RequestBody JsonNode body) {
    var c = ceremony(session, auth, Operation.UNLOCK, true);
    try {
      PublicKeyCredential<AuthenticatorAssertionResponse> response =
          JSON.readValue(body.toString(), new TypeReference<>() {});
      validateCredential(response);
      repository.saveAndFlush(c.account().authenticate(response));
      return locks.unlock(session, c.status());
    } catch (JacksonException | WebAuthnException | IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid assertion", ex);
    }
  }
}
