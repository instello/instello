package in.instello.module.admission;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.admission.dto.AdmissionApplication.AdmissionApplicationActionResponse;
import in.instello.module.admission.dto.AdmissionApplication.AdmissionApplicationDetailResponse;
import in.instello.module.admission.dto.AdmissionApplication.AdmissionApplicationListResponse;
import in.instello.module.admission.dto.AdmissionApplication.ApplicantApplicationFormPreviewResponse;
import in.instello.module.admission.dto.AdmissionApplication.ApplicationFormLinkQueuedResponse;
import in.instello.module.admission.dto.AdmissionApplication.CheckApplicantEmailRequest;
import in.instello.module.admission.dto.AdmissionApplication.CheckApplicantEmailResponse;
import in.instello.module.admission.dto.AdmissionApplication.CreateApplicationFormLinkRequest;
import in.instello.module.admission.dto.AdmissionApplication.MarkAdmissionApplicationReviewedRequest;
import in.instello.module.admission.dto.AdmissionApplication.MarkAdmissionApplicationReviewedResponse;
import in.instello.module.admission.dto.AdmissionApplication.StaffAdmissionApplicationFormResponse;
import in.instello.module.admission.dto.AdmissionApplication.SubmitApplicantApplicationRequest;
import in.instello.module.admission.dto.AdmissionApplication.SubmitStaffApplicationRequest;
import in.instello.module.admission.dto.AdmissionApplication.UpdateAdmissionApplicationRequest;
import in.instello.module.admission.service.AdmissionApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "admissionApplications", description = "Application submission and review")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
public class AdmissionApplicationController {

  private final AdmissionApplicationService admissionApplicationService;

  public AdmissionApplicationController(AdmissionApplicationService admissionApplicationService) {
    this.admissionApplicationService = admissionApplicationService;
  }

  @PostMapping("/admissions/applications/{institution}/{program}/{academicYear}/email-check")
  @Operation(
      operationId = "checkApplicantEmailForAcademicYear",
      summary = "Check for an existing application")
  @ApiResponse(
      responseCode = "200",
      description = "Email check completed",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid email")
  @ApiResponse(responseCode = "403", description = "Caller lacks admissions-intake permission")
  @ApiResponse(responseCode = "404", description = "Institution or academic year not found")
  public ResponseEntity<CheckApplicantEmailResponse> checkApplicantEmail(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Valid @RequestBody CheckApplicantEmailRequest checkApplicantEmailRequest) {
    return ResponseEntity.ok(
        admissionApplicationService.checkApplicantEmailForAcademicYear(
            institution, academicYear, checkApplicantEmailRequest));
  }

  @PostMapping("/admissions/applications/{institution}/{program}/{academicYear}/form-links")
  @Operation(
      operationId = "createApplicantApplicationLink",
      summary = "Send or replace an application link")
  @ApiResponse(responseCode = "201", description = "Form link queued", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid email or idempotency key")
  @ApiResponse(responseCode = "403", description = "Caller lacks admissions-intake permission")
  @ApiResponse(responseCode = "409", description = "Application is not eligible for a form link")
  public ResponseEntity<ApplicationFormLinkQueuedResponse> createApplicationFormLink(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(
              description = "Unique key for this form-link request",
              example = "ksdc-link-2026-001")
          @RequestHeader("Idempotency-Key")
          String idempotencyKey,
      @Valid @RequestBody CreateApplicationFormLinkRequest createApplicationFormLinkRequest) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            admissionApplicationService.createApplicantApplicationLink(
                institution,
                program,
                academicYear,
                idempotencyKey,
                createApplicationFormLinkRequest));
  }

  @PostMapping(
      value = "/admissions/applications/{institution}/{program}/{academicYear}",
      consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "submitStaffCreatedApplication", summary = "Submit directly as staff")
  @ApiResponse(
      responseCode = "200",
      description = "An application already exists for this email",
      content = @Content(schema = @Schema(implementation = CheckApplicantEmailResponse.class)))
  @ApiResponse(
      responseCode = "201",
      description = "Application submitted",
      content =
          @Content(schema = @Schema(implementation = AdmissionApplicationActionResponse.class)))
  @ApiResponse(responseCode = "400", description = "Invalid application details or answers")
  @ApiResponse(responseCode = "403", description = "Caller lacks admissions-submit permission")
  @ApiResponse(responseCode = "409", description = "Duplicate application or inactive intake")
  public ResponseEntity<?> submitStaffApplication(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Valid @RequestBody SubmitStaffApplicationRequest submitStaffApplicationRequest,
      Authentication authentication) {
    Object response =
        admissionApplicationService.submitStaffCreatedApplication(
            institution,
            program,
            academicYear,
            submitStaffApplicationRequest,
            authentication.getName());
    if (response instanceof CheckApplicantEmailResponse) {
      return ResponseEntity.ok(response);
    }
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/admissions/applications/{institution}/{program}/{academicYear}/form")
  @Operation(
      operationId = "getStaffAdmissionApplicationForm",
      summary = "Load the application form for staff")
  @ApiResponse(
      responseCode = "200",
      description = "Staff application form",
      useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "400",
      description = "Invalid entry type, admission category, or caste category")
  @ApiResponse(responseCode = "403", description = "Caller lacks admissions-submit permission")
  @ApiResponse(
      responseCode = "404",
      description = "Institution, academic year, or program not found")
  @ApiResponse(
      responseCode = "409",
      description = "Academic year completed or selected category has no active intake")
  public ResponseEntity<StaffAdmissionApplicationFormResponse> getStaffApplicationForm(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or readable year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Active entry type", example = "REGULAR") @RequestParam
          String entryType,
      @Parameter(description = "Admission category", example = "management") @RequestParam
          String admissionCategory,
      @Parameter(description = "Active caste category", example = "GENERAL") @RequestParam
          String admissionCasteCategory) {
    return ResponseEntity.ok(
        admissionApplicationService.getStaffApplicationForm(
            institution,
            program,
            academicYear,
            entryType,
            admissionCategory,
            admissionCasteCategory));
  }

  @GetMapping("/admissions/applications/{institution}/{program}/{academicYear}")
  @Operation(operationId = "listAdmissionApplications", summary = "List applications")
  @ApiResponse(responseCode = "200", description = "Application page", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid filter or pagination")
  @ApiResponse(responseCode = "403", description = "Caller lacks application-list permission")
  public ResponseEntity<AdmissionApplicationListResponse> listApplications(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Application status filter", example = "REQUIRE_REVIEW")
          @RequestParam(required = false)
          @Nullable String status,
      @Parameter(description = "Entry type name or ID", example = "REGULAR")
          @RequestParam(required = false)
          @Nullable String entryType,
      @Parameter(description = "Admission category name or ID", example = "management")
          @RequestParam(required = false)
          @Nullable String admissionCategory,
      @Parameter(description = "Caste category name or ID", example = "GENERAL")
          @RequestParam(required = false)
          @Nullable String admissionCasteCategory,
      @Parameter(description = "Whether the application has been published", example = "false")
          @RequestParam(required = false)
          @Nullable Boolean published,
      @Parameter(description = "Search by applicant or application details", example = "Anu Rao")
          @RequestParam(required = false)
          @Nullable String search,
      @Parameter(description = "Zero-based page number", example = "0")
          @RequestParam(defaultValue = "0")
          int page,
      @Parameter(description = "Number of applications per page", example = "20")
          @RequestParam(defaultValue = "20")
          int size) {
    return ResponseEntity.ok(
        admissionApplicationService.listApplications(
            institution,
            program,
            academicYear,
            status,
            entryType,
            admissionCategory,
            admissionCasteCategory,
            published,
            search,
            page,
            size));
  }

  @GetMapping("/admissions/applications/{institution}/{academicYear}/application/{application}")
  @Operation(operationId = "getAdmissionApplication", summary = "Read application details")
  @ApiResponse(
      responseCode = "200",
      description = "Application details",
      useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "403",
      description = "Caller lacks permission to view this application")
  @ApiResponse(responseCode = "404", description = "Application not found")
  public ResponseEntity<AdmissionApplicationDetailResponse> getApplication(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Application ID or application number", example = "KSIT26CS001")
          @PathVariable
          String application) {
    return ResponseEntity.ok(
        admissionApplicationService.getApplication(institution, academicYear, application));
  }

  @PatchMapping("/admissions/applications/{institution}/{program}/{academicYear}/{application}")
  @Operation(operationId = "updateAdmissionApplication", summary = "Correct application details")
  @ApiResponse(
      responseCode = "200",
      description = "Application updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid update or missing reason")
  @ApiResponse(
      responseCode = "403",
      description = "Caller lacks permission to edit submitted fields")
  @ApiResponse(responseCode = "409", description = "Application state prevents this update")
  public ResponseEntity<AdmissionApplicationActionResponse> updateApplication(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Application ID or application number", example = "KSIT26CS001")
          @PathVariable
          String application,
      @Valid @RequestBody UpdateAdmissionApplicationRequest updateAdmissionApplicationRequest) {
    return ResponseEntity.ok(
        admissionApplicationService.updateApplication(
            institution, program, academicYear, application, updateAdmissionApplicationRequest));
  }

  @PatchMapping(
      "/admissions/applications/{institution}/{program}/{academicYear}/{application}/mark-reviewed")
  @Operation(
      operationId = "markAdmissionApplicationReviewed",
      summary = "Mark the submission reviewed")
  @ApiResponse(
      responseCode = "200",
      description = "Application marked reviewed",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "403", description = "Caller lacks admissions-review permission")
  @ApiResponse(responseCode = "404", description = "Application not found")
  @ApiResponse(responseCode = "409", description = "Application is not awaiting review")
  public ResponseEntity<MarkAdmissionApplicationReviewedResponse> markReviewed(
      @Parameter(description = "Institution ID or slug", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "cse") @PathVariable String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Application ID or application number", example = "KSIT26CS001")
          @PathVariable
          String application,
      @Valid @RequestBody
          MarkAdmissionApplicationReviewedRequest markAdmissionApplicationReviewedRequest,
      Authentication authentication) {
    return ResponseEntity.ok(
        admissionApplicationService.markAdmissionApplicationReviewed(
            institution,
            program,
            academicYear,
            application,
            markAdmissionApplicationReviewedRequest,
            authentication.getName()));
  }

  @GetMapping("/admissions/application-form-links/{token}")
  @Operation(
      operationId = "previewApplicantApplicationForm",
      summary = "Preview the applicant form")
  @ApiResponse(
      responseCode = "200",
      description = "Applicant form preview",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Token not found")
  @ApiResponse(responseCode = "409", description = "Academic year or intake is no longer eligible")
  @ApiResponse(responseCode = "410", description = "Form link expired, consumed, or superseded")
  public ResponseEntity<ApplicantApplicationFormPreviewResponse> previewApplicantForm(
      @Parameter(description = "Single-use applicant form token", example = "form-token")
          @PathVariable
          String token) {
    return ResponseEntity.ok(admissionApplicationService.previewApplicantForm(token));
  }

  @PutMapping("/admissions/application-form-links/{token}")
  @Operation(operationId = "submitApplicantApplication", summary = "Submit the applicant form")
  @ApiResponse(
      responseCode = "200",
      description = "Application submitted for review",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid application details or answers")
  @ApiResponse(responseCode = "404", description = "Token not found")
  @ApiResponse(responseCode = "409", description = "Academic year or intake is no longer eligible")
  @ApiResponse(responseCode = "410", description = "Form link expired, consumed, or superseded")
  public ResponseEntity<AdmissionApplicationActionResponse> submitApplicantApplication(
      @Parameter(description = "Single-use applicant form token", example = "form-token")
          @PathVariable
          String token,
      @Valid @RequestBody SubmitApplicantApplicationRequest request) {
    return ResponseEntity.ok(
        admissionApplicationService.submitApplicantApplication(token, request));
  }
}
