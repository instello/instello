package in.instello.module.accessRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import in.instello.common.address.Address;
import in.instello.common.address.dto.AddressRequest;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.RateLimitExceededException;
import in.instello.module.accessRequest.dto.CreateAccessRequestRequest;
import in.instello.module.accessRequest.dto.CreateAccessRequestResponse;
import in.instello.module.accessRequest.dto.UpdateAccessRequestRequest;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import in.instello.module.accessRequest.repository.AccessRequestRepository;
import in.instello.module.invitation.InvitationService;
import in.instello.module.invitation.entity.Invitation;
import in.instello.module.invitation.repository.InvitationRepository;
import in.instello.module.organization.OrganizationService;
import in.instello.module.organization.entity.Organization;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import in.instello.redis.RedisService;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AccessRequestServiceTest {

  private static final String ADMIN_EMAIL = "admin@example.com";
  private static final String OWNER_EMAIL = "owner@example.com";
  private static final String IP = "1.2.3.4";
  private static final Set<AccessRequestStatus> OPEN =
      EnumSet.of(AccessRequestStatus.PENDING, AccessRequestStatus.CONTACTED);

  @Mock private AccessRequestRepository accessRequestRepository;
  @Mock private InvitationRepository invitationRepository;
  @Mock private UserRepository userRepository;
  @Mock private OrganizationService organizationService;
  @Mock private InvitationService invitationService;
  @Mock private RedisService redisService;
  @Mock private AddressRequest addressRequest;

  private final Address address =
      Address.builder()
          .lineOne("1 Main St")
          .city("Chennai")
          .state("Tamil Nadu")
          .postalCode("600001")
          .build();
  private final User admin = User.builder().email(ADMIN_EMAIL).build();
  private AccessRequestService service;

  @BeforeEach
  void setUp() {
    service =
        new AccessRequestService(
            accessRequestRepository,
            invitationRepository,
            userRepository,
            organizationService,
            invitationService,
            redisService);
  }

  private CreateAccessRequestRequest submission(String email) {
    return new CreateAccessRequestRequest(
        " Acme ", " Olivia ", " Owner ", email, " 9876543210 ", addressRequest, "  hello ");
  }

  private AccessRequest givenRequest(AccessRequestStatus status) {
    AccessRequest request =
        AccessRequest.builder()
            .id("ar1")
            .organizationName("Acme")
            .firstName("Olivia")
            .lastName("Owner")
            .email(OWNER_EMAIL)
            .phone("9876543210")
            .address(address)
            .status(status)
            .build();
    when(accessRequestRepository.findById("ar1")).thenReturn(Optional.of(request));
    return request;
  }

  private void givenAdmin() {
    when(userRepository.findByEmailIgnoreCase(ADMIN_EMAIL)).thenReturn(Optional.of(admin));
  }

  private static Organization organization() {
    return Organization.builder().id("org1").name("Acme").build();
  }

  private static Invitation invitation() {
    return Invitation.builder()
        .id("inv1")
        .email(OWNER_EMAIL)
        .expiresAt(Instant.now().plus(Duration.ofDays(1)))
        .build();
  }

  // ---------- submit ----------

  @Test
  void submitSavesPendingRequestWithTrimmedValuesAndLowercaseEmail() {
    when(redisService.increment(anyString(), any(Duration.class))).thenReturn(1L);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(false);
    when(addressRequest.toAddress()).thenReturn(address);
    when(accessRequestRepository.save(any(AccessRequest.class)))
        .thenAnswer(
            invocation -> {
              AccessRequest saved = invocation.getArgument(0);
              saved.setId("ar1");
              return saved;
            });

    CreateAccessRequestResponse response = service.submit(submission("  Owner@Example.COM "), IP);

    ArgumentCaptor<AccessRequest> captor = ArgumentCaptor.forClass(AccessRequest.class);
    verify(accessRequestRepository).save(captor.capture());
    AccessRequest saved = captor.getValue();
    assertThat(saved.getEmail()).isEqualTo(OWNER_EMAIL);
    assertThat(saved.getOrganizationName()).isEqualTo("Acme");
    assertThat(saved.getMessage()).isEqualTo("hello");
    assertThat(saved.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    assertThat(response.id()).isEqualTo("ar1");
    verify(redisService).increment("access-request:ip:" + IP, Duration.ofHours(1));
    verify(redisService).increment("access-request:email:" + OWNER_EMAIL, Duration.ofDays(1));
  }

  @Test
  void submitRejectsEmailThatAlreadyHasAnOpenRequest() {
    when(redisService.increment(anyString(), any(Duration.class))).thenReturn(1L);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(true);

    assertThatThrownBy(() -> service.submit(submission(OWNER_EMAIL), IP))
        .isInstanceOf(ConflictException.class);
    verify(accessRequestRepository, never()).save(any());
  }

  @Test
  void submitIsRateLimitedAfterFiveAttemptsFromOneIp() {
    when(redisService.increment("access-request:ip:" + IP, Duration.ofHours(1))).thenReturn(6L);
    when(redisService.getRemainingExpiration("access-request:ip:" + IP)).thenReturn(120L);

    assertThatThrownBy(() -> service.submit(submission(OWNER_EMAIL), IP))
        .isInstanceOfSatisfying(
            RateLimitExceededException.class,
            exception -> assertThat(exception.getRetryAfterSeconds()).isEqualTo(120));
    verify(accessRequestRepository, never()).save(any());
  }

  // ---------- list ----------

  @Test
  void listCapsPageSizeAndIgnoresUnknownSortFields() {
    when(accessRequestRepository.findAll(
            ArgumentMatchers.<Specification<AccessRequest>>any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of()));

    service.list(AccessRequestStatus.PENDING, "acme", PageRequest.of(0, 500, Sort.by("password")));

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(accessRequestRepository)
        .findAll(ArgumentMatchers.<Specification<AccessRequest>>any(), captor.capture());
    assertThat(captor.getValue().getPageSize()).isEqualTo(100);
    assertThat(captor.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
  }

  // ---------- update ----------

  @Test
  void updateChangesStatusAndNotesOfAnOpenRequest() {
    AccessRequest request = givenRequest(AccessRequestStatus.PENDING);
    givenAdmin();

    service.update(
        "ar1",
        new UpdateAccessRequestRequest(AccessRequestStatus.CONTACTED, "  called him "),
        ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.CONTACTED);
    assertThat(request.getAdminNotes()).isEqualTo("called him");
    assertThat(request.getReviewedBy()).isSameAs(admin);
    assertThat(request.getReviewedAt()).isNotNull();
  }

  @Test
  void updateRejectsARequestThatIsAlreadyDecided() {
    givenRequest(AccessRequestStatus.APPROVED);

    assertThatThrownBy(
            () ->
                service.update(
                    "ar1",
                    new UpdateAccessRequestRequest(AccessRequestStatus.CONTACTED, null),
                    ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class);
  }

  // ---------- reject ----------

  @Test
  void rejectStoresTrimmedReasonAndReviewer() {
    AccessRequest request = givenRequest(AccessRequestStatus.CONTACTED);
    givenAdmin();

    service.reject("ar1", "  incomplete details ", ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.REJECTED);
    assertThat(request.getRejectionReason()).isEqualTo("incomplete details");
    assertThat(request.getReviewedBy()).isSameAs(admin);
  }

  @Test
  void rejectFailsWhenRequestIsAlreadyDecided() {
    givenRequest(AccessRequestStatus.REJECTED);

    assertThatThrownBy(() -> service.reject("ar1", "again", ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessage("Access request is already rejected");
  }

  // ---------- approve ----------

  @Test
  void approveCreatesOrganizationAndInvitesTheOwner() {
    AccessRequest request = givenRequest(AccessRequestStatus.PENDING);
    givenAdmin();
    Organization organization = organization();
    when(organizationService.create("Acme", OWNER_EMAIL, "9876543210", address, admin))
        .thenReturn(organization);

    service.approve("ar1", null, ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.APPROVED);
    assertThat(request.getOrganization()).isSameAs(organization);
    verify(invitationService)
        .createOwnerInvitation(organization, OWNER_EMAIL, "Olivia", request, admin);
  }

  @Test
  void approveFailsWhenRequestIsAlreadyDecided() {
    givenRequest(AccessRequestStatus.APPROVED);

    assertThatThrownBy(() -> service.approve("ar1", null, ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class);
    verifyNoInteractions(organizationService, invitationService);
  }

  // ---------- resend invitation ----------

  @Test
  void resendRevokesTheOldInvitationAndCreatesANewOne() {
    AccessRequest request = givenRequest(AccessRequestStatus.APPROVED);
    Organization organization = organization();
    request.setOrganization(organization);
    givenAdmin();
    when(invitationRepository.findFirstByAccessRequestIdOrderByCreatedAtDesc("ar1"))
        .thenReturn(Optional.of(invitation()));

    service.resendInvitation("ar1", ADMIN_EMAIL);

    verify(invitationService).revokeActive("ar1");
    verify(invitationService)
        .createOwnerInvitation(organization, OWNER_EMAIL, "Olivia", request, admin);
  }

  @Test
  void resendFailsWhenInvitationWasAlreadyAccepted() {
    AccessRequest request = givenRequest(AccessRequestStatus.APPROVED);
    request.setOrganization(organization());
    Invitation accepted = invitation();
    accepted.setAcceptedAt(Instant.now());
    when(invitationRepository.findFirstByAccessRequestIdOrderByCreatedAtDesc("ar1"))
        .thenReturn(Optional.of(accepted));

    assertThatThrownBy(() -> service.resendInvitation("ar1", ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessage("The invitation has already been accepted");
    verifyNoInteractions(invitationService);
  }
}
