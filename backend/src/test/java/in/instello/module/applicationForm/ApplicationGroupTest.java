package in.instello.module.applicationForm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.applicationForm.dto.CreateFieldGroupRequest;
import in.instello.module.applicationForm.dto.FieldGroupListResponse.StatusFilter;
import in.instello.module.applicationForm.dto.FieldGroupResponse;
import in.instello.module.applicationForm.dto.UpdateFieldGroupDisplayOrderRequest;
import in.instello.module.applicationForm.dto.UpdateFieldGroupNameRequest;
import in.instello.module.applicationForm.dto.UpdateFieldGroupResponse;
import in.instello.module.applicationForm.entity.ApplicationForm;
import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.applicationForm.entity.FieldGroup.Status;
import in.instello.module.applicationForm.service.FieldGroupService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import tools.jackson.databind.json.JsonMapper;

@PostgresJpaTest
@Import(FieldGroupService.class)
class ApplicationGroupTest {
  private static final String COLLEGE = "ksdc";
  private static final String OTHER_COLLEGE = "ksc";
  private static final Sort DISPLAY_ORDER = Sort.by("displayOrder", "id");
  private static final JsonMapper JSON = JsonMapper.builder().build();

  @Autowired private EntityManager entityManager;
  @Autowired private FieldGroupService groups;

  @BeforeEach
  void setUpInstitutions() {
    Organization organization =
        Organization.builder()
            .name("Test organization")
            .email("test@example.test")
            .phone("9000000000")
            .address(address())
            .build();
    entityManager.persist(organization);
    createInstitution(organization, COLLEGE, "KSDC-001");
    createInstitution(organization, OTHER_COLLEGE, "KSC-001");
    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void createsActiveGroupsAndChecksNameAndOrderWithinEachInstitution() {
    FieldGroupResponse created =
        groups.create(
            new CreateFieldGroupRequest("  Student details  ", 1, "  Basic student data  "),
            COLLEGE);

    assertThat(created.name()).isEqualTo("Student details");
    assertThat(created.key()).isEqualTo("student-details");
    assertThat(created.description()).isEqualTo("Basic student data");
    assertThat(groups.get(COLLEGE, created.id()).id()).isEqualTo(created.id());
    assertThat(groups.get(COLLEGE, created.key()).id()).isEqualTo(created.id());
    assertThat(groups.get(COLLEGE, created.key()).tombstonedByName()).isNull();
    assertThat(created.status()).isEqualTo(Status.ACTIVE);
    assertThat(created.displayOrder()).isEqualTo(1);
    assertThat(created.createdAt()).isNotNull();
    assertThat(
            groups
                .create(new CreateFieldGroupRequest("Student details", 1, null), OTHER_COLLEGE)
                .id())
        .isNotEqualTo(created.id());

    assertThatThrownBy(() -> create("student DETAILS", 2))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("name");
    assertThatThrownBy(() -> create("Family information", 1))
        .isInstanceOf(ConflictException.class)
        .hasMessageMatching("(?i).*display order.*");
    assertThatThrownBy(() -> create("Student-details", 2))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("key");
  }

  @Test
  void createsReplacementWithNewIdAndKeyWhileKeepingTheTombstonedRecord() {
    FieldGroupResponse created = create("Student details", 1);
    groups.delete(COLLEGE, created.key());

    FieldGroupResponse replacement = create("student DETAILS", 2);
    assertThat(replacement.id()).isNotEqualTo(created.id());
    assertThat(replacement.key()).isEqualTo("student-details-2");
    assertThat(replacement.displayOrder()).isEqualTo(2);
    assertThat(replacement.status()).isEqualTo(Status.ACTIVE);
    assertThat(replacement.tombstonedAt()).isNull();
    assertThat(replacement.tombstonedBy()).isNull();

    FieldGroup previous = entityManager.find(FieldGroup.class, created.id());
    assertThat(previous.getStatus()).isEqualTo(Status.TOMBSTONE);
    assertThat(previous.getTombstonedAt()).isNotNull();
    assertThatThrownBy(() -> groups.get(COLLEGE, created.key()))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(() -> create("Other group", 1))
        .isInstanceOf(ConflictException.class)
        .hasMessageMatching("(?i).*display order.*");
  }

  @Test
  void listsByDisplayOrderWithPaginationAndOptionalStatus() {
    FieldGroupResponse second = create("Family information", 2);
    FieldGroupResponse first = create("Student details", 1);
    FieldGroupResponse retired = create("Older group", 3);
    groups.delete(COLLEGE, retired.id());
    groups.create(new CreateFieldGroupRequest("Other institution group", 1, null), OTHER_COLLEGE);

    var page = groups.list(COLLEGE, StatusFilter.ACTIVE, PageRequest.of(0, 1, DISPLAY_ORDER));
    assertThat(page.items()).extracting(FieldGroupResponse::id).containsExactly(first.id());
    assertThat(page.total()).isEqualTo(2);
    assertThat(
            groups.list(COLLEGE, StatusFilter.ACTIVE, PageRequest.of(1, 1, DISPLAY_ORDER)).items())
        .extracting(FieldGroupResponse::id)
        .containsExactly(second.id());
    assertThat(
            groups
                .list(COLLEGE, StatusFilter.TOMBSTONE, PageRequest.of(0, 10, DISPLAY_ORDER))
                .items())
        .extracting(FieldGroupResponse::id)
        .containsExactly(retired.id());
    assertThat(groups.list(COLLEGE, StatusFilter.ALL, PageRequest.of(0, 10, DISPLAY_ORDER)).items())
        .extracting(FieldGroupResponse::id)
        .containsExactly(first.id(), second.id(), retired.id());
  }

  @Test
  void updatesNameDescriptionAndExplicitOrderAndRegeneratesTheKey() {
    FieldGroupResponse created = create("Student details", 1);

    FieldGroupResponse renamed =
        groups.updateName(
            new UpdateFieldGroupNameRequest("  Student information  ", "  Student profile  "),
            COLLEGE,
            created.key());
    assertThat(renamed.name()).isEqualTo("Student information");
    assertThat(renamed.description()).isEqualTo("Student profile");
    assertThat(renamed.key()).isEqualTo("student-information");
    assertThatThrownBy(() -> groups.get(COLLEGE, created.key()))
        .isInstanceOf(ResourceNotFoundException.class);
    assertJson(
        groups.updateDisplayOrder(
            new UpdateFieldGroupDisplayOrderRequest(4), COLLEGE, renamed.key()),
        "{\"id\":\"%s\",\"name\":\"Student information\",\"displayOrder\":4}"
            .formatted(created.id()));

    entityManager.clear();
    FieldGroup saved = entityManager.find(FieldGroup.class, created.id());
    assertThat(saved.getName()).isEqualTo("Student information");
    assertThat(saved.getDescription()).isEqualTo("Student profile");
    assertThat(saved.getKey()).isEqualTo(renamed.key());
    assertThat(saved.getDisplayOrder()).isEqualTo(4);
    assertThat(saved.getStatus()).isEqualTo(Status.ACTIVE);

    groups.updateName(
        new UpdateFieldGroupNameRequest("Student information", null), COLLEGE, renamed.key());
    assertThat(groups.get(COLLEGE, renamed.key()).description()).isEqualTo("Student profile");
    groups.updateName(new UpdateFieldGroupNameRequest(null, " "), COLLEGE, renamed.key());
    assertThat(groups.get(COLLEGE, renamed.key()).description()).isNull();
  }

  @Test
  void rejectsConflictingAndCrossInstitutionUpdates() {
    FieldGroupResponse existing = create("Student details", 1);
    FieldGroupResponse other = create("Family information", 2);

    assertThatThrownBy(
            () ->
                groups.updateName(
                    new UpdateFieldGroupNameRequest("student details", null), COLLEGE, other.id()))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("name");
    assertThatThrownBy(
            () ->
                groups.updateName(
                    new UpdateFieldGroupNameRequest("Student-details", null), COLLEGE, other.id()))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("key");
    assertThatThrownBy(
            () ->
                groups.updateDisplayOrder(
                    new UpdateFieldGroupDisplayOrderRequest(1), COLLEGE, other.id()))
        .isInstanceOf(ConflictException.class)
        .hasMessageMatching("(?i).*display order.*");
    assertThatThrownBy(
            () ->
                groups.updateName(
                    new UpdateFieldGroupNameRequest("New name", null),
                    OTHER_COLLEGE,
                    existing.key()))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void deleteRequiresTombstonedFieldsAndPreservesThem() {
    FieldGroupResponse group = create("Student details", 1);
    FieldGroup saved = entityManager.find(FieldGroup.class, group.id());
    ApplicationForm field =
        ApplicationForm.builder()
            .institution(saved.getInstitution())
            .fieldGroup(saved)
            .key("preferred-name")
            .name("Preferred name")
            .displayOrder(1)
            .fieldType(ApplicationForm.FieldType.ALPHABETS)
            .build();
    entityManager.persist(field);
    entityManager.flush();

    assertThatThrownBy(() -> groups.delete(COLLEGE, group.key()))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("linked fields");
    assertThat(saved.getStatus()).isEqualTo(Status.ACTIVE);

    field.setStatus(ApplicationForm.Status.TOMBSTONE);
    entityManager.flush();
    groups.delete(COLLEGE, group.key());
    var deletedAt = saved.getTombstonedAt();
    assertThat(deletedAt).isNotNull();
    assertThat(saved.getStatus()).isEqualTo(Status.TOMBSTONE);
    assertThatThrownBy(() -> groups.get(COLLEGE, group.key()))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThat(
            groups
                .list(COLLEGE, StatusFilter.TOMBSTONE, PageRequest.of(0, 10, DISPLAY_ORDER))
                .items())
        .singleElement()
        .extracting(FieldGroupResponse::tombstonedByName)
        .isNull();
    groups.delete(COLLEGE, group.id());
    assertThat(saved.getTombstonedAt()).isEqualTo(deletedAt);

    entityManager.clear();
    ApplicationForm linkedField = entityManager.find(ApplicationForm.class, field.getId());
    assertThat(linkedField.getFieldGroup().getId()).isEqualTo(group.id());
    assertThat(linkedField.getStatus()).isEqualTo(ApplicationForm.Status.TOMBSTONE);
    assertThat(linkedField.getFieldGroup().getStatus()).isEqualTo(Status.TOMBSTONE);
    assertThatThrownBy(
            () ->
                groups.updateName(
                    new UpdateFieldGroupNameRequest("New name", null), COLLEGE, group.id()))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("tombstoned");
  }

  private FieldGroupResponse create(String name, int displayOrder) {
    return groups.create(new CreateFieldGroupRequest(name, displayOrder, null), COLLEGE);
  }

  private static void assertJson(UpdateFieldGroupResponse response, String expected) {
    assertThat(JSON.readTree(JSON.writeValueAsString(response))).isEqualTo(JSON.readTree(expected));
  }

  private void createInstitution(Organization organization, String slug, String code) {
    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(organization)
            .name(slug)
            .durationInYears(1)
            .systemType(AcademicSystemType.ANNUAL)
            .build();
    entityManager.persist(pattern);
    entityManager.persist(
        Institution.builder()
            .organization(organization)
            .academicPattern(pattern)
            .name(slug)
            .slug(slug)
            .code(code)
            .address(address())
            .build());
  }

  private static Address address() {
    return Address.builder()
        .lineOne("1 Main Road")
        .city("Pune")
        .state("MH")
        .postalCode("411001")
        .build();
  }
}
