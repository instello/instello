package in.instello.module.accessRequest.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import in.instello.module.organization.entity.Organization;
import in.instello.module.organization.repository.OrganizationRepository;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

@PostgresJpaTest
class AccessRequestRepositoryTest {

  private static final Set<AccessRequestStatus> OPEN =
      EnumSet.of(AccessRequestStatus.PENDING, AccessRequestStatus.CONTACTED);

  @Autowired private AccessRequestRepository repository;
  @Autowired private OrganizationRepository organizationRepository;
  @Autowired private UserRepository userRepository;
  @Autowired private EntityManager entityManager;

  private static Address address() {
    return Address.builder()
        .lineOne("1 Main St")
        .city("Chennai")
        .state("Tamil Nadu")
        .postalCode("600001")
        .build();
  }

  private AccessRequest.AccessRequestBuilder builder(String email) {
    return AccessRequest.builder()
        .organizationName("Acme")
        .firstName("Olivia")
        .lastName("Owner")
        .email(email)
        .phone("9876543210")
        .address(address());
  }

  private AccessRequest save(String email, AccessRequestStatus status) {
    return repository.saveAndFlush(builder(email).status(status).build());
  }

  private Organization saveOrganization() {
    return organizationRepository.saveAndFlush(
        Organization.builder()
            .name("Acme")
            .email("acme@example.com")
            .phone("9876543210")
            .address(address())
            .build());
  }

  // ---------- existsByEmailIgnoreCaseAndStatusIn ----------

  @Test
  void existsByEmailIgnoreCaseAndStatusInFindsOpenRequestIgnoringCase() {
    save("owner@example.com", AccessRequestStatus.PENDING);

    assertThat(repository.existsByEmailIgnoreCaseAndStatusIn("OWNER@Example.com", OPEN)).isTrue();
  }

  @Test
  void existsByEmailIgnoreCaseAndStatusInIgnoresDecidedRequestsAndOtherEmails() {
    save("owner@example.com", AccessRequestStatus.REJECTED);
    save("other@example.com", AccessRequestStatus.PENDING);

    assertThat(repository.existsByEmailIgnoreCaseAndStatusIn("owner@example.com", OPEN)).isFalse();
  }

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"PENDING", "CONTACTED"})
  void anOpenStatusCountsAsInReview(AccessRequestStatus status) {
    save("owner@example.com", status);

    assertThat(repository.existsByEmailIgnoreCaseAndStatusIn("owner@example.com", OPEN)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(
      value = AccessRequestStatus.class,
      names = {"APPROVED", "REJECTED"})
  void aDecidedStatusDoesNotCountAsInReview(AccessRequestStatus status) {
    save("owner@example.com", status);

    assertThat(repository.existsByEmailIgnoreCaseAndStatusIn("owner@example.com", OPEN)).isFalse();
  }

  @Test
  void aRejectedRequestDoesNotBlockANewOneButAnotherOpenRequestDoes() {
    save("owner@example.com", AccessRequestStatus.REJECTED);
    assertThat(repository.existsByEmailIgnoreCaseAndStatusIn("owner@example.com", OPEN)).isFalse();

    save("owner@example.com", AccessRequestStatus.PENDING);

    assertThat(repository.existsByEmailIgnoreCaseAndStatusIn("owner@example.com", OPEN)).isTrue();
  }

  // ---------- saving ----------

  @Test
  void savedRequestGetsGeneratedIdDefaultStatusAndTimestamps() {
    AccessRequest saved = save("owner@example.com", AccessRequestStatus.PENDING);

    assertThat(saved.getId()).isNotBlank();
    assertThat(saved.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    assertThat(saved.getCreatedAt()).isNotNull();
  }

  @Test
  void aRequestWithoutAStatusIsSavedAsPending() {
    AccessRequest saved = repository.saveAndFlush(builder("owner@example.com").build());
    entityManager.clear();

    AccessRequest found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
  }

  @Test
  void addressIsSavedWithTheDefaultCountry() {
    AccessRequest saved = save("owner@example.com", AccessRequestStatus.PENDING);
    entityManager.clear();

    AccessRequest found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getAddress()).isNotNull();
    assertThat(Objects.requireNonNull(found.getAddress()).getLineOne()).isEqualTo("1 Main St");
    assertThat(found.getAddress().getCity()).isEqualTo("Chennai");
    assertThat(found.getAddress().getState()).isEqualTo("Tamil Nadu");
    assertThat(found.getAddress().getPostalCode()).isEqualTo("600001");
    assertThat(found.getAddress().getCountry()).isEqualTo("India");
  }

  @Test
  void aLongMessageAndAdminNotesAreSavedInFull() {
    AccessRequest saved =
        repository.saveAndFlush(
            builder("owner@example.com")
                .message("m".repeat(2000))
                .adminNotes("n".repeat(5000))
                .rejectionReason("r".repeat(2000))
                .build());
    entityManager.clear();

    AccessRequest found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getMessage()).hasSize(2000);
    assertThat(found.getAdminNotes()).hasSize(5000);
    assertThat(found.getRejectionReason()).hasSize(2000);
  }

  @Test
  void reviewerAndReviewTimeAreSaved() {
    User admin = userRepository.saveAndFlush(User.builder().email("admin@example.com").build());
    AccessRequest saved =
        repository.saveAndFlush(
            builder("owner@example.com").reviewedBy(admin).reviewedAt(Instant.now()).build());
    entityManager.clear();

    AccessRequest found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getReviewedBy()).isNotNull();
    assertThat(Objects.requireNonNull(found.getReviewedBy()).getEmail())
        .isEqualTo("admin@example.com");
    assertThat(found.getReviewedAt()).isNotNull();
  }

  // ---------- organization link ----------

  @Test
  void anApprovedRequestKeepsItsOrganization() {
    Organization organization = saveOrganization();
    AccessRequest saved =
        repository.saveAndFlush(
            builder("owner@example.com")
                .status(AccessRequestStatus.APPROVED)
                .organization(organization)
                .build());
    entityManager.clear();

    AccessRequest found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getOrganization()).isNotNull();
    assertThat(Objects.requireNonNull(found.getOrganization()).getId())
        .isEqualTo(organization.getId());
  }

  @Test
  void anOrganizationCanBeLinkedToOnlyOneRequest() {
    Organization organization = saveOrganization();
    repository.saveAndFlush(
        builder("owner@example.com")
            .status(AccessRequestStatus.APPROVED)
            .organization(organization)
            .build());

    assertThatThrownBy(
            () ->
                repository.saveAndFlush(
                    builder("other@example.com")
                        .status(AccessRequestStatus.APPROVED)
                        .organization(organization)
                        .build()))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}
