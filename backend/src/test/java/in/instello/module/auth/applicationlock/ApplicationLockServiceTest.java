package in.instello.module.auth.applicationlock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.ConflictException;
import in.instello.security.ApplicationLockProperties;
import jakarta.servlet.http.HttpSession;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;

class ApplicationLockServiceTest {

  private static final String EMAIL = "owner@example.com";
  private static final Bytes USER_ID = new Bytes("user-handle".getBytes());

  private final PublicKeyCredentialUserEntityRepository userEntities =
      mock(PublicKeyCredentialUserEntityRepository.class);
  private final UserCredentialRepository credentials = mock(UserCredentialRepository.class);
  private final ApplicationLockService service =
      new ApplicationLockService(
          new ApplicationLockProperties(Duration.ofMinutes(10)), userEntities, credentials);

  @BeforeEach
  void configurePasskey() {
    PublicKeyCredentialUserEntity userEntity = mock(PublicKeyCredentialUserEntity.class);
    when(userEntity.getId()).thenReturn(USER_ID);
    when(userEntities.findByUsername(EMAIL)).thenReturn(userEntity);
    when(credentials.findByUserId(USER_ID)).thenReturn(List.of(mock(CredentialRecord.class)));
  }

  @Test
  void initializesSessionUnlockedAndStartsActivityClock() {
    HttpSession session = new MockHttpSession();

    service.initialize(session);

    assertThat(service.isLocked(session)).isFalse();
    assertThat(session.getAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE))
        .isInstanceOf(Long.class);
  }

  @Test
  void sessionLocksWhenInactivityThresholdIsReached() {
    HttpSession session = new MockHttpSession();
    long lastActivity = Duration.ofMinutes(10).toMillis();
    session.setAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE, lastActivity);

    assertThat(service.hasExpired(session, lastActivity + Duration.ofMinutes(10).toMillis() - 1))
        .isFalse();
    assertThat(service.hasExpired(session, lastActivity + Duration.ofMinutes(10).toMillis()))
        .isTrue();
  }

  @Test
  void recordsBrowserActivityOnlyWhileUnlocked() {
    HttpSession session = new MockHttpSession();
    session.setAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE, 1L);

    service.recordActivity(session);
    long updatedActivity =
        (long)
            Objects.requireNonNull(
                session.getAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE));
    assertThat(updatedActivity).isGreaterThan(1L);

    service.lock(session);
    service.recordActivity(session);
    assertThat(session.getAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE))
        .isEqualTo(updatedActivity);
  }

  @Test
  void refusesToLockWhenNoPasskeyIsRegistered() {
    when(userEntities.findByUsername(EMAIL)).thenReturn(null);

    assertThat(service.isUnlockConfigured(EMAIL)).isFalse();
    assertThatThrownBy(() -> service.requireUnlockConfigured(EMAIL))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void unlockClearsLockAndRestartsActivityClock() {
    HttpSession session = new MockHttpSession();
    session.setAttribute(ApplicationLockService.LOCKED_ATTRIBUTE, true);
    session.setAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE, 1L);

    service.unlock(session);

    assertThat(service.isLocked(session)).isFalse();
    assertThat(session.getAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE))
        .isInstanceOf(Long.class)
        .isNotEqualTo(1L);
  }
}
