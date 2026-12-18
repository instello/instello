package in.instello.module.invitation;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.auth.otp.OtpService;
import in.instello.module.invitation.dto.AcceptInvitationResponse;
import in.instello.module.invitation.dto.InvitationPreviewResponse;
import in.instello.module.invitation.entity.Invitation;
import in.instello.module.invitation.entity.InvitationStatus;
import in.instello.module.invitation.repository.InvitationRepository;
import in.instello.module.organization.entity.Organization;
import in.instello.module.user.entity.AppAuthority;
import in.instello.module.user.entity.User;
import in.instello.module.user.entity.UserProfile;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class InvitationService {

  static final String EMAIL_METADATA_KEY = "email";

  private static final int TOKEN_BYTES = 32;

  private final SecureRandom secureRandom = new SecureRandom();
  private final InvitationRepository invitationRepository;
  private final EmailTemplateService emailTemplateService;
  private final InvitationProperties properties;
  private final UserRepository userRepository;
  private final OtpService otpService;

  @Transactional
  public Invitation createOwnerInvitation(
      Organization organization,
      String email,
      String firstName,
      AccessRequest accessRequest,
      User invitedBy) {
    String rawToken = generateToken();
    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

    Invitation invitation =
        invitationRepository.save(
            Invitation.builder()
                .email(normalizedEmail)
                .organization(organization)
                .role(AppAuthority.ROLE_OWNER)
                .metadata(Map.of(EMAIL_METADATA_KEY, normalizedEmail))
                .accessRequest(accessRequest)
                .tokenHash(hash(rawToken))
                .expiresAt(Instant.now().plus(properties.ttl()))
                .invitedBy(invitedBy)
                .build());

    String inviteUrl =
        UriComponentsBuilder.fromUriString(properties.acceptUrl())
            .queryParam("token", rawToken)
            .build()
            .toUriString();

    emailTemplateService.sendInvitation(
        invitation.getEmail(),
        firstName,
        organization.getName(),
        inviteUrl,
        (int) properties.ttl().toDays());

    return invitation;
  }

  @Transactional(readOnly = true)
  public InvitationPreviewResponse preview(String token) {
    Invitation invitation = findPending(token);
    return new InvitationPreviewResponse(
        lockedEmail(invitation), invitation.getOrganization().getName(), invitation.getExpiresAt());
  }

  /**
   * Creates (or refreshes) an unverified account for the invited email and sends the verification
   * OTP. The invitation stays open until the email is verified, so an abandoned attempt can be
   * retried.
   */
  @Transactional
  public AcceptInvitationResponse accept(String token) {
    Invitation invitation = findPending(token);
    String email = lockedEmail(invitation);

    User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
    if (user != null
        && (user.getEmailVerifiedAt() != null
            || !email.equals(user.getEmail().trim().toLowerCase(Locale.ROOT)))) {
      throw new ConflictException("An account with this email already exists");
    }

    if (user == null) {
      user = User.builder().email(email).authorities(new ArrayList<>()).build();
      user.setUserProfile(
          UserProfile.builder()
              .firstName(firstNameFor(invitation, email))
              .lastName(
                  invitation.getAccessRequest() != null
                      ? invitation.getAccessRequest().getLastName()
                      : null)
              .user(user)
              .build());
    }

    try {
      userRepository.saveAndFlush(user);
    } catch (DataIntegrityViolationException exception) {
      throw new ConflictException("An account with this email already exists");
    }

    otpService.requestEmailVerificationOtp(email, invitation.getId());

    return new AcceptInvitationResponse(email);
  }

  @Transactional
  public void revokeActive(String accessRequestId) {
    Instant now = Instant.now();
    invitationRepository
        .findByAccessRequestIdAndAcceptedAtIsNullAndRevokedAtIsNull(accessRequestId)
        .forEach(invitation -> invitation.setRevokedAt(now));
  }

  private Invitation findPending(String token) {
    return invitationRepository
        .findByTokenHash(hash(token.trim()))
        .filter(invitation -> invitation.getStatus() == InvitationStatus.PENDING)
        .orElseThrow(
            () -> new ResourceNotFoundException("Invitation not found or no longer valid"));
  }

  // The email is fixed at invite time; the invitee can never choose it, and it must match the
  // invitation row
  private static String lockedEmail(Invitation invitation) {
    Map<String, String> metadata = invitation.getMetadata();
    String email = metadata != null ? metadata.get(EMAIL_METADATA_KEY) : null;
    if (email == null
        || email.isBlank()
        || !email.trim().toLowerCase(Locale.ROOT).equals(invitation.getEmail())) {
      throw new ConflictException("Invitation is invalid, please ask for a new one");
    }
    return email.trim().toLowerCase(Locale.ROOT);
  }

  private static String firstNameFor(Invitation invitation, String email) {
    if (invitation.getAccessRequest() != null) {
      return invitation.getAccessRequest().getFirstName();
    }
    return email.substring(0, email.indexOf('@') > 0 ? email.indexOf('@') : email.length());
  }

  private String generateToken() {
    byte[] bytes = new byte[TOKEN_BYTES];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  static String hash(String rawToken) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 is not available", exception);
    }
  }
}
