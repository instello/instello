package in.instello.module.auth.otp;

import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpService {

  private final OtpGenerator otpGenerator;
  private final OtpStore otpStore;
  private final UserRepository userRepository;
  private final EmailTemplateService emailTemplateService;
  private final OtpProperties properties;

  @Async("otpExecutor")
  public void requestLoginOtp(String email) {
    verifiedUser(normalize(email))
        .ifPresent(user -> issue(OtpPurpose.LOGIN, user.getEmail(), user.getId()));
  }

  public User verifyLoginOtp(String email, String code) {
    String normalizedEmail = normalize(email);
    String userId = otpStore.consume(keyPrefix(OtpPurpose.LOGIN, normalizedEmail), code);
    return verifiedUser(normalizedEmail)
        .filter(user -> userId.equals(user.getId()))
        .orElseThrow(InvalidOtpException::new);
  }

  public void requestEmailVerificationOtp(String email, String invitationId) {
    issue(OtpPurpose.EMAIL_VERIFICATION, email, invitationId);
  }

  public String verifyEmailVerificationOtp(String email, String code) {
    return otpStore.consume(keyPrefix(OtpPurpose.EMAIL_VERIFICATION, normalize(email)), code);
  }

  private void issue(OtpPurpose purpose, String email, String subject) {
    String code = otpGenerator.generate();
    if (otpStore.issue(keyPrefix(purpose, normalize(email)), code, subject)) {
      emailTemplateService.sendOtp(email, code, (int) properties.ttl().toMinutes());
    }
  }

  private Optional<User> verifiedUser(String email) {
    return userRepository
        .findWithAuthoritiesByEmailIgnoreCase(email)
        .filter(user -> normalize(user.getEmail()).equals(email))
        .filter(user -> user.getEmailVerifiedAt() != null);
  }

  private String keyPrefix(OtpPurpose purpose, String normalizedEmail) {
    // Keep the challenge and issuance counter in the same Redis Cluster slot.
    return "otp:" + purpose.key() + ":{" + otpStore.identity(normalizedEmail) + "}";
  }

  private static String normalize(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }
}
