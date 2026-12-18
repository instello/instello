package in.instello.module.invitation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.auth.otp.OtpService;
import in.instello.module.invitation.dto.AcceptInvitationResponse;
import in.instello.module.invitation.entity.Invitation;
import in.instello.module.invitation.repository.InvitationRepository;
import in.instello.module.organization.entity.Organization;
import in.instello.module.user.entity.AppAuthority;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InvitationServiceAcceptTest {

  private static final String TOKEN = "raw-token";
  private static final String EMAIL = "owner@example.com";

  @Mock private InvitationRepository invitationRepository;
  @Mock private EmailTemplateService emailTemplateService;
  @Mock private UserRepository userRepository;
  @Mock private OtpService otpService;

  private InvitationService service;

  @BeforeEach
  void setUp() {
    service =
        new InvitationService(
            invitationRepository,
            emailTemplateService,
            new InvitationProperties(Duration.ofDays(7), "http://localhost/signup"),
            userRepository,
            otpService);
  }

  private Invitation invitation() {
    return Invitation.builder()
        .id("invite-1")
        .email(EMAIL)
        .organization(Organization.builder().name("Acme").build())
        .role(AppAuthority.ROLE_OWNER)
        .accessRequest(AccessRequest.builder().firstName("Olivia").lastName("Owner").build())
        .metadata(Map.of("email", EMAIL))
        .tokenHash(InvitationService.hash(TOKEN))
        .expiresAt(Instant.now().plus(Duration.ofDays(1)))
        .build();
  }

  private void givenInvitation(Invitation invitation) {
    when(invitationRepository.findByTokenHash(InvitationService.hash(TOKEN)))
        .thenReturn(Optional.of(invitation));
  }

  @Test
  void createsUnverifiedUserAndSendsOtp() {
    givenInvitation(invitation());
    when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());

    AcceptInvitationResponse response = service.accept(TOKEN);

    assertThat(response.email()).isEqualTo(EMAIL);

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).saveAndFlush(captor.capture());
    User saved = captor.getValue();
    assertThat(saved.getEmail()).isEqualTo(EMAIL);
    assertThat(saved.getEmailVerifiedAt()).isNull();
    assertThat(saved.getAuthorities()).isEmpty();
    assertThat(Objects.requireNonNull(saved.getUserProfile()).getFirstName()).isEqualTo("Olivia");
    verify(otpService).requestEmailVerificationOtp(EMAIL, "invite-1");
  }

  @Test
  void unknownToken() {
    when(invitationRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.accept(TOKEN)).isInstanceOf(ResourceNotFoundException.class);
    verify(userRepository, never()).saveAndFlush(any());
  }

  @Test
  void expiredInvitationIsRejected() {
    Invitation invitation = invitation();
    invitation.setExpiresAt(Instant.now().minusSeconds(5));
    givenInvitation(invitation);

    assertThatThrownBy(() -> service.accept(TOKEN)).isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void revokedInvitationIsRejected() {
    Invitation invitation = invitation();
    invitation.setRevokedAt(Instant.now());
    givenInvitation(invitation);

    assertThatThrownBy(() -> service.accept(TOKEN)).isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void missingMetadataFailsIntegrityCheck() {
    Invitation invitation = invitation();
    invitation.setMetadata(null);
    givenInvitation(invitation);

    assertThatThrownBy(() -> service.accept(TOKEN)).isInstanceOf(ConflictException.class);
    verify(userRepository, never()).saveAndFlush(any());
  }

  @Test
  void metadataEmailMismatchFailsIntegrityCheck() {
    Invitation invitation = invitation();
    invitation.setMetadata(Map.of("email", "someone-else@example.com"));
    givenInvitation(invitation);

    assertThatThrownBy(() -> service.accept(TOKEN)).isInstanceOf(ConflictException.class);
  }

  @Test
  void verifiedUserAlreadyExists() {
    givenInvitation(invitation());
    when(userRepository.findByEmailIgnoreCase(EMAIL))
        .thenReturn(
            Optional.of(User.builder().email(EMAIL).emailVerifiedAt(Instant.now()).build()));

    assertThatThrownBy(() -> service.accept(TOKEN)).isInstanceOf(ConflictException.class);
    verify(userRepository, never()).saveAndFlush(any());
  }

  @Test
  void retryReusesUnverifiedUser() {
    givenInvitation(invitation());
    User existing = User.builder().email(EMAIL).authorities(new ArrayList<>()).build();
    when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(existing));

    service.accept(TOKEN);

    verify(userRepository).saveAndFlush(existing);
    verify(otpService).requestEmailVerificationOtp(EMAIL, "invite-1");
  }
}
