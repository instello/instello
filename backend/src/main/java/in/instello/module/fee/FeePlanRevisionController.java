package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.Revision;
import in.instello.module.fee.dto.FeePlan.FeePlanResponse.RevisionListResponse;
import in.instello.module.fee.service.FeePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fees/plans/{institution}")
@Tag(name = "feePlanRevisions", description = "Read-only fee plan amount history")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class FeePlanRevisionController {

  private final FeePlanService feePlanService;

  public FeePlanRevisionController(FeePlanService feePlanService) {
    this.feePlanService = feePlanService;
  }

  @GetMapping("/{feePlan}/revisions")
  @Operation(operationId = "listFeePlanRevisions", summary = "List fee plan revisions")
  @ApiResponse(
      responseCode = "200",
      description = "Fee plan revision history",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid pagination")
  @ApiResponse(responseCode = "404", description = "Institution or fee plan not found")
  public ResponseEntity<RevisionListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feePlan,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(feePlanService.listRevisions(institution, feePlan, page, size));
  }

  @GetMapping("/revisions/{revision}")
  @Operation(operationId = "getFeePlanRevision", summary = "Get a fee plan revision by ID")
  @ApiResponse(responseCode = "200", description = "Fee plan revision", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or revision not found")
  public ResponseEntity<Revision> get(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Fee plan revision ID") @PathVariable String revision) {
    return ResponseEntity.ok(feePlanService.getRevision(institution, revision));
  }
}
