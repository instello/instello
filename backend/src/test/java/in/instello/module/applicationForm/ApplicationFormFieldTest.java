package in.instello.module.applicationForm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.address.Address;
import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.academicPattern.entity.AcademicPattern;
import in.instello.module.academicPattern.entity.AcademicSystemType;
import in.instello.module.applicationForm.dto.ApplicationFormFieldListResponse.StatusFilter;
import in.instello.module.applicationForm.dto.ApplicationFormFieldOrderResponse;
import in.instello.module.applicationForm.dto.ApplicationFormFieldResponse;
import in.instello.module.applicationForm.dto.CreateApplicationFormFieldRequest;
import in.instello.module.applicationForm.dto.CreateFieldGroupRequest;
import in.instello.module.applicationForm.dto.ReorderApplicationFormFieldsRequest;
import in.instello.module.applicationForm.dto.UpdateApplicationFormFieldRequest;
import in.instello.module.applicationForm.entity.ApplicationForm;
import in.instello.module.applicationForm.entity.ApplicationForm.FieldType;
import in.instello.module.applicationForm.entity.ApplicationForm.Status;
import in.instello.module.applicationForm.service.ApplicationFormService;
import in.instello.module.applicationForm.service.FieldGroupService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.organization.entity.Organization;
import in.instello.support.PostgresJpaTest;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@PostgresJpaTest
@Import({ApplicationFormService.class, FieldGroupService.class})
class ApplicationFormFieldTest {
  private static final String COLLEGE = "ksdc";
  private static final String STUDENT_GROUP = "student-details";
  private static final String FAMILY_GROUP = "family-information";

  @Autowired private EntityManager entityManager;
  @Autowired private ApplicationFormService fields;
  @Autowired private FieldGroupService groups;

  @BeforeEach
  void createInstitutionAndGroups() {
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
            .email("test@example.test")
            .phone("9000000000")
            .address(address)
            .build();
    entityManager.persist(organization);
    AcademicPattern pattern =
        AcademicPattern.builder()
            .organization(organization)
            .name("Annual")
            .durationInYears(1)
            .systemType(AcademicSystemType.ANNUAL)
            .build();
    entityManager.persist(pattern);
    entityManager.persist(
        Institution.builder()
            .organization(organization)
            .academicPattern(pattern)
            .name("KSDC")
            .slug(COLLEGE)
            .code("KSDC-001")
            .address(address)
            .build());
    groups.create(new CreateFieldGroupRequest("Student details", 1, null), COLLEGE);
    groups.create(new CreateFieldGroupRequest("Family information", 2, null), COLLEGE);
  }

  @Test
  void listsOnlyTheSelectedGroupInDisplayOrderByKeyOrId() {
    var second = create(STUDENT_GROUP, "Middle name", 2);
    var first = create(STUDENT_GROUP, "Preferred name", 1);
    create(FAMILY_GROUP, "Parent name", 1);
    entityManager.clear();

    assertThat(list(STUDENT_GROUP, StatusFilter.ACTIVE)).containsExactly(first, second);
    assertThat(list(first.groupId(), StatusFilter.ACTIVE)).containsExactly(first, second);
    assertThatThrownBy(() -> list("unknown-group", StatusFilter.ACTIVE))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void storesOrderedChoicesAndRejectsOptionsIncompatibleWithTheType() {
    var single =
        fields.create(
            COLLEGE,
            STUDENT_GROUP,
            new CreateApplicationFormFieldRequest(
                "Preferred language",
                FieldType.SINGLE_SELECT,
                true,
                1,
                List.of(" English ", "Hindi")));
    var multiple =
        fields.create(
            COLLEGE,
            STUDENT_GROUP,
            new CreateApplicationFormFieldRequest(
                "Areas of interest", FieldType.MULTI_SELECT, false, 2, List.of("Music", "Coding")));
    entityManager.clear();

    var saved = list(STUDENT_GROUP, StatusFilter.ACTIVE);
    assertThat(saved).containsExactly(single, multiple);
    assertThat(saved.getFirst().options()).containsExactly("English", "Hindi");
    assertThat(saved.getLast().options()).containsExactly("Music", "Coding");
    assertInvalidOptions(FieldType.SINGLE_SELECT, List.of());
    assertInvalidOptions(FieldType.MULTI_SELECT, List.of("Music", " Music "));
    assertInvalidOptions(FieldType.ALPHABETS, List.of("Music"));
  }

  @Test
  void rejectsDuplicatePositionsWithinTheGroup() {
    create(STUDENT_GROUP, "Preferred name", 1);

    assertThatThrownBy(() -> create(STUDENT_GROUP, "Middle name", 1))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("display order");
    assertThat(create(FAMILY_GROUP, "Parent name", 1).displayOrder()).isEqualTo(1);
  }

  @Test
  void updatesNameRequiredAndKeyWithinTheSelectedGroup() {
    var created = create(STUDENT_GROUP, "Preferred name", 1);
    create(STUDENT_GROUP, "Middle name", 2);
    var update = new UpdateApplicationFormFieldRequest("Given name", true, null);

    assertThatThrownBy(() -> fields.update(COLLEGE, FAMILY_GROUP, created.id(), update))
        .isInstanceOf(ResourceNotFoundException.class);
    assertThatThrownBy(
            () ->
                fields.update(
                    COLLEGE,
                    STUDENT_GROUP,
                    created.id(),
                    new UpdateApplicationFormFieldRequest("Middle/name", null, null)))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("key");

    var changed = fields.update(COLLEGE, STUDENT_GROUP, created.key(), update);
    assertThat(changed.id()).isEqualTo(created.id());
    assertThat(changed.key()).isEqualTo("given-name");
    assertThat(changed.name()).isEqualTo("Given name");
    assertThat(changed.required()).isTrue();
    assertThatThrownBy(() -> fields.update(COLLEGE, STUDENT_GROUP, created.key(), update))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void updatesOptionsInOrderAndPreservesThemWhenOmitted() {
    var created =
        fields.create(
            COLLEGE,
            STUDENT_GROUP,
            new CreateApplicationFormFieldRequest(
                "Areas of interest", FieldType.MULTI_SELECT, false, 1, List.of("Music", "Coding")));
    var update = new UpdateApplicationFormFieldRequest(null, null, List.of(" Coding ", "Sports"));
    assertThat(update.isUpdateProvided()).isTrue();
    assertThat(fields.update(COLLEGE, STUDENT_GROUP, created.id(), update).options())
        .containsExactly("Coding", "Sports");

    var reordered = new UpdateApplicationFormFieldRequest(null, null, List.of("Sports", "Coding"));
    assertThat(fields.update(COLLEGE, STUDENT_GROUP, created.id(), reordered).options())
        .containsExactly("Sports", "Coding");

    entityManager.clear();
    var required = new UpdateApplicationFormFieldRequest(null, true, null);
    assertThat(fields.update(COLLEGE, STUDENT_GROUP, created.id(), required).options())
        .containsExactly("Sports", "Coding");
    var duplicate = new UpdateApplicationFormFieldRequest(null, null, List.of("Music", " Music "));
    assertThatThrownBy(() -> fields.update(COLLEGE, STUDENT_GROUP, created.id(), duplicate))
        .isInstanceOf(BadRequestException.class);
  }

  @Test
  void rejectsEmptyOptionsForSelectFieldsAndChoicesForNonSelectFields() {
    var select =
        fields.create(
            COLLEGE,
            STUDENT_GROUP,
            new CreateApplicationFormFieldRequest(
                "Preferred language", FieldType.SINGLE_SELECT, false, 1, List.of("English")));
    var nonSelect = create(STUDENT_GROUP, "Preferred name", 2);
    var empty = new UpdateApplicationFormFieldRequest(null, null, List.of());
    var choices = new UpdateApplicationFormFieldRequest(null, null, List.of("English"));

    assertThatThrownBy(() -> fields.update(COLLEGE, STUDENT_GROUP, select.id(), empty))
        .isInstanceOf(BadRequestException.class);
    assertThatThrownBy(() -> fields.update(COLLEGE, STUDENT_GROUP, nonSelect.id(), choices))
        .isInstanceOf(BadRequestException.class);
  }

  @Test
  void reordersByIdOrKeyAndSkipsTombstonedPositions() {
    var first = create(STUDENT_GROUP, "Preferred name", 1);
    var retired = create(STUDENT_GROUP, "Middle name", 2);
    var last = create(STUDENT_GROUP, "Last name", 3);
    fields.delete(COLLEGE, STUDENT_GROUP, retired.id());

    assertThatThrownBy(
            () ->
                fields.reorder(
                    COLLEGE,
                    STUDENT_GROUP,
                    new ReorderApplicationFormFieldsRequest(List.of(first.id()))))
        .isInstanceOf(BadRequestException.class);
    assertThatThrownBy(
            () ->
                fields.reorder(
                    COLLEGE,
                    STUDENT_GROUP,
                    new ReorderApplicationFormFieldsRequest(List.of(first.id(), first.key()))))
        .isInstanceOf(BadRequestException.class);
    assertThat(
            fields.reorder(
                COLLEGE,
                STUDENT_GROUP,
                new ReorderApplicationFormFieldsRequest(List.of(last.key(), first.id()))))
        .containsExactly(
            new ApplicationFormFieldOrderResponse(last.id(), last.key(), last.name(), 1),
            new ApplicationFormFieldOrderResponse(first.id(), first.key(), first.name(), 3));

    entityManager.clear();
    assertThat(list(STUDENT_GROUP, StatusFilter.ACTIVE))
        .extracting(ApplicationFormFieldResponse::id)
        .containsExactly(last.id(), first.id());
    assertThat(entityManager.find(ApplicationForm.class, retired.id()).getDisplayOrder())
        .isEqualTo(2);
  }

  @Test
  void deletesOnlyFromTheSelectedGroupAndPreservesTheTombstone() {
    var created = create(STUDENT_GROUP, "Preferred name", 1);
    assertThatThrownBy(() -> fields.delete(COLLEGE, FAMILY_GROUP, created.id()))
        .isInstanceOf(ResourceNotFoundException.class);
    fields.delete(COLLEGE, STUDENT_GROUP, created.key());
    fields.delete(COLLEGE, STUDENT_GROUP, created.id());
    entityManager.clear();

    assertThat(list(STUDENT_GROUP, StatusFilter.ACTIVE)).isEmpty();
    assertThat(list(STUDENT_GROUP, StatusFilter.TOMBSTONE))
        .singleElement()
        .extracting(ApplicationFormFieldResponse::status)
        .isEqualTo(Status.TOMBSTONE);
    assertThat(list(STUDENT_GROUP, StatusFilter.ALL))
        .extracting(ApplicationFormFieldResponse::id)
        .containsExactly(created.id());
    assertThat(entityManager.find(ApplicationForm.class, created.id()).getTombstonedAt())
        .isNotNull();
    assertThatThrownBy(() -> create(STUDENT_GROUP, "Middle name", 1))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("display order");
  }

  private ApplicationFormFieldResponse create(String group, String name, int displayOrder) {
    return fields.create(
        COLLEGE,
        group,
        new CreateApplicationFormFieldRequest(
            name, FieldType.ALPHABETS, false, displayOrder, null));
  }

  private List<ApplicationFormFieldResponse> list(String group, StatusFilter status) {
    return fields.list(COLLEGE, group, status).groups().stream()
        .flatMap(result -> result.fields().stream())
        .toList();
  }

  private void assertInvalidOptions(FieldType type, List<String> options) {
    assertThatThrownBy(
            () ->
                fields.create(
                    COLLEGE,
                    STUDENT_GROUP,
                    new CreateApplicationFormFieldRequest(
                        "Invalid field", type, false, 3, options)))
        .isInstanceOf(BadRequestException.class);
  }
}
