package in.instello.module.admission.service;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.repository.AcademicStageRepository;
import in.instello.module.admission.dto.entryType.AdmissionEntryTypeResponse;
import in.instello.module.admission.dto.entryType.CreateAdmissionEntryTypeRequest;
import in.instello.module.admission.dto.entryType.UpdateAdmissionEntryTypeRequest;
import in.instello.module.admission.entity.AdmissionEntryType;
import in.instello.module.admission.entity.AdmissionEntryType.Status;
import in.instello.module.admission.repository.AdmissionEntryTypeRepository;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionEntryTypeService {
  private static final String DUPLICATE_NAME = "An entry type with this name already exists";

  private final AdmissionEntryTypeRepository repository;
  private final InstitutionRepository institutionRepository;
  private final AcademicStageRepository academicStageRepository;

  public AdmissionEntryTypeService(
      AdmissionEntryTypeRepository repository,
      InstitutionRepository institutionRepository,
      AcademicStageRepository academicStageRepository) {
    this.repository = repository;
    this.institutionRepository = institutionRepository;
    this.academicStageRepository = academicStageRepository;
  }

  @Transactional
  public AdmissionEntryTypeResponse create(
      String institutionIdentifier, CreateAdmissionEntryTypeRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    AcademicStage stage = findAcademicStage(institution, request.academicStageId());
    String name = request.name().strip();
    if (repository.existsByInstitutionAndNameIgnoreCase(institution, name)) {
      throw new ConflictException(DUPLICATE_NAME);
    }

    AdmissionEntryType entryType =
        AdmissionEntryType.builder()
            .institution(institution)
            .academicStage(stage)
            .name(name)
            .build();
    return save(entryType);
  }

  @Transactional(readOnly = true)
  public List<AdmissionEntryTypeResponse> list(String institutionIdentifier) {
    return repository
        .findByInstitutionAndStatusOrderByNameAscIdAsc(
            findInstitution(institutionIdentifier), Status.ACTIVE)
        .stream()
        .map(AdmissionEntryTypeResponse::from)
        .toList();
  }

  @Transactional
  public AdmissionEntryTypeResponse update(
      String institutionIdentifier, String id, UpdateAdmissionEntryTypeRequest request) {
    Institution institution = findInstitution(institutionIdentifier);
    AdmissionEntryType entryType = findEntryType(institution, id);
    if (entryType.getStatus() != Status.ACTIVE) {
      throw new ResourceNotFoundException("Active entry type not found");
    }

    String requestedName = request.name();
    if (requestedName != null) {
      String name = requestedName.strip();
      if (repository.existsByInstitutionAndNameIgnoreCaseAndIdNot(
          institution, name, entryType.getId())) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      entryType.setName(name);
    }

    String academicStageId = request.academicStageId();
    if (academicStageId != null) {
      entryType.setAcademicStage(findAcademicStage(institution, academicStageId));
    }
    return save(entryType);
  }

  @Transactional
  public void delete(String institutionIdentifier, String id) {
    AdmissionEntryType entryType = findEntryType(findInstitution(institutionIdentifier), id);
    entryType.setStatus(Status.TOMBSTONED);
  }

  @Transactional(readOnly = true)
  public AdmissionEntryType findActiveOrThrow(Institution institution, String id) {
    AdmissionEntryType entryType = findEntryType(institution, id);
    if (entryType.getStatus() != Status.ACTIVE) {
      throw new ConflictException("The selected entry type is not active");
    }
    return entryType;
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

  private AdmissionEntryType findEntryType(Institution institution, String id) {
    return repository
        .findByInstitutionAndId(institution, id)
        .orElseThrow(() -> new ResourceNotFoundException("Entry type not found"));
  }

  private AdmissionEntryTypeResponse save(AdmissionEntryType entryType) {
    try {
      return AdmissionEntryTypeResponse.from(repository.saveAndFlush(entryType));
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation
          && "uk_enrollment_types_institution_name".equals(violation.getConstraintName())) {
        throw new ConflictException(DUPLICATE_NAME);
      }
      throw exception;
    }
  }
}
