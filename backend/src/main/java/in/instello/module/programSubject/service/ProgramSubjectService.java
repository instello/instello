package in.instello.module.programSubject.service;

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
import in.instello.module.programSubject.dto.*;
import in.instello.module.programSubject.entity.ProgramSubject;
import in.instello.module.programSubject.entity.SubjectType;
import in.instello.module.programSubject.repository.ProgramSubjectRepository;
import in.instello.module.subjectCatalog.Subject;
import in.instello.module.subjectCatalog.SubjectCatalogService;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramSubjectService {

  private final ProgramService programService;

  private final AcademicStageService academicStageService;
  private final SubjectCatalogService subjectCatalogService;
  private final SubjectTypeService subjectTypeService;

  private final InstitutionRepository institutionRepository;
  private final ProgramSubjectRepository programSubjectRepository;

  private static final Set<String> SORTABLE_FIELDS = Set.of("name", "code", "alias");
  private static final int MAX_PAGE_SIZE = 100;

  public ProgramSubjectService(
      ProgramService programService,
      AcademicStageService academicStageService,
      SubjectCatalogService subjectCatalogService,
      SubjectTypeService subjectTypeService,
      InstitutionRepository institutionRepository,
      ProgramSubjectRepository programSubjectRepository) {
    this.programService = programService;

    this.academicStageService = academicStageService;
    this.subjectCatalogService = subjectCatalogService;
    this.subjectTypeService = subjectTypeService;

    this.institutionRepository = institutionRepository;
    this.programSubjectRepository = programSubjectRepository;
  }

  @Transactional
  public AddProgramSubjectResponse add(
      AddProgramSubjectRequest addProgramSubjectRequest,
      String institutionIdOrSlug,
      String programIdOrAlias,
      String academicStageIdOrAlias) {

    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    AcademicStage academicStage =
        academicStageService.getInInstitutionOrThrow(institution, academicStageIdOrAlias);
    Subject subject =
        subjectCatalogService.findOrThrow(
            institutionIdOrSlug, addProgramSubjectRequest.subjectIdOrAlias());
    SubjectType subjectType =
        subjectTypeService.findOrThrow(institution, addProgramSubjectRequest.subjectTypeIdOrName());

    requireUniqueSubjectWithSubjectType(subject, subjectType);

    ProgramSubject newProgramSubject =
        programSubjectRepository.save(
            ProgramSubject.builder()
                .institution(institution)
                .program(program)
                .academicStage(academicStage)
                .subjectType(subjectType)
                .subject(subject)
                .description(addProgramSubjectRequest.description())
                .build());
    return AddProgramSubjectResponse.fromProgramSubject(newProgramSubject);
  }

  public ProgramSubjectResponse show(String institutionIdOrSlug, String programSubjectId) {
    Institution institution = findInstitution(institutionIdOrSlug);
    ProgramSubject programSubject = findOrThrow(institution, programSubjectId);

    return ProgramSubjectResponse.from(programSubject);
  }

  public ProgramSubjectResponse updateDescription(
      UpdateProgramSubjectDescriptionRequest updateProgramSubjectDescriptionRequest,
      String institutionIdOrSlug,
      String programSubjectId) {

    Institution institution = findInstitution(institutionIdOrSlug);
    ProgramSubject programSubject = findOrThrow(institution, programSubjectId);

    programSubject.setDescription(updateProgramSubjectDescriptionRequest.description());
    return ProgramSubjectResponse.from(programSubjectRepository.save(programSubject));
  }

  public ProgramSubjectArchiveResponse archive(
      String institutionIdOrSlug, String programSubjectId) {

    Institution institution = findInstitution(institutionIdOrSlug);
    ProgramSubject programSubject = findOrThrow(institution, programSubjectId);

    if (programSubject.isArchive()) {
      throw new BadRequestException("Program Subject archived already");
    }

    programSubject.setArchive(true);
    programSubjectRepository.save(programSubject);

    return ProgramSubjectArchiveResponse.from(programSubject);
  }

  public ProgramSubjectArchiveResponse unarchive(
      String institutionIdOrSlug, String programSubjectId) {

    Institution institution = findInstitution(institutionIdOrSlug);
    ProgramSubject programSubject = findOrThrow(institution, programSubjectId);

    if (!programSubject.isArchive()) {
      throw new BadRequestException("Program Subject unarchived already");
    }

    programSubject.setArchive(false);
    programSubjectRepository.save(programSubject);

    return ProgramSubjectArchiveResponse.from(programSubject);
  }

  @Transactional(readOnly = true)
  public PageResponse<ProgramSubjectResponse> listByScope(
      String institutionIdOrSlug,
      String programIdOrAlias,
      String academicStageIdOrAlias,
      boolean archived,
      @Nullable String search,
      Pageable pageable) {
    Institution institution = findInstitution(institutionIdOrSlug);
    Program program = programService.findOrThrow(institutionIdOrSlug, programIdOrAlias);
    AcademicStage academicStage =
        academicStageService.getInInstitutionOrThrow(institution, academicStageIdOrAlias);

    Specification<ProgramSubject> specification =
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();
          predicates.add(cb.equal(root.get("institution"), institution));
          predicates.add(cb.equal(root.get("program"), program));
          predicates.add(cb.equal(root.get("academicStage"), academicStage));
          predicates.add(cb.equal(root.get("archive"), archived));

          String term = trimToNull(search);
          if (term != null) {
            String pattern = "%" + term.toLowerCase(Locale.ROOT) + "%";
            var subject = root.<ProgramSubject, Subject>join("subject");
            predicates.add(
                cb.or(
                    cb.like(cb.lower(subject.get("name")), pattern),
                    cb.like(cb.lower(subject.get("code")), pattern),
                    cb.like(cb.lower(subject.get("alias")), pattern)));
          }
          return cb.and(predicates.toArray(Predicate[]::new));
        };

    Page<ProgramSubjectResponse> page =
        programSubjectRepository
            .findAll(specification, sanitize(pageable))
            .map(ProgramSubjectResponse::from);

    return PageResponse.from(page);
  }

  // Private Methods

  private void requireUniqueSubjectWithSubjectType(Subject subject, SubjectType subjectType) {
    if (programSubjectRepository.findBySubjectAndSubjectType(subject, subjectType).isPresent()) {
      throw new BadRequestException("Subject allocated already with subject type");
    }
  }

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdOrSlug(institution, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Institution Id not found"));
  }

  private String findSubjectAvailabilityOrThrow(Institution institution, String subjectIdorAlias) {
    ProgramSubject programSubject = find(institution, subjectIdorAlias);
    if (programSubject != null) throw new ConflictException("Subject Added exists already");
    return subjectIdorAlias;
  }

  private @Nullable ProgramSubject find(Institution institution, String subjectIdOrName) {
    return programSubjectRepository
        .findByIdOrNameInInstitution(subjectIdOrName, subjectIdOrName, institution)
        .orElse(null);
  }

  private ProgramSubject findOrThrow(Institution institution, String subjectId) {

    return programSubjectRepository
        .findByIdOrNameInInstitution(subjectId, subjectId, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Subject Type not found"));
  }

  private static Pageable sanitize(Pageable pageable) {
    List<Sort.Order> orders =
        pageable.getSort().stream()
            .filter(order -> SORTABLE_FIELDS.contains(order.getProperty()))
            .map(order -> order.withProperty("subject." + order.getProperty()))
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
