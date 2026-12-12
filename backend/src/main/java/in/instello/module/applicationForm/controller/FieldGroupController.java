package in.instello.module.applicationForm.controller;

import in.instello.annotations.SanitizePageable;
import in.instello.common.pagination.SortProfile;
import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.applicationForm.dto.CreateFieldGroupRequest;
import in.instello.module.applicationForm.dto.FieldGroupListResponse;
import in.instello.module.applicationForm.dto.FieldGroupListResponse.StatusFilter;
import in.instello.module.applicationForm.dto.FieldGroupResponse;
import in.instello.module.applicationForm.dto.UpdateFieldGroupDisplayOrderRequest;
import in.instello.module.applicationForm.dto.UpdateFieldGroupNameRequest;
import in.instello.module.applicationForm.dto.UpdateFieldGroupResponse;
import in.instello.module.applicationForm.service.FieldGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admissions/{institution}/application-form/groups")
@Tag(name = "admissionFieldGroups", description = "Admission application field group management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class FieldGroupController {

  private static final String INSTITUTION_IDENTIFIER = "Institution ID or slug";
  private static final String GROUP_IDENTIFIER = "Field group ID or current key";

  private final FieldGroupService fieldGroupService;

  public FieldGroupController(FieldGroupService fieldGroupService) {
    this.fieldGroupService = fieldGroupService;
  }

  @PostMapping
  @Operation(
      operationId = "createApplicationFormGroup",
      summary = "Create an active admission field group",
      description =
          "Creates an active group at the requested display order. A replacement for a"
              + " tombstoned group receives a new ID and key.")
  @ApiResponse(
      responseCode = "201",
      description = "Field group created",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution not found")
  @ApiResponse(
      responseCode = "409",
      description = "A group in the institution already uses this name, key, or display order")
  public ResponseEntity<FieldGroupResponse> create(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody CreateFieldGroupRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(fieldGroupService.create(request, institution));
  }

  @GetMapping
  @Operation(
      operationId = "listApplicationFormGroups",
      summary = "List admission field groups",
      description =
          "Returns field groups ordered by displayOrder by default. If status is omitted, the"
              + " page includes active groups. Page numbers start at zero.")
  @ApiResponse(
      responseCode = "200",
      description = "Matching field groups",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public ResponseEntity<FieldGroupListResponse> list(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Filter groups by status", example = "ACTIVE")
          @RequestParam(defaultValue = "ACTIVE")
          StatusFilter status,
      @ParameterObject @SanitizePageable(SortProfile.FIELD_GROUP) Pageable pageable) {
    return ResponseEntity.ok(fieldGroupService.list(institution, status, pageable));
  }

  @GetMapping("/{group}")
  @Operation(
      operationId = "getApplicationFormGroup",
      summary = "Get an active admission field group by ID or key")
  @ApiResponse(
      responseCode = "200",
      description = "Field group details",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or active field group not found")
  public ResponseEntity<FieldGroupResponse> get(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER, example = "student-details") @PathVariable
          String group) {
    return ResponseEntity.ok(fieldGroupService.get(institution, group));
  }

  @PatchMapping("/{group}")
  @Operation(
      operationId = "updateApplicationFormGroup",
      summary = "Update a field group's name or description",
      description =
          "Updates the supplied name, description, or both. A name change regenerates the"
              + " key. Use the returned key or the original group ID for later requests.")
  @ApiResponse(
      responseCode = "200",
      description = "Field group updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or field group not found")
  @ApiResponse(
      responseCode = "409",
      description = "A group already uses this name or key, or the group is tombstoned")
  public ResponseEntity<FieldGroupResponse> updateName(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER) @PathVariable String group,
      @Valid @RequestBody UpdateFieldGroupNameRequest request) {
    return ResponseEntity.ok(fieldGroupService.updateName(request, institution, group));
  }

  @PatchMapping("/{group}/display-order")
  @Operation(
      operationId = "updateApplicationFormGroupDisplayOrder",
      summary = "Update a group's display order",
      description = "Changes the group position independently of the order of fields within it.")
  @ApiResponse(
      responseCode = "200",
      description = "Group display order updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or field group not found")
  @ApiResponse(
      responseCode = "409",
      description =
          "The display order is already used in the institution or the group is tombstoned")
  public ResponseEntity<UpdateFieldGroupResponse> updateDisplayOrder(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER) @PathVariable String group,
      @Valid @RequestBody UpdateFieldGroupDisplayOrderRequest request) {
    return ResponseEntity.ok(fieldGroupService.updateDisplayOrder(request, institution, group));
  }

  @DeleteMapping("/{group}")
  @Operation(
      operationId = "tombstoneApplicationFormGroup",
      summary = "Retire an admission field group",
      description =
          "Sets the group status to TOMBSTONE when it has no linked fields or all linked"
              + " fields are already tombstoned. Linked field records are preserved.")
  @ApiResponse(
      responseCode = "200",
      description = "Field group deleted successfully",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or field group not found")
  @ApiResponse(
      responseCode = "409",
      description = "The group still has a field that is not tombstoned")
  public ResponseEntity<Map<String, String>> delete(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER) @PathVariable String group) {
    fieldGroupService.delete(institution, group);
    return ResponseEntity.ok(Map.of("message", "Field group deleted successfully"));
  }
}
