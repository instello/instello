package in.instello.module.academicYear;

import in.instello.annotations.SanitizePageable;
import in.instello.common.pagination.SortProfile;
import in.instello.common.responses.ApiProblemDetails;
import in.instello.common.responses.PageResponse;
import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.academicYear.dto.AcademicYearResponse;
import in.instello.module.academicYear.dto.CompleteAcademicYearResponse;
import in.instello.module.academicYear.dto.UpdateAcademicYearRequest;
import in.instello.module.academicYear.dto.UpdateAcademicYearResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/academic-years/{institution}")
@Tag(name = "academicYears", description = "Institution academic year management")
@CommonErrorResponses
@ApiResponse(
    responseCode = "404",
    description = "Institution or academic year not found",
    content =
        @Content(
            mediaType = "application/problem+json",
            schema = @Schema(implementation = ApiProblemDetails.class)))
public class AcademicYearController {

  private final AcademicYearService academicYearService;

  public AcademicYearController(AcademicYearService academicYearService) {
    this.academicYearService = academicYearService;
  }

  @GetMapping
  @Operation(
      operationId = "listAcademicYears",
      description =
          "List an institution's academic years. Omit status and search to include all years."
              + " Page numbers start at zero. Sort by createdAt.")
  @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Academic year page")
  public ResponseEntity<PageResponse<AcademicYearResponse>> list(
      @AuthenticationPrincipal String email,
      @Parameter(description = "Institution ID, slug, or code", example = "ks-polyetchnic")
          @PathVariable
          String institution,
      @Parameter(description = "Filter by academic year status", example = "ACTIVE")
          @RequestParam(required = false)
          AcademicYear.@Nullable Status status,
      @Parameter(description = "Case-insensitive label search or exact year", example = "2027")
          @RequestParam(required = false)
          @Nullable String search,
      @ParameterObject @SanitizePageable(SortProfile.ACADEMIC_YEAR) Pageable pageable) {
    return ResponseEntity.ok(
        academicYearService.list(email, institution, status, search, pageable));
  }

  @GetMapping("/{academicYear}")
  @Operation(
      operationId = "getAcademicYear",
      description = "Get one academic year in an institution")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Academic year found")
  public ResponseEntity<AcademicYearResponse> get(
      @AuthenticationPrincipal String email,
      @Parameter(description = "Institution ID, slug, or code", example = "ks-polyetchnic")
          @PathVariable
          String institution,
      @Parameter(description = "Academic year ID, year number, or label", example = "2027")
          @PathVariable
          String academicYear) {
    return ResponseEntity.ok(academicYearService.get(email, institution, academicYear));
  }

  @PatchMapping("/{academicYear}")
  @Operation(
      operationId = "updateAcademicYear",
      description =
          "Update the supplied label or dates. Date ranges must not overlap,"
              + " and the end date must follow the start date.")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Academic year updated")
  @ApiResponse(
      responseCode = "409",
      description = "Another academic year in the institution uses the label",
      content =
          @Content(
              mediaType = "application/problem+json",
              schema = @Schema(implementation = ApiProblemDetails.class)))
  public ResponseEntity<UpdateAcademicYearResponse> update(
      @AuthenticationPrincipal String email,
      @Parameter(description = "Institution ID, slug, or code", example = "ks-polyetchnic")
          @PathVariable
          String institution,
      @Parameter(description = "Academic year ID, year number, or label", example = "2027")
          @PathVariable
          String academicYear,
      @Valid @RequestBody UpdateAcademicYearRequest updateAcademicYearRequest) {
    return ResponseEntity.ok(
        academicYearService.update(email, institution, academicYear, updateAcademicYearRequest));
  }

  @PostMapping("/{academicYear}/complete")
  @Operation(
      operationId = "completeAcademicYear",
      description =
          "Complete the active year, promote the upcoming year, and create the next upcoming"
              + " year from June 1 through May 31 in one transaction.")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Academic year completed and calendar advanced")
  @ApiResponse(
      responseCode = "409",
      description = "The institution's calendar cannot advance in its current state",
      content =
          @Content(
              mediaType = "application/problem+json",
              schema = @Schema(implementation = ApiProblemDetails.class)))
  public ResponseEntity<CompleteAcademicYearResponse> complete(
      @AuthenticationPrincipal String email,
      @Parameter(description = "Institution ID, slug, or code", example = "ks-polyetchnic")
          @PathVariable
          String institution,
      @Parameter(description = "Active academic year ID, year number, or label", example = "2026")
          @PathVariable
          String academicYear) {
    return ResponseEntity.ok(academicYearService.complete(email, institution, academicYear));
  }
}
