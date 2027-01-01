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
import in.instello.module.fee.dto.UpiAccount.UpiAccountRequest.Create;
import in.instello.module.fee.dto.UpiAccount.UpiAccountRequest.Update;
import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.entity.UpiAccount;
import in.instello.module.fee.repository.UpiAccountRepository;
import in.instello.module.fee.service.BankAccountService;
import in.instello.module.fee.service.BankAndUPiRevisionsService;
import in.instello.module.fee.service.FeeCategoryService;
import in.instello.module.fee.service.UpiAccountService;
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
class UpiAccountServiceTest {

  private static final String INSTITUTION_IDENTIFIER = "ksdc";
  private static final String BANK_ID = "bank-id";
  private static final String UPI_ID = "upi-id";
  private static final String ACTOR_EMAIL = "staff@example.edu";
  private static final Instant CREATED_AT = Instant.parse("2027-01-01T10:00:00Z");

  @Mock private InstitutionService institutionService;
  @Mock private BankAccountService bankAccountService;
  @Mock private UpiAccountRepository upiAccountRepository;
  @Mock private FeeCategoryService feeCategoryService;
  @Mock private BankAndUPiRevisionsService revisionsService;

  private UpiAccountService service;
  private Institution institution;
  private BankAccount bankAccount;
  private User actor;

  @BeforeEach
  void setUp() {
    service =
        new UpiAccountService(
            institutionService,
            bankAccountService,
            upiAccountRepository,
            feeCategoryService,
            revisionsService);
    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    actor = User.builder().id("staff-id").email(ACTOR_EMAIL).build();
    bankAccount =
        BankAccount.builder()
            .id(BANK_ID)
            .institution(institution)
            .bankName("State Bank of India")
            .accountHolderName("KSDC Institution")
            .accountNumber("123456789012")
            .ifsc("SBIN0001234")
            .type("Current")
            .branchName("Bengaluru Main Branch")
            .address("12 College Road, Bengaluru")
            .status(BankAccount.Status.ACTIVE)
            .createdBy(actor)
            .createdAt(CREATED_AT)
            .build();
  }

  @Test
  void createStoresActorAndRecordsCreateRevision() {
    givenInstitution();
    givenActiveBank();
    givenActor();
    when(upiAccountRepository.existsByInstitutionAndUpiIdIgnoreCaseAndStatus(
            institution, "ksdcfees@sbi", UpiAccount.Status.ACTIVE))
        .thenReturn(false);
    when(upiAccountRepository.saveAndFlush(any(UpiAccount.class)))
        .thenAnswer(
            invocation -> {
              UpiAccount saved = invocation.getArgument(0);
              saved.setId(UPI_ID);
              return saved;
            });

    var response =
        service.create(
            INSTITUTION_IDENTIFIER,
            BANK_ID,
            new Create(
                "College Fees UPI", "ksdcfees@sbi", "9876543210", "https://qr.example/ksdc.png"),
            ACTOR_EMAIL);

    assertThat(response.id()).isEqualTo(UPI_ID);
    assertThat(response.bankAccountId()).isEqualTo(BANK_ID);
    assertThat(response.status()).isEqualTo(UpiAccount.Status.ACTIVE);
    assertThat(response.createdBy()).isEqualTo(actor.getId());
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.UPI_ACCOUNT),
            eq(UPI_ID),
            eq(Action.CREATE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void createRejectsDuplicateActiveUpiId() {
    givenInstitution();
    givenActiveBank();
    givenActor();
    when(upiAccountRepository.existsByInstitutionAndUpiIdIgnoreCaseAndStatus(
            institution, "ksdcfees@sbi", UpiAccount.Status.ACTIVE))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.create(
                    INSTITUTION_IDENTIFIER,
                    BANK_ID,
                    new Create("College Fees UPI", "ksdcfees@sbi", null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already uses this UPI ID");
    verify(upiAccountRepository, never()).saveAndFlush(any(UpiAccount.class));
  }

  @Test
  void listReturnsAccountsAndActorIds() {
    givenInstitution();
    givenBank();
    UpiAccount account = upiAccount(UpiAccount.Status.ACTIVE);
    when(upiAccountRepository.findByInstitutionAndBankAccountAndStatusOrderByNameAscIdAsc(
            eq(institution),
            eq(bankAccount),
            eq(UpiAccount.Status.ACTIVE),
            eq(PageRequest.of(0, 20))))
        .thenReturn(new PageImpl<>(List.of(account), PageRequest.of(0, 20), 1));

    var response = service.list(INSTITUTION_IDENTIFIER, BANK_ID, UpiAccount.Status.ACTIVE, 0, 20);

    assertThat(response.total()).isEqualTo(1);
    assertThat(response.items()).hasSize(1);
    assertThat(response.items().getFirst().bankAccountId()).isEqualTo(BANK_ID);
    assertThat(response.items().getFirst().createdBy()).isEqualTo(actor.getId());
    assertThat(response.items().getFirst().key()).isEqualTo("college-fees-upi");
  }

  @Test
  void getReturnsUpiDetails() {
    givenInstitution();
    givenBank();
    when(upiAccountRepository.findByInstitutionAndBankAccountAndId(
            institution, bankAccount, UPI_ID))
        .thenReturn(Optional.of(upiAccount(UpiAccount.Status.ACTIVE)));

    var response = service.get(INSTITUTION_IDENTIFIER, BANK_ID, UPI_ID);

    assertThat(response.id()).isEqualTo(UPI_ID);
    assertThat(response.upiId()).isEqualTo("ksdcfees@sbi");
    assertThat(response.createdBy()).isEqualTo(actor.getId());
  }

  @Test
  void updateChangesFieldsAndRecordsRevision() {
    givenInstitution();
    givenActiveBank();
    givenActor();
    UpiAccount account = upiAccount(UpiAccount.Status.ACTIVE);
    when(upiAccountRepository.findByInstitutionAndBankAccountAndId(
            institution, bankAccount, UPI_ID))
        .thenReturn(Optional.of(account));
    when(upiAccountRepository.saveAndFlush(account)).thenReturn(account);

    var response =
        service.update(
            INSTITUTION_IDENTIFIER,
            BANK_ID,
            UPI_ID,
            new Update("Student Payments UPI", "students@sbi", null, null),
            ACTOR_EMAIL);

    assertThat(response.name()).isEqualTo("Student Payments UPI");
    assertThat(response.upiId()).isEqualTo("students@sbi");
    assertThat(response.updatedBy()).isEqualTo(actor.getId());
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.UPI_ACCOUNT),
            eq(UPI_ID),
            eq(Action.UPDATE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void updateRejectsDuplicateActiveUpiId() {
    givenInstitution();
    givenActiveBank();
    UpiAccount account = upiAccount(UpiAccount.Status.ACTIVE);
    when(upiAccountRepository.findByInstitutionAndBankAccountAndId(
            institution, bankAccount, UPI_ID))
        .thenReturn(Optional.of(account));
    when(upiAccountRepository.existsByInstitutionAndUpiIdIgnoreCaseAndStatusAndIdNot(
            institution, "other@sbi", UpiAccount.Status.ACTIVE, UPI_ID))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.update(
                    INSTITUTION_IDENTIFIER,
                    BANK_ID,
                    UPI_ID,
                    new Update(null, "other@sbi", null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already uses this UPI ID");
    verify(upiAccountRepository, never()).saveAndFlush(any(UpiAccount.class));
  }

  @Test
  void updateRejectsArchivedUpiAccount() {
    givenInstitution();
    givenActiveBank();
    when(upiAccountRepository.findByInstitutionAndBankAccountAndId(
            institution, bankAccount, UPI_ID))
        .thenReturn(Optional.of(upiAccount(UpiAccount.Status.ARCHIVED)));

    assertThatThrownBy(
            () ->
                service.update(
                    INSTITUTION_IDENTIFIER,
                    BANK_ID,
                    UPI_ID,
                    new Update("Changed", null, null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("archived");
    verify(upiAccountRepository, never()).saveAndFlush(any(UpiAccount.class));
  }

  @Test
  void archiveAndUnarchiveChangeStatusAndRecordBothRevisions() {
    givenInstitution();
    givenActiveBank();
    givenActor();
    UpiAccount account = upiAccount(UpiAccount.Status.ACTIVE);
    when(upiAccountRepository.findByInstitutionAndBankAccountAndId(
            institution, bankAccount, UPI_ID))
        .thenReturn(Optional.of(account));
    when(upiAccountRepository.saveAndFlush(account)).thenReturn(account);

    var archived = service.archive(INSTITUTION_IDENTIFIER, BANK_ID, UPI_ID, ACTOR_EMAIL);

    assertThat(archived.status()).isEqualTo(UpiAccount.Status.ARCHIVED);
    assertThat(archived.archivedBy()).isEqualTo(actor.getId());
    assertThat(account.getArchivedBy()).isSameAs(actor);

    var unarchived = service.unarchive(INSTITUTION_IDENTIFIER, BANK_ID, UPI_ID, ACTOR_EMAIL);

    assertThat(unarchived.status()).isEqualTo(UpiAccount.Status.ACTIVE);
    assertThat(unarchived.archivedBy()).isNull();
    assertThat(account.getArchivedAt()).isNull();
    assertThat(account.getArchivedBy()).isNull();
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.UPI_ACCOUNT),
            eq(UPI_ID),
            eq(Action.ARCHIVE),
            eq(actor),
            anyMap(),
            anyMap());
    verify(revisionsService)
        .record(
            eq(institution),
            eq(ResourceType.UPI_ACCOUNT),
            eq(UPI_ID),
            eq(Action.UNARCHIVE),
            eq(actor),
            anyMap(),
            anyMap());
  }

  @Test
  void unarchiveRejectsActiveUpiAccount() {
    givenInstitution();
    givenActiveBank();
    when(upiAccountRepository.findByInstitutionAndBankAccountAndId(
            institution, bankAccount, UPI_ID))
        .thenReturn(Optional.of(upiAccount(UpiAccount.Status.ACTIVE)));

    assertThatThrownBy(
            () -> service.unarchive(INSTITUTION_IDENTIFIER, BANK_ID, UPI_ID, ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Only archived UPI accounts");
    verify(upiAccountRepository, never()).saveAndFlush(any(UpiAccount.class));
  }

  @Test
  void listRejectsInvalidPagination() {
    assertThatThrownBy(
            () -> service.list(INSTITUTION_IDENTIFIER, BANK_ID, UpiAccount.Status.ACTIVE, 0, 101))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("Pagination");
    verify(institutionService, never()).findOrThrow(any());
  }

  private void givenInstitution() {
    when(institutionService.findOrThrow(INSTITUTION_IDENTIFIER)).thenReturn(institution);
  }

  private void givenBank() {
    when(bankAccountService.findInInstitutionOrThrow(institution, BANK_ID)).thenReturn(bankAccount);
  }

  private void givenActiveBank() {
    when(bankAccountService.findActiveInInstitutionOrThrow(institution, BANK_ID))
        .thenReturn(bankAccount);
  }

  private void givenActor() {
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
  }

  private UpiAccount upiAccount(UpiAccount.Status status) {
    return UpiAccount.builder()
        .id(UPI_ID)
        .institution(institution)
        .bankAccount(bankAccount)
        .name("College Fees UPI")
        .key("college-fees-upi")
        .upiId("ksdcfees@sbi")
        .upiNumber("9876543210")
        .qrImageUrl("https://qr.example/ksdc.png")
        .status(status)
        .createdBy(actor)
        .createdAt(CREATED_AT)
        .build();
  }
}
