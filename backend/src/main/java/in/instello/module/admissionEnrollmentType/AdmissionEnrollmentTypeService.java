package in.instello.module.admissionEnrollmentType;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.repository.AcademicStageRepository;
import in.instello.module.admissionEnrollmentType.AdmissionEnrollmentType.Status;
import in.instello.module.admissionEnrollmentType.dto.AdmissionEnrollmentTypeResponse;
import in.instello.module.admissionEnrollmentType.dto.CreateAdmissionEnrollmentTypeRequest;
import in.instello.module.admissionEnrollmentType.dto.UpdateAdmissionEnrollmentTypeRequest;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionEnrollmentTypeService {
  private static final String DUPLICATE_NAME = "An enrollment type with this name already exists";

  private final AdmissionEnrollmentTypeRepository repository;
  private final InstitutionRepository institutionRepository;
  private final AcademicStageRepository academicStageRepository;

  public AdmissionEnrollmentTypeService(
      AdmissionEnrollmentTypeRepository repository,
      InstitutionRepository institutionRepository,
      AcademicStageRepository academicStageRepository) {
    this.repository = repository;
    this.institutionRepository = institutionRepository;
    this.academicStageRepository = academicStageRepository;
  }

  @Transactional
  public AdmissionEnrollmentTypeResponse create(
      String institutionIdentifier, CreateAdmissionEnrollmentTypeRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    AcademicStage stage = findAcademicStage(institution, request.academicStageId());
    String name = request.name().strip();
    if (repository.existsByInstitutionAndNameIgnoreCase(institution, name)) {
      throw new ConflictException(DUPLICATE_NAME);
    }

    AdmissionEnrollmentType enrollmentType =
        AdmissionEnrollmentType.builder()
            .institution(institution)
            .academicStage(stage)
            .name(name)
            .build();
    return save(enrollmentType);
  }

  @Transactional(readOnly = true)
  public List<AdmissionEnrollmentTypeResponse> list(String institutionIdentifier) {
    return repository
        .findByInstitutionAndStatusOrderByNameAscIdAsc(
            findInstitution(institutionIdentifier), Status.ACTIVE)
        .stream()
        .map(AdmissionEnrollmentTypeResponse::from)
        .toList();
  }

  @Transactional
  public AdmissionEnrollmentTypeResponse update(
      String institutionIdentifier, String id, UpdateAdmissionEnrollmentTypeRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    AdmissionEnrollmentType enrollmentType = findEnrollmentType(institution, id);
    if (enrollmentType.getStatus() != Status.ACTIVE) {
      throw new ResourceNotFoundException("Active enrollment type not found");
    }

    String requestedName = request.name();
    if (requestedName != null) {
      String name = requestedName.strip();
      if (repository.existsByInstitutionAndNameIgnoreCaseAndIdNot(
          institution, name, enrollmentType.getId())) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      enrollmentType.setName(name);
    }

    String academicStageId = request.academicStageId();
    if (academicStageId != null) {
      enrollmentType.setAcademicStage(findAcademicStage(institution, academicStageId));
    }
    return save(enrollmentType);
  }

  @Transactional
  public void delete(String institutionIdentifier, String id) {
    AdmissionEnrollmentType enrollmentType =
        findEnrollmentType(findInstitution(institutionIdentifier), id);
    enrollmentType.setStatus(Status.TOMBSTONED);
  }

  private Institution findInstitution(String identifier) {
    return institutionRepository
        .findByIdentifier(identifier.strip())
        .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
  }

  private AcademicStage findAcademicStage(Institution institution, String identifier) {
    return academicStageRepository
        .findByIdOrAliasInInstitution(institution, identifier.strip())
        .orElseThrow(
            () -> new ResourceNotFoundException("Academic stage not found for institution"));
  }

  private AdmissionEnrollmentType findEnrollmentType(Institution institution, String id) {
    return repository
        .findByInstitutionAndId(institution, id)
        .orElseThrow(() -> new ResourceNotFoundException("Enrollment type not found"));
  }

  private AdmissionEnrollmentTypeResponse save(AdmissionEnrollmentType enrollmentType) {
    try {
      return AdmissionEnrollmentTypeResponse.from(repository.saveAndFlush(enrollmentType));
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && "uk_enrollment_types_institution_name".equals(violation.getConstraintName())) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      throw exception;
    }
  }
}
