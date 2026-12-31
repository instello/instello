package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.AddComponent;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.CreatePlan;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdateComponentAmount;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdatePlan;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.CategoryPlansResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.Component;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.FeeTypePlansResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.GetPlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PlanDetail;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PlanListResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.ArchiveFeePlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PublishFeePlanResponse;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.UnarchiveFeePlanResponse;
import in.instello.module.fee.entity.FeePlan.Status;
import in.instello.module.fee.service.FeePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fees/plans/{institution}")
@Tag(name = "feePlans", description = "Institution fee plan management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class FeePlanController {

  private final FeePlanService feePlanService;

  public FeePlanController(FeePlanService feePlanService) {
    this.feePlanService = feePlanService;
  }

  @PostMapping
  @Operation(operationId = "createFeePlan", summary = "Create a fee plan")
  @ApiResponse(responseCode = "201", description = "Fee plan created", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid plan details")
  @ApiResponse(responseCode = "404", description = "Institution or referenced record not found")
  @ApiResponse(
      responseCode = "409",
      description = "A plan with this name or scope already exists, or a reference is inactive")
  public ResponseEntity<PlanDetail> create(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody CreatePlan request,
      Authentication authentication) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(feePlanService.create(institution, request, authentication.getName()));
  }

  @PutMapping("/{feePlan}")
  @Operation(operationId = "updateFeePlan", summary = "Update a draft fee plan")
  @ApiResponse(responseCode = "200", description = "Fee plan updated", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid plan details")
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  @ApiResponse(responseCode = "409", description = "Only draft plans can be updated")
  public ResponseEntity<PlanDetail> update(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      @Valid @RequestBody UpdatePlan request) {
    return ResponseEntity.ok(feePlanService.update(institution, feePlan, request));
  }

  @GetMapping
  @Operation(operationId = "listFeePlans", summary = "List fee plans")
  @ApiResponse(responseCode = "200", description = "Matching fee plans", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid filter or pagination")
  @ApiResponse(responseCode = "404", description = "Institution or referenced record not found")
  public ResponseEntity<PlanListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @RequestParam(required = false) @Nullable String search,
      @RequestParam(required = false) @Nullable Status status,
      @RequestParam(required = false) @Nullable String feeCategory,
      @RequestParam(required = false) @Nullable String program,
      @RequestParam(required = false) @Nullable String academicYear,
      @RequestParam(required = false) @Nullable String academicStage,
      @RequestParam(required = false) @Nullable String entryType,
      @RequestParam(required = false) @Nullable String admissionCategory,
      @RequestParam(required = false) @Nullable String casteCategory,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(
        feePlanService.list(
            institution,
            search,
            status,
            feeCategory,
            program,
            academicYear,
            academicStage,
            entryType,
            admissionCategory,
            casteCategory,
            page,
            size));
  }

  @GetMapping("/{feePlan}")
  @Operation(operationId = "getFeePlan", summary = "Get a fee plan")
  @ApiResponse(
      responseCode = "200",
      description = "Fee plan details with active components",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  public ResponseEntity<GetPlanResponse> getPlan(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan) {
    return ResponseEntity.ok(feePlanService.getPlan(institution, feePlan));
  }

  @PostMapping("/{feePlan}/components")
  @Operation(operationId = "addFeePlanComponent", summary = "Add a fee type to a draft plan")
  @ApiResponse(responseCode = "201", description = "Fee type added", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid amount or display order")
  @ApiResponse(responseCode = "404", description = "Plan or fee type not found")
  @ApiResponse(responseCode = "409", description = "Only draft plans can be changed")
  public ResponseEntity<Component> addComponent(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      @Valid @RequestBody AddComponent request,
      Authentication authentication) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(feePlanService.addComponent(institution, feePlan, request, authentication.getName()));
  }

  @PatchMapping("/{feePlan}/components/{component}")
  @Operation(
      operationId = "updateFeePlanComponentAmount",
      summary = "Update a fee plan component amount")
  @ApiResponse(
      responseCode = "200",
      description = "Amount updated and revision recorded",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid amount or missing update remarks")
  @ApiResponse(responseCode = "404", description = "Plan component not found")
  public ResponseEntity<FeePlanResponse.AmountUpdateResponse> updateComponentAmount(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      @PathVariable String component,
      @Valid @RequestBody UpdateComponentAmount request,
      Authentication authentication) {
    return ResponseEntity.ok(
        feePlanService.updateComponentAmount(
            institution, feePlan, component, request, authentication.getName()));
  }

  @DeleteMapping("/{feePlan}/components/{component}")
  @Operation(
      operationId = "removeFeePlanComponent",
      summary = "Remove a fee type from a draft plan")
  @ApiResponse(
      responseCode = "200",
      description = "Fee plan component removed",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Plan component ID or fee type key not found")
  @ApiResponse(
      responseCode = "409",
      description = "Only draft plans can be changed, or the fee type key is ambiguous")
  public ResponseEntity<FeePlanResponse.MessageResponse> removeComponent(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      @Parameter(description = "Fee plan component ID or fee type key", example = "skill-fee")
          @PathVariable
          String component,
      Authentication authentication) {
    return ResponseEntity.ok(
        feePlanService.removeComponent(
            institution, feePlan, component, authentication.getName()));
  }

  @PostMapping("/{feePlan}/publish")
  @Operation(operationId = "publishFeePlan", summary = "Publish a fee plan")
  @ApiResponse(responseCode = "200", description = "Fee plan published", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  @ApiResponse(
      responseCode = "409",
      description = "Fee plan cannot be published in its current state")
  public ResponseEntity<PublishFeePlanResponse> publish(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      Authentication authentication) {
    return ResponseEntity.ok(
        feePlanService.publish(institution, feePlan, authentication.getName()));
  }

  @PostMapping("/{feePlan}/archive")
  @Operation(operationId = "archiveFeePlan", summary = "Archive a fee plan")
  @ApiResponse(responseCode = "200", description = "Fee plan archived", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  @ApiResponse(responseCode = "409", description = "Fee plan is already archived")
  public ResponseEntity<ArchiveFeePlanResponse> archive(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      Authentication authentication) {
    return ResponseEntity.ok(
        feePlanService.archive(institution, feePlan, authentication.getName()));
  }

  @PostMapping("/{feePlan}/unarchive")
  @Operation(operationId = "unarchiveFeePlan", summary = "Unarchive a fee plan")
  @ApiResponse(
      responseCode = "200",
      description = "Fee plan returned to draft",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  @ApiResponse(responseCode = "409", description = "Only archived plans can be unarchived")
  public ResponseEntity<UnarchiveFeePlanResponse> unarchive(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan) {
    return ResponseEntity.ok(feePlanService.unarchive(institution, feePlan));
  }

  @GetMapping("/categories/{feeCategory}/plans")
  @Operation(
      operationId = "listFeePlansByCategory",
      summary = "List fee plans using a fee category")
  @ApiResponse(
      responseCode = "200",
      description = "Fee category and the plans that use it, with total count",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee category not found")
  public ResponseEntity<CategoryPlansResponse> listPlansByCategory(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Fee category ID or key", example = "college-fee") @PathVariable
          String feeCategory) {
    return ResponseEntity.ok(feePlanService.listPlansByCategory(institution, feeCategory));
  }

  @GetMapping("/types/{feeType}/plans")
  @Operation(operationId = "listFeePlansByType", summary = "List fee plans using a fee type")
  @ApiResponse(
      responseCode = "200",
      description = "Fee type and the plans that use it, with total count",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee type not found")
  public ResponseEntity<FeeTypePlansResponse> listPlansByType(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Fee type ID or key", example = "tuition-fee") @PathVariable
          String feeType) {
    return ResponseEntity.ok(feePlanService.listPlansByType(institution, feeType));
  }
}
