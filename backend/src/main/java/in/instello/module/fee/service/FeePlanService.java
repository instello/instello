package in.instello.module.fee.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.service.AcademicStageService;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.entity.AdmissionEntryType;
import in.instello.module.admission.service.AdmissionCategoryService;
import in.instello.module.admission.service.AdmissionCasteCategoryService;
import in.instello.module.admission.service.AdmissionEntryTypeService;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.CreatePlan;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.AddComponent;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdateComponentAmount;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdatePlan;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdatePlanNameAndDescription;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.AmountUpdateResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.ArchiveFeePlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.Component;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.FeePlanComponentSummary;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.FeeTypePlansResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.GetPlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.MessageResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PlanDetail;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PlanListResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PlanSummary;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PublishFeePlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.Revision;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.RevisionListResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.CategoryPlansResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.UnarchiveFeePlanResponse;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlan.Status;
import in.instello.module.fee.entity.FeePlanComponent;
import in.instello.module.fee.entity.FeePlanRevision;
import in.instello.module.fee.entity.FeeType;
import in.instello.module.fee.repository.FeePlanComponentRepository;
import in.instello.module.fee.repository.FeePlanRepository;
import in.instello.module.fee.repository.FeePlanRevisionRepository;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramService;
import in.instello.module.user.entity.User;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeePlanService {

  private static final int MAX_PAGE_SIZE = 100;

  private final InstitutionService institutionService;
  private final ProgramService programService;
  private final AcademicYearService academicYearService;
  private final AcademicStageService academicStageService;
  private final AdmissionEntryTypeService admissionEntryTypeService;
  private final AdmissionCategoryService admissionCategoryService;
  private final AdmissionCasteCategoryService admissionCasteCategoryService;
  private final FeeCategoryService feeCategoryService;
  private final FeeTypeService feeTypeService;
  private final FeePlanRepository feePlanRepository;
  private final FeePlanComponentRepository feePlanComponentRepository;
  private final FeePlanRevisionRepository feePlanRevisionRepository;

  public FeePlanService(
      InstitutionService institutionService,
      ProgramService programService,
      AcademicYearService academicYearService,
      AcademicStageService academicStageService,
      AdmissionEntryTypeService admissionEntryTypeService,
      AdmissionCategoryService admissionCategoryService,
      AdmissionCasteCategoryService admissionCasteCategoryService,
      FeeCategoryService feeCategoryService,
      FeeTypeService feeTypeService,
      FeePlanRepository feePlanRepository,
      FeePlanComponentRepository feePlanComponentRepository,
      FeePlanRevisionRepository feePlanRevisionRepository) {
    this.institutionService = institutionService;
    this.programService = programService;
    this.academicYearService = academicYearService;
    this.academicStageService = academicStageService;
    this.admissionEntryTypeService = admissionEntryTypeService;
    this.admissionCategoryService = admissionCategoryService;
    this.admissionCasteCategoryService = admissionCasteCategoryService;
    this.feeCategoryService = feeCategoryService;
    this.feeTypeService = feeTypeService;
    this.feePlanRepository = feePlanRepository;
    this.feePlanComponentRepository = feePlanComponentRepository;
    this.feePlanRevisionRepository = feePlanRevisionRepository;
  }

  @Transactional
  public PlanDetail create(String institutionIdentifier, CreatePlan request, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    FeeCategory feeCategory =
        feeCategoryService.findActiveOrThrow(institution, request.feeCategory());

    @Nullable Program program =
        request.program() == null
            ? null
            : programService.findOrThrow(institution.getId(), request.program());
    @Nullable AcademicYear academicYear =
        request.academicYear() == null
            ? null
            : academicYearService.findOrThrow(institution, request.academicYear());
    @Nullable AcademicStage academicStage =
        request.academicStage() == null
            ? null
            : academicStageService.getInInstitutionOrThrow(institution, request.academicStage());
    @Nullable AdmissionEntryType entryType =
        request.entryType() == null
            ? null
            : admissionEntryTypeService.findActiveOrThrow(institution, request.entryType());
    @Nullable AdmissionCategory admissionCategory =
        request.admissionCategory() == null
            ? null
            : admissionCategoryService.findActiveOrThrow(institution, request.admissionCategory());
    @Nullable AdmissionCasteCategory casteCategory =
        request.casteCategory() == null
            ? null
            : admissionCasteCategoryService.findActiveOrThrow(request.casteCategory());

    String name = request.name().strip();
    String key = name.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
    if (feePlanRepository.existsByInstitutionAndKey(institution, key)) {
      throw new ConflictException("A fee plan with this name already exists for the institution");
    }
    if (feePlanRepository.existsByScope(
        institution,
        feeCategory,
        program,
        academicYear,
        academicStage,
        entryType,
        admissionCategory,
        casteCategory)) {
      throw new ConflictException("A fee plan already exists for this scope");
    }

    FeePlan plan =
        FeePlan.builder()
            .institution(institution)
            .createdBy(actor)
            .program(program)
            .academicYear(academicYear)
            .academicStage(academicStage)
            .entryType(entryType)
            .admissionCategory(admissionCategory)
            .casteCategory(casteCategory)
            .name(name)
            .description(request.description())
            .feeCategory(feeCategory)
            .feeCategoryNameSnapshot(feeCategory.getName())
            .status(FeePlan.Status.DRAFT)
            .createdAt(Instant.now())
            .build();

    FeePlan savedPlan = feePlanRepository.saveAndFlush(plan);
    return new PlanDetail(PlanSummary.from(savedPlan), List.of());
  }

  @Transactional
  public PlanDetail update(
      String institutionIdentifier, String feePlanIdentifier, UpdatePlan request) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    ensureDraft(plan);

    FeeCategory feeCategory = feeCategoryService.findActiveOrThrow(institution, request.feeCategory());
    @Nullable Program program =
        request.program() == null
            ? null
            : programService.findOrThrow(institution.getId(), request.program());
    @Nullable AcademicYear academicYear =
        request.academicYear() == null
            ? null
            : academicYearService.findOrThrow(institution, request.academicYear());
    @Nullable AcademicStage academicStage =
        request.academicStage() == null
            ? null
            : academicStageService.getInInstitutionOrThrow(institution, request.academicStage());
    @Nullable AdmissionEntryType entryType =
        request.entryType() == null
            ? null
            : admissionEntryTypeService.findActiveOrThrow(institution, request.entryType());
    @Nullable AdmissionCategory admissionCategory =
        request.admissionCategory() == null
            ? null
            : admissionCategoryService.findActiveOrThrow(institution, request.admissionCategory());
    @Nullable AdmissionCasteCategory casteCategory =
        request.casteCategory() == null
            ? null
            : admissionCasteCategoryService.findActiveOrThrow(request.casteCategory());

    if (feePlanRepository.existsByScopeAndIdNot(
        institution,
        feeCategory,
        program,
        academicYear,
        academicStage,
        entryType,
        admissionCategory,
        casteCategory,
        plan.getId())) {
      throw new ConflictException("A fee plan already exists for this scope");
    }

    plan.setFeeCategory(feeCategory);
    plan.setFeeCategoryNameSnapshot(feeCategory.getName());
    plan.setProgram(program);
    plan.setAcademicYear(academicYear);
    plan.setAcademicStage(academicStage);
    plan.setEntryType(entryType);
    plan.setAdmissionCategory(admissionCategory);
    plan.setCasteCategory(casteCategory);

    FeePlan savedPlan = feePlanRepository.saveAndFlush(plan);
    return new PlanDetail(PlanSummary.from(savedPlan), List.of());
  }

  @Transactional
  public PlanDetail updateNameAndDescription(
      String institutionIdentifier,
      String feePlanIdentifier,
      UpdatePlanNameAndDescription request) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    ensureDraft(plan);

    String name = request.name().strip();
    String key = name.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
    if (feePlanRepository.existsByInstitutionAndKeyAndIdNot(institution, key, plan.getId())) {
      throw new ConflictException("A fee plan with this name already exists for the institution");
    }

    plan.setName(name);
    plan.setDescription(request.description());

    FeePlan savedPlan = feePlanRepository.saveAndFlush(plan);
    return new PlanDetail(PlanSummary.from(savedPlan), List.of());
  }

  @Transactional(readOnly = true)
  public PlanListResponse list(
      String institutionIdentifier,
      @Nullable String search,
      @Nullable Status status,
      @Nullable String feeCategoryIdentifier,
      @Nullable String programIdentifier,
      @Nullable String academicYearIdentifier,
      @Nullable String academicStageIdentifier,
      @Nullable String entryTypeIdentifier,
      @Nullable String admissionCategoryIdentifier,
      @Nullable String casteCategoryIdentifier,
      int page,
      int size) {
    validatePagination(page, size);
    feeCategoryIdentifier = normalizeOptionalIdentifier(feeCategoryIdentifier);
    programIdentifier = normalizeOptionalIdentifier(programIdentifier);
    academicYearIdentifier = normalizeOptionalIdentifier(academicYearIdentifier);
    academicStageIdentifier = normalizeOptionalIdentifier(academicStageIdentifier);
    entryTypeIdentifier = normalizeOptionalIdentifier(entryTypeIdentifier);
    admissionCategoryIdentifier = normalizeOptionalIdentifier(admissionCategoryIdentifier);
    casteCategoryIdentifier = normalizeOptionalIdentifier(casteCategoryIdentifier);
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    @Nullable FeeCategory feeCategory =
        feeCategoryIdentifier == null
            ? null
            : feeCategoryService.findActiveOrThrow(institution, feeCategoryIdentifier);
    @Nullable Program program =
        programIdentifier == null
            ? null
            : programService.findOrThrow(institution.getId(), programIdentifier);
    @Nullable AcademicYear academicYear =
        academicYearIdentifier == null
            ? null
            : academicYearService.findOrThrow(institution, academicYearIdentifier);
    @Nullable AcademicStage academicStage =
        academicStageIdentifier == null
            ? null
            : academicStageService.getInInstitutionOrThrow(institution, academicStageIdentifier);
    @Nullable AdmissionEntryType entryType =
        entryTypeIdentifier == null
            ? null
            : admissionEntryTypeService.findActiveOrThrow(institution, entryTypeIdentifier);
    @Nullable AdmissionCategory admissionCategory =
        admissionCategoryIdentifier == null
            ? null
            : admissionCategoryService.findActiveOrThrow(institution, admissionCategoryIdentifier);
    @Nullable AdmissionCasteCategory casteCategory =
        casteCategoryIdentifier == null
            ? null
            : admissionCasteCategoryService.findActiveOrThrow(casteCategoryIdentifier);
    @Nullable String searchFilter =
        search == null || search.isBlank()
            ? null
            : "%" + search.strip().toLowerCase(Locale.ROOT) + "%";

    Page<FeePlan> plans =
        feePlanRepository.search(
            institution,
            status,
            feeCategory,
            program,
            academicYear,
            academicStage,
            entryType,
            admissionCategory,
            casteCategory,
            searchFilter,
            PageRequest.of(page, size));
    return new PlanListResponse(
        planSummaries(plans.getContent()),
        page,
        size,
        plans.getTotalElements(),
        plans.getTotalPages());
  }

  @Transactional(readOnly = true)
  public GetPlanResponse getPlan(String institutionIdentifier, String feePlanIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    List<FeePlanComponent> components =
        feePlanComponentRepository.findByFeePlanAndStatusOrderByDisplayOrderAscIdAsc(
            plan, FeePlanComponent.Status.ACTIVE);
    return new GetPlanResponse(
        PlanSummary.from(plan, components.size()),
        components.stream().map(FeePlanService::toComponentSummary).toList());
  }

  @Transactional
  public AmountUpdateResponse updateComponentAmount(
      String institutionIdentifier,
      String feePlanIdentifier,
      String componentIdentifier,
      UpdateComponentAmount request,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    FeePlanComponent component = findComponent(plan, componentIdentifier);
    if (component.getStatus() != FeePlanComponent.Status.ACTIVE) {
      throw new ConflictException("A removed fee type cannot be updated");
    }
    if (component.getAmount().compareTo(request.amount()) == 0) {
      throw new BadRequestException("The fee type amount must be changed");
    }

    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    FeePlanRevision revision =
        FeePlanRevision.builder()
            .feePlan(plan)
            .feeType(component.getFeeType())
            .feeTypeNameSnapshot(component.getFeeTypeNameSnapshot())
            .oldValue(component.getAmount())
            .newValue(request.amount())
            .updateRemarks(request.updateRemarks().strip())
            .updatedBy(actor)
            .build();
    component.setAmount(request.amount());
    FeePlanComponent savedComponent = feePlanComponentRepository.saveAndFlush(component);
    FeePlanRevision savedRevision = feePlanRevisionRepository.saveAndFlush(revision);
    return new AmountUpdateResponse(
        toComponentResponse(savedComponent), toRevisionResponse(savedRevision));
  }

  @Transactional
  public MessageResponse removeComponent(
      String institutionIdentifier,
      String feePlanIdentifier,
      String componentIdentifier,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    ensureDraft(plan);
    FeePlanComponent component = findComponentForRemoval(plan, componentIdentifier);
    if (component.getStatus() == FeePlanComponent.Status.TOMBSTONED) {
      throw new ConflictException("The fee type has already been removed from this plan");
    }
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    component.setStatus(FeePlanComponent.Status.TOMBSTONED);
    component.setTombstonedBy(actor);
    component.setTombstonedAt(Instant.now());
    feePlanComponentRepository.saveAndFlush(component);
    return new MessageResponse("Fee type removed from plan successfully");
  }

  @Transactional
  public PublishFeePlanResponse publish(
      String institutionIdentifier, String feePlanIdentifier, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    ensureDraft(plan);
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    Instant publishedAt = Instant.now();
    plan.setStatus(Status.PUBLISHED);
    plan.setPublishedAt(publishedAt);
    plan.setPublishedBy(actor);
    FeePlan savedPlan = feePlanRepository.saveAndFlush(plan);
    return new PublishFeePlanResponse(
        savedPlan.getId(),
        savedPlan.getKey(),
        savedPlan.getName(),
        savedPlan.getStatus(),
        publishedAt,
        actor.getId());
  }

  @Transactional
  public ArchiveFeePlanResponse archive(
      String institutionIdentifier, String feePlanIdentifier, String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    if (plan.getStatus() == Status.ARCHIVED) {
      throw new ConflictException("The fee plan is already archived");
    }
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    Instant archivedAt = Instant.now();
    plan.setStatus(Status.ARCHIVED);
    plan.setArchivedAt(archivedAt);
    plan.setArchivedBy(actor);
    FeePlan savedPlan = feePlanRepository.saveAndFlush(plan);
    return new ArchiveFeePlanResponse(
        savedPlan.getId(),
        savedPlan.getKey(),
        savedPlan.getName(),
        savedPlan.getStatus(),
        archivedAt,
        actor.getId());
  }

  @Transactional
  public UnarchiveFeePlanResponse unarchive(
      String institutionIdentifier, String feePlanIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    if (plan.getStatus() != Status.ARCHIVED) {
      throw new ConflictException("Only archived fee plans can be unarchived");
    }
    plan.setStatus(Status.DRAFT);
    plan.setArchivedAt(null);
    plan.setArchivedBy(null);
    FeePlan savedPlan = feePlanRepository.saveAndFlush(plan);
    return new UnarchiveFeePlanResponse(
        savedPlan.getId(), savedPlan.getKey(), savedPlan.getName(), savedPlan.getStatus());
  }

  @Transactional(readOnly = true)
  public CategoryPlansResponse listPlansByCategory(
      String institutionIdentifier, String feeCategoryIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeeCategory feeCategory =
        feeCategoryService.findActiveOrThrow(institution, feeCategoryIdentifier);
    List<FeePlan> plans =
        feePlanRepository.findByInstitutionAndFeeCategoryOrderByNameAsc(institution, feeCategory);
    return new CategoryPlansResponse(
        feeCategory.getId(),
        feeCategory.getName(),
        feeCategory.getKey(),
        feeCategory.getType(),
        planSummaries(plans),
        plans.size());
  }

  @Transactional(readOnly = true)
  public FeeTypePlansResponse listPlansByType(
      String institutionIdentifier, String feeTypeIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeeType feeType = feeTypeService.findActiveOrThrow(institution, feeTypeIdentifier);
    List<FeePlan> plans =
        feePlanRepository.findByInstitutionAndActiveComponentType(
            institution, feeType, FeePlanComponent.Status.ACTIVE);
    return new FeeTypePlansResponse(
        feeType.getId(),
        feeType.getKey(),
        feeType.getName(),
        planSummaries(plans),
        plans.size());
  }

  @Transactional(readOnly = true)
  public RevisionListResponse listRevisions(
      String institutionIdentifier, String feePlanIdentifier, int page, int size) {
    validatePagination(page, size);
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    Page<FeePlanRevision> revisions =
        feePlanRevisionRepository.findByFeePlanOrderByCreatedAtDescIdDesc(
            plan, PageRequest.of(page, size));
    return new RevisionListResponse(
        revisions.getContent().stream().map(FeePlanService::toRevisionResponse).toList(),
        page,
        size,
        revisions.getTotalElements(),
        revisions.getTotalPages());
  }

  @Transactional(readOnly = true)
  public Revision getRevision(String institutionIdentifier, String revisionIdentifier) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlanRevision revision =
        feePlanRevisionRepository
            .findById(revisionIdentifier.strip())
            .orElseThrow(() -> new ResourceNotFoundException("Fee plan revision not found"));
    if (!revision.getFeePlan().getInstitution().getId().equals(institution.getId())) {
      throw new ResourceNotFoundException("Fee plan revision not found");
    }
    return toRevisionResponse(revision);
  }

  private List<PlanSummary> planSummaries(List<FeePlan> plans) {
    if (plans.isEmpty()) {
      return List.of();
    }
    Map<String, Long> feeTypeCounts = new HashMap<>();
    feePlanComponentRepository
        .countActiveFeeTypesByPlanIds(
            plans.stream().map(FeePlan::getId).toList(), FeePlanComponent.Status.ACTIVE)
        .forEach(count -> feeTypeCounts.put(count.getFeePlanId(), count.getFeeTypeCount()));
    return planSummaries(plans, feeTypeCounts);
  }

  private static List<PlanSummary> planSummaries(
      List<FeePlan> plans, Map<String, Long> feeTypeCounts) {
    return plans.stream()
        .map(plan -> PlanSummary.from(plan, feeTypeCounts.getOrDefault(plan.getId(), 0L)))
        .toList();
  }

  private static FeePlanComponentSummary toComponentSummary(FeePlanComponent component) {
    return new FeePlanComponentSummary(
        component.getId(),
        component.getFeeTypeNameSnapshot(),
        component.getDisplayOrder(),
        component.getAmount(),
        component.getCreatedBy().getId(),
        component.getCreatedAt());
  }

  private static Revision toRevisionResponse(FeePlanRevision revision) {
    return new Revision(
        revision.getId(),
        revision.getFeePlan().getId(),
        revision.getFeeType().getId(),
        revision.getFeeTypeNameSnapshot(),
        revision.getOldValue(),
        revision.getNewValue(),
        revision.getUpdateRemarks(),
        revision.getUpdatedBy().getId(),
        revision.getCreatedAt());
  }

  @Transactional
  public Component addComponent(
      String institutionIdentifier,
      String feePlanIdentifier,
      AddComponent request,
      String actorEmail) {
    Institution institution = institutionService.findOrThrow(institutionIdentifier);
    FeePlan plan = findPlan(institution, feePlanIdentifier);
    ensureDraft(plan);

    FeeType feeType = feeTypeService.findActiveOrThrow(institution, request.feeType());
    if (feePlanComponentRepository.existsByFeePlanAndFeeTypeAndStatus(
        plan, feeType, FeePlanComponent.Status.ACTIVE)) {
      throw new ConflictException("This fee type is already in the plan");
    }
    User actor = feeCategoryService.findInstitutionMember(institution, actorEmail);
    var tombstonedComponent =
        feePlanComponentRepository.findFirstByFeePlanAndFeeTypeAndStatusOrderByTombstonedAtDesc(
            plan, feeType, FeePlanComponent.Status.TOMBSTONED);
    if (tombstonedComponent.isPresent()) {
      FeePlanComponent component = tombstonedComponent.get();
      component.setStatus(FeePlanComponent.Status.ACTIVE);
      component.setTombstonedAt(null);
      component.setTombstonedBy(null);
      component.setFeeTypeNameSnapshot(feeType.getName());
      component.setAmount(request.amount());
      component.setDisplayOrder(request.displayOrder());
      component.setCreatedAt(Instant.now());
      return toComponentResponse(feePlanComponentRepository.saveAndFlush(component));
    }

    FeePlanComponent component =
        FeePlanComponent.builder()
            .feePlan(plan)
            .createdBy(actor)
            .feeType(feeType)
            .feeTypeNameSnapshot(feeType.getName())
            .amount(request.amount())
            .displayOrder(request.displayOrder())
            .status(FeePlanComponent.Status.ACTIVE)
            .createdAt(Instant.now())
            .build();
    return toComponentResponse(feePlanComponentRepository.saveAndFlush(component));
  }

  private static Component toComponentResponse(FeePlanComponent component) {
    User tombstonedBy = component.getTombstonedBy();
    return new Component(
        component.getId(),
        component.getFeeType().getId(),
        component.getFeeTypeNameSnapshot(),
        component.getAmount(),
        component.getDisplayOrder(),
        component.getStatus(),
        component.getCreatedAt(),
        component.getCreatedBy().getId(),
        component.getTombstonedAt(),
        tombstonedBy == null ? null : tombstonedBy.getId());
  }

  private FeePlan findPlan(Institution institution, String identifier) {
    var matches = feePlanRepository.findByInstitutionAndIdentifier(institution, identifier.strip());
    if (matches.isEmpty()) {
      throw new ResourceNotFoundException("Fee plan not found");
    }
    if (matches.size() > 1) {
      throw new ConflictException("Fee plan key is ambiguous; use its ID");
    }
    return matches.getFirst();
  }

  private FeePlanComponent findComponent(FeePlan plan, String componentIdentifier) {
    return feePlanComponentRepository
        .findByIdAndFeePlan(componentIdentifier.strip(), plan)
        .orElseThrow(() -> new ResourceNotFoundException("Fee plan component not found"));
  }

  private FeePlanComponent findComponentForRemoval(FeePlan plan, String identifier) {
    String componentIdentifier = identifier.strip();
    @Nullable FeePlanComponent component =
        feePlanComponentRepository.findByIdAndFeePlan(componentIdentifier, plan).orElse(null);
    if (component != null) {
      return component;
    }

    List<FeePlanComponent> components =
        feePlanComponentRepository.findByFeePlanAndFeeType_Key(
            plan, componentIdentifier.toLowerCase(Locale.ROOT));
    if (components.isEmpty()) {
      throw new ResourceNotFoundException("Fee plan component not found");
    }
    if (components.size() > 1) {
      throw new ConflictException("Fee type key matches multiple plan components; use a component ID");
    }
    return components.getFirst();
  }

  private static void ensureDraft(FeePlan plan) {
    if (plan.getStatus() != Status.DRAFT) {
      throw new ConflictException("Only draft fee plans can be changed");
    }
  }

  private static void validatePagination(int page, int size) {
    if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
      throw new BadRequestException(
          "Pagination must use a non-negative page and size from 1 to 100");
    }
  }

  private static @Nullable String normalizeOptionalIdentifier(@Nullable String identifier) {
    return identifier == null || identifier.isBlank() ? null : identifier.strip();
  }
}
