package in.instello.module.admissionEnrollmentType;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.admissionEnrollmentType.dto.AdmissionEnrollmentTypeResponse;
import in.instello.module.admissionEnrollmentType.dto.CreateAdmissionEnrollmentTypeRequest;
import in.instello.module.admissionEnrollmentType.dto.UpdateAdmissionEnrollmentTypeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admissions/{institution}/enrollment-types")
@Tag(name = "admissionEnrollmentTypes", description = "Admission enrollment type management")
@CommonErrorResponses
public class AdmissionEnrollmentTypeController {
  private static final String INSTITUTION_IDENTIFIER = "Institution ID, slug, or code";
  private static final String ENROLLMENT_TYPE_ID = "Enrollment type ID";
  private static final String ENROLLMENT_TYPE_EXAMPLE = "ex8j5gy8ns64jqe7vzu0ptfw";

  private final AdmissionEnrollmentTypeService service;

  public AdmissionEnrollmentTypeController(AdmissionEnrollmentTypeService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create an active enrollment type")
  @ApiResponse(
      responseCode = "201",
      description = "Enrollment type created",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or academic stage not found")
  @ApiResponse(responseCode = "409", description = "Enrollment type name is already in use")
  public AdmissionEnrollmentTypeResponse create(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody CreateAdmissionEnrollmentTypeRequest request) {
    return service.create(institution, request);
  }

  @GetMapping
  @Operation(summary = "List active enrollment types ordered by name")
  @ApiResponse(
      responseCode = "200",
      description = "Active enrollment types",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public List<AdmissionEnrollmentTypeResponse> list(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution) {
    return service.list(institution);
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Update the name or academic stage of an active enrollment type")
  @ApiResponse(
      responseCode = "200",
      description = "Enrollment type updated",
      useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Institution, active enrollment type, or academic stage not found")
  @ApiResponse(responseCode = "409", description = "Enrollment type name is already in use")
  public AdmissionEnrollmentTypeResponse update(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = ENROLLMENT_TYPE_ID, example = ENROLLMENT_TYPE_EXAMPLE) @PathVariable
          String id,
      @Valid @RequestBody UpdateAdmissionEnrollmentTypeRequest request) {
    return service.update(institution, id, request);
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Tombstone an enrollment type")
  @ApiResponse(
      responseCode = "200",
      description = "Enrollment type deleted",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or enrollment type not found")
  public Map<String, String> delete(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = ENROLLMENT_TYPE_ID, example = ENROLLMENT_TYPE_EXAMPLE) @PathVariable
          String id) {
    service.delete(institution, id);
    return Map.of("message", "Enrollment type deleted successfully");
  }
}
