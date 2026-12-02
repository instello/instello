package in.instello.module.programClass;

import in.instello.common.responses.PageResponse;
import in.instello.module.programClass.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "programClass")
@RequestMapping("/classes/{institution}/{program}")
public class ProgramClassController {

  private final ProgramClassService programClassService;

  public ProgramClassController(ProgramClassService programClassService) {
    this.programClassService = programClassService;
  }

  @PostMapping
  @Operation(operationId = "CreateProgramClass")
  public ResponseEntity<CreateProgramClassResponse> createProgramClass(
      @RequestBody @Valid CreateProgramClassRequest createProgramClassRequest,
      @PathVariable String institution,
      @PathVariable String program) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            programClassService.createProgramClass(
                createProgramClassRequest, institution, program));
  }

  @GetMapping
  @Operation(operationId = "listProgramClasses")
  public ResponseEntity<PageResponse<ProgramClassResponse>> list(
      @PathVariable String institution,
      @PathVariable String program,
      @RequestParam(required = false) String search,
      @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.ok(programClassService.list(institution, program, search, pageable));
  }

  @GetMapping("/{class}")
  @Operation(operationId = "showProgramClass")
  public ResponseEntity<ProgramClassResponse> show(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass) {
    return ResponseEntity.ok(programClassService.show(institution, program, programClass));
  }

  @GetMapping("/aliases/check")
  @Operation(operationId = "checkAlias")
  public ResponseEntity<ProgramClassAliasAvailabilityResponse> checkAlias(
      @PathVariable String institution,
      @PathVariable String program,
      @Valid @RequestBody
          ProgramClassAliasAvailabilityRequest programClassAliasAvailabilityRequest) {
    return ResponseEntity.ok(
        programClassService.checkAlias(institution, program, programClassAliasAvailabilityRequest));
  }

  @PatchMapping("/{class}")
  @Operation(operationId = "updateProgramClassName")
  public ResponseEntity<UpdateProgramClassNameResponse> updateName(
      @RequestBody @Valid UpdateProgramClassNameRequest updateProgramClassNameRequest,
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass) {
    return ResponseEntity.ok(
        programClassService.updateName(
            updateProgramClassNameRequest, institution, program, programClass));
  }

  @PatchMapping("/{class}/alias")
  @Operation(operationId = "updateProgramClassAlias")
  public ResponseEntity<UpdateProgramClassAliasResponse> updateAlias(
      @RequestBody @Valid UpdateProgramClassAliasRequest updateProgramClassAliasRequest,
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass) {
    return ResponseEntity.ok(
        programClassService.updateAlias(
            updateProgramClassAliasRequest, institution, program, programClass));
  }
}
