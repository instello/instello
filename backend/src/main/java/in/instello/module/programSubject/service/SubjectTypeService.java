package in.instello.module.programSubject.service;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.common.responses.PageResponse;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.programSubject.dto.*;
import in.instello.module.programSubject.entity.SubjectType;
import in.instello.module.programSubject.repository.ProgramSubjectRepository;
import in.instello.module.programSubject.repository.SubjectTypeRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubjectTypeService {

  private final InstitutionRepository institutionRepository;
  private final SubjectTypeRepository subjectTypeRepository;
  private final ProgramSubjectRepository programSubjectRepository;

  public SubjectTypeService(
      InstitutionRepository institutionRepository,
      SubjectTypeRepository subjectTypeRepository,
      ProgramSubjectRepository programSubjectRepository) {
    this.institutionRepository = institutionRepository;
    this.subjectTypeRepository = subjectTypeRepository;
    this.programSubjectRepository = programSubjectRepository;
  }

  public CreateSubjectTypeResponse create(
      CreateSubjectTypeRequest createSubjectTypeRequest, String institutionIdOrSlug) {

    Institution institution = findInstitution(institutionIdOrSlug);

    String name = createSubjectTypeRequest.name();

    requireNameAvailability(institution, name);

    SubjectType newSubjectType =
        subjectTypeRepository.save(
            SubjectType.builder().institution(institution).name(name).build());
    return CreateSubjectTypeResponse.fromSubjectType(newSubjectType);
  }

  @Transactional(readOnly = true)
  public PageResponse<SubjectTypeResponse> listByScope(
      String institutionIdOrSlug, Boolean archived, @Nullable String search, Pageable pageable) {
    Institution institution = findInstitution(institutionIdOrSlug);

    Specification<SubjectType> specification =
        (root, _, cb) -> {
          List<Predicate> predicates = new ArrayList<>();
          predicates.add(
              cb.and(
                  cb.equal(root.get("institution"), institution),
                  cb.equal(root.get("archive"), archived)));

          String term = StringUtils.stripToNull(search);

          if (term != null) {
            String pattern = "%" + term.toLowerCase(Locale.ROOT) + "%";
            predicates.add(
                cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("alias")), pattern)));
          }
          return cb.and(predicates.toArray(Predicate[]::new));
        };

    return withUsageCounts(institution, subjectTypeRepository.findAll(specification, pageable));
  }

  public SubjectTypeResponse show(String institutionIdOrSlug, String subjectTypeIdOrName) {
    Institution institution = findInstitution(institutionIdOrSlug);
    SubjectType subjectType = findOrThrow(institution, subjectTypeIdOrName);

    return SubjectTypeResponse.from(
        subjectType,
        programSubjectRepository.countByInstitutionAndSubjectType(institution, subjectType));
  }

  public SubjectTypeResponse updateName(
      UpdateSubjectTypeNameRequest updateSubjectTypeNameRequest,
      String institutionIdOrSlug,
      String subjectTypeIdOrName) {

    Institution institution = findInstitution(institutionIdOrSlug);
    SubjectType subjectType = findOrThrow(institution, subjectTypeIdOrName);
    requireMutable(subjectType);

    String name = updateSubjectTypeNameRequest.name();
    requireNameAvailability(institution, name);

    subjectType.setName(name);
    subjectTypeRepository.save(subjectType);

    return SubjectTypeResponse.from(
        subjectType,
        programSubjectRepository.countByInstitutionAndSubjectType(institution, subjectType));
  }

  public SubjectTypeArchiveResponse archive(
      String institutionIdOrSlug, String subjectTypeIdOrName) {

    Institution institution = findInstitution(institutionIdOrSlug);
    SubjectType subjectType = findOrThrow(institution, subjectTypeIdOrName);
    requireMutable(subjectType);

    if (subjectType.isArchive()) {
      throw new BadRequestException("Subject Type archived already");
    }

    subjectType.setArchive(true);
    subjectTypeRepository.save(subjectType);

    return SubjectTypeArchiveResponse.from(subjectType);
  }

  public SubjectTypeArchiveResponse unarchive(
      String institutionIdOrSlug, String subjectTypeIdOrName) {

    Institution institution = findInstitution(institutionIdOrSlug);
    SubjectType subjectType = findOrThrow(institution, subjectTypeIdOrName);
    requireMutable(subjectType);

    if (!subjectType.isArchive()) {
      throw new BadRequestException("Subject Type unarchived already");
    }

    subjectType.setArchive(false);
    subjectTypeRepository.save(subjectType);

    return SubjectTypeArchiveResponse.from(subjectType);
  }

  // ------------------------- PRIVATE METHODS -------------------------------------

  private PageResponse<SubjectTypeResponse> withUsageCounts(
      Institution institution, Page<SubjectType> page) {
    List<String> subjectTypeIds = page.getContent().stream().map(SubjectType::getId).toList();
    Map<String, Long> counts =
        subjectTypeIds.isEmpty()
            ? Map.of()
            : programSubjectRepository.countBySubjectTypeIds(institution, subjectTypeIds).stream()
                .collect(
                    Collectors.toMap(
                        ProgramSubjectRepository.SubjectTypeUsage::getSubjectTypeId,
                        ProgramSubjectRepository.SubjectTypeUsage::getProgramSubjectCount));
    return PageResponse.from(
        page.map(type -> SubjectTypeResponse.from(type, counts.getOrDefault(type.getId(), 0L))));
  }

  private Institution findInstitution(String institution) {
    return institutionRepository
        .findByIdOrSlug(institution, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Institution Id not found"));
  }

  private static void requireMutable(SubjectType subjectType) {
    if (subjectType.isBuiltIn()) {
      throw new ConflictException("Built-in subject types cannot be modified");
    }
  }

  private void requireNameAvailability(Institution institution, String name) {
    if (!subjectTypeRepository.findByNormalizedName(institution, name).isEmpty()) {
      throw new ConflictException("Subject Type exists already");
    }
  }

  public SubjectType findOrThrow(Institution institution, String subjectTypeIdOrName) {

    return subjectTypeRepository
        .findByIdOrNameInInstitution(subjectTypeIdOrName, institution)
        .orElseThrow(() -> new ResourceNotFoundException("Subject type not found"));
  }
}
