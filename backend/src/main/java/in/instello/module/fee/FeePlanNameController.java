package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.FeePlan.FeePlanRequest.UpdatePlanNameAndDescription;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.PlanDetail;
import in.instello.module.fee.service.FeePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fees/plans/{institution}/{feePlan}/name")
@Tag(name = "feePlans", description = "Institution fee plan management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class FeePlanNameController {

  private final FeePlanService feePlanService;

  public FeePlanNameController(FeePlanService feePlanService) {
    this.feePlanService = feePlanService;
  }

  @PatchMapping
  @Operation(
      operationId = "updateFeePlanNameAndDescription",
      summary = "Update a draft fee plan name and description")
  @ApiResponse(
      responseCode = "200",
      description = "Fee plan name and description updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid plan name")
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  @ApiResponse(
      responseCode = "409",
      description = "Plan name is already in use or only draft plans can be updated")
  public ResponseEntity<PlanDetail> updateNameAndDescription(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      @Valid @RequestBody UpdatePlanNameAndDescription request) {
    return ResponseEntity.ok(
        feePlanService.updateNameAndDescription(institution, feePlan, request));
  }
}
