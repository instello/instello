package in.instello.module.auth.applicationlock;

import in.instello.common.exceptions.ConflictException;
import in.instello.security.ApplicationLockProperties;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationLockService {

  public static final String LOCKED_ATTRIBUTE = "instello.application-lock.locked";
  public static final String LAST_ACTIVITY_ATTRIBUTE = "instello.application-lock.last-activity";

  private final ApplicationLockProperties properties;
  private final PublicKeyCredentialUserEntityRepository userEntities;
  private final UserCredentialRepository credentials;

  public boolean isUnlockConfigured(String username) {
    var userEntity = userEntities.findByUsername(username);
    return userEntity != null && !credentials.findByUserId(userEntity.getId()).isEmpty();
  }

  public void initialize(HttpSession session) {
    session.setAttribute(LAST_ACTIVITY_ATTRIBUTE, System.currentTimeMillis());
    session.removeAttribute(LOCKED_ATTRIBUTE);
  }

  public boolean isLocked(HttpSession session) {
    return Boolean.TRUE.equals(session.getAttribute(LOCKED_ATTRIBUTE));
  }

  public void lock(HttpSession session) {
    session.setAttribute(LOCKED_ATTRIBUTE, true);
  }

  public void requireUnlockConfigured(String username) {
    if (!isUnlockConfigured(username)) {
      throw new ConflictException("Register a passkey before locking this session");
    }
  }

  public void recordActivity(HttpSession session) {
    if (!isLocked(session)) {
      session.setAttribute(LAST_ACTIVITY_ATTRIBUTE, System.currentTimeMillis());
    }
  }

  public boolean hasExpired(HttpSession session, long nowMillis) {
    Object lastActivity = session.getAttribute(LAST_ACTIVITY_ATTRIBUTE);
    return lastActivity instanceof Long timestamp
        && nowMillis - timestamp >= properties.inactivityTimeout().toMillis();
  }

  public long timeoutSeconds() {
    return properties.inactivityTimeout().toSeconds();
  }

  public void unlock(HttpSession session) {
    session.removeAttribute(LOCKED_ATTRIBUTE);
    recordActivity(session);
  }
}
