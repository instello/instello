package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.module.fee.dto.BankAccount.BankAccountRequest.Create;
import in.instello.module.fee.dto.BankAccount.BankAccountRequest.Update;
import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.BankAccount.Status;
import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.repository.BankAccountRepository;
import in.instello.module.fee.service.BankAccountService;
import in.instello.module.fee.service.BankAndUPiRevisionsService;
import in.instello.module.fee.service.FeeCategoryService;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceTest {

  private static final String INSTITUTION_IDENTIFIER = "ksdc";
  private static final String ACTOR_EMAIL = "staff@example.edu";
  private static final Instant CREATED_AT = Instant.parse("2027-01-01T10:00:00Z");

  @Mock private InstitutionService institutionService;
  @Mock private BankAccountRepository bankAccountRepository;
  @Mock private FeeCategoryService feeCategoryService;
  @Mock private BankAndUPiRevisionsService revisionsService;

  private BankAccountService service;
  private Institution institution;
  private User actor;

  @BeforeEach
  void setUp() {
    service =
        new BankAccountService(
            institutionService, bankAccountRepository, feeCategoryService, revisionsService);
    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    actor = User.builder().id("staff-id").email(ACTOR_EMAIL).build();
  }

  @Test
  void createStoresActorAndRecordsCreateRevision() {
    givenInstitution();
    givenActor();
    when(bankAccountRepository.existsByInstitutionAndAccountNumber(institution, "123456789012"))
        .thenReturn(false);
    when(bankAccountRepository.saveAndFlush(any(BankAccount.class)))
        .thenAnswer(
            invocation -> {
              BankAccount saved = invocation.getArgument(0);
              saved.setId("bank-id");
              return saved;
            });

    var response =
        service.create(
            INSTITUTION_IDENTIFIER,
            new Create(
                "State Bank of India",
                "KSDC Institution",
                "123456789012",
                "SBIN0001234",
                "Current",
                "Bengaluru Main Branch",
                "12 College Road, Bengaluru"),
            ACTOR_EMAIL);

    assertThat(response.id()).isEqualTo("bank-id");
    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(response.createdBy()).isEqualTo(actor.getId());
    assertThat(response.updatedBy()).isNull();
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.BANK_ACCOUNT),
            eq("bank-id"),
            eq(Action.CREATE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void createRejectsDuplicateAccountNumberWithoutSaving() {
    givenInstitution();
    givenActor();
    when(bankAccountRepository.existsByInstitutionAndAccountNumber(institution, "123456789012"))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.create(
                    INSTITUTION_IDENTIFIER,
                    new Create(
                        "State Bank of India",
                        "KSDC Institution",
                        "123456789012",
                        "SBIN0001234",
                        "Current",
                        "Bengaluru Main Branch",
                        "12 College Road, Bengaluru"),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("account number already exists");
    verify(bankAccountRepository, never()).saveAndFlush(any(BankAccount.class));
  }

  @Test
  void listMasksAccountNumberAndReturnsActorIds() {
    givenInstitution();
    BankAccount account = bankAccount(Status.ACTIVE);
    when(bankAccountRepository.findByInstitutionAndStatusOrderByBankNameAscIdAsc(
            eq(institution), eq(Status.ACTIVE), eq(PageRequest.of(0, 20))))
        .thenReturn(new PageImpl<>(List.of(account), PageRequest.of(0, 20), 1));

    var response = service.list(INSTITUTION_IDENTIFIER, Status.ACTIVE, 0, 20);

    assertThat(response.total()).isEqualTo(1);
    assertThat(response.items()).hasSize(1);
    assertThat(response.items().getFirst().accountNumber()).isEqualTo("********9012");
    assertThat(response.items().getFirst().createdBy()).isEqualTo(actor.getId());
    assertThat(response.items().getFirst().updatedBy()).isNull();
  }

  @Test
  void getReturnsAccountDetailsAndCreatorId() {
    givenInstitution();
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(bankAccount(Status.ACTIVE)));

    var response = service.get(INSTITUTION_IDENTIFIER, "bank-id");

    assertThat(response.id()).isEqualTo("bank-id");
    assertThat(response.accountNumber()).isEqualTo("123456789012");
    assertThat(response.createdBy()).isEqualTo(actor.getId());
  }

  @Test
  void updateStoresActorAndRecordsUpdateRevision() {
    givenInstitution();
    givenActor();
    BankAccount account = bankAccount(Status.ACTIVE);
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(account));
    when(bankAccountRepository.saveAndFlush(account)).thenReturn(account);

    var response =
        service.update(
            INSTITUTION_IDENTIFIER,
            "bank-id",
            new Update("Updated Bank", null, null, null, null, null, null),
            ACTOR_EMAIL);

    assertThat(account.getBankName()).isEqualTo("Updated Bank");
    assertThat(account.getUpdatedBy()).isSameAs(actor);
    assertThat(response.updatedBy()).isEqualTo(actor.getId());
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.BANK_ACCOUNT),
            eq("bank-id"),
            eq(Action.UPDATE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void updateRejectsDuplicateAccountNumber() {
    givenInstitution();
    givenActor();
    BankAccount account = bankAccount(Status.ACTIVE);
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(account));
    when(bankAccountRepository.existsByInstitutionAndAccountNumberAndIdNot(
            institution, "999999999999", "bank-id"))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.update(
                    INSTITUTION_IDENTIFIER,
                    "bank-id",
                    new Update(null, null, "999999999999", null, null, null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("account number already exists");
    verify(bankAccountRepository, never()).saveAndFlush(any(BankAccount.class));
  }

  @Test
  void updateRejectsArchivedAccount() {
    givenInstitution();
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(bankAccount(Status.ARCHIVED)));

    assertThatThrownBy(
            () ->
                service.update(
                    INSTITUTION_IDENTIFIER,
                    "bank-id",
                    new Update("Updated Bank", null, null, null, null, null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("not active");
    verify(bankAccountRepository, never()).saveAndFlush(any(BankAccount.class));
  }

  @Test
  void archiveChangesStatusAndReturnsArchiverId() {
    givenInstitution();
    givenActor();
    BankAccount account = bankAccount(Status.ACTIVE);
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(account));
    when(bankAccountRepository.saveAndFlush(account)).thenReturn(account);

    var response = service.archive(INSTITUTION_IDENTIFIER, "bank-id", ACTOR_EMAIL);

    assertThat(response.status()).isEqualTo(Status.ARCHIVED);
    assertThat(response.archivedBy()).isEqualTo(actor.getId());
    assertThat(account.getArchivedBy()).isSameAs(actor);
    assertThat(account.getUpdatedBy()).isSameAs(actor);
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.BANK_ACCOUNT),
            eq("bank-id"),
            eq(Action.ARCHIVE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void archiveRejectsAlreadyArchivedAccount() {
    givenInstitution();
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(bankAccount(Status.ARCHIVED)));

    assertThatThrownBy(() -> service.archive(INSTITUTION_IDENTIFIER, "bank-id", ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already archived");
    verify(bankAccountRepository, never()).saveAndFlush(any(BankAccount.class));
  }

  @Test
  void unarchiveClearsArchiveMetadataAndRecordsUnarchiveRevision() {
    givenInstitution();
    givenActor();
    BankAccount account = bankAccount(Status.ARCHIVED);
    account.setArchivedAt(CREATED_AT);
    account.setArchivedBy(actor);
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(account));
    when(bankAccountRepository.saveAndFlush(account)).thenReturn(account);

    var response = service.unarchive(INSTITUTION_IDENTIFIER, "bank-id", ACTOR_EMAIL);

    assertThat(response.status()).isEqualTo(Status.ACTIVE);
    assertThat(response.archivedBy()).isNull();
    assertThat(response.updatedBy()).isEqualTo(actor.getId());
    assertThat(account.getArchivedAt()).isNull();
    assertThat(account.getArchivedBy()).isNull();
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.BANK_ACCOUNT),
            eq("bank-id"),
            eq(Action.UNARCHIVE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void unarchiveRejectsActiveAccount() {
    givenInstitution();
    when(bankAccountRepository.findByInstitutionAndId(institution, "bank-id"))
        .thenReturn(Optional.of(bankAccount(Status.ACTIVE)));

    assertThatThrownBy(() -> service.unarchive(INSTITUTION_IDENTIFIER, "bank-id", ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Only archived bank accounts");
    verify(bankAccountRepository, never()).saveAndFlush(any(BankAccount.class));
  }

  @Test
  void listRejectsInvalidPagination() {
    assertThatThrownBy(() -> service.list(INSTITUTION_IDENTIFIER, Status.ACTIVE, -1, 20))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Pagination");
    verify(institutionService, never()).findOrThrow(any());
  }

  private void givenInstitution() {
    when(institutionService.findOrThrow(INSTITUTION_IDENTIFIER)).thenReturn(institution);
  }

  private void givenActor() {
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
  }

  private BankAccount bankAccount(Status status) {
    return BankAccount.builder()
        .id("bank-id")
        .institution(institution)
        .bankName("State Bank of India")
        .accountHolderName("KSDC Institution")
        .accountNumber("123456789012")
        .ifsc("SBIN0001234")
        .type("Current")
        .branchName("Bengaluru Main Branch")
        .address("12 College Road, Bengaluru")
        .status(status)
        .createdBy(actor)
        .createdAt(CREATED_AT)
        .build();
  }
}
