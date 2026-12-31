package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.ConflictException;
import in.instello.module.academicPattern.service.AcademicStageService;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.admission.service.AdmissionCasteCategoryService;
import in.instello.module.admission.service.AdmissionCategoryService;
import in.instello.module.admission.service.AdmissionEntryTypeService;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.CreatePlan;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdatePlanNameAndDescription;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlan.Status;
import in.instello.module.fee.repository.FeePlanComponentRepository;
import in.instello.module.fee.repository.FeePlanRepository;
import in.instello.module.fee.repository.FeePlanRevisionRepository;
import in.instello.module.fee.service.FeeCategoryService;
import in.instello.module.fee.service.FeePlanService;
import in.instello.module.fee.service.FeeTypeService;
import in.instello.module.institution.InstitutionService;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.ProgramService;
import in.instello.module.user.entity.User;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class FeePlanServiceTest {

  private static final String ACTOR_EMAIL = "staff@example.edu";

  @Mock private InstitutionService institutionService;
  @Mock private ProgramService programService;
  @Mock private AcademicYearService academicYearService;
  @Mock private AcademicStageService academicStageService;
  @Mock private AdmissionEntryTypeService admissionEntryTypeService;
  @Mock private AdmissionCategoryService admissionCategoryService;
  @Mock private AdmissionCasteCategoryService admissionCasteCategoryService;
  @Mock private FeeCategoryService feeCategoryService;
  @Mock private FeeTypeService feeTypeService;
  @Mock private FeePlanRepository feePlanRepository;
  @Mock private FeePlanComponentRepository feePlanComponentRepository;
  @Mock private FeePlanRevisionRepository feePlanRevisionRepository;

  private FeePlanService service;
  private Institution institution;
  private User actor;
  private FeeCategory category;

  @BeforeEach
  void setUp() {
    service =
        new FeePlanService(
            institutionService,
            programService,
            academicYearService,
            academicStageService,
            admissionEntryTypeService,
            admissionCategoryService,
            admissionCasteCategoryService,
            feeCategoryService,
            feeTypeService,
            feePlanRepository,
            feePlanComponentRepository,
            feePlanRevisionRepository);
    institution = Institution.builder().id("institution-id").name("KSDC").slug("ksdc").build();
    actor = User.builder().id("staff-id").email(ACTOR_EMAIL).build();
    category =
        FeeCategory.builder()
            .id("category-id")
            .institution(institution)
            .createdBy(actor)
            .name("College Fee")
            .key("college-fee")
            .type(Type.ACADEMICS)
            .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
            .build();
    when(institutionService.findOrThrow("ksdc")).thenReturn(institution);
  }

  @Test
  void createBuildsDraftPlanAndRepresentsUnrestrictedScopeAsAll() {
    givenCategoryAndActor();
    when(feePlanRepository.existsByInstitutionAndKey(institution, "cse-fee-plan"))
        .thenReturn(false);
    when(feePlanRepository.existsByScope(institution, category, null, null, null, null, null, null))
        .thenReturn(false);
    when(feePlanRepository.saveAndFlush(any(FeePlan.class)))
        .thenAnswer(
            invocation -> {
              FeePlan saved = invocation.getArgument(0);
              saved.setId("plan-id");
              saved.setKey("cse-fee-plan");
              return saved;
            });

    var response =
        service.create(
            "ksdc",
            new CreatePlan(
                "CSE Fee Plan",
                "Annual CSE fees",
                "college-fee",
                null,
                null,
                null,
                null,
                null,
                null),
            ACTOR_EMAIL);

    assertThat(response.plan().id()).isEqualTo("plan-id");
    assertThat(response.plan().status()).isEqualTo(Status.DRAFT);
    assertThat(response.plan().feeCategory().key()).isEqualTo("college-fee");
    assertThat(response.plan().program()).isEqualTo("ALL");
    assertThat(response.plan().academicYear()).isEqualTo("ALL");
    assertThat(response.plan().entryType()).isEqualTo("ALL");
    assertThat(response.components()).isEmpty();
  }

  @Test
  void createRejectsDuplicatePlanNameKey() {
    givenCategoryAndActor();
    when(feePlanRepository.existsByInstitutionAndKey(institution, "cse-fee-plan")).thenReturn(true);

    assertThatThrownBy(
            () ->
                service.create(
                    "ksdc",
                    new CreatePlan(
                        "CSE Fee Plan", null, "college-fee", null, null, null, null, null, null),
                    ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("name already exists");
  }

  @Test
  void updateNameAndDescriptionChangesDraftPlan() {
    FeePlan plan = plan(Status.DRAFT);
    givenPlan("plan-id", plan);
    when(feePlanRepository.existsByInstitutionAndKeyAndIdNot(
            institution, "cse-fee-plan-revised", "plan-id"))
        .thenReturn(false);
    when(feePlanRepository.saveAndFlush(plan)).thenReturn(plan);

    var response =
        service.updateNameAndDescription(
            "ksdc",
            "plan-id",
            new UpdatePlanNameAndDescription("CSE Fee Plan Revised", "Updated description"));

    assertThat(response.plan().name()).isEqualTo("CSE Fee Plan Revised");
    assertThat(response.plan().description()).isEqualTo("Updated description");
    verify(feePlanRepository).saveAndFlush(plan);
  }

  @Test
  void updateNameAndDescriptionRejectsPublishedPlan() {
    FeePlan plan = plan(Status.PUBLISHED);
    givenPlan("plan-id", plan);

    assertThatThrownBy(
            () ->
                service.updateNameAndDescription(
                    "ksdc", "plan-id", new UpdatePlanNameAndDescription("New Name", null)))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Only draft fee plans");
  }

  @Test
  void listNormalizesSearchAndKeepsRequestedPagination() {
    when(feePlanRepository.search(
            eq(institution),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            eq("%cse%"),
            eq(PageRequest.of(1, 10))))
        .thenReturn(Page.empty(PageRequest.of(1, 10)));

    var response =
        service.list("ksdc", "  CSE  ", null, null, null, null, null, null, null, null, 1, 10);

    assertThat(response.items()).isEmpty();
    assertThat(response.page()).isEqualTo(1);
    assertThat(response.size()).isEqualTo(10);
    assertThat(response.totalElements()).isZero();
    verify(feePlanRepository)
        .search(
            eq(institution),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            isNull(),
            eq("%cse%"),
            eq(PageRequest.of(1, 10)));
  }

  @Test
  void publishArchiveAndUnarchiveApplyExpectedStatusesAndActors() {
    FeePlan plan = plan(Status.DRAFT);
    givenPlan("plan-id", plan);
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
    when(feePlanRepository.saveAndFlush(plan)).thenReturn(plan);

    var published = service.publish("ksdc", "plan-id", ACTOR_EMAIL);
    assertThat(published.status()).isEqualTo(Status.PUBLISHED);
    assertThat(published.publishedBy()).isEqualTo("staff-id");
    assertThat(published.publishedAt()).isNotNull();

    var archived = service.archive("ksdc", "plan-id", ACTOR_EMAIL);
    assertThat(archived.status()).isEqualTo(Status.ARCHIVED);
    assertThat(archived.archivedBy()).isEqualTo("staff-id");
    assertThat(archived.archivedAt()).isNotNull();

    var unarchived = service.unarchive("ksdc", "plan-id");
    assertThat(unarchived.status()).isEqualTo(Status.DRAFT);
    assertThat(plan.getArchivedAt()).isNull();
    assertThat(plan.getArchivedBy()).isNull();
  }

  private void givenCategoryAndActor() {
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
    when(feeCategoryService.findActiveOrThrow(institution, "college-fee")).thenReturn(category);
  }

  private void givenPlan(String identifier, FeePlan plan) {
    when(feePlanRepository.findByInstitutionAndIdentifier(institution, identifier))
        .thenReturn(List.of(plan));
  }

  private FeePlan plan(Status status) {
    return FeePlan.builder()
        .id("plan-id")
        .institution(institution)
        .createdBy(actor)
        .name("CSE Fee Plan")
        .key("cse-fee-plan")
        .description("CSE fees")
        .feeCategory(category)
        .feeCategoryNameSnapshot(category.getName())
        .status(status)
        .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
        .build();
  }
}
