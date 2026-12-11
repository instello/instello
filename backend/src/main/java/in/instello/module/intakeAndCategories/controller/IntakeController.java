package in.instello.module.intakeAndCategories.controller;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.intakeAndCategories.dto.CreateIntakeRequest;
import in.instello.module.intakeAndCategories.dto.IntakeResponse;
import in.instello.module.intakeAndCategories.dto.UpdateIntakeRequest;
import in.instello.module.intakeAndCategories.service.IntakeService;
import in.instello.module.intakeAndCategories.service.IntakeService.IntakeListing;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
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
import tools.jackson.databind.node.NullNode;

@RestController
@RequestMapping("/admission-intakes/{institution}/{program}/{academicYear}")
@Tag(name = "admissionIntake", description = "Program intake management by academic year")
@CommonErrorResponses
public class IntakeController {

  private final IntakeService intakeService;

  public IntakeController(IntakeService intakeService) {
    this.intakeService = intakeService;
  }

  @PostMapping
  @Operation(
      operationId = "createIntake",
      summary = "Create an admission intake",
      description =
          "Assigns seats and a fee to an admission category for a program and academic year."
              + " Each category can have one intake per program and academic year.")
  @ApiResponse(responseCode = "201", description = "Intake created", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "401", description = "Authentication is required")
  @ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
  @ApiResponse(
      responseCode = "404",
      description = "Institution, program, academic year, or admission category not found")
  @ApiResponse(
      responseCode = "409",
      description = "Intake already exists, the year is completed, or the category is archived")
  public ResponseEntity<IntakeResponse> create(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Valid @RequestBody CreateIntakeRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(intakeService.create(request, institution, program, academicYear));
  }

  @PatchMapping("/{admissionCategory}")
  @Operation(
      operationId = "updateIntake",
      summary = "Update an admission category's intake",
      description =
          "Updates seats, fee, or both for the specified category, program, and academic year."
              + " Intakes in completed academic years are read-only.")
  @ApiResponse(responseCode = "200", description = "Intake updated", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "401", description = "Authentication is required")
  @ApiResponse(
      responseCode = "404",
      description = "Institution, program, academic year, admission category, or intake not found")
  @ApiResponse(responseCode = "409", description = "The academic year is completed")
  public ResponseEntity<IntakeResponse> update(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Admission category ID") @PathVariable String admissionCategory,
      @Valid @RequestBody UpdateIntakeRequest request) {
    return ResponseEntity.ok(
        intakeService.update(request, institution, program, academicYear, admissionCategory));
  }

  @DeleteMapping("/{admissionCategory}")
  @Operation(
      operationId = "deleteIntake",
      summary = "Remove a category's intake assignment",
      description =
          "Deletes the intake assignment for the specified program, academic year, and category."
              + " The admission category remains available for future assignments.")
  @ApiResponse(responseCode = "204", description = "Intake assignment deleted")
  @ApiResponse(responseCode = "401", description = "Authentication is required")
  @ApiResponse(
      responseCode = "404",
      description = "Institution, program, academic year, admission category, or intake not found")
  @ApiResponse(responseCode = "409", description = "The academic year is completed")
  public ResponseEntity<Void> delete(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(description = "Admission category ID") @PathVariable String admissionCategory) {
    intakeService.delete(institution, program, academicYear, admissionCategory);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/usePreviousYear")
  @Operation(
      operationId = "usePreviousYear",
      summary = "Copy intake assignments from the previous academic year",
      description =
          "Copies seats and fees from the immediately preceding academic year for the same"
              + " program when the requested year has no intake assignments. Archived categories"
              + " are skipped.")
  @ApiResponse(
      responseCode = "200",
      description =
          "Newly copied intake assignments, or an empty list when there is nothing to copy",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "401", description = "Authentication is required")
  @ApiResponse(responseCode = "404", description = "Institution, program, or target year not found")
  @ApiResponse(
      responseCode = "409",
      description =
          "Intake assigned already, the target year is completed, or a concurrent request"
              + " assigned the same category")
  public ResponseEntity<Map<String, List<IntakeResponse>>> usePreviousYear(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Target academic year ID or start year", example = "2027")
          @PathVariable
          String academicYear) {
    return ResponseEntity.ok(
        Map.of("intakes", intakeService.usePreviousYear(institution, program, academicYear)));
  }

  @GetMapping
  @Operation(
      operationId = "listIntakes",
      summary = "List admission intakes or unassigned categories",
      description =
          "Lists intakes for the requested program and academic year. When that year has no intake"
              + " records, intakes is null. When search has no matches in a year with intake"
              + " records, intakes is an empty array. Set unassignedOnly to true to list active"
              + " categories without an intake for the exact requested program and year.")
  @ApiResponse(
      responseCode = "200",
      description = "Matching intake records or unassigned admission categories",
      useReturnTypeSchema = true,
      content =
          @Content(
              mediaType = "application/json",
              examples = {
                @ExampleObject(
                    name = "Intakes",
                    value =
                        """
                        {"intakes":[{"id":"intake-id","name":"Management","seats":30,"fee":45000.25}]}
                        """),
                @ExampleObject(
                    name = "No intakes for the requested year",
                    value = "{\"intakes\":null}"),
                @ExampleObject(
                    name = "Unassigned categories",
                    value =
                        """
                        {"categories":[{"id":"category-id","name":"Management","archived":false,"createdAt":"2026-12-09T08:00:00Z","updatedAt":"2026-12-09T08:00:00Z"}]}
                        """)
              }),
      headers =
          @Header(
              name = "X-Intake-Academic-Year",
              description = "Selected academic year label for the regular intake list",
              schema = @Schema(type = "string", example = "MAHISHMATHI-POLYTECHNIC_2025-26")))
  @ApiResponse(responseCode = "401", description = "Authentication is required")
  @ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
  @ApiResponse(
      responseCode = "404",
      description = "Institution, program, or academic year not found")
  public ResponseEntity<Map<String, Object>> list(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Academic year ID or start year", example = "2026") @PathVariable
          String academicYear,
      @Parameter(
              description = "Case-insensitive search by admission category name",
              example = "management")
          @RequestParam(required = false)
          @Nullable String search,
      @Parameter(description = "Return active categories without an intake for the requested year")
          @RequestParam(defaultValue = "false")
          boolean unassignedOnly) {
    IntakeListing listing =
        intakeService.list(institution, program, academicYear, search, unassignedOnly);
    if (listing == null) {
      return ResponseEntity.ok(Map.of("intakes", NullNode.getInstance()));
    }
    if (unassignedOnly) {
      return ResponseEntity.ok(Map.of("categories", listing.items()));
    }
    return ResponseEntity.ok()
        .header("X-Intake-Academic-Year", Objects.requireNonNull(listing.academicYearLabel()))
        .body(Map.of("intakes", listing.items()));
  }
}
