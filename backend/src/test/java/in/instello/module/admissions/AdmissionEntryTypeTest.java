package in.instello.module.admissions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.admissions.dto.entryType.AdmissionEntryTypeResponse;
import in.instello.module.admissions.dto.entryType.CreateAdmissionEntryTypeRequest;
import in.instello.module.admissions.dto.entryType.UpdateAdmissionEntryTypeRequest;
import in.instello.module.admissions.entity.AdmissionEntryType;
import in.instello.module.admissions.entity.AdmissionEntryType.Status;
import in.instello.module.admissions.service.AdmissionEntryTypeService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@PostgresJpaTest
@Import(AdmissionEntryTypeService.class)
class AdmissionEntryTypeTest {
  private static final String COLLEGE = "ksc";
  private static final String OTHER_COLLEGE = "other-college";

  @Autowired private AdmissionEntryTypeService service;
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
  void createsActiveEntryTypesUsingStageAliasOrId() {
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
                    COLLEGE, lateral.id(), new UpdateAdmissionEntryTypeRequest("regular", null)))
        .isInstanceOf(ConflictException.class);
    assertThat(
            service
                .update(COLLEGE, regular.id(), new UpdateAdmissionEntryTypeRequest("REGULAR", null))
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
    var foreignStage = new UpdateAdmissionEntryTypeRequest(null, other.academicStageId());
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

    var changes = new UpdateAdmissionEntryTypeRequest("Change of college", "s2");
    var updated = service.update(COLLEGE, transfer.id(), changes);
    assertThat(updated.id()).isEqualTo(transfer.id());
    assertThat(updated.academicStageId()).isNotEqualTo(transfer.academicStageId());

    service.delete(COLLEGE, lateral.id());
    entityManager.flush();
    entityManager.clear();
    assertThat(service.list(COLLEGE))
        .extracting(AdmissionEntryTypeResponse::id)
        .containsExactly(updated.id(), regular.id());
    assertThat(
            entityManager.find(AdmissionEntryType.class, updated.id()).getAcademicStage().getId())
        .isEqualTo(updated.academicStageId());
    assertThat(entityManager.find(AdmissionEntryType.class, lateral.id()).getStatus())
        .isEqualTo(Status.TOMBSTONED);
    assertThatThrownBy(() -> service.update(COLLEGE, lateral.id(), changes))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(() -> create(COLLEGE, "Lateral entry", "s1"))
        .isInstanceOf(ConflictException.class);
  }

  private AdmissionEntryTypeResponse create(String college, String name, String stage) {
    return service.create(college, new CreateAdmissionEntryTypeRequest(name, stage));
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
