package in.instello.module.fee.dto.FeePlan;

import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlan.Status;
import in.instello.module.fee.entity.FeePlanComponent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class FeePlanResponse {

  private FeePlanResponse() {}

  public record Category(String id, String name, String key, Type type) {
    public static Category from(FeeCategory category) {
      return new Category(
          category.getId(), category.getName(), category.getKey(), category.getType());
    }
  }

  public record CategoryPlansResponse(
      String id, String name, String key, Type type, List<PlanSummary> plans, long totalCount) {}

  public record FeeTypePlansResponse(
      String id, String key, String name, List<PlanSummary> plans, long totalCount) {}

  public record PlanSummary(
      String id,
      String key,
      String name,
      @Nullable String description,
      Status status,
      Category feeCategory,
      long feeTypeCount,
      String program,
      String academicYear,
      String academicStage,
      String entryType,
      String admissionCategory,
      String casteCategory,
      Instant createdAt,
      String createdBy,
      @Nullable Instant publishedAt,
      @Nullable String publishedBy,
      @Nullable Instant archivedAt,
      @Nullable String archivedBy) {
    public static PlanSummary from(FeePlan plan) {
      return from(plan, 0);
    }

    public static PlanSummary from(FeePlan plan, long feeTypeCount) {
      var program = plan.getProgram();
      var academicYear = plan.getAcademicYear();
      var academicStage = plan.getAcademicStage();
      var entryType = plan.getEntryType();
      var admissionCategory = plan.getAdmissionCategory();
      var casteCategory = plan.getCasteCategory();
      var createdBy = plan.getCreatedBy();
      var publishedBy = plan.getPublishedBy();
      var archivedBy = plan.getArchivedBy();
      return new PlanSummary(
          plan.getId(),
          plan.getKey(),
          plan.getName(),
          plan.getDescription(),
          plan.getStatus(),
          Category.from(plan.getFeeCategory()),
          feeTypeCount,
          program == null ? "ALL" : program.getName(),
          academicYear == null ? "ALL" : academicYear.getLabel(),
          academicStage == null ? "ALL" : academicStage.getName(),
          entryType == null ? "ALL" : entryType.getName(),
          admissionCategory == null ? "ALL" : admissionCategory.getName(),
          casteCategory == null ? "ALL" : casteCategory.getName(),
          plan.getCreatedAt(),
          createdBy.getId(),
          plan.getPublishedAt(),
          publishedBy == null ? null : publishedBy.getId(),
          plan.getArchivedAt(),
          archivedBy == null ? null : archivedBy.getId());
    }
  }

  public record PlanDetail(PlanSummary plan, List<Component> components) {}

  public record GetPlanResponse(PlanSummary plan, List<FeePlanComponentSummary> components) {}

  public record PlanListResponse(
      List<PlanSummary> items, int page, int size, long totalElements, int totalPages) {}

  public record Component(
      String id,
      String feeTypeId,
      String feeTypeName,
      BigDecimal amount,
      int displayOrder,
      FeePlanComponent.Status status,
      Instant createdAt,
      String createdBy,
      @Nullable Instant tombstonedAt,
      @Nullable String tombstonedBy) {}

  public record FeePlanComponentSummary(
      String id,
      String feeTypeNameSnapshot,
      int displayOrder,
      BigDecimal amount,
      String createdBy,
      Instant createdAt) {}

  public record AmountUpdateResponse(Component component, Revision revision) {}

  public record Revision(
      String id,
      String feePlanId,
      String feeTypeId,
      String feeTypeNameSnapshot,
      BigDecimal oldValue,
      BigDecimal newValue,
      String updateRemarks,
      String updatedBy,
      Instant createdAt) {}

  public record RevisionListResponse(
      List<Revision> items, int page, int size, long totalElements, int totalPages) {}

  public record MessageResponse(String message) {}

  public record PublishFeePlanResponse(
      String id, String key, String name, Status status, Instant publishedAt, String publishedBy) {}

  public record ArchiveFeePlanResponse(
      String id, String key, String name, Status status, Instant archivedAt, String archivedBy) {}

  public record UnarchiveFeePlanResponse(String id, String key, String name, Status status) {}
}
