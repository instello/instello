package in.instello.module.programClass;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.service.AcademicStageService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.program.Program;
import in.instello.module.program.ProgramService;
import in.instello.module.programClass.dto.*;
import in.instello.module.studentBatch.StudentBatch;
import in.instello.module.studentBatch.StudentBatchRepository;
import in.instello.module.studentBatch.StudentBatchService;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramClassService {

  private final ProgramService programService;
  private final AcademicStageService academicStageService;

  private final InstitutionRepository institutionRepository;
  private final ProgramClassRepository programClassRepository;
  private final StudentBatchService studentBatchService;
  private final StudentBatchRepository studentBatchRepository;

  private static final Set<String> SORTABLE_FIELDS = Set.of("name", "alias");
  private static final int MAX_PAGE_SIZE = 100;

  public ProgramClassService(
      ProgramService programService,
      AcademicStageService academicStageService,
      InstitutionRepository institutionRepository,
      ProgramClassRepository programClassRepository,
      StudentBatchService studentBatchService,
      StudentBatchRepository studentBatchRepository) {
    this.programService = programService;
    this.academicStageService = academicStageService;
    this.institutionRepository = institutionRepository;
    this.programClassRepository = programClassRepository;
    this.studentBatchService = studentBatchService;
    this.studentBatchRepository = studentBatchRepository;
  }

  @Transactional
  public CreateProgramClassResponse createProgramClass(
      CreateProgramClassRequest createProgramClassRequest,
      String institutionIdOrSlug,
      String programIdOrAlias) {

    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    AcademicStage academicStage =
        academicStageService.getInInstitutionOrThrow(
            institution, createProgramClassRequest.academicStage());

    String name = createProgramClassRequest.name().toLowerCase(Locale.ROOT);
    String alias = createProgramClassRequest.alias().toLowerCase(Locale.ROOT);

    requireClassNameAvailability(name, program, institution);
    requireClassAliasAvailability(alias, program);

    ProgramClass newProgramClass =
        saveClass(
            ProgramClass.builder()
                .institution(institution)
                .program(program)
                .academicStage(academicStage)
                .name(name)
                .alias(alias)
                .build());
    return CreateProgramClassResponse.fromProgramClass(newProgramClass);
  }

  @Transactional(readOnly = true)
  public PageResponse<ProgramClassResponse> list(
      String institutionIdOrSlug,
      String programIdOrAlias,
      @Nullable String search,
      Pageable pageable) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);

    Specification<ProgramClass> specification =
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();
          predicates.add(cb.equal(root.get("institution"), institution));
          predicates.add(cb.equal(root.get("program"), program));

          String term = trimToNull(search);
          if (term != null) {
            String pattern = "%" + term.toLowerCase(Locale.ROOT) + "%";
            predicates.add(
                cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("alias")), pattern)));
          }
          return cb.and(predicates.toArray(Predicate[]::new));
        };

    Page<ProgramClassResponse> page =
        programClassRepository
            .findAll(specification, sanitize(pageable))
            .map(ProgramClassResponse::from);

    return PageResponse.from(page);
  }

  public ProgramClassResponse show(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    return ProgramClassResponse.from(findOrThrow(institution, program, programClassIdOrAlias));
  }

  public ProgramClassAliasAvailabilityResponse checkAlias(
      String institutionIdOrSlug,
      String programIdOrAlias,
      ProgramClassAliasAvailabilityRequest programClassAliasAvailabilityRequest) {
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    String alias = programClassAliasAvailabilityRequest.alias().toLowerCase(Locale.ROOT);
    boolean available = !programClassRepository.existsByProgramAndAlias(program, alias);
    return new ProgramClassAliasAvailabilityResponse(available);
  }

  @Transactional
  public UpdateProgramClassNameResponse updateName(
      UpdateProgramClassNameRequest request,
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias) {

    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass = findOrThrow(institution, program, programClassIdOrAlias);

    String name = request.name().toLowerCase(Locale.ROOT);
    if (!name.equalsIgnoreCase(programClass.getName())) {
      requireClassNameAvailability(name, program, institution);
    }

    programClass.setName(name);
    return UpdateProgramClassNameResponse.from(programClassRepository.save(programClass));
  }

  @Transactional
  public UpdateProgramClassAliasResponse updateAlias(
      UpdateProgramClassAliasRequest request,
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias) {

    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    ProgramClass programClass = findOrThrow(institution, program, programClassIdOrAlias);

    String alias = request.alias().toLowerCase(Locale.ROOT);

    if (!alias.equalsIgnoreCase(programClass.getAlias())) {
      requireClassAliasAvailability(alias, program);
    }

    programClass.setAlias(alias);
    return UpdateProgramClassAliasResponse.from(saveClass(programClass));
  }

  // Private Methods

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdentifier(institution)
        .orElseThrow(() -> new ResourceNotFoundException("Institution Id not found"));
  }

  private void requireClassNameAvailability(String name, Program program, Institution institution) {
    if (programClassRepository.existsByNameInProgramAndInstitution(name, program, institution)) {
      throw new BadRequestException("Class Name exists already");
    }
  }

  private void requireClassAliasAvailability(String alias, Program program) {
    if (programClassRepository.existsByProgramAndAlias(program, alias)) {
      throw new ConflictException("Class alias already exists in this program");
    }
  }

  private ProgramClass saveClass(ProgramClass programClass) {
    try {
      return programClassRepository.saveAndFlush(programClass);
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && ProgramClass.UNIQUE_PROGRAM_CLASS_PROGRAM_ALIAS.equals(
              violation.getConstraintName())) {
        throw new ConflictException("Class alias already exists in this program");
      }
      throw exception;
    }
  }

  public ProgramClass findOrThrow(
      Institution institution, Program program, String programClassIdOrAlias) {
    return programClassRepository
        .findByIdOrAliasInInstitution(
            programClassIdOrAlias, programClassIdOrAlias, institution, program)
        .orElseThrow(() -> new ResourceNotFoundException("Class not found"));
  }

  @Transactional
  public UpdateStartingBatchIndexResponse updateStartingBatchIndex(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String programClassIdOrAlias,
      UpdateStartingBatchIndexRequest updateStartingBatchIndexRequest) {
    int firstBatchNumIdx = updateStartingBatchIndexRequest.firstBatchNumIdx();
    ProgramClass programClass =
        studentBatchService.lockProgramClass(
            findProgramClass(institutionIdOrSlug, programIdOrAlias, programClassIdOrAlias).getId());
    if (!programClass.isBatchesEnabled()) {
      throw new ConflictException("Batches are not enabled for this class");
    }

    List<StudentBatch> batches =
        studentBatchRepository.findCurrentBatches(programClass, StudentBatch.Status.TOMBSTONE);
    long lastIndex = (long) firstBatchNumIdx + Math.max(0, batches.size() - 1);
    studentBatchService.validateBatchIndex(lastIndex, programClass.getBatchDisplaySequence());

    int renumberedCount = studentBatchService.renumberBatches(batches, firstBatchNumIdx);
    programClass.setFirstBatchNumIdx(firstBatchNumIdx);
    return new UpdateStartingBatchIndexResponse(
        programClass.getId(), firstBatchNumIdx, renumberedCount);
  }

  private ProgramClass findProgramClass(
      String institutionIdOrSlug, String programIdOrAlias, String programClassIdOrAlias) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    return findOrThrow(institution, program, programClassIdOrAlias);
  }

  private static Pageable sanitize(Pageable pageable) {
    List<Sort.Order> orders =
        pageable.getSort().stream()
            .filter(order -> SORTABLE_FIELDS.contains(order.getProperty()))
            .toList();
    Sort sort = orders.isEmpty() ? Sort.by(Sort.Direction.DESC, "createdAt") : Sort.by(orders);

    return PageRequest.of(
        pageable.getPageNumber(), Math.min(pageable.getPageSize(), MAX_PAGE_SIZE), sort);
  }

  private static @Nullable String trimToNull(@Nullable String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
