package in.instello.module.accessRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import in.instello.common.address.Address;
import in.instello.common.address.dto.AddressRequest;
import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.RateLimitExceededException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.exceptions.UnauthorizedException;
import in.instello.common.responses.PageResponse;
import in.instello.module.accessRequest.dto.AccessRequestDetail;
import in.instello.module.accessRequest.dto.AccessRequestSummary;
import in.instello.module.accessRequest.dto.ApproveAccessRequestRequest;
import in.instello.module.accessRequest.dto.CreateAccessRequestRequest;
import in.instello.module.accessRequest.dto.CreateAccessRequestResponse;
import in.instello.module.accessRequest.dto.UpdateAccessRequestRequest;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import in.instello.module.accessRequest.repository.AccessRequestRepository;
import in.instello.module.invitation.InvitationService;
import in.instello.module.invitation.entity.Invitation;
import in.instello.module.invitation.entity.InvitationStatus;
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
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InOrder;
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
  private static final String IP_KEY = "access-request:ip:" + IP;
  private static final String EMAIL_KEY = "access-request:email:" + OWNER_EMAIL;
  private static final Duration IP_WINDOW = Duration.ofHours(1);
  private static final Duration EMAIL_WINDOW = Duration.ofDays(1);
  private static final Set<AccessRequestStatus> OPEN =
      EnumSet.of(AccessRequestStatus.PENDING, AccessRequestStatus.CONTACTED);

  @Mock private AccessRequestRepository accessRequestRepository;
  @Mock private InvitationRepository invitationRepository;
  @Mock private UserRepository userRepository;
  @Mock private OrganizationService organizationService;
  @Mock private InvitationService invitationService;
  @Mock private RedisService redisService;

  private final AddressRequest addressRequest =
      new AddressRequest("1 Main St", null, "Chennai", "Tamil Nadu", "600001");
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

  // ---------- helpers ----------

  private CreateAccessRequestRequest submission(String email, String message) {
    return new CreateAccessRequestRequest(
        " Acme ", " Olivia ", " Owner ", email, " 9876543210 ", addressRequest, message);
  }

  private CreateAccessRequestRequest submission(String email) {
    return submission(email, "  hello ");
  }

  private AccessRequest request(AccessRequestStatus status) {
    return AccessRequest.builder()
        .id("ar1")
        .organizationName("Acme")
        .firstName("Olivia")
        .lastName("Owner")
        .email(OWNER_EMAIL)
        .phone("9876543210")
        .address(address)
        .status(status)
        .build();
  }

  private AccessRequest givenRequest(AccessRequestStatus status) {
    AccessRequest request = request(status);
    when(accessRequestRepository.findById("ar1")).thenReturn(Optional.of(request));
    return request;
  }

  private void givenAdmin() {
    when(userRepository.findByEmailIgnoreCase(ADMIN_EMAIL)).thenReturn(Optional.of(admin));
  }

  private void givenLimitCounts(long ipCount, long emailCount) {
    when(redisService.increment(IP_KEY, IP_WINDOW)).thenReturn(ipCount);
    when(redisService.increment(EMAIL_KEY, EMAIL_WINDOW)).thenReturn(emailCount);
  }

  private void givenSaveAssignsId() {
    when(accessRequestRepository.save(any(AccessRequest.class)))
        .thenAnswer(
            invocation -> {
              AccessRequest saved = invocation.getArgument(0);
              saved.setId("ar1");
              return saved;
            });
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

  private Pageable listWith(Pageable requested) {
    when(accessRequestRepository.findAll(
            ArgumentMatchers.<Specification<AccessRequest>>any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of()));

    service.list(AccessRequestStatus.PENDING, "acme", requested);

    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(accessRequestRepository)
        .findAll(ArgumentMatchers.<Specification<AccessRequest>>any(), captor.capture());
    return captor.getValue();
  }

  // ---------- submit ----------

  @Test
  void submitSavesPendingRequestWithTrimmedValuesAndLowercaseEmail() {
    givenLimitCounts(1, 1);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(false);
    givenSaveAssignsId();

    CreateAccessRequestResponse response = service.submit(submission("  Owner@Example.COM "), IP);

    ArgumentCaptor<AccessRequest> captor = ArgumentCaptor.forClass(AccessRequest.class);
    verify(accessRequestRepository).save(captor.capture());
    AccessRequest saved = captor.getValue();
    assertThat(saved.getEmail()).isEqualTo(OWNER_EMAIL);
    assertThat(saved.getOrganizationName()).isEqualTo("Acme");
    assertThat(saved.getFirstName()).isEqualTo("Olivia");
    assertThat(saved.getLastName()).isEqualTo("Owner");
    assertThat(saved.getPhone()).isEqualTo("9876543210");
    assertThat(saved.getMessage()).isEqualTo("hello");
    assertThat(saved.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    assertThat(saved.getAddress()).usingRecursiveComparison().isEqualTo(address);
    assertThat(response.id()).isEqualTo("ar1");
    assertThat(response.status()).isEqualTo(AccessRequestStatus.PENDING);
    verify(redisService).increment(IP_KEY, IP_WINDOW);
    verify(redisService).increment(EMAIL_KEY, EMAIL_WINDOW);
  }

  @Test
  void submitStoresABlankMessageAsNull() {
    givenLimitCounts(1, 1);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(false);
    givenSaveAssignsId();

    service.submit(submission(OWNER_EMAIL, "   "), IP);

    ArgumentCaptor<AccessRequest> captor = ArgumentCaptor.forClass(AccessRequest.class);
    verify(accessRequestRepository).save(captor.capture());
    assertThat(captor.getValue().getMessage()).isNull();
  }

  @Test
  void submitRejectsEmailThatAlreadyHasAnOpenRequest() {
    givenLimitCounts(1, 1);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(true);

    assertThatThrownBy(() -> service.submit(submission(OWNER_EMAIL), IP))
        .isInstanceOf(ConflictException.class);
    verify(accessRequestRepository, never()).save(any());
  }

  @Test
  void submitCountsTheAttemptTowardsBothLimitsEvenWhenItIsADuplicate() {
    givenLimitCounts(1, 1);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(true);

    assertThatThrownBy(() -> service.submit(submission(OWNER_EMAIL), IP))
        .isInstanceOf(ConflictException.class);

    verify(redisService).increment(IP_KEY, IP_WINDOW);
    verify(redisService).increment(EMAIL_KEY, EMAIL_WINDOW);
  }

  @Test
  void submitIsRateLimitedAfterFiveAttemptsFromOneIp() {
    when(redisService.increment(IP_KEY, IP_WINDOW)).thenReturn(6L);
    when(redisService.getRemainingExpiration(IP_KEY)).thenReturn(120L);

    assertThatThrownBy(() -> service.submit(submission(OWNER_EMAIL), IP))
        .isInstanceOfSatisfying(
            RateLimitExceededException.class,
            exception -> assertThat(exception.getRetryAfterSeconds()).isEqualTo(120));
    verify(accessRequestRepository, never()).save(any());
    verify(redisService, never()).increment(eq(EMAIL_KEY), any(Duration.class));
  }

  @Test
  void submitIsRateLimitedAfterThreeAttemptsFromOneEmail() {
    givenLimitCounts(1, 4);
    when(redisService.getRemainingExpiration(EMAIL_KEY)).thenReturn(300L);

    assertThatThrownBy(() -> service.submit(submission(OWNER_EMAIL), IP))
        .isInstanceOfSatisfying(
            RateLimitExceededException.class,
            exception -> assertThat(exception.getRetryAfterSeconds()).isEqualTo(300));
    verify(accessRequestRepository, never()).save(any());
    verify(accessRequestRepository, never()).existsByEmailIgnoreCaseAndStatusIn(any(), any());
  }

  @Test
  void submitIsAllowedAtExactlyTheIpAndEmailLimits() {
    givenLimitCounts(5, 3);
    when(accessRequestRepository.existsByEmailIgnoreCaseAndStatusIn(OWNER_EMAIL, OPEN))
        .thenReturn(false);
    givenSaveAssignsId();

    CreateAccessRequestResponse response = service.submit(submission(OWNER_EMAIL), IP);

    assertThat(response.id()).isEqualTo("ar1");
  }

  // ---------- list ----------

  @Test
  void listCapsPageSizeAndIgnoresUnknownSortFields() {
    Pageable used = listWith(PageRequest.of(0, 500, Sort.by("password")));

    assertThat(used.getPageSize()).isEqualTo(100);
    assertThat(used.getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
  }

  @Test
  void listDefaultsToNewestFirstWhenNoSortIsGiven() {
    Pageable used = listWith(PageRequest.of(0, 20));

    assertThat(used.getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"createdAt", "updatedAt", "status", "organizationName", "email"})
  void listKeepsThePageAndAllowedSortFields(String field) {
    Pageable used = listWith(PageRequest.of(2, 10, Sort.by(Sort.Direction.ASC, field)));

    assertThat(used.getPageNumber()).isEqualTo(2);
    assertThat(used.getPageSize()).isEqualTo(10);
    assertThat(used.getSort()).isEqualTo(Sort.by(Sort.Direction.ASC, field));
  }

  @Test
  void listDropsOnlyTheDisallowedSortFields() {
    Pageable used = listWith(PageRequest.of(0, 20, Sort.by("password", "email")));

    assertThat(used.getSort()).isEqualTo(Sort.by("email"));
  }

  @Test
  void listMapsRequestsToSummariesWithPageMetadata() {
    when(accessRequestRepository.findAll(
            ArgumentMatchers.<Specification<AccessRequest>>any(), any(Pageable.class)))
        .thenReturn(
            new PageImpl<>(
                List.of(request(AccessRequestStatus.PENDING)), PageRequest.of(0, 20), 1));

    PageResponse<AccessRequestSummary> result = service.list(null, null, PageRequest.of(0, 20));

    assertThat(result.totalElements()).isEqualTo(1);
    assertThat(result.totalPages()).isEqualTo(1);
    assertThat(result.page()).isZero();
    assertThat(result.size()).isEqualTo(20);
    assertThat(result.content()).hasSize(1);
    AccessRequestSummary summary = result.content().getFirst();
    assertThat(summary.id()).isEqualTo("ar1");
    assertThat(summary.email()).isEqualTo(OWNER_EMAIL);
    assertThat(summary.city()).isEqualTo("Chennai");
    assertThat(summary.status()).isEqualTo(AccessRequestStatus.PENDING);
  }

  @Test
  void listReturnsAnEmptyPageWhenNothingMatches() {
    when(accessRequestRepository.findAll(
            ArgumentMatchers.<Specification<AccessRequest>>any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

    PageResponse<AccessRequestSummary> result =
        service.list(AccessRequestStatus.APPROVED, "nothing", PageRequest.of(0, 20));

    assertThat(result.content()).isEmpty();
    assertThat(result.totalElements()).isZero();
    assertThat(result.totalPages()).isZero();
  }

  // ---------- get ----------

  @Test
  void getReturnsTheSubmittedValuesOfAnOpenRequest() {
    givenRequest(AccessRequestStatus.PENDING);

    AccessRequestDetail detail = service.get("ar1");

    assertThat(detail.id()).isEqualTo("ar1");
    assertThat(detail.organizationName()).isEqualTo("Acme");
    assertThat(detail.email()).isEqualTo(OWNER_EMAIL);
    assertThat(detail.status()).isEqualTo(AccessRequestStatus.PENDING);
    assertThat(detail.address()).isNotNull();
    assertThat(Objects.requireNonNull(detail.address()).city()).isEqualTo("Chennai");
    assertThat(detail.reviewedBy()).isNull();
    assertThat(detail.organization()).isNull();
    assertThat(detail.invitation()).isNull();
  }

  @Test
  void getIncludesReviewerOrganizationAndLatestInvitationOfAnApprovedRequest() {
    AccessRequest request = givenRequest(AccessRequestStatus.APPROVED);
    request.setOrganization(organization());
    request.setReviewedBy(admin);
    request.setReviewedAt(Instant.now());
    when(invitationRepository.findFirstByAccessRequestIdOrderByCreatedAtDesc("ar1"))
        .thenReturn(Optional.of(invitation()));

    AccessRequestDetail detail = service.get("ar1");

    assertThat(detail.reviewedBy()).isEqualTo(ADMIN_EMAIL);
    assertThat(detail.reviewedAt()).isNotNull();
    assertThat(Objects.requireNonNull(detail.organization()).id()).isEqualTo("org1");
    assertThat(detail.organization().name()).isEqualTo("Acme");
    assertThat(Objects.requireNonNull(detail.invitation()).id()).isEqualTo("inv1");
    assertThat(detail.invitation().status()).isEqualTo(InvitationStatus.PENDING);
  }

  @Test
  void getFailsForAnUnknownRequest() {
    assertThatThrownBy(() -> service.get("missing"))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Access request not found");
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
  void updateCanReturnAContactedRequestToPending() {
    AccessRequest request = givenRequest(AccessRequestStatus.CONTACTED);
    givenAdmin();

    service.update(
        "ar1", new UpdateAccessRequestRequest(AccessRequestStatus.PENDING, null), ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
  }

  @Test
  void updateWithOnlyNotesKeepsTheStatus() {
    AccessRequest request = givenRequest(AccessRequestStatus.CONTACTED);
    givenAdmin();

    service.update("ar1", new UpdateAccessRequestRequest(null, "  note "), ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.CONTACTED);
    assertThat(request.getAdminNotes()).isEqualTo("note");
  }

  @Test
  void updateWithOnlyStatusKeepsTheNotes() {
    AccessRequest request = givenRequest(AccessRequestStatus.PENDING);
    request.setAdminNotes("old note");
    givenAdmin();

    service.update(
        "ar1", new UpdateAccessRequestRequest(AccessRequestStatus.CONTACTED, null), ADMIN_EMAIL);

    assertThat(request.getAdminNotes()).isEqualTo("old note");
  }

  @Test
  void updateTurnsBlankNotesIntoNoNotes() {
    AccessRequest request = givenRequest(AccessRequestStatus.PENDING);
    request.setAdminNotes("old note");
    givenAdmin();

    service.update("ar1", new UpdateAccessRequestRequest(null, "   "), ADMIN_EMAIL);

    assertThat(request.getAdminNotes()).isNull();
  }

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"APPROVED", "REJECTED"})
  void updateCannotApproveOrRejectARequest(AccessRequestStatus closingStatus) {
    AccessRequest request = givenRequest(AccessRequestStatus.PENDING);

    assertThatThrownBy(
            () ->
                service.update(
                    "ar1", new UpdateAccessRequestRequest(closingStatus, null), ADMIN_EMAIL))
        .isInstanceOf(BadRequestException.class);
    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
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

  @Test
  void updateFailsForAnUnknownRequest() {
    assertThatThrownBy(
            () ->
                service.update(
                    "missing",
                    new UpdateAccessRequestRequest(AccessRequestStatus.CONTACTED, null),
                    ADMIN_EMAIL))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void updateFailsWhenTheAdminAccountNoLongerExists() {
    givenRequest(AccessRequestStatus.PENDING);

    assertThatThrownBy(
            () -> service.update("ar1", new UpdateAccessRequestRequest(null, "note"), ADMIN_EMAIL))
        .isInstanceOf(UnauthorizedException.class);
  }

  // ---------- reject ----------

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"PENDING", "CONTACTED"})
  void rejectStoresTrimmedReasonAndReviewerForAnOpenRequest(AccessRequestStatus openStatus) {
    AccessRequest request = givenRequest(openStatus);
    givenAdmin();

    AccessRequestDetail detail = service.reject("ar1", "  incomplete details ", ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.REJECTED);
    assertThat(request.getRejectionReason()).isEqualTo("incomplete details");
    assertThat(request.getReviewedBy()).isSameAs(admin);
    assertThat(request.getReviewedAt()).isNotNull();
    assertThat(detail.status()).isEqualTo(AccessRequestStatus.REJECTED);
    assertThat(detail.rejectionReason()).isEqualTo("incomplete details");
    assertThat(detail.reviewedBy()).isEqualTo(ADMIN_EMAIL);
  }

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"APPROVED", "REJECTED"})
  void rejectFailsWhenRequestIsAlreadyDecided(AccessRequestStatus decidedStatus) {
    AccessRequest request = givenRequest(decidedStatus);

    assertThatThrownBy(() -> service.reject("ar1", "again", ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessage("Access request is already " + decidedStatus.name().toLowerCase(Locale.ROOT));
    assertThat(request.getStatus()).isEqualTo(decidedStatus);
  }

  @Test
  void rejectFailsForAnUnknownRequest() {
    assertThatThrownBy(() -> service.reject("missing", "reason", ADMIN_EMAIL))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  // ---------- approve ----------

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"PENDING", "CONTACTED"})
  void approveCreatesOrganizationAndInvitesTheOwner(AccessRequestStatus openStatus) {
    AccessRequest request = givenRequest(openStatus);
    givenAdmin();
    Organization organization = organization();
    when(organizationService.create("Acme", OWNER_EMAIL, "9876543210", address, admin))
        .thenReturn(organization);

    AccessRequestDetail detail = service.approve("ar1", null, ADMIN_EMAIL);

    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.APPROVED);
    assertThat(request.getOrganization()).isSameAs(organization);
    assertThat(request.getReviewedBy()).isSameAs(admin);
    assertThat(request.getReviewedAt()).isNotNull();
    assertThat(detail.status()).isEqualTo(AccessRequestStatus.APPROVED);
    assertThat(Objects.requireNonNull(detail.organization()).id()).isEqualTo("org1");
    verify(invitationService)
        .createOwnerInvitation(organization, OWNER_EMAIL, "Olivia", request, admin);
  }

  @Test
  void approveKeepsSubmittedValuesForBlankOrMissingOverrides() {
    givenRequest(AccessRequestStatus.PENDING);
    givenAdmin();
    when(organizationService.create("Acme", OWNER_EMAIL, "9876543210", address, admin))
        .thenReturn(organization());

    service.approve("ar1", new ApproveAccessRequestRequest("  ", null, "  ", null), ADMIN_EMAIL);

    verify(organizationService).create("Acme", OWNER_EMAIL, "9876543210", address, admin);
  }

  @Test
  void approveUsesTheTrimmedOverridesForTheOrganization() {
    givenRequest(AccessRequestStatus.PENDING);
    givenAdmin();
    AddressRequest newAddress =
        new AddressRequest("9 Hill Rd", null, "Mumbai", "Maharashtra", "400001");
    when(organizationService.create(
            eq("New Name"), eq("new@example.com"), eq("9123456780"), any(Address.class), eq(admin)))
        .thenReturn(organization());

    service.approve(
        "ar1",
        new ApproveAccessRequestRequest(
            " New Name ", " NEW@Example.com ", " 9123456780 ", newAddress),
        ADMIN_EMAIL);

    ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
    verify(organizationService)
        .create(
            eq("New Name"), eq("new@example.com"), eq("9123456780"), captor.capture(), eq(admin));
    assertThat(captor.getValue().getCity()).isEqualTo("Mumbai");
    assertThat(captor.getValue().getPostalCode()).isEqualTo("400001");
  }

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"APPROVED", "REJECTED"})
  void approveFailsWhenRequestIsAlreadyDecided(AccessRequestStatus decidedStatus) {
    givenRequest(decidedStatus);

    assertThatThrownBy(() -> service.approve("ar1", null, ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class);
    verifyNoInteractions(organizationService, invitationService);
  }

  @Test
  void approveFailsWhenThereIsNoAddressToCreateTheOrganizationWith() {
    AccessRequest request = givenRequest(AccessRequestStatus.PENDING);
    request.setAddress(null);
    givenAdmin();

    assertThatThrownBy(() -> service.approve("ar1", null, ADMIN_EMAIL))
        .isInstanceOf(BadRequestException.class);
    verifyNoInteractions(organizationService, invitationService);
    assertThat(request.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
  }

  @Test
  void approveFailsForAnUnknownRequest() {
    assertThatThrownBy(() -> service.approve("missing", null, ADMIN_EMAIL))
        .isInstanceOf(ResourceNotFoundException.class);
    verifyNoInteractions(organizationService, invitationService);
  }

  @Test
  void approveFailsWhenTheAdminAccountNoLongerExists() {
    givenRequest(AccessRequestStatus.PENDING);

    assertThatThrownBy(() -> service.approve("ar1", null, ADMIN_EMAIL))
        .isInstanceOf(UnauthorizedException.class);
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

    InOrder inOrder = inOrder(invitationService);
    inOrder.verify(invitationService).revokeActive("ar1");
    inOrder
        .verify(invitationService)
        .createOwnerInvitation(organization, OWNER_EMAIL, "Olivia", request, admin);
  }

  @Test
  void resendWorksWhenTheRequestHasNoEarlierInvitation() {
    AccessRequest request = givenRequest(AccessRequestStatus.APPROVED);
    Organization organization = organization();
    request.setOrganization(organization);
    givenAdmin();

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

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"PENDING", "CONTACTED", "REJECTED"})
  void resendFailsWhenTheRequestIsNotApproved(AccessRequestStatus status) {
    givenRequest(status);

    assertThatThrownBy(() -> service.resendInvitation("ar1", ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessage("Only approved requests can have their invitation resent");
    verifyNoInteractions(invitationService);
  }

  @Test
  void resendFailsWhenAnApprovedRequestHasNoOrganization() {
    givenRequest(AccessRequestStatus.APPROVED);

    assertThatThrownBy(() -> service.resendInvitation("ar1", ADMIN_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessage("Only approved requests can have their invitation resent");
    verifyNoInteractions(invitationService);
  }

  @Test
  void resendFailsForAnUnknownRequest() {
    assertThatThrownBy(() -> service.resendInvitation("missing", ADMIN_EMAIL))
        .isInstanceOf(ResourceNotFoundException.class);
    verifyNoInteractions(invitationService);
  }
}
