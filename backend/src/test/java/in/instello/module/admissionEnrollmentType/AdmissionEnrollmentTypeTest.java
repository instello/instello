package in.instello.module.admissionEnrollmentType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.admissionEnrollmentType.AdmissionEnrollmentType.Status;
import in.instello.module.admissionEnrollmentType.dto.AdmissionEnrollmentTypeResponse;
import in.instello.module.admissionEnrollmentType.dto.CreateAdmissionEnrollmentTypeRequest;
import in.instello.module.admissionEnrollmentType.dto.UpdateAdmissionEnrollmentTypeRequest;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@PostgresJpaTest
@Import(AdmissionEnrollmentTypeService.class)
class AdmissionEnrollmentTypeTest {
  private static final String COLLEGE = "ksc";
  private static final String OTHER_COLLEGE = "other-college";

  @Autowired private AdmissionEnrollmentTypeService service;
  @Autowired private EntityManager entityManager;

  @BeforeEach
  void createInstitutions() {
    Address address =
        Address.builder()
            .lineOne("1 Main Road")
            .city("Pune")
            .state("MH")
            .postalCode("411001")
            .build();
    Organization organization =
        Organization.builder()
            .name("Test organization")
            .email("organization@example.test")
            .phone("9000000000")
            .address(address)
            .build();
    entityManager.persist(organization);
    createInstitution(organization, COLLEGE, 2);
    createInstitution(organization, OTHER_COLLEGE, 1);
    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void createsActiveEnrollmentTypesUsingStageAliasOrId() {
    var regular = create(COLLEGE, "  Regular  ", "s1");
    var lateral = create(COLLEGE, "Lateral entry", regular.academicStageId());

    assertThat(regular.name()).isEqualTo("Regular");
    assertThat(regular.status()).isEqualTo(Status.ACTIVE);
    assertThat(regular.createdAt()).isNotNull();
    assertThat(regular.updatedAt()).isNotNull();
    assertThat(lateral.academicStageId()).isEqualTo(regular.academicStageId());
    assertThat(lateral.institutionId()).isEqualTo(regular.institutionId());
    assertThat(lateral.id()).isNotEqualTo(regular.id());
  }

  @Test
  void checksNamesCaseInsensitivelyWithinAnInstitution() {
    var regular = create(COLLEGE, "Regular", "s1");
    var lateral = create(COLLEGE, "Lateral entry", "s1");
    var other = create(OTHER_COLLEGE, "Regular", "s1");

    assertThat(other.institutionId()).isNotEqualTo(regular.institutionId());
    assertThatThrownBy(() -> create(COLLEGE, "  REGULAR  ", "s1"))
        .isInstanceOf(ConflictException.class);
    assertThatThrownBy(
            () ->
                service.update(
                    COLLEGE,
                    lateral.id(),
                    new UpdateAdmissionEnrollmentTypeRequest("regular", null)))
        .isInstanceOf(ConflictException.class);
    assertThat(
            service
                .update(
                    COLLEGE,
                    regular.id(),
                    new UpdateAdmissionEnrollmentTypeRequest("REGULAR", null))
                .name())
        .isEqualTo("REGULAR");
  }

  @Test
  void rejectsMissingInstitutionsAndStagesFromAnotherPattern() {
    var other = create(OTHER_COLLEGE, "Regular", "s1");
    var regular = create(COLLEGE, "Regular", "s1");

    assertThatThrownBy(() -> create("missing-college", "Regular", "s1"))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(() -> create(COLLEGE, "Lateral entry", other.academicStageId()))
        .isInstanceOf(ResourceNotFoundException.class);
    var foreignStage = new UpdateAdmissionEnrollmentTypeRequest(null, other.academicStageId());
    assertThatThrownBy(() -> service.update(COLLEGE, regular.id(), foreignStage))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(() -> service.update(OTHER_COLLEGE, regular.id(), foreignStage))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(() -> service.delete(OTHER_COLLEGE, regular.id()))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void updatesNameAndStageAndListsOnlyActiveTypesInNameOrder() {
    var regular = create(COLLEGE, "Regular", "s1");
    var lateral = create(COLLEGE, "Lateral entry", "s1");
    var transfer = create(COLLEGE, "Transfer", "s1");
    create(OTHER_COLLEGE, "Other type", "s1");

    var changes = new UpdateAdmissionEnrollmentTypeRequest("Change of college", "s2");
    var updated = service.update(COLLEGE, transfer.id(), changes);
    assertThat(updated.id()).isEqualTo(transfer.id());
    assertThat(updated.academicStageId()).isNotEqualTo(transfer.academicStageId());

    service.delete(COLLEGE, lateral.id());
    entityManager.flush();
    entityManager.clear();
    assertThat(service.list(COLLEGE))
        .extracting(AdmissionEnrollmentTypeResponse::id)
        .containsExactly(updated.id(), regular.id());
    assertThat(
            entityManager
                .find(AdmissionEnrollmentType.class, updated.id())
                .getAcademicStage()
                .getId())
        .isEqualTo(updated.academicStageId());
    assertThat(entityManager.find(AdmissionEnrollmentType.class, lateral.id()).getStatus())
        .isEqualTo(Status.TOMBSTONED);
    assertThatThrownBy(() -> service.update(COLLEGE, lateral.id(), changes))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(() -> create(COLLEGE, "Lateral entry", "s1"))
        .isInstanceOf(ConflictException.class);
  }

  private AdmissionEnrollmentTypeResponse create(String college, String name, String stage) {
    return service.create(college, new CreateAdmissionEnrollmentTypeRequest(name, stage));
  }

  private void createInstitution(Organization organization, String slug, int semesters) {
    AcademicPattern pattern =
        AcademicPattern.builder()
            .name(slug)
            .organization(organization)
            .durationInYears(1)
            .systemType(AcademicSystemType.SEMESTER)
            .build();
    entityManager.persist(pattern);
    for (int semester = 1; semester <= semesters; semester++) {
      entityManager.persist(
          AcademicStage.builder()
              .academicPattern(pattern)
              .name("Sem " + semester)
              .alias("s" + semester)
              .sequenceNumber(semester)
              .yearNumber(1)
              .build());
    }
    entityManager.persist(
        Institution.builder()
            .name(slug)
            .slug(slug)
            .code(slug)
            .organization(organization)
            .academicPattern(pattern)
            .address(organization.getAddress())
            .build());
  }
}
