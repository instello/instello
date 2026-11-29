package in.instello.module.accessRequest.repository;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.common.address.Address;
import in.instello.module.accessRequest.entity.AccessRequest;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import in.instello.support.PostgresJpaTest;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@PostgresJpaTest
class AccessRequestRepositoryTest {

  private static final Set<AccessRequestStatus> OPEN =
      EnumSet.of(AccessRequestStatus.PENDING, AccessRequestStatus.CONTACTED);

  @Autowired private AccessRequestRepository repository;

  private AccessRequest save(String email, AccessRequestStatus status) {
    return repository.saveAndFlush(
        AccessRequest.builder()
            .organizationName("Acme")
            .firstName("Olivia")
            .lastName("Owner")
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

  @Test
  void savedRequestGetsGeneratedIdDefaultStatusAndTimestamps() {
    AccessRequest saved = save("owner@example.com", AccessRequestStatus.PENDING);

    assertThat(saved.getId()).isNotBlank();
    assertThat(saved.getStatus()).isEqualTo(AccessRequestStatus.PENDING);
    assertThat(saved.getCreatedAt()).isNotNull();
  }
}
