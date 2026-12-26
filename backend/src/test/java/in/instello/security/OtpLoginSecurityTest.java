package in.instello.security;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.instello.module.auth.otp.*;
import in.instello.module.user.entity.*;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import in.instello.redis.RedisConfiguration;
import in.instello.redis.RedisService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.testcontainers.containers.GenericContainer;

class OtpLoginSecurityTest {
  private static final GenericContainer<?> redis =
      new GenericContainer<>("redis:7").withExposedPorts(6379);
  private static LettuceConnectionFactory connection;
  private final UserRepository users = mock(UserRepository.class);
  private final EmailTemplateService mail = mock(EmailTemplateService.class);
  private final String email = UUID.randomUUID() + "@example.com";
  private OtpService service;
  private ApplicationLock locks;

  @BeforeAll
  static void startRedis() {
    redis.start();
    connection = new LettuceConnectionFactory(redis.getHost(), redis.getMappedPort(6379));
    connection.afterPropertiesSet();
    connection.start();
  }

  @AfterAll
  static void stopRedis() {
    if (connection != null) connection.destroy();
    redis.stop();
  }

  @BeforeEach
  void setUp() {
    var template = new StringRedisTemplate(connection);
    locks = new ApplicationLock(new RedisService(template));
    var config = new OtpProperties(Duration.ofMinutes(5), 5, 5);
    var generator = mock(OtpGenerator.class);
    when(generator.generate()).thenReturn("001234", "005678");
    try (var context = new AnnotationConfigApplicationContext()) {
      context.registerBean(StringRedisTemplate.class, () -> template);
      context.registerBean(OtpProperties.class, () -> config);
      context.register(
          RedisConfiguration.class, RedisService.class, OtpConfiguration.class, OtpStore.class);
      context.refresh();
      service = new OtpService(generator, context.getBean(OtpStore.class), users, mail, config);
    }
  }

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  private void issue(AppAuthority role) {
    var user =
        User.builder()
            .id("original")
            .email(email)
            .emailVerifiedAt(Instant.now())
            .authorities(List.of(Authority.builder().authority(role).build()))
            .build();
    when(users.findWithAuthoritiesByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
    service.requestLoginOtp(email.toUpperCase(java.util.Locale.ROOT));
    verify(mail).sendOtp(email, "001234", 5);
  }

  @ParameterizedTest
  @EnumSource(AppAuthority.class)
  void loginRotatesSessionAndPersistsOnlyAssignedRoles(AppAuthority role) {
    issue(role);
    var user = service.verifyLoginOtp(email, "001234");
    var repository = new HttpSessionSecurityContextRepository();
    var request = new MockHttpServletRequest();
    var session = request.getSession();
    var oldId = session.getId();
    new SessionAuthenticator(locks, repository)
        .authenticate(request, new MockHttpServletResponse(), user);
    assertThat(session.getId()).isNotEqualTo(oldId);
    SecurityContextHolder.clearContext();
    var next = new MockHttpServletRequest();
    next.setSession(session);
    var identity =
        java.util.Objects.requireNonNull(
            repository.loadDeferredContext(next).get().getAuthentication());
    assertThat(identity.getName()).isEqualTo(email);
    assertThat(identity.getAuthorities()).extracting("authority").containsExactly(role.name());
  }

  @Test
  void unknownAndUnverifiedAccountsReceiveNoLoginCode() {
    service.requestLoginOtp(email);
    when(users.findWithAuthoritiesByEmailIgnoreCase("pending@example.com"))
        .thenReturn(Optional.of(User.builder().email("pending@example.com").build()));
    service.requestLoginOtp("pending@example.com");
    verifyNoInteractions(mail);
    assertThatThrownBy(() -> service.verifyLoginOtp(email, "001234"))
        .isInstanceOf(InvalidOtpException.class);
  }

  @Test
  void accountEligibilityIsRecheckedBeforeStartingSession() {
    issue(AppAuthority.ROLE_ADMIN);
    when(users.findWithAuthoritiesByEmailIgnoreCase(email)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.verifyLoginOtp(email, "001234"))
        .isInstanceOf(InvalidOtpException.class);
  }

  @Test
  void concurrentRequestsOnlyRedeemCodeOnce() {
    issue(AppAuthority.ROLE_ADMIN);
    long successes =
        IntStream.range(0, 8)
            .parallel()
            .filter(
                i -> {
                  try {
                    service.verifyLoginOtp(email, "001234");
                    return true;
                  } catch (InvalidOtpException ex) {
                    return false;
                  }
                })
            .count();
    assertThat(successes).isOne();
  }

  @Test
  void immediateResendsReplaceThePreviousCode() {
    issue(AppAuthority.ROLE_USER);
    service.requestLoginOtp(email);
    verify(mail).sendOtp(email, "005678", 5);
    assertThatThrownBy(() -> service.verifyLoginOtp(email, "001234"))
        .isInstanceOf(InvalidOtpException.class);
    assertThat(service.verifyLoginOtp(email, "005678").getEmail()).isEqualTo(email);
  }

  @Test
  void failedAttemptLimitIsEnforced() {
    issue(AppAuthority.ROLE_USER);
    for (int i = 0; i < 5; i++) {
      assertThatThrownBy(() -> service.verifyLoginOtp(email, "999999"))
          .isInstanceOf(InvalidOtpException.class);
    }
    assertThatThrownBy(() -> service.verifyLoginOtp(email, "001234"))
        .isInstanceOf(InvalidOtpException.class);
  }

  @Test
  void invitationCodeCannotStartOrdinaryLogin() {
    service.requestEmailVerificationOtp(email, "invite-1");
    assertThatThrownBy(() -> service.verifyLoginOtp(email, "001234"))
        .isInstanceOf(InvalidOtpException.class);
    assertThat(service.verifyEmailVerificationOtp(email, "001234")).isEqualTo("invite-1");
  }

  @Test
  void concurrentResendsShareABudgetEvenAfterRedemption() {
    issue(AppAuthority.ROLE_USER);
    service.verifyLoginOtp(email, "001234");
    IntStream.range(0, 12).parallel().forEach(i -> service.requestLoginOtp(email));
    verify(mail, times(4)).sendOtp(email, "005678", 5);
    assertThat(service.verifyLoginOtp(email, "005678").getEmail()).isEqualTo(email);
  }

  @Test
  void databaseCaseMatchCannotRedirectLoginMail() {
    var user = User.builder().email("i@example.com").emailVerifiedAt(Instant.now()).build();
    when(users.findWithAuthoritiesByEmailIgnoreCase("ı@example.com")).thenReturn(Optional.of(user));
    service.requestLoginOtp("ı@example.com");
    verifyNoInteractions(mail);
  }

  @Test
  void replacementAccountCannotUsePreviousAccountsCode() {
    issue(AppAuthority.ROLE_ADMIN);
    var replacement = User.builder().id("new").email(email).emailVerifiedAt(Instant.now()).build();
    when(users.findWithAuthoritiesByEmailIgnoreCase(email)).thenReturn(Optional.of(replacement));
    assertThatThrownBy(() -> service.verifyLoginOtp(email, "001234"))
        .isInstanceOf(InvalidOtpException.class);
  }

  @Test
  void publicLoginRequestsRunOnTheOtpExecutor() throws Exception {
    var worker = new CompletableFuture<String>();
    when(users.findWithAuthoritiesByEmailIgnoreCase(email))
        .thenAnswer(
            invocation -> {
              worker.complete(Thread.currentThread().getName());
              return Optional.empty();
            });
    try (var context = new AnnotationConfigApplicationContext()) {
      context.register(OtpConfiguration.class);
      context.registerBean(OtpService.class, () -> service);
      context.refresh();
      context.getBean(OtpService.class).requestLoginOtp(email);
      assertThat(worker.get(5, TimeUnit.SECONDS)).startsWith("otp-");
    }
  }

  @Test
  void inactivityIsStickyAndOnlyFreshUnlockRestoresAccess() {
    var session = new MockHttpServletRequest().getSession();
    locks.start(session, User.builder().build());
    assertThat(locks.status(session).timeoutMinutes()).isEqualTo(10);
    assertThat(locks.settings(session, 1).timeoutMinutes()).isOne();
    String key = "app-lock:" + session.getAttribute(ApplicationLock.class.getName());
    var redis = new StringRedisTemplate(connection);
    redis.opsForHash().put(key, "last", "1");
    var expired = locks.activity(session);
    assertThat(expired.locked()).isTrue();
    assertThat(locks.settings(session, 60).timeoutMinutes()).isOne();
    assertThat(locks.lock(session)).isEqualTo(expired);
    assertThat(locks.unlock(session, expired).locked()).isFalse();
    locks.lock(session);
    assertThatThrownBy(() -> locks.unlock(session, expired))
        .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
    assertThat(locks.status(session).locked()).isTrue();
    redis.delete(key);
    assertThatThrownBy(() -> locks.activity(session))
        .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
  }

  @Test
  void lockedSessionRejectsProtectedRequestsButPermitsRecovery() throws Exception {
    var request = new MockHttpServletRequest("GET", "/v1/users/me");
    var session = request.getSession();
    var repository = new HttpSessionSecurityContextRepository();
    issue(AppAuthority.values()[0]);
    new SessionAuthenticator(locks, repository)
        .authenticate(
            request, new MockHttpServletResponse(), service.verifyLoginOtp(email, "001234"));
    locks.lock(session);
    var filter =
        new ApplicationLockFilter(
            locks, new ApiErrorWriter(tools.jackson.databind.json.JsonMapper.builder().build()));
    var chain = new org.springframework.mock.web.MockFilterChain();
    var response = new MockHttpServletResponse();
    filter.doFilter(request, response, chain);
    assertThat(response.getStatus()).isEqualTo(423);
    assertThat(response.getContentAsString()).contains("APPLICATION_LOCKED");
    assertThat(chain.getRequest()).isNull();
    request.setMethod("POST");
    request.setRequestURI("/v1/auth/lock/activity");
    response = new MockHttpServletResponse();
    filter.doFilter(request, response, chain);
    assertThat(response.getStatus()).isEqualTo(423);
    request.setRequestURI("/v1/auth/unlock/options");
    filter.doFilter(request, new MockHttpServletResponse(), chain);
    assertThat(chain.getRequest()).isSameAs(request);
    session.removeAttribute(ApplicationLock.class.getName());
    response = new MockHttpServletResponse();
    filter.doFilter(request, response, new org.springframework.mock.web.MockFilterChain());
    assertThat(response.getStatus()).isEqualTo(401);
    assertThat(request.getSession(false)).isNull();
  }
}
