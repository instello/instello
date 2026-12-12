package in.instello.module.programClass;

import in.instello.common.responses.PageResponse;
import in.instello.module.programClass.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "programClasses", description = "Program class management")
@RequestMapping("/classes/{institution}/{program}")
public class ProgramClassController {

  private final ProgramClassService programClassService;

  public ProgramClassController(ProgramClassService programClassService) {
    this.programClassService = programClassService;
  }

  @PostMapping
  @Operation(operationId = "createProgramClass", description = "Create a class in a program")
  @ApiResponse(
      responseCode = "201",
      useReturnTypeSchema = true,
      description = "Program class created")
  public ResponseEntity<CreateProgramClassResponse> createProgramClass(
      @RequestBody @Valid CreateProgramClassRequest createProgramClassRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            programClassService.createProgramClass(
                createProgramClassRequest, institution, program));
  }

  @GetMapping
  @Operation(operationId = "listProgramClasses", description = "List classes in a program")
  public ResponseEntity<PageResponse<ProgramClassResponse>> list(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Case-insensitive search by name or alias", example = "section")
          @RequestParam(required = false)
          @Nullable String search,
      @ParameterObject @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(programClassService.list(institution, program, search, pageable));
  }

  @GetMapping("/{class}")
  @Operation(operationId = "showProgramClass", description = "Get a program class")
  public ResponseEntity<ProgramClassResponse> show(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass) {
    return ResponseEntity.ok(programClassService.show(institution, program, programClass));
  }

  @GetMapping("/aliases/check")
  @Operation(
      operationId = "checkAlias",
      description = "Check whether a class alias is available in the program")
  public ResponseEntity<ProgramClassAliasAvailabilityResponse> checkAlias(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Valid @RequestBody
          ProgramClassAliasAvailabilityRequest programClassAliasAvailabilityRequest) {
    return ResponseEntity.ok(
        programClassService.checkAlias(institution, program, programClassAliasAvailabilityRequest));
  }

  @PatchMapping("/{class}")
  @Operation(operationId = "updateProgramClassName", description = "Update a program class name")
  public ResponseEntity<UpdateProgramClassNameResponse> updateName(
      @RequestBody @Valid UpdateProgramClassNameRequest updateProgramClassNameRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass) {
    return ResponseEntity.ok(
        programClassService.updateName(
            updateProgramClassNameRequest, institution, program, programClass));
  }

  @PatchMapping("/{class}/alias")
  @Operation(operationId = "updateProgramClassAlias", description = "Update a program class alias")
  public ResponseEntity<UpdateProgramClassAliasResponse> updateAlias(
      @RequestBody @Valid UpdateProgramClassAliasRequest updateProgramClassAliasRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass) {
    return ResponseEntity.ok(
        programClassService.updateAlias(
            updateProgramClassAliasRequest, institution, program, programClass));
  }

  @PatchMapping("/{class}/starting-batch-index")
  @Operation(
      operationId = "updateStartingBatchIndex",
      description = "Set the first batch index and renumber the class's current batches")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Batch indexes updated")
  public ResponseEntity<UpdateStartingBatchIndexResponse> updateStartingBatchIndex(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable("institution")
          String institutionIdOrSlug,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable("program")
          String programIdOrAlias,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClassIdOrAlias,
      @Valid @RequestBody UpdateStartingBatchIndexRequest updateStartingBatchIndexRequest) {
    return ResponseEntity.ok(
        programClassService.updateStartingBatchIndex(
            institutionIdOrSlug,
            programIdOrAlias,
            programClassIdOrAlias,
            updateStartingBatchIndexRequest));
  }
}
