package in.instello.module.applicationForm.controller;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.applicationForm.dto.ApplicationFormFieldListResponse;
import in.instello.module.applicationForm.dto.ApplicationFormFieldListResponse.StatusFilter;
import in.instello.module.applicationForm.dto.ApplicationFormFieldOrderResponse;
import in.instello.module.applicationForm.dto.ApplicationFormFieldResponse;
import in.instello.module.applicationForm.dto.CreateApplicationFormFieldRequest;
import in.instello.module.applicationForm.dto.ReorderApplicationFormFieldsRequest;
import in.instello.module.applicationForm.dto.UpdateApplicationFormFieldRequest;
import in.instello.module.applicationForm.service.ApplicationFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/admissions/{institution}/application-form/groups/{group}")
@Tag(name = "admissionFormFields", description = "Institution application form field management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
public class ApplicationFormController {

  private static final String INSTITUTION_IDENTIFIER = "Institution ID or slug";
  private static final String GROUP_IDENTIFIER = "Field group ID or current key";
  private static final String FIELD_IDENTIFIER = "Field ID or current key";
  private final ApplicationFormService applicationFormService;

  public ApplicationFormController(ApplicationFormService applicationFormService) {
    this.applicationFormService = applicationFormService;
  }

  @PostMapping("/fields")
  @Operation(
      operationId = "createApplicationFormField",
      summary = "Create a custom application form field",
      description =
          "Creates an active custom field in an active group. Single-select and multi-select"
              + " fields include configured choices with their own display order.")
  @ApiResponse(
      responseCode = "201",
      description = "Active field created",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or field group not found")
  @ApiResponse(
      responseCode = "409",
      description = "A name, key, or display order is already in use, or the group is tombstoned")
  public ResponseEntity<ApplicationFormFieldResponse> create(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER, example = "student-details") @PathVariable("group")
          String group,
      @Valid @RequestBody CreateApplicationFormFieldRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(applicationFormService.create(institution, group, request));
  }

  @GetMapping("/fields")
  @Operation(
      operationId = "listApplicationFormFields",
      summary = "List application form fields by group",
      description =
          "Orders fields by display order within the selected group. ACTIVE is the default status.")
  @ApiResponse(
      responseCode = "200",
      description = "Field definitions in the selected group",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid status")
  @ApiResponse(responseCode = "404", description = "Institution or field group not found")
  public ResponseEntity<ApplicationFormFieldListResponse> list(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER, example = "student-details") @PathVariable("group")
          String group,
      @Parameter(description = "Filter by ACTIVE, TOMBSTONE, or ALL", example = "ACTIVE")
          @RequestParam(defaultValue = "ACTIVE")
          StatusFilter status) {
    return ResponseEntity.ok(applicationFormService.list(institution, group, status));
  }

  @PatchMapping("/fields/{field}")
  @Operation(
      operationId = "updateApplicationFormField",
      summary = "Update a field's name, required flag, or options",
      description =
          "Supplying a name regenerates the field key. Supplying options replaces the ordered"
              + " choices for a select field.")
  @ApiResponse(responseCode = "200", description = "Field updated", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Institution, field group, or application form field not found")
  @ApiResponse(
      responseCode = "409",
      description = "A name or key is already in use, or the field or group is tombstoned")
  public ResponseEntity<ApplicationFormFieldResponse> update(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER, example = "student-details") @PathVariable("group")
          String group,
      @Parameter(description = FIELD_IDENTIFIER, example = "areas-of-interest") @PathVariable
          String field,
      @Valid @RequestBody UpdateApplicationFormFieldRequest request) {
    return ResponseEntity.ok(applicationFormService.update(institution, group, field, request));
  }

  @PutMapping("/fields/order")
  @Operation(
      operationId = "reorderApplicationFormFields",
      summary = "Set the display order of fields in a group",
      description =
          "Provide each active field in the group once by ID or key, in the desired order.")
  @ApiResponse(
      responseCode = "200",
      description = "Fields in their new display order",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or field group not found")
  @ApiResponse(
      responseCode = "409",
      description = "The field group is tombstoned or a display order is already in use")
  public ResponseEntity<Map<String, List<ApplicationFormFieldOrderResponse>>> reorder(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER, example = "student-details") @PathVariable("group")
          String group,
      @Valid @RequestBody ReorderApplicationFormFieldsRequest request) {
    return ResponseEntity.ok(
        Map.of("fields", applicationFormService.reorder(institution, group, request)));
  }

  @DeleteMapping("/fields/{field}")
  @Operation(
      operationId = "tombstoneApplicationFormField",
      summary = "Retire an application form field",
      description =
          "Marks the field TOMBSTONE and retains it and its options for historical records.")
  @ApiResponse(
      responseCode = "200",
      description = "Field deleted successfully",
      useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Institution, field group, or application form field not found")
  public ResponseEntity<Map<String, String>> delete(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = GROUP_IDENTIFIER, example = "student-details") @PathVariable("group")
          String group,
      @Parameter(description = FIELD_IDENTIFIER, example = "areas-of-interest") @PathVariable
          String field) {
    applicationFormService.delete(institution, group, field);
    return ResponseEntity.ok(Map.of("message", "Field deleted successfully"));
  }
}
