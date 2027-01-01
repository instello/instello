package in.instello.module.fee.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.fee.dto.UpiAccount.UpiAccountRequest.Create;
import in.instello.module.fee.dto.UpiAccount.UpiAccountRequest.Update;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.Archived;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.Detail;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.ListItem;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.ListResponse;
import in.instello.module.fee.entity.BankAccount;
import in.instello.module.fee.entity.BankAndUPiRevisions.Action;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.entity.UpiAccount;
import in.instello.module.fee.entity.UpiAccount.Status;
import in.instello.module.fee.repository.UpiAccountRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpiAccountService {

  private static final int MAX_PAGE_SIZE = 100;

  private final InstitutionService institutionService;
  private final BankAccountService bankAccountService;
  private final UpiAccountRepository upiAccountRepository;
  private final FeeCategoryService feeCategoryService;
  private final BankAndUPiRevisionsService revisionsService;

  public UpiAccountService(
      InstitutionService institutionService,
      BankAccountService bankAccountService,
      UpiAccountRepository upiAccountRepository,
      FeeCategoryService feeCategoryService,
      BankAndUPiRevisionsService revisionsService) {
    this.institutionService = institutionService;
    this.bankAccountService = bankAccountService;
    this.upiAccountRepository = upiAccountRepository;
    this.feeCategoryService = feeCategoryService;
    this.revisionsService = revisionsService;
  }

  @Transactional(readOnly = true)
  public ListResponse list(
      String institutionIdentifier,
      String bankAccountIdentifier,
      Status status,
      int page,
      int size) {
    validatePagination(page, size);
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount bankAccount =
        bankAccountService.findInInstitutionOrThrow(institution, bankAccountIdentifier);
    Page<UpiAccount> accounts =
        upiAccountRepository.findByInstitutionAndBankAccountAndStatusOrderByNameAscIdAsc(
            institution, bankAccount, status, PageRequest.of(page, size));
    return new ListResponse(
        accounts.getContent().stream().map(UpiAccountService::toListItem).toList(),
        page,
        size,
        accounts.getTotalElements());
  }

  @Transactional
  public Detail create(
      String institutionIdentifier,
      String bankAccountIdentifier,
      Create request,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount bankAccount =
        bankAccountService.findActiveInInstitutionOrThrow(institution, bankAccountIdentifier);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    if (upiAccountRepository.existsByInstitutionAndUpiIdIgnoreCaseAndStatus(
        institution, request.upiId(), Status.ACTIVE)) {
      throw new ConflictException("An active UPI account already uses this UPI ID");
    }

    UpiAccount account =
        UpiAccount.builder()
            .institution(institution)
            .bankAccount(bankAccount)
            .name(request.name())
            .upiId(request.upiId())
            .upiNumber(request.upiNumber())
            .qrImageUrl(request.qrImageUrl())
            .status(Status.ACTIVE)
            .createdBy(actor)
            .createdAt(Instant.now())
            .build();
    UpiAccount saved = upiAccountRepository.saveAndFlush(account);
    revisionsService.record(
        institution,
        ResourceType.UPI_ACCOUNT,
        saved.getId(),
        Action.CREATE,
        actor,
        Map.of(),
        snapshot(saved));
    return toDetail(saved);
  }

  @Transactional(readOnly = true)
  public Detail get(
      String institutionIdentifier, String bankAccountIdentifier, String upiAccountIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount bankAccount =
        bankAccountService.findInInstitutionOrThrow(institution, bankAccountIdentifier);
    return toDetail(findUpiAccountOrThrow(institution, bankAccount, upiAccountIdentifier));
  }

  @Transactional
  public Detail update(
      String institutionIdentifier,
      String bankAccountIdentifier,
      String upiAccountIdentifier,
      Update request,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount bankAccount =
        bankAccountService.findActiveInInstitutionOrThrow(institution, bankAccountIdentifier);
    UpiAccount account = findUpiAccountOrThrow(institution, bankAccount, upiAccountIdentifier);
    ensureActive(account);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);

    if (request.upiId() != null
        && !request.upiId().equalsIgnoreCase(account.getUpiId())
        && upiAccountRepository.existsByInstitutionAndUpiIdIgnoreCaseAndStatusAndIdNot(
            institution, request.upiId(), Status.ACTIVE, account.getId())) {
      throw new ConflictException("An active UPI account already uses this UPI ID");
    }

    Map<String, Object> before = snapshot(account);
    if (request.name() != null) {
      account.setName(request.name());
    }
    if (request.upiId() != null) {
      account.setUpiId(request.upiId());
    }
    if (request.upiNumber() != null) {
      account.setUpiNumber(request.upiNumber());
    }
    if (request.qrImageUrl() != null) {
      account.setQrImageUrl(request.qrImageUrl());
    }
    account.setUpdatedBy(actor);
    UpiAccount saved = upiAccountRepository.saveAndFlush(account);
    revisionsService.record(
        institution,
        ResourceType.UPI_ACCOUNT,
        saved.getId(),
        Action.UPDATE,
        actor,
        before,
        snapshot(saved));
    return toDetail(saved);
  }

  @Transactional
  public Archived archive(
      String institutionIdentifier,
      String bankAccountIdentifier,
      String upiAccountIdentifier,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount bankAccount =
        bankAccountService.findActiveInInstitutionOrThrow(institution, bankAccountIdentifier);
    UpiAccount account = findUpiAccountOrThrow(institution, bankAccount, upiAccountIdentifier);
    ensureActive(account);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);

    Map<String, Object> before = snapshot(account);
    Instant archivedAt = Instant.now();
    account.setStatus(Status.ARCHIVED);
    account.setArchivedAt(archivedAt);
    account.setArchivedBy(actor);
    account.setUpdatedBy(actor);
    UpiAccount saved = upiAccountRepository.saveAndFlush(account);
    Map<String, Object> after = snapshot(saved);
    after.put("archivedAt", archivedAt.toString());
    after.put("archivedBy", actor.getId());
    revisionsService.record(
        institution, ResourceType.UPI_ACCOUNT, saved.getId(), Action.ARCHIVE, actor, before, after);
    return new Archived(
        saved.getId(),
        saved.getBankAccount().getId(),
        saved.getStatus(),
        archivedAt,
        actor.getId());
  }

  @Transactional
  public Detail unarchive(
      String institutionIdentifier,
      String bankAccountIdentifier,
      String upiAccountIdentifier,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    BankAccount bankAccount =
        bankAccountService.findActiveInInstitutionOrThrow(institution, bankAccountIdentifier);
    UpiAccount account = findUpiAccountOrThrow(institution, bankAccount, upiAccountIdentifier);
    if (account.getStatus() != Status.ARCHIVED) {
      throw new ConflictException("Only archived UPI accounts can be unarchived");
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
    UpiAccount saved = upiAccountRepository.saveAndFlush(account);
    Map<String, Object> after = snapshot(saved);
    after.put("archivedAt", null);
    after.put("archivedBy", null);
    revisionsService.record(
        institution,
        ResourceType.UPI_ACCOUNT,
        saved.getId(),
        Action.UNARCHIVE,
        actor,
        before,
        after);
    return toDetail(saved);
  }

  private UpiAccount findUpiAccountOrThrow(
      Institution institution, BankAccount bankAccount, String upiAccountIdentifier) {
    return upiAccountRepository
        .findByInstitutionAndBankAccountAndId(
            institution, bankAccount, upiAccountIdentifier.strip())
        .orElseThrow(() -> new ResourceNotFoundException("UPI account not found"));
  }

  private static void ensureActive(UpiAccount account) {
    if (account.getStatus() != Status.ACTIVE) {
      throw new ConflictException("The UPI account is archived");
    }
  }

  private static Detail toDetail(UpiAccount account) {
    return new Detail(
        account.getId(),
        account.getBankAccount().getId(),
        account.getName(),
        account.getKey(),
        account.getUpiId(),
        account.getUpiNumber(),
        account.getQrImageUrl(),
        account.getStatus(),
        account.getCreatedBy().getId(),
        account.getUpdatedBy() == null ? null : account.getUpdatedBy().getId(),
        account.getArchivedBy() == null ? null : account.getArchivedBy().getId(),
        account.getCreatedAt(),
        account.getUpdatedAt());
  }

  private static ListItem toListItem(UpiAccount account) {
    return new ListItem(
        account.getId(),
        account.getBankAccount().getId(),
        account.getName(),
        account.getKey(),
        account.getUpiId(),
        account.getUpiNumber(),
        account.getQrImageUrl(),
        account.getStatus(),
        account.getCreatedBy().getId(),
        account.getUpdatedBy() == null ? null : account.getUpdatedBy().getId(),
        account.getArchivedBy() == null ? null : account.getArchivedBy().getId());
  }

  private static Map<String, Object> snapshot(UpiAccount account) {
    Map<String, Object> values = new LinkedHashMap<>();
    values.put("bankAccountId", account.getBankAccount().getId());
    values.put("name", account.getName());
    values.put("key", account.getKey());
    values.put("upiId", account.getUpiId());
    values.put("upiNumber", account.getUpiNumber());
    values.put("qrImageUrl", account.getQrImageUrl());
    values.put("status", account.getStatus().name());
    values.put("createdBy", account.getCreatedBy().getId());
    values.put("updatedBy", account.getUpdatedBy() == null ? null : account.getUpdatedBy().getId());
    values.put(
        "archivedBy", account.getArchivedBy() == null ? null : account.getArchivedBy().getId());
    return values;
  }

  private static void validatePagination(int page, int size) {
    if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
      throw new BadRequestException(
          "Pagination must use a non-negative page and size from 1 to 100");
    }
  }
}
