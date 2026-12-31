package in.instello.module.fee.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ForbiddenException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.fee.dto.FeeTypes.CreateFeeTypeRequest;
import in.instello.module.fee.dto.FeeTypes.FeeTypeListResponse;
import in.instello.module.fee.dto.FeeTypes.FeeTypeResponse;
import in.instello.module.fee.dto.FeeTypes.UpdateFeeTypeRequest;
import in.instello.module.fee.entity.FeeType;
import in.instello.module.fee.entity.FeeType.Status;
import in.instello.module.fee.repository.FeeTypeRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionMemberRepository;
import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import java.time.Instant;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeeTypeService {

  private static final int MAX_PAGE_SIZE = 100;

  private final InstitutionService institutionService;
  private final FeeTypeRepository feeTypeRepository;
  private final UserRepository userRepository;
  private final InstitutionMemberRepository institutionMemberRepository;

  public FeeTypeService(
      InstitutionService institutionService,
      FeeTypeRepository feeTypeRepository,
      UserRepository userRepository,
      InstitutionMemberRepository institutionMemberRepository) {
    this.institutionService = institutionService;
    this.feeTypeRepository = feeTypeRepository;
    this.userRepository = userRepository;
    this.institutionMemberRepository = institutionMemberRepository;
  }

  @Transactional(readOnly = true)
  public FeeType findActiveOrThrow(Institution institution, String identifier) {
    FeeType feeType = findFeeType(institution.getId(), identifier);
    if (feeType.getStatus() != Status.ACTIVE) {
      throw new ConflictException("The selected fee type is not active");
    }
    return feeType;
  }

  @Transactional(readOnly = true)
  public FeeTypeListResponse list(
      String institutionIdentifier,
      @Nullable String search,
      @Nullable Status status,
      int page,
      int size) {
    if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
      throw new BadRequestException(
          "Pagination must use a non-negative page and size from 1 to 100");
    }
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    @Nullable String searchFilter =
        search == null || search.isBlank()
            ? null
            : "%" + search.strip().toLowerCase(Locale.ROOT) + "%";
    Page<FeeType> feeTypes =
        feeTypeRepository.search(
            institution, status, searchFilter, PageRequest.of(page, size));
    return new FeeTypeListResponse(
        feeTypes.getContent().stream().map(FeeTypeResponse::from).toList(),
        page,
        size,
        feeTypes.getTotalElements());
  }

  @Transactional
  public FeeTypeResponse create(
      String institutionIdentifier, CreateFeeTypeRequest request, String actorEmail) {
    if (request.isSystem() != null || request.systemCode() != null) {
      throw new BadRequestException("System fields cannot be supplied when creating a fee type");
    }
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    User actor = findInstitutionMember(institution, actorEmail);
    String name = normalizeName(request.name());
    if (feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatus(
        institution, name, Status.ACTIVE)) {
      throw new ConflictException("An active fee type already uses this name");
    }
    var tombstonedFeeType =
        feeTypeRepository
            .findFirstByInstitutionAndNameIgnoreCaseAndStatusOrderByTombstonedAtDesc(
                institution, name, Status.TOMBSTONED);
    if (tombstonedFeeType.isPresent()) {
      FeeType feeType = tombstonedFeeType.get();
      feeType.setStatus(Status.ACTIVE);
      feeType.setTombstonedAt(null);
      feeType.setTombstonedBy(null);
      feeType.setCreatedBy(actor);
      feeType.setCreatedAt(Instant.now());
      return FeeTypeResponse.from(feeTypeRepository.saveAndFlush(feeType));
    }
    FeeType feeType =
        FeeType.builder()
            .institution(institution)
            .createdBy(actor)
            .name(name)
            .createdAt(Instant.now())
            .build();
    return FeeTypeResponse.from(feeTypeRepository.saveAndFlush(feeType));
  }

  @Transactional
  public FeeTypeResponse update(
      String institutionIdentifier, String feeTypeIdentifier, UpdateFeeTypeRequest request) {
    if (request.isSystem() != null || request.systemCode() != null) {
      throw new BadRequestException("System fields cannot be changed");
    }
    FeeType feeType = findFeeType(institutionIdentifier, feeTypeIdentifier);
    ensureEditable(feeType);
    String name = normalizeName(request.name());
    if (feeTypeRepository.existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
        feeType.getInstitution(), name, Status.ACTIVE, feeType.getId())) {
      throw new ConflictException("An active fee type already uses this name");
    }
    feeType.setName(name);
    return FeeTypeResponse.from(feeTypeRepository.saveAndFlush(feeType));
  }

  @Transactional
  public FeeTypeResponse delete(
      String institutionIdentifier, String feeTypeIdentifier, String actorEmail) {
    FeeType feeType = findFeeType(institutionIdentifier, feeTypeIdentifier);
    ensureEditable(feeType);
    User actor = findInstitutionMember(feeType.getInstitution(), actorEmail);
    feeType.setStatus(Status.TOMBSTONED);
    feeType.setTombstonedAt(Instant.now());
    feeType.setTombstonedBy(actor);
    return FeeTypeResponse.from(feeTypeRepository.saveAndFlush(feeType));
  }

  private User findInstitutionMember(Institution institution, String email) {
    User user =
        userRepository
            .findByEmailIgnoreCase(email.strip())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    if (!institutionMemberRepository.existsByUser_IdAndInstitution_Id(
        user.getId(), institution.getId())) {
      throw new ForbiddenException("User does not belong to this institution");
    }
    return user;
  }

  private FeeType findFeeType(String institutionIdentifier, String identifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    var matches = feeTypeRepository.findByInstitutionAndIdentifier(institution, identifier.strip());
    if (matches.isEmpty()) {
      throw new ResourceNotFoundException("Fee type not found");
    }
    if (matches.size() > 1) {
      throw new ConflictException("Fee type name is ambiguous; use its ID");
    }
    return matches.getFirst();
  }

  private static void ensureEditable(FeeType feeType) {
    if (feeType.isSystem()) {
      throw new ConflictException("System fee types cannot be changed");
    }
    if (feeType.getStatus() == Status.TOMBSTONED) {
      throw new ConflictException("Tombstoned fee types cannot be changed");
    }
  }

  private static String normalizeName(String name) {
    String normalized = name.strip();
    if (normalized.isEmpty()) {
      throw new BadRequestException("Fee type name cannot be blank");
    }
    return normalized;
  }
}
