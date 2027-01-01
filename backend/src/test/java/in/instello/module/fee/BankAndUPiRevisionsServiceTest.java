package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.fee.entity.BankAndUPiRevisions;
import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.repository.BankAndUPiRevisionsRepository;
import in.instello.module.fee.service.BankAndUPiRevisionsService;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class BankAndUPiRevisionsServiceTest {

  private static final String INSTITUTION_IDENTIFIER = "ksdc";
  private static final Instant OCCURRED_AT = Instant.parse("2027-01-01T10:00:00Z");

  @Mock private InstitutionService institutionService;
  @Mock private BankAndUPiRevisionsRepository revisionsRepository;

  private BankAndUPiRevisionsService service;
  private Institution institution;
  private User actor;

  @BeforeEach
  void setUp() {
    service = new BankAndUPiRevisionsService(institutionService, revisionsRepository);
    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    actor = User.builder().id("staff-id").email("staff@example.edu").build();
  }

  @Test
  void recordStoresOnlyValuesThatChanged() {
    Map<String, Object> before = new LinkedHashMap<>();
    before.put("bankName", "Old Bank");
    before.put("accountNumber", "1234");
    before.put("unchanged", "same");
    Map<String, Object> after = new LinkedHashMap<>();
    after.put("bankName", "New Bank");
    after.put("accountNumber", "1234");
    after.put("unchanged", "same");
    after.put("added", "value");
    when(revisionsRepository.saveAndFlush(any(BankAndUPiRevisions.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    BankAndUPiRevisions revision =
        service.record(
            institution, ResourceType.BANK_ACCOUNT, "bank-id", Action.UPDATE, actor, before, after);

    assertThat(revision.getInstitution()).isSameAs(institution);
    assertThat(revision.getResourceType()).isEqualTo(ResourceType.BANK_ACCOUNT);
    assertThat(revision.getResourceId()).isEqualTo("bank-id");
    assertThat(revision.getAction()).isEqualTo(Action.UPDATE);
    assertThat(revision.getActor()).isSameAs(actor);
    assertThat(revision.getBeforeValues()).containsExactly(Map.entry("bankName", "Old Bank"));
    assertThat(revision.getAfterValues())
        .containsExactly(Map.entry("bankName", "New Bank"), Map.entry("added", "value"));
  }

  @Test
  void listTrimsOptionalFiltersAndReturnsPageMetadata() {
    givenInstitution();
    BankAndUPiRevisions revision = revision("revision-id", institution, actor);
    when(revisionsRepository.search(
            institution, ResourceType.UPI_ACCOUNT, "upi-id", "staff-id", PageRequest.of(1, 10)))
        .thenReturn(new PageImpl<>(List.of(revision), PageRequest.of(1, 10), 11));

    var response =
        service.list(
            INSTITUTION_IDENTIFIER, ResourceType.UPI_ACCOUNT, " upi-id ", " staff-id ", 1, 10);

    assertThat(response.items()).hasSize(1);
    assertThat(response.items().getFirst().id()).isEqualTo("revision-id");
    assertThat(response.items().getFirst().actorId()).isEqualTo(actor.getId());
    assertThat(response.totalElements()).isEqualTo(11);
    assertThat(response.totalPages()).isEqualTo(2);
  }

  @Test
  void listPassesNullForBlankOptionalFilters() {
    givenInstitution();
    when(revisionsRepository.search(institution, null, null, null, PageRequest.of(0, 20)))
        .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

    var response = service.list(INSTITUTION_IDENTIFIER, null, "  ", null, 0, 20);

    assertThat(response.items()).isEmpty();
    verify(revisionsRepository).search(institution, null, null, null, PageRequest.of(0, 20));
  }

  @Test
  void getReturnsRevisionInRequestedInstitution() {
    givenInstitution();
    when(revisionsRepository.findById("revision-id"))
        .thenReturn(Optional.of(revision("revision-id", institution, actor)));

    var response = service.get(INSTITUTION_IDENTIFIER, " revision-id ");

    assertThat(response.id()).isEqualTo("revision-id");
    assertThat(response.actorId()).isEqualTo(actor.getId());
    assertThat(response.resourceType()).isEqualTo(ResourceType.BANK_ACCOUNT);
  }

  @Test
  void getHidesRevisionFromAnotherInstitution() {
    givenInstitution();
    Institution anotherInstitution =
        Institution.builder().id("another-institution").name("Other").slug("other").build();
    when(revisionsRepository.findById("revision-id"))
        .thenReturn(Optional.of(revision("revision-id", anotherInstitution, actor)));

    assertThatThrownBy(() -> service.get(INSTITUTION_IDENTIFIER, "revision-id"))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("Revision not found");
  }

  @Test
  void listRejectsInvalidPaginationBeforeResolvingInstitution() {
    assertThatThrownBy(() -> service.list(INSTITUTION_IDENTIFIER, null, null, null, 0, 0))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Pagination");
    verify(institutionService, never()).findOrThrow(any());
    verify(revisionsRepository, never()).search(any(), any(), any(), any(), any());
  }

  private void givenInstitution() {
    when(institutionService.findOrThrow(INSTITUTION_IDENTIFIER)).thenReturn(institution);
  }

  private BankAndUPiRevisions revision(
      String id, Institution revisionInstitution, User revisionActor) {
    return BankAndUPiRevisions.builder()
        .id(id)
        .institution(revisionInstitution)
        .resourceType(ResourceType.BANK_ACCOUNT)
        .resourceId("bank-id")
        .action(Action.UPDATE)
        .actor(revisionActor)
        .beforeValues(Map.of("bankName", "Old Bank"))
        .afterValues(Map.of("bankName", "New Bank"))
        .occurredAt(OCCURRED_AT)
        .build();
  }
}
