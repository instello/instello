package in.instello.module.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.ConflictException;
import in.instello.module.auth.emailverification.EmailVerificationService;
import in.instello.module.auth.otp.InvalidOtpException;
import in.instello.module.auth.otp.OtpService;
import in.instello.module.invitation.entity.Invitation;
import in.instello.module.invitation.repository.InvitationRepository;
import in.instello.module.organization.OrganizationMembershipService;
import in.instello.module.organization.entity.Organization;
import in.instello.module.user.entity.AppAuthority;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import io.github.thibaultmeyer.cuid.CUID;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

  private static final String EMAIL = "owner@example.com";

  @Mock private OtpService otpService;
  @Mock private UserRepository userRepository;
  @Mock private InvitationRepository invitationRepository;
  @Mock private OrganizationMembershipService membershipService;
  @InjectMocks private EmailVerificationService service;

  private User unverifiedUser() {
    return User.builder().email(EMAIL).authorities(new ArrayList<>()).build();
  }

  private Invitation openInvitation() {
    return Invitation.builder()
        .id("invite-1")
        .expiresAt(Instant.now().plusSeconds(3600))
        .email(EMAIL)
        .role(AppAuthority.ROLE_OWNER)
        .build();
  }

  @Test
  void validCodeVerifiesEmailAcceptsInvitationAndGrantsOwnerAuthority() {
    User user = unverifiedUser();
    Invitation invitation = openInvitation();
    Organization organization =
        Organization.builder().name("Acme").email("acme@example.com").phone("1234567890").build();
    organization.setId(CUID.randomCUID2().toString());
    invitation.setOrganization(organization);
    when(otpService.verifyEmailVerificationOtp(EMAIL, "123456")).thenReturn("invite-1");
    when(userRepository.findWithAuthoritiesByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(user));
    when(invitationRepository
            .findByIdAndEmailAndAcceptedAtIsNullAndRevokedAtIsNull("invite-1", EMAIL))
        .thenReturn(Optional.of(invitation));

    service.verify(" Owner@Example.com ", "123456");

    Mockito.verify(otpService).verifyEmailVerificationOtp(EMAIL, "123456");
    assertThat(user.getEmailVerifiedAt()).isNotNull();
    assertThat(invitation.getAcceptedAt()).isNotNull();
    assertThat(user.getAuthorities()).hasSize(1);
    assertThat(Objects.requireNonNull(user.getAuthorities()).getFirst().getAuthority())
        .isEqualTo(AppAuthority.ROLE_OWNER);
    Mockito.verify(membershipService).ensureMember(user, organization, AppAuthority.ROLE_OWNER);
  }

  @Test
  void wrongCodeLeavesUserUntouched() {
    doThrow(new InvalidOtpException()).when(otpService).verifyEmailVerificationOtp(EMAIL, "000000");

    assertThatThrownBy(() -> service.verify(EMAIL, "000000"))
        .isInstanceOf(InvalidOtpException.class);
    Mockito.verifyNoInteractions(userRepository, invitationRepository);
  }

  @Test
  void revokedInvitationBlocksVerification() {
    User user = unverifiedUser();
    when(otpService.verifyEmailVerificationOtp(EMAIL, "123456")).thenReturn("invite-1");
    when(userRepository.findWithAuthoritiesByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(user));
    when(invitationRepository
            .findByIdAndEmailAndAcceptedAtIsNullAndRevokedAtIsNull("invite-1", EMAIL))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.verify(EMAIL, "123456")).isInstanceOf(ConflictException.class);
    assertThat(user.getEmailVerifiedAt()).isNull();
    assertThat(user.getAuthorities()).isEmpty();
  }

  @Test
  void expiredInvitationCannotBeActivatedWithAValidCode() {
    var user = unverifiedUser();
    var invitation = openInvitation();
    invitation.setExpiresAt(Instant.now().minusSeconds(1));
    when(otpService.verifyEmailVerificationOtp(EMAIL, "123456")).thenReturn("invite-1");
    when(userRepository.findWithAuthoritiesByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(user));
    when(invitationRepository
            .findByIdAndEmailAndAcceptedAtIsNullAndRevokedAtIsNull("invite-1", EMAIL))
        .thenReturn(Optional.of(invitation));
    assertThatThrownBy(() -> service.verify(EMAIL, "123456")).isInstanceOf(ConflictException.class);
    assertThat(user.getEmailVerifiedAt()).isNull();
    Mockito.verifyNoInteractions(membershipService);
  }

  @Test
  void alreadyVerifiedUserIsRejected() {
    User user = unverifiedUser();
    user.setEmailVerifiedAt(Instant.now());
    when(otpService.verifyEmailVerificationOtp(EMAIL, "123456")).thenReturn("invite-1");
    when(userRepository.findWithAuthoritiesByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(user));

    assertThatThrownBy(() -> service.verify(EMAIL, "123456"))
        .isInstanceOf(InvalidOtpException.class);
  }

  @Test
  void resendDeliversOnlyForUnverifiedUserWithOpenInvitation() {
    when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(unverifiedUser()));
    when(invitationRepository
            .findFirstByEmailAndAcceptedAtIsNullAndRevokedAtIsNullOrderByCreatedAtDesc(EMAIL))
        .thenReturn(Optional.of(openInvitation()));

    service.resendOtp(EMAIL);

    Mockito.verify(otpService).requestEmailVerificationOtp(EMAIL, "invite-1");
  }

  @Test
  void expiredInvitationDoesNotReceiveAnotherCode() {
    var expired = openInvitation();
    expired.setExpiresAt(Instant.now().minusSeconds(1));
    when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(unverifiedUser()));
    when(invitationRepository
            .findFirstByEmailAndAcceptedAtIsNullAndRevokedAtIsNullOrderByCreatedAtDesc(EMAIL))
        .thenReturn(Optional.of(expired));
    service.resendOtp(EMAIL);
    Mockito.verifyNoInteractions(otpService);
  }

  @Test
  void resendDoesNotDeliverForUnknownEmail() {
    when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());
    service.resendOtp(EMAIL);
    Mockito.verifyNoInteractions(otpService, invitationRepository);
  }
}
