package in.instello.module.auth.emailverification;

import in.instello.common.exceptions.ConflictException;
import in.instello.module.auth.otp.InvalidOtpException;
import in.instello.module.auth.otp.OtpService;
import in.instello.module.invitation.entity.Invitation;
import in.instello.module.invitation.repository.InvitationRepository;
import in.instello.module.organization.OrganizationMembershipService;
import in.instello.module.user.entity.Authority;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

  private final OtpService otpService;
  private final UserRepository userRepository;
  private final InvitationRepository invitationRepository;
  private final OrganizationMembershipService membershipService;

  /** Sends a fresh code only to an unverified account that still has an open invitation. */
  @Async("otpExecutor")
  public void resendOtp(String email) {
    String normalizedEmail = normalize(email);
    userRepository
        .findByEmailIgnoreCase(normalizedEmail)
        .filter(user -> user.getEmailVerifiedAt() == null)
        .filter(user -> normalize(user.getEmail()).equals(normalizedEmail))
        .flatMap(
            user ->
                invitationRepository
                    .findFirstByEmailAndAcceptedAtIsNullAndRevokedAtIsNullOrderByCreatedAtDesc(
                        normalizedEmail))
        .filter(invitation -> invitation.getExpiresAt().isAfter(Instant.now()))
        .ifPresent(
            invitation ->
                otpService.requestEmailVerificationOtp(invitation.getEmail(), invitation.getId()));
  }

  /**
   * Marks the email as verified, accepts the open invitation and grants the invited authority. The
   * controller signs in the user after this transaction commits.
   */
  @Transactional
  public User verify(String email, String code) {
    String normalizedEmail = normalize(email);
    String invitationId = otpService.verifyEmailVerificationOtp(normalizedEmail, code);

    User user =
        userRepository
            .findWithAuthoritiesByEmailIgnoreCase(normalizedEmail)
            .filter(candidate -> normalize(candidate.getEmail()).equals(normalizedEmail))
            .filter(candidate -> candidate.getEmailVerifiedAt() == null)
            .orElseThrow(InvalidOtpException::new);

    Invitation invitation =
        invitationRepository
            .findByIdAndEmailAndAcceptedAtIsNullAndRevokedAtIsNull(invitationId, normalizedEmail)
            .filter(pending -> pending.getExpiresAt().isAfter(Instant.now()))
            .orElseThrow(() -> new ConflictException("Invitation is no longer valid"));

    Instant now = Instant.now();
    user.setEmailVerifiedAt(now);
    invitation.setAcceptedAt(now);

    List<Authority> authorities = user.getAuthorities();
    if (authorities == null) {
      authorities = new ArrayList<>();
      user.setAuthorities(authorities);
    }
    boolean alreadyGranted =
        authorities.stream()
            .anyMatch(authority -> authority.getAuthority() == invitation.getRole());
    if (!alreadyGranted) {
      authorities.add(Authority.builder().authority(invitation.getRole()).user(user).build());
    }
    membershipService.ensureMember(user, invitation.getOrganization(), invitation.getRole());
    return user;
  }

  private static String normalize(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }
}
