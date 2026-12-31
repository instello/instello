package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.BadRequestException;
import in.instello.common.exceptions.ConflictException;
import in.instello.module.academicPattern.service.AcademicStageService;
import in.instello.module.academicYear.AcademicYearService;
import in.instello.module.admission.service.AdmissionCasteCategoryService;
import in.instello.module.admission.service.AdmissionCategoryService;
import in.instello.module.admission.service.AdmissionEntryTypeService;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.AddComponent;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdateComponentAmount;
import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlan.Status;
import in.instello.module.fee.entity.FeePlanComponent;
import in.instello.module.fee.entity.FeePlanRevision;
import in.instello.module.fee.entity.FeeType;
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
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeePlanComponentTest {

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
  private FeePlan plan;
  private FeeType feeType;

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
    plan =
        FeePlan.builder()
            .id("plan-id")
            .institution(institution)
            .createdBy(actor)
            .name("CSE Fee Plan")
            .key("cse-fee-plan")
            .description("CSE fees")
            .feeCategory(category)
            .feeCategoryNameSnapshot(category.getName())
            .status(Status.DRAFT)
            .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
            .build();
    feeType =
        FeeType.builder()
            .id("lab-type-id")
            .institution(institution)
            .createdBy(actor)
            .name("Lab Fee")
            .key("lab-fee")
            .status(FeeType.Status.ACTIVE)
            .createdAt(Instant.parse("2025-01-01T00:00:00Z"))
            .build();
    when(institutionService.findOrThrow("ksdc")).thenReturn(institution);
  }

  @Test
  void addComponentPersistsAnActiveComponentWithAmountAndOrder() {
    givenPlan("plan-id", plan);
    when(feeTypeService.findActiveOrThrow(institution, "lab-fee")).thenReturn(feeType);
    when(feePlanComponentRepository.existsByFeePlanAndFeeTypeAndStatus(
            plan, feeType, FeePlanComponent.Status.ACTIVE))
        .thenReturn(false);
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
    when(feePlanComponentRepository.findFirstByFeePlanAndFeeTypeAndStatusOrderByTombstonedAtDesc(
            plan, feeType, FeePlanComponent.Status.TOMBSTONED))
        .thenReturn(Optional.empty());
    when(feePlanComponentRepository.saveAndFlush(any(FeePlanComponent.class)))
        .thenAnswer(
            invocation -> {
              FeePlanComponent saved = invocation.getArgument(0);
              saved.setId("component-id");
              return saved;
            });

    var response =
        service.addComponent(
            "ksdc",
            "plan-id",
            new AddComponent("lab-fee", new BigDecimal("2500.00"), 2),
            ACTOR_EMAIL);

    assertThat(response.id()).isEqualTo("component-id");
    assertThat(response.feeTypeId()).isEqualTo("lab-type-id");
    assertThat(response.feeTypeName()).isEqualTo("Lab Fee");
    assertThat(response.amount()).isEqualByComparingTo("2500.00");
    assertThat(response.displayOrder()).isEqualTo(2);
    assertThat(response.status()).isEqualTo(FeePlanComponent.Status.ACTIVE);
    assertThat(response.createdBy()).isEqualTo("staff-id");
  }

  @Test
  void addComponentReactivatesTheSameTombstonedRecordAndRefreshesCreatedAt() {
    givenPlan("plan-id", plan);
    when(feeTypeService.findActiveOrThrow(institution, "lab-fee")).thenReturn(feeType);
    when(feePlanComponentRepository.existsByFeePlanAndFeeTypeAndStatus(
            plan, feeType, FeePlanComponent.Status.ACTIVE))
        .thenReturn(false);
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
    Instant oldCreatedAt = Instant.parse("2025-01-01T00:00:00Z");
    FeePlanComponent tombstoned =
        component("component-id", plan, feeType, FeePlanComponent.Status.TOMBSTONED, oldCreatedAt);
    tombstoned.setTombstonedAt(oldCreatedAt);
    tombstoned.setTombstonedBy(actor);
    when(feePlanComponentRepository.findFirstByFeePlanAndFeeTypeAndStatusOrderByTombstonedAtDesc(
            plan, feeType, FeePlanComponent.Status.TOMBSTONED))
        .thenReturn(Optional.of(tombstoned));
    when(feePlanComponentRepository.saveAndFlush(tombstoned)).thenReturn(tombstoned);

    var response =
        service.addComponent(
            "ksdc",
            "plan-id",
            new AddComponent("lab-fee", new BigDecimal("3000.00"), 4),
            ACTOR_EMAIL);

    assertThat(response.id()).isEqualTo("component-id");
    assertThat(response.status()).isEqualTo(FeePlanComponent.Status.ACTIVE);
    assertThat(response.amount()).isEqualByComparingTo("3000.00");
    assertThat(response.displayOrder()).isEqualTo(4);
    assertThat(response.createdAt()).isAfter(oldCreatedAt);
    assertThat(response.tombstonedAt()).isNull();
    assertThat(response.tombstonedBy()).isNull();
    verify(feePlanComponentRepository).saveAndFlush(tombstoned);
  }

  @Test
  void addComponentRejectsDuplicateActiveFeeType() {
    givenPlan("plan-id", plan);
    when(feeTypeService.findActiveOrThrow(institution, "lab-fee")).thenReturn(feeType);
    when(feePlanComponentRepository.existsByFeePlanAndFeeTypeAndStatus(
            plan, feeType, FeePlanComponent.Status.ACTIVE))
        .thenReturn(true);

    assertThatThrownBy(
            () ->
                service.addComponent(
                    "ksdc", "plan-id", new AddComponent("lab-fee", BigDecimal.TEN, 1), ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("already in the plan");
    verify(feePlanComponentRepository, never()).saveAndFlush(any());
  }

  @Test
  void getPlanKeepsAnActivePlanComponentWhenItsCatalogTypeIsTombstoned() {
    plan.setStatus(Status.PUBLISHED);
    FeeType tombstonedType = feeType;
    tombstonedType.setStatus(FeeType.Status.TOMBSTONED);
    FeePlanComponent component =
        component(
            "component-id",
            plan,
            tombstonedType,
            FeePlanComponent.Status.ACTIVE,
            Instant.parse("2025-03-01T00:00:00Z"));
    component.setAmount(new BigDecimal("2500.00"));
    component.setDisplayOrder(1);
    givenPlan("plan-id", plan);
    when(feePlanComponentRepository.findByFeePlanAndStatusOrderByDisplayOrderAscIdAsc(
            plan, FeePlanComponent.Status.ACTIVE))
        .thenReturn(List.of(component));

    var response = service.getPlan("ksdc", "plan-id");

    assertThat(response.plan().feeTypeCount()).isEqualTo(1);
    assertThat(response.components()).hasSize(1);
    assertThat(response.components().getFirst().feeTypeNameSnapshot()).isEqualTo("Lab Fee");
  }

  @Test
  void updateAmountCreatesRevisionEvenWhenPlanIsPublished() {
    plan.setStatus(Status.PUBLISHED);
    FeePlanComponent component =
        component(
            "component-id",
            plan,
            feeType,
            FeePlanComponent.Status.ACTIVE,
            Instant.parse("2025-01-01T00:00:00Z"));
    component.setAmount(new BigDecimal("2500.00"));
    givenPlan("plan-id", plan);
    when(feePlanComponentRepository.findByIdAndFeePlan("component-id", plan))
        .thenReturn(Optional.of(component));
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
    when(feePlanComponentRepository.saveAndFlush(component)).thenReturn(component);
    when(feePlanRevisionRepository.saveAndFlush(any(FeePlanRevision.class)))
        .thenAnswer(
            invocation -> {
              FeePlanRevision revision = invocation.getArgument(0);
              return FeePlanRevision.builder()
                  .id("revision-id")
                  .feePlan(revision.getFeePlan())
                  .feeType(revision.getFeeType())
                  .feeTypeNameSnapshot(revision.getFeeTypeNameSnapshot())
                  .oldValue(revision.getOldValue())
                  .newValue(revision.getNewValue())
                  .updateRemarks(revision.getUpdateRemarks())
                  .updatedBy(revision.getUpdatedBy())
                  .createdAt(Instant.parse("2025-04-01T00:00:00Z"))
                  .build();
            });

    var response =
        service.updateComponentAmount(
            "ksdc",
            "plan-id",
            "component-id",
            new UpdateComponentAmount(new BigDecimal("2750.00"), "Revised laboratory rate"),
            ACTOR_EMAIL);

    assertThat(response.component().amount()).isEqualByComparingTo("2750.00");
    assertThat(response.revision().oldValue()).isEqualByComparingTo("2500.00");
    assertThat(response.revision().newValue()).isEqualByComparingTo("2750.00");
    assertThat(response.revision().updateRemarks()).isEqualTo("Revised laboratory rate");
    assertThat(response.revision().updatedBy()).isEqualTo("staff-id");
    verify(feePlanRevisionRepository).saveAndFlush(any(FeePlanRevision.class));
  }

  @Test
  void updateAmountRejectsUnchangedAmountWithoutCreatingRevision() {
    FeePlanComponent component =
        component(
            "component-id",
            plan,
            feeType,
            FeePlanComponent.Status.ACTIVE,
            Instant.parse("2025-01-01T00:00:00Z"));
    component.setAmount(new BigDecimal("2500.00"));
    givenPlan("plan-id", plan);
    when(feePlanComponentRepository.findByIdAndFeePlan("component-id", plan))
        .thenReturn(Optional.of(component));

    assertThatThrownBy(
            () ->
                service.updateComponentAmount(
                    "ksdc",
                    "plan-id",
                    "component-id",
                    new UpdateComponentAmount(new BigDecimal("2500.00"), "No change"),
                    ACTOR_EMAIL))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("must be changed");
    verify(feePlanRevisionRepository, never()).saveAndFlush(any());
  }

  @Test
  void removeComponentAcceptsFeeTypeKeyAndTombstonesTheMatchingComponent() {
    FeeType catalogType = feeType;
    catalogType.setStatus(FeeType.Status.TOMBSTONED);
    FeePlanComponent component =
        component(
            "component-id",
            plan,
            catalogType,
            FeePlanComponent.Status.ACTIVE,
            Instant.parse("2025-01-01T00:00:00Z"));
    givenPlan("plan-id", plan);
    when(feePlanComponentRepository.findByIdAndFeePlan("LAB-FEE", plan))
        .thenReturn(Optional.empty());
    when(feePlanComponentRepository.findByFeePlanAndFeeType_Key(plan, "lab-fee"))
        .thenReturn(List.of(component));
    when(feeCategoryService.findInstitutionMember(institution, ACTOR_EMAIL)).thenReturn(actor);
    when(feePlanComponentRepository.saveAndFlush(component)).thenReturn(component);

    var response = service.removeComponent("ksdc", "plan-id", "LAB-FEE", ACTOR_EMAIL);

    assertThat(response.message()).isEqualTo("Fee type removed from plan successfully");
    assertThat(component.getStatus()).isEqualTo(FeePlanComponent.Status.TOMBSTONED);
    assertThat(component.getTombstonedAt()).isNotNull();
    assertThat(component.getTombstonedBy()).isSameAs(actor);
  }

  @Test
  void removeComponentRejectsPublishedPlan() {
    plan.setStatus(Status.PUBLISHED);
    givenPlan("plan-id", plan);

    assertThatThrownBy(() -> service.removeComponent("ksdc", "plan-id", "lab-fee", ACTOR_EMAIL))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Only draft fee plans");
  }

  private void givenPlan(String identifier, FeePlan feePlan) {
    when(feePlanRepository.findByInstitutionAndIdentifier(institution, identifier))
        .thenReturn(List.of(feePlan));
  }

  private FeePlanComponent component(
      String id, FeePlan feePlan, FeeType type, FeePlanComponent.Status status, Instant createdAt) {
    return FeePlanComponent.builder()
        .id(id)
        .feePlan(feePlan)
        .createdBy(actor)
        .feeType(type)
        .feeTypeNameSnapshot(type.getName())
        .amount(new BigDecimal("1000.00"))
        .displayOrder(0)
        .status(status)
        .createdAt(createdAt)
        .build();
  }
}
