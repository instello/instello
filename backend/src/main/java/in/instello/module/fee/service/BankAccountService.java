package in.instello.module.fee.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.fee.dto.BankAccount.BankAccountRequest.Create;
import in.instello.module.fee.dto.BankAccount.BankAccountRequest.Update;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.Archived;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.Detail;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.ListItem;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.ListResponse;
import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.BankAccount.Status;
import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.repository.BankAccountRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankAccountService {

  private static final int MAX_PAGE_SIZE = 100;

  private final InstitutionService institutionService;
  private final BankAccountRepository bankAccountRepository;
  private final FeeCategoryService feeCategoryService;
  private final BankAndUPiRevisionsService revisionsService;

  public BankAccountService(
      InstitutionService institutionService,
      BankAccountRepository bankAccountRepository,
      FeeCategoryService feeCategoryService,
      BankAndUPiRevisionsService revisionsService) {
    this.institutionService = institutionService;
    this.bankAccountRepository = bankAccountRepository;
    this.feeCategoryService = feeCategoryService;
    this.revisionsService = revisionsService;
  }

  @Transactional(readOnly = true)
  public ListResponse list(String institutionIdentifier, Status status, int page, int size) {
    validatePagination(page, size);
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    Page<BankAccount> accounts =
        bankAccountRepository.findByInstitutionAndStatusOrderByBankNameAscIdAsc(
            institution, status, PageRequest.of(page, size));
    return new ListResponse(
        accounts.getContent().stream().map(BankAccountService::toListItem).toList(),
        page,
        size,
        accounts.getTotalElements());
  }

  @Transactional
  public Detail create(String institutionIdentifier, Create request, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    if (bankAccountRepository.existsByInstitutionAndAccountNumber(
        institution, request.accountNumber())) {
      throw new ConflictException("A bank account with this account number already exists");
    }

    BankAccount account =
        BankAccount.builder()
            .institution(institution)
            .bankName(request.bankName())
            .accountHolderName(request.accountHolderName())
            .accountNumber(request.accountNumber())
            .ifsc(request.ifsc())
            .type(request.type())
            .branchName(request.branch())
            .address(request.address())
            .status(Status.ACTIVE)
            .createdBy(actor)
            .createdAt(Instant.now())
            .build();
    BankAccount saved = saveAccount(account);
    revisionsService.record(
        institution,
        ResourceType.BANK_ACCOUNT,
        saved.getId(),
        Action.CREATE,
        actor,
        Map.of(),
        snapshot(saved));
    return toDetail(saved);
  }

  @Transactional(readOnly = true)
  public Detail get(String institutionIdentifier, String bankAccountIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    return toDetail(findInInstitutionOrThrow(institution, bankAccountIdentifier));
  }

  @Transactional
  public Detail update(
      String institutionIdentifier,
      String bankAccountIdentifier,
      Update request,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount account = findActiveInInstitutionOrThrow(institution, bankAccountIdentifier);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);

    if (request.accountNumber() != null
        && !request.accountNumber().equals(account.getAccountNumber())
        && bankAccountRepository.existsByInstitutionAndAccountNumberAndIdNot(
            institution, request.accountNumber(), account.getId())) {
      throw new ConflictException("A bank account with this account number already exists");
    }

    Map<String, Object> before = snapshot(account);
    if (request.bankName() != null) {
      account.setBankName(request.bankName());
    }
    if (request.accountHolderName() != null) {
      account.setAccountHolderName(request.accountHolderName());
    }
    if (request.accountNumber() != null) {
      account.setAccountNumber(request.accountNumber());
    }
    if (request.ifsc() != null) {
      account.setIfsc(request.ifsc());
    }
    if (request.type() != null) {
      account.setType(request.type());
    }
    if (request.branch() != null) {
      account.setBranchName(request.branch());
    }
    if (request.address() != null) {
      account.setAddress(request.address());
    }
    account.setUpdatedBy(actor);

    BankAccount saved = saveAccount(account);
    revisionsService.record(
        institution,
        ResourceType.BANK_ACCOUNT,
        saved.getId(),
        Action.UPDATE,
        actor,
        before,
        snapshot(saved));
    return toDetail(saved);
  }

  @Transactional
  public Archived archive(
      String institutionIdentifier, String bankAccountIdentifier, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount account = findInInstitutionOrThrow(institution, bankAccountIdentifier);
    if (account.getStatus() == Status.ARCHIVED) {
      throw new ConflictException("The bank account is already archived");
    }
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    Map<String, Object> before = snapshot(account);
    Instant archivedAt = Instant.now();
    account.setStatus(Status.ARCHIVED);
    account.setArchivedAt(archivedAt);
    account.setArchivedBy(actor);
    account.setUpdatedBy(actor);
    BankAccount saved = saveAccount(account);
    Map<String, Object> after = snapshot(saved);
    after.put("archivedAt", archivedAt.toString());
    after.put("archivedBy", actor.getId());
    revisionsService.record(
        institution,
        ResourceType.BANK_ACCOUNT,
        saved.getId(),
        Action.ARCHIVE,
        actor,
        before,
        after);
    return new Archived(saved.getId(), saved.getStatus(), archivedAt, actor.getId());
  }

  @Transactional
  public Detail unarchive(
      String institutionIdentifier, String bankAccountIdentifier, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount account = findInInstitutionOrThrow(institution, bankAccountIdentifier);
    if (account.getStatus() != Status.ARCHIVED) {
      throw new ConflictException("Only archived bank accounts can be unarchived");
    }
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    Map<String, Object> before = snapshot(account);
    before.put(
        "archivedAt", account.getArchivedAt() == null ? null : account.getArchivedAt().toString());
    before.put(
        "archivedBy", account.getArchivedBy() == null ? null : account.getArchivedBy().getId());

    account.setStatus(Status.ACTIVE);
    account.setArchivedAt(null);
    account.setArchivedBy(null);
    account.setUpdatedBy(actor);
    BankAccount saved = saveAccount(account);
    Map<String, Object> after = snapshot(saved);
    after.put("archivedAt", null);
    after.put("archivedBy", null);
    revisionsService.record(
        institution,
        ResourceType.BANK_ACCOUNT,
        saved.getId(),
        Action.UNARCHIVE,
        actor,
        before,
        after);
    return toDetail(saved);
  }

  public BankAccount findInInstitutionOrThrow(
      Institution institution, String bankAccountIdentifier) {
    return bankAccountRepository
        .findByInstitutionAndId(institution, bankAccountIdentifier.strip())
        .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
  }

  public BankAccount findActiveInInstitutionOrThrow(
      Institution institution, String bankAccountIdentifier) {
    BankAccount account = findInInstitutionOrThrow(institution, bankAccountIdentifier);
    if (account.getStatus() != Status.ACTIVE) {
      throw new ConflictException("The selected bank account is not active");
    }
    return account;
  }

  private BankAccount saveAccount(BankAccount account) {
    try {
      return bankAccountRepository.saveAndFlush(account);
    } catch (DataIntegrityViolationException exception) {
      if (violatesConstraint(exception, BankAccount.UNIQUE_INSTITUTION_ACCOUNT_NUMBER)) {
        throw new ConflictException("A bank account with this account number already exists");
      }
      throw exception;
    }
  }

  private static boolean violatesConstraint(Throwable exception, String constraintName) {
    Throwable current = exception;
    while (current != null) {
      if (current instanceof ConstraintViolationException violation
          && constraintName.equals(violation.getConstraintName())) {
        return true;
      }
      current = current.getCause();
    }
    return false;
  }

  private static Detail toDetail(BankAccount account) {
    return new Detail(
        account.getId(),
        account.getBankName(),
        account.getAccountHolderName(),
        account.getAccountNumber(),
        account.getIfsc(),
        account.getType(),
        account.getBranchName(),
        account.getAddress(),
        account.getStatus(),
        account.getCreatedBy().getId(),
        account.getUpdatedBy() == null ? null : account.getUpdatedBy().getId(),
        account.getArchivedBy() == null ? null : account.getArchivedBy().getId(),
        account.getCreatedAt(),
        account.getUpdatedAt());
  }

  private static ListItem toListItem(BankAccount account) {
    return new ListItem(
        account.getId(),
        account.getBankName(),
        account.getAccountHolderName(),
        maskAccountNumber(account.getAccountNumber()),
        account.getIfsc(),
        account.getType(),
        account.getBranchName(),
        account.getAddress(),
        account.getStatus(),
        account.getCreatedBy().getId(),
        account.getUpdatedBy() == null ? null : account.getUpdatedBy().getId(),
        account.getArchivedBy() == null ? null : account.getArchivedBy().getId());
  }

  private static Map<String, Object> snapshot(BankAccount account) {
    Map<String, Object> values = new LinkedHashMap<>();
    values.put("bankName", account.getBankName());
    values.put("accountHolderName", account.getAccountHolderName());
    values.put("accountNumber", account.getAccountNumber());
    values.put("ifsc", account.getIfsc());
    values.put("type", account.getType());
    values.put("branch", account.getBranchName());
    values.put("address", account.getAddress());
    values.put("status", account.getStatus().name());
    values.put("createdBy", account.getCreatedBy().getId());
    values.put("updatedBy", account.getUpdatedBy() == null ? null : account.getUpdatedBy().getId());
    values.put(
        "archivedBy", account.getArchivedBy() == null ? null : account.getArchivedBy().getId());
    return values;
  }

  private static String maskAccountNumber(String accountNumber) {
    int visibleDigits = Math.min(4, accountNumber.length());
    int maskedDigits = accountNumber.length() - visibleDigits;
    return "*".repeat(Math.max(maskedDigits, 0))
        + accountNumber.substring(accountNumber.length() - visibleDigits);
  }

  private static void validatePagination(int page, int size) {
    if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
      throw new BadRequestException(
          "Pagination must use a non-negative page and size from 1 to 100");
    }
  }
}
