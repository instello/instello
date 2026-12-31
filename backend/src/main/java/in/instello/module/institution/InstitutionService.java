package in.instello.module.institution;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.service.AcademicPatternService;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.institution.dto.CreateInstitutionRequest;
import in.instello.module.institution.dto.CreateInstitutionResponse;
import in.instello.module.institution.dto.InstitutionResponse;
import in.instello.module.institution.dto.UpdateInstitutionDetailsRequest;
import in.instello.module.institution.dto.UpdateInstitutionSlugRequest;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.organization.entity.Organization;
import in.instello.module.organization.repository.OrganizationRepository;
import in.instello.module.programSubject.entity.SubjectType;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InstitutionService {

  private final InstitutionRepository institutionRepository;
  private final OrganizationRepository organizationRepository;
  private final AcademicPatternService academicPatternService;
  private final AcademicYearService academicYearService;

  public InstitutionService(
      InstitutionRepository institutionRepository,
      OrganizationRepository organizationRepository,
      AcademicPatternService academicPatternService,
      AcademicYearService academicYearService) {
    this.institutionRepository = institutionRepository;
    this.organizationRepository = organizationRepository;
    this.academicPatternService = academicPatternService;
    this.academicYearService = academicYearService;
  }

  public CreateInstitutionResponse create(
      CreateInstitutionRequest createInstitutionRequest, String organizationId) {

    Organization organization = findOrganization(organizationId);
    AcademicPattern academicPattern =
        academicPatternService.find(organizationId, createInstitutionRequest.academicPatternId());

    Institution newInstitution =
        Institution.builder()
            .organization(organization)
            .name(createInstitutionRequest.name())
            .slug(createInstitutionRequest.slug())
            .code(createInstitutionRequest.code())
            .academicPattern(academicPattern)
            .address(createInstitutionRequest.address().toAddress())
            .build();

    newInstitution.setSubjectTypes(
        List.of(
            builtInSubjectType(newInstitution, "theory"),
            builtInSubjectType(newInstitution, "practical")));

    academicYearService.initialize(newInstitution);
    return CreateInstitutionResponse.fromInstitution(save(newInstitution));
  }

  public InstitutionResponse get(String identifier) {
    return InstitutionResponse.from(findInstitution(identifier));
  }

  @Transactional
  public InstitutionResponse updateDetails(
      UpdateInstitutionDetailsRequest request, String institutionIdentifier) {
    Institution institution = findInstitution(institutionIdentifier);
    request.applyTo(institution);
    return InstitutionResponse.from(institution);
  }

  @Transactional
  public InstitutionResponse updateSlug(UpdateInstitutionSlugRequest request, String identifier) {
    Institution institution = findInstitution(identifier);
    String slug = request.slug();

    if (slug.equals(institution.getSlug())) {
      return InstitutionResponse.from(institution);
    }

    institution.setSlug(slug);
    return InstitutionResponse.from(save(institution));
  }

  private Institution save(Institution institution) {
    try {
      return institutionRepository.saveAndFlush(institution);
    } catch (DataIntegrityViolationException exception) {
      if (exception.getCause() instanceof ConstraintViolationException violation) {
        if (Institution.UNIQUE_SLUG.equals(violation.getConstraintName())) {
          throw new ConflictException("Institution slug is already in use");
        }
        if (Institution.UNIQUE_CODE.equals(violation.getConstraintName())) {
          throw new ConflictException("Institution code is already in use");
        }
      }
      throw exception;
    }
  }

  private Institution findInstitution(String identifier) {
    try {
      return institutionRepository
          .findByIdentifier(identifier.strip())
          .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
    } catch (IncorrectResultSizeDataAccessException exception) {
      throw new ConflictException("Institution identifier matches more than one institution");
    }
  }

  public Institution findOrThrow(String identifier) {
    return findInstitution(identifier);
  }

  private static SubjectType builtInSubjectType(Institution institution, String name) {
    return SubjectType.builder().institution(institution).name(name).builtIn(true).build();
  }

  private Organization findOrganization(String organizationId) {
    return organizationRepository
        .findById(organizationId)
        .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
  }
}
