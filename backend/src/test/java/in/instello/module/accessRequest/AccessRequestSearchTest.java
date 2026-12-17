package in.instello.module.accessRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import in.instello.common.address.Address;
import in.instello.common.responses.PageResponse;
import in.instello.module.accessRequest.dto.AccessRequestSummary;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import in.instello.module.accessRequest.repository.AccessRequestRepository;
import in.instello.module.invitation.InvitationService;
import in.instello.module.invitation.repository.InvitationRepository;
import in.instello.module.organization.OrganizationService;
import in.instello.module.user.repository.UserRepository;
import in.instello.redis.RedisService;
import in.instello.support.PostgresJpaTest;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Runs AccessRequestService.list against real PostgreSQL to check filtering, search and paging. */
@PostgresJpaTest
class AccessRequestSearchTest {

  @Autowired private AccessRequestRepository repository;

  private AccessRequestService service;

  @BeforeEach
  void setUp() {
    service =
        new AccessRequestService(
            repository,
            mock(InvitationRepository.class),
            mock(UserRepository.class),
            mock(OrganizationService.class),
            mock(InvitationService.class),
            mock(RedisService.class));
  }

  private void save(
      String organizationName,
      String firstName,
      String lastName,
      String email,
      AccessRequestStatus status) {
    repository.saveAndFlush(
        AccessRequest.builder()
            .organizationName(organizationName)
            .firstName(firstName)
            .lastName(lastName)
            .email(email)
            .phone("9876543210")
            .address(
                Address.builder()
                    .lineOne("1 Main St")
                    .city("Chennai")
                    .state("Tamil Nadu")
                    .postalCode("600001")
                    .build())
            .status(status)
            .build());
  }

  private void saveSampleRequests() {
    save("Acme Schools", "Olivia", "Owner", "olivia@acme.test", AccessRequestStatus.PENDING);
    save("Bright Academy", "Ravi", "Kumar", "ravi@bright.test", AccessRequestStatus.CONTACTED);
    save("Cedar College", "Meera", "Nair", "meera@cedar.test", AccessRequestStatus.APPROVED);
    save("Delta Institute", "Arun", "Iyer", "arun@delta.test", AccessRequestStatus.REJECTED);
  }

  private PageResponse<AccessRequestSummary> list(
      @Nullable AccessRequestStatus status, @Nullable String search) {
    return service.list(status, search, PageRequest.of(0, 20));
  }

  private static List<String> emails(PageResponse<AccessRequestSummary> page) {
    return page.content().stream().map(AccessRequestSummary::email).toList();
  }

  // ---------- filters ----------

  @Test
  void withoutFiltersEveryRequestIsReturnedNewestFirst() {
    saveSampleRequests();

    PageResponse<AccessRequestSummary> result = list(null, null);

    assertThat(result.totalElements()).isEqualTo(4);
    assertThat(emails(result))
        .containsExactly(
            "arun@delta.test", "meera@cedar.test", "ravi@bright.test", "olivia@acme.test");
  }

  @ParameterizedTest
  @ValueSource(strings = {"PENDING", "CONTACTED", "APPROVED", "REJECTED"})
  void theStatusFilterReturnsOnlyRequestsWithThatStatus(String status) {
    saveSampleRequests();

    PageResponse<AccessRequestSummary> result = list(AccessRequestStatus.valueOf(status), null);

    assertThat(result.content()).hasSize(1);
    assertThat(result.content().getFirst().status()).isEqualTo(AccessRequestStatus.valueOf(status));
  }

  // ---------- search ----------

  @Test
  void searchMatchesPartOfTheOrganizationNameIgnoringCase() {
    saveSampleRequests();

    assertThat(emails(list(null, "ACME SCH"))).containsExactly("olivia@acme.test");
  }

  @Test
  void searchMatchesPartOfTheFirstName() {
    saveSampleRequests();

    assertThat(emails(list(null, "avi"))).containsExactly("ravi@bright.test");
  }

  @Test
  void searchMatchesPartOfTheLastName() {
    saveSampleRequests();

    assertThat(emails(list(null, "NAIR"))).containsExactly("meera@cedar.test");
  }

  @Test
  void searchMatchesPartOfTheEmail() {
    saveSampleRequests();

    assertThat(emails(list(null, "@delta"))).containsExactly("arun@delta.test");
  }

  @Test
  void searchIgnoresSurroundingWhitespace() {
    saveSampleRequests();

    assertThat(emails(list(null, "  acme  "))).containsExactly("olivia@acme.test");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void aBlankSearchIsIgnored(String search) {
    saveSampleRequests();

    assertThat(list(null, search).totalElements()).isEqualTo(4);
  }

  @Test
  void searchDoesNotMatchThePhoneNumber() {
    saveSampleRequests();

    assertThat(list(null, "9876543210").content()).isEmpty();
  }

  @Test
  void statusAndSearchAreCombined() {
    saveSampleRequests();
    save("Acme Day School", "Sara", "Shah", "sara@acme.test", AccessRequestStatus.REJECTED);

    assertThat(emails(list(AccessRequestStatus.REJECTED, "acme")))
        .containsExactly("sara@acme.test");
    assertThat(emails(list(AccessRequestStatus.APPROVED, "acme"))).isEmpty();
  }

  @Test
  void noMatchReturnsAnEmptyPage() {
    saveSampleRequests();

    PageResponse<AccessRequestSummary> result = list(null, "nothing-like-this");

    assertThat(result.content()).isEmpty();
    assertThat(result.totalElements()).isZero();
    assertThat(result.totalPages()).isZero();
  }

  // ---------- paging and sorting ----------

  @Test
  void resultsArePagedWithTotals() {
    saveSampleRequests();
    save("Echo School", "Nila", "Das", "nila@echo.test", AccessRequestStatus.PENDING);

    PageResponse<AccessRequestSummary> result =
        service.list(null, null, PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "email")));

    assertThat(result.page()).isEqualTo(1);
    assertThat(result.size()).isEqualTo(2);
    assertThat(result.totalElements()).isEqualTo(5);
    assertThat(result.totalPages()).isEqualTo(3);
    assertThat(emails(result)).containsExactly("nila@echo.test", "olivia@acme.test");
  }

  @Test
  void resultsCanBeSortedByOrganizationName() {
    saveSampleRequests();

    PageResponse<AccessRequestSummary> result =
        service.list(null, null, PageRequest.of(0, 20, Sort.by("organizationName")));

    assertThat(result.content())
        .extracting(AccessRequestSummary::organizationName)
        .containsExactly("Acme Schools", "Bright Academy", "Cedar College", "Delta Institute");
  }

  @Test
  void aSortFieldThatIsNotAllowedFallsBackToNewestFirst() {
    saveSampleRequests();

    PageResponse<AccessRequestSummary> result =
        service.list(null, null, PageRequest.of(0, 20, Sort.by("phone")));

    assertThat(emails(result).getFirst()).isEqualTo("arun@delta.test");
  }

  @Test
  void aPageSizeAbove100IsCappedAt100() {
    saveSampleRequests();

    PageResponse<AccessRequestSummary> result = service.list(null, null, PageRequest.of(0, 500));

    assertThat(result.size()).isEqualTo(100);
    assertThat(result.totalElements()).isEqualTo(4);
  }
}
