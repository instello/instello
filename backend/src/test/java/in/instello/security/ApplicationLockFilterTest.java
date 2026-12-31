package in.instello.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.module.auth.applicationlock.ApplicationLockService;
import jakarta.servlet.FilterChain;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;

class ApplicationLockFilterTest {

  private static final String EMAIL = "owner@example.com";
  private static final Bytes USER_ID = new Bytes("user-handle".getBytes());

  private final PublicKeyCredentialUserEntityRepository userEntities =
      mock(PublicKeyCredentialUserEntityRepository.class);
  private final UserCredentialRepository credentials = mock(UserCredentialRepository.class);
  private final ApiErrorWriter apiErrorWriter = mock(ApiErrorWriter.class);
  private final SecurityContextRepository securityContextRepository =
      mock(SecurityContextRepository.class);
  private final ApplicationLockService applicationLockService =
      new ApplicationLockService(
          new ApplicationLockProperties(Duration.ofMinutes(10)), userEntities, credentials);
  private final ApplicationLockFilter filter =
      new ApplicationLockFilter(applicationLockService, apiErrorWriter, securityContextRepository);

  @BeforeEach
  void setUp() {
    PublicKeyCredentialUserEntity userEntity = mock(PublicKeyCredentialUserEntity.class);
    when(userEntity.getId()).thenReturn(USER_ID);
    when(userEntities.findByUsername(EMAIL)).thenReturn(userEntity);
    when(credentials.findByUserId(USER_ID)).thenReturn(List.of(mock(CredentialRecord.class)));
    SecurityContextHolder.clearContext();
    setAuthentication(authenticated(EMAIL));
  }

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void expiredSessionGetsLockedAndProtectedRequestGets423() throws Exception {
    var request = request("GET", "/v1/users/me");
    var session = request.getSession();
    session.setAttribute(
        ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE,
        System.currentTimeMillis() - Duration.ofMinutes(10).toMillis());
    var response = new MockHttpServletResponse();
    AtomicBoolean chainCalled = new AtomicBoolean();

    filter.doFilter(request, response, markingChain(chainCalled));

    assertThat(applicationLockService.isLocked(session)).isTrue();
    assertThat(chainCalled).isFalse();
    verify(apiErrorWriter).write(eq(request), eq(response), eq(423), any());
  }

  @Test
  void manuallyLockedSessionBlocksProtectedRequests() throws Exception {
    var request = request("PATCH", "/v1/users/me");
    var session = request.getSession();
    applicationLockService.lock(session);
    var chainCalled = new AtomicBoolean();

    filter.doFilter(request, new MockHttpServletResponse(), markingChain(chainCalled));

    assertThat(chainCalled).isFalse();
    assertThat(applicationLockService.isLocked(session)).isTrue();
  }

  @Test
  void statusCsrfLogoutAndPasskeyCeremonyRequestsRemainAvailableWhileLocked() throws Exception {
    List<RequestCase> allowedRequests =
        List.of(
            new RequestCase("GET", "/v1/auth/lock"),
            new RequestCase("GET", "/v1/auth/csrf-token"),
            new RequestCase("POST", "/v1/auth/logout"),
            new RequestCase("POST", "/webauthn/authenticate/options"));

    for (RequestCase requestCase : allowedRequests) {
      var request = request(requestCase.method(), requestCase.path());
      applicationLockService.lock(request.getSession());
      var chainCalled = new AtomicBoolean();

      filter.doFilter(request, new MockHttpServletResponse(), markingChain(chainCalled));

      assertThat(chainCalled).as(requestCase.path()).isTrue();
    }
  }

  @Test
  void unconfiguredAccountIsNotAutomaticallyLocked() throws Exception {
    when(userEntities.findByUsername(EMAIL)).thenReturn(null);
    var request = request("GET", "/v1/users/me");
    var session = request.getSession();
    session.setAttribute(
        ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE,
        System.currentTimeMillis() - Duration.ofHours(1).toMillis());
    var chainCalled = new AtomicBoolean();

    filter.doFilter(request, new MockHttpServletResponse(), markingChain(chainCalled));

    assertThat(chainCalled).isTrue();
    assertThat(applicationLockService.isLocked(session)).isFalse();
  }

  @Test
  void sameAccountPasskeyAuthenticationUnlocksAndPreservesExistingAuthentication()
      throws Exception {
    Authentication original = authenticated(EMAIL);
    setAuthentication(original);
    var request = request("POST", "/login/webauthn");
    var session = request.getSession();
    applicationLockService.lock(session);
    FilterChain authenticationSuccess =
        (servletRequest, servletResponse) -> setAuthentication(authenticated(EMAIL));

    filter.doFilter(request, new MockHttpServletResponse(), authenticationSuccess);

    assertThat(applicationLockService.isLocked(session)).isFalse();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(original);
    verify(securityContextRepository).saveContext(any(), eq(request), any());
  }

  @Test
  void differentAccountPasskeyCannotUnlockCurrentSession() throws Exception {
    Authentication original = authenticated(EMAIL);
    setAuthentication(original);
    var request = request("POST", "/login/webauthn");
    var session = request.getSession();
    applicationLockService.lock(session);
    FilterChain authenticationSuccess =
        (servletRequest, servletResponse) -> setAuthentication(authenticated("other@example.com"));

    filter.doFilter(request, new MockHttpServletResponse(), authenticationSuccess);

    assertThat(applicationLockService.isLocked(session)).isTrue();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(original);
    verify(securityContextRepository).saveContext(any(), eq(request), any());
  }

  @Test
  void failedPasskeyAttemptKeepsLockedSessionAndExistingAuthentication() throws Exception {
    Authentication original = authenticated(EMAIL);
    setAuthentication(original);
    var request = request("POST", "/login/webauthn");
    var session = request.getSession();
    applicationLockService.lock(session);
    FilterChain authenticationFailure =
        (servletRequest, servletResponse) -> SecurityContextHolder.clearContext();

    filter.doFilter(request, new MockHttpServletResponse(), authenticationFailure);

    assertThat(applicationLockService.isLocked(session)).isTrue();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(original);
    verify(securityContextRepository).saveContext(any(), eq(request), any());
  }

  @Test
  void passkeyLoginIsNormalizedToTheExistingStringPrincipalContract() throws Exception {
    var request = request("POST", "/login/webauthn");
    request.getSession();
    var response = new MockHttpServletResponse();
    FilterChain authenticationSuccess =
        (servletRequest, servletResponse) -> setAuthentication(authenticated(EMAIL));

    filter.doFilter(request, response, authenticationSuccess);

    assertThat(
            Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication())
                .getPrincipal())
        .isEqualTo(EMAIL);
    verify(securityContextRepository).saveContext(any(), eq(request), eq(response));
    verify(apiErrorWriter, never()).write(any(), any(), any(Integer.class), any());
  }

  private static MockHttpServletRequest request(String method, String path) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setMethod(method);
    request.setRequestURI(path);
    return request;
  }

  private static FilterChain markingChain(AtomicBoolean chainCalled) {
    return (request, response) -> chainCalled.set(true);
  }

  private static Authentication authenticated(String email) {
    return UsernamePasswordAuthenticationToken.authenticated(
        email, null, List.of(new SimpleGrantedAuthority("ROLE_OWNER")));
  }

  private static void setAuthentication(Authentication authentication) {
    var context = SecurityContextHolder.getContextHolderStrategy().createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.getContextHolderStrategy().setContext(context);
  }

  private record RequestCase(String method, String path) {}
}
