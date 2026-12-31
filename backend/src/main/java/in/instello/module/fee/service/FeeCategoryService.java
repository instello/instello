package in.instello.module.fee.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ForbiddenException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.fee.dto.FeeCategory.CreateFeeCategoryRequest;
import in.instello.module.fee.dto.FeeCategory.FeeCategoryListResponse;
import in.instello.module.fee.dto.FeeCategory.FeeCategoryResponse;
import in.instello.module.fee.dto.FeeCategory.UpdateFeeCategoryRequest;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Status;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.fee.repository.FeeCategoryRepository;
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
public class FeeCategoryService {

  private static final int DEFAULT_PAGE_SIZE = 20;
  private static final int MAX_PAGE_SIZE = 100;

  private final InstitutionService institutionService;
  private final FeeCategoryRepository feeCategoryRepository;
  private final UserRepository userRepository;
  private final InstitutionMemberRepository institutionMemberRepository;

  public FeeCategoryService(
      InstitutionService institutionService,
      FeeCategoryRepository feeCategoryRepository,
      UserRepository userRepository,
      InstitutionMemberRepository institutionMemberRepository) {
    this.institutionService = institutionService;
    this.feeCategoryRepository = feeCategoryRepository;
    this.userRepository = userRepository;
    this.institutionMemberRepository = institutionMemberRepository;
  }

  @Transactional(readOnly = true)
  public FeeCategory findActiveOrThrow(Institution institution, String categoryIdentifier) {
    var matches =
        feeCategoryRepository.findAllByInstitutionAndIdentifier(
            institution, categoryIdentifier.strip());
    if (matches.isEmpty()) {
      throw new ResourceNotFoundException("Fee category not found");
    }
    if (matches.size() > 1) {
      throw new ConflictException("Fee category key is ambiguous; use its ID");
    }
    FeeCategory category = matches.getFirst();
    if (category.getStatus() != Status.ACTIVE) {
      throw new ConflictException("The selected fee category is not active");
    }
    return category;
  }

  @Transactional(readOnly = true)
  public FeeCategoryListResponse list(
      String institutionIdentifier,
      @Nullable String search,
      @Nullable Status status,
      @Nullable Type type,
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
    Page<FeeCategory> categories =
        feeCategoryRepository.search(
            institution, status, type, searchFilter, PageRequest.of(page, size));
    return new FeeCategoryListResponse(
        categories.getContent().stream()
            .map(FeeCategoryResponse::from)
            .toList(),
        page,
        size,
        categories.getTotalElements());
  }

  @Transactional
  public FeeCategoryResponse create(
      String institutionIdentifier, CreateFeeCategoryRequest request, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    User actor = findInstitutionMember(institution, actorEmail);
    String name = normalizeName(request.name());
    Type type = request.type();
    if (feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatus(
        institution, name, type, Status.ACTIVE)) {
      throw new ConflictException("An active fee category already uses this name and type");
    }
    var tombstonedCategory =
        feeCategoryRepository
            .findFirstByInstitutionAndNameIgnoreCaseAndTypeAndStatusOrderByTombstonedAtDesc(
                institution, name, type, Status.TOMBSTONED);
    if (tombstonedCategory.isPresent()) {
      FeeCategory category = tombstonedCategory.get();
      category.setStatus(Status.ACTIVE);
      category.setTombstonedAt(null);
      category.setTombstonedBy(null);
      category.setCreatedBy(actor);
      category.setCreatedAt(Instant.now());
      return FeeCategoryResponse.from(feeCategoryRepository.saveAndFlush(category));
    }
    FeeCategory category =
        FeeCategory.builder()
            .institution(institution)
            .createdBy(actor)
            .name(name)
            .type(type)
            .createdAt(Instant.now())
            .build();
    return FeeCategoryResponse.from(feeCategoryRepository.saveAndFlush(category));
  }

  @Transactional
  public FeeCategoryResponse update(
      String institutionIdentifier, String categoryIdentifier, UpdateFeeCategoryRequest request) {
    FeeCategory category = findCategory(institutionIdentifier, categoryIdentifier);
    ensureEditable(category);

    String name = request.name() == null ? category.getName() : normalizeName(request.name());
    Type type = request.type() == null ? category.getType() : request.type();
    if (feeCategoryRepository.existsByInstitutionAndNameIgnoreCaseAndTypeAndStatusAndIdNot(
        category.getInstitution(), name, type, Status.ACTIVE, category.getId())) {
      throw new ConflictException("An active fee category already uses this name and type");
    }
    if (request.name() != null) {
      category.setName(name);
    }
    if (request.type() != null) {
      category.setType(type);
    }
    return FeeCategoryResponse.from(feeCategoryRepository.saveAndFlush(category));
  }

  @Transactional
  public FeeCategoryResponse delete(
      String institutionIdentifier, String categoryIdentifier, String actorEmail) {
    FeeCategory category = findCategory(institutionIdentifier, categoryIdentifier);
    ensureEditable(category);
    User actor = findInstitutionMember(category.getInstitution(), actorEmail);
    category.setStatus(Status.TOMBSTONED);
    category.setTombstonedAt(Instant.now());
    category.setTombstonedBy(actor);
    return FeeCategoryResponse.from(feeCategoryRepository.saveAndFlush(category));
  }

  public User findInstitutionMember(Institution institution, String email) {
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

  private FeeCategory findCategory(String institutionIdentifier, String categoryIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    var matches =
        feeCategoryRepository.findAllByInstitutionAndIdentifier(
            institution, categoryIdentifier.strip());
    if (matches.isEmpty()) {
      throw new ResourceNotFoundException("Fee category not found");
    }
    if (matches.size() > 1) {
      throw new ConflictException("Fee category name is ambiguous; use its ID");
    }
    return matches.getFirst();
  }

  private void ensureEditable(FeeCategory category) {
    if (category.isSystem()) {
      throw new ConflictException("System fee categories cannot be changed");
    }
    if (category.getStatus() == Status.TOMBSTONED) {
      throw new ConflictException("Tombstoned fee categories cannot be changed");
    }
  }

  private static String normalizeName(String name) {
    String normalized = name.strip();
    if (normalized.isEmpty()) {
      throw new BadRequestException("Fee category name cannot be blank");
    }
    return normalized;
  }
}
