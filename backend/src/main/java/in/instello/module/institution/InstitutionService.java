package in.instello.module.institution;

import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.service.AcademicPatternService;
import in.instello.module.institution.dto.CreateInstitutionRequest;
import in.instello.module.institution.dto.CreateInstitutionResponse;
import in.instello.module.institution.dto.InstitutionResponse;
import in.instello.module.institution.dto.UpdateInstitutionDetailsRequest;
import in.instello.module.institution.entity.Institution;
import in.instello.module.institution.repository.InstitutionRepository;
import in.instello.module.organization.entity.Organization;
import in.instello.module.organization.repository.OrganizationRepository;
import in.instello.module.programSubject.entity.SubjectType;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class InstitutionService {

  private final InstitutionRepository institutionRepository;
  private final OrganizationRepository organizationRepository;
  private final AcademicPatternService academicPatternService;

  public InstitutionService(
      InstitutionRepository institutionRepository,
      OrganizationRepository organizationRepository,
      AcademicPatternService academicPatternService) {
    this.institutionRepository = institutionRepository;
    this.organizationRepository = organizationRepository;
    this.academicPatternService = academicPatternService;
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

    return CreateInstitutionResponse.fromInstitution(institutionRepository.save(newInstitution));
  }

  public InstitutionResponse get(String organizationId, String institutionId) {
    Organization organization = findOrganization(organizationId);
    Institution institution =
        institutionRepository
            .findInstitutionByOrganizationAndId(organization, institutionId)
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));

    return InstitutionResponse.from(institution);
  }

  public InstitutionResponse updateDetails(
      UpdateInstitutionDetailsRequest updateInstitutionDetails,
      String organizationId,
      String institutionId) {
    Organization organization = findOrganization(organizationId);
    Institution institution =
        institutionRepository
            .findInstitutionByOrganizationAndId(organization, institutionId)
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));

    if (updateInstitutionDetails.name() != null) {
      institution.setName(updateInstitutionDetails.name());
    }

    return InstitutionResponse.from(institution);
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
