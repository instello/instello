package in.instello.module.program;

import in.instello.annotations.SanitizePageable;
import in.instello.common.pagination.SortProfile;
import in.instello.common.responses.PageResponse;
import in.instello.module.program.dto.CreateProgramRequest;
import in.instello.module.program.dto.CreateProgramResponse;
import in.instello.module.program.dto.ProgramAliasAvailabilityRequest;
import in.instello.module.program.dto.ProgramAliasAvailabilityResponse;
import in.instello.module.program.dto.ProgramArchiveResponse;
import in.instello.module.program.dto.ProgramResponse;
import in.instello.module.program.dto.UpdateProgramAliasRequest;
import in.instello.module.program.dto.UpdateProgramNameRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "programs", description = "Program management")
@RequestMapping("/programs/{institution}")
public class ProgramController {

  private final ProgramService programService;

  public ProgramController(ProgramService programService) {
    this.programService = programService;
  }

  @PostMapping
  @Operation(operationId = "createProgram", description = "Create a program")
  @ApiResponse(responseCode = "201", useReturnTypeSchema = true, description = "Program created")
  public ResponseEntity<CreateProgramResponse> create(
      @RequestBody @Valid CreateProgramRequest createProgramRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(programService.create(createProgramRequest, institution));
  }

  @GetMapping("/{program}")
  @Operation(operationId = "showProgram", description = "Get a program")
  public ResponseEntity<ProgramResponse> show(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program) {
    return ResponseEntity.ok(programService.show(institution, program));
  }

  @PatchMapping("/{program}")
  @Operation(operationId = "updateProgramName", description = "Update a program name")
  public ResponseEntity<ProgramResponse> update(
      @RequestBody @Valid UpdateProgramNameRequest updateProgramNameRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program) {
    return ResponseEntity.ok(programService.update(updateProgramNameRequest, institution, program));
  }

  @GetMapping("/aliases/check")
  @Operation(operationId = "checkProgramAlias", description = "Check program alias availability")
  public ResponseEntity<ProgramAliasAvailabilityResponse> checkAlias(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Valid @RequestBody ProgramAliasAvailabilityRequest programAliasAvailabilityRequest) {
    return ResponseEntity.ok(
        programService.checkAlias(institution, programAliasAvailabilityRequest));
  }

  @PatchMapping("/{program}/alias")
  @Operation(operationId = "updateProgramAlias", description = "Update a program alias")
  public ResponseEntity<ProgramResponse> updateAlias(
      @RequestBody @Valid UpdateProgramAliasRequest updateProgramAliasRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program) {
    return ResponseEntity.ok(
        programService.updateAlias(updateProgramAliasRequest, institution, program));
  }

  @PatchMapping("/{program}/archive")
  @Operation(operationId = "archiveProgram", description = "Archive a program")
  public ResponseEntity<ProgramArchiveResponse> archive(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program) {
    return ResponseEntity.ok(programService.archive(institution, program));
  }

  @PatchMapping("/{program}/unarchive")
  @Operation(operationId = "unarchiveProgram", description = "Restore an archived program")
  public ResponseEntity<ProgramArchiveResponse> unarchive(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program) {
    return ResponseEntity.ok(programService.unarchive(institution, program));
  }

  @GetMapping
  @Operation(
      operationId = "listPrograms",
      description =
          "List programs in an institution. Returns active programs by default. Set archived to true to list archived programs only.")
  public ResponseEntity<PageResponse<ProgramResponse>> list(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Case-insensitive search by name or alias", example = "computer")
          @RequestParam(required = false)
          @Nullable String search,
      @Parameter(
              description =
                  "Set to true for archived programs or false for active programs. Defaults to false.",
              example = "false")
          @RequestParam(required = false)
          @Nullable Boolean archived,
      @ParameterObject @SanitizePageable(SortProfile.PROGRAM) Pageable pageable) {
    return ResponseEntity.ok(
        programService.listByScope(institution, Boolean.TRUE.equals(archived), search, pageable));
  }
}
