package in.instello.module.programSubject;

import in.instello.common.responses.PageResponse;
import in.instello.module.programSubject.dto.*;
import in.instello.module.programSubject.service.ProgramSubjectService;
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
@Tag(name = "ProgramSubject")
@RequestMapping("/program-subjects/{institution}/{program}/{academicStage}")
public class ProgramSubjectController {

  private final ProgramSubjectService programSubjectService;

  public ProgramSubjectController(ProgramSubjectService programSubjectService) {
    this.programSubjectService = programSubjectService;
  }

  @PostMapping
  @Operation(operationId = "addSubject")
  public ResponseEntity<AddProgramSubjectResponse> add(
      @RequestBody @Valid AddProgramSubjectRequest addProgramSubjectRequest,
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable String academicStage) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            programSubjectService.add(
                addProgramSubjectRequest, institution, program, academicStage));
  }

  @GetMapping
  @Operation(operationId = "listProgramSubjects")
  public ResponseEntity<PageResponse<ProgramSubjectResponse>> list(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable String academicStage,
      @RequestParam(required = false) String search,
      @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(
        programSubjectService.listByScope(
            institution, program, academicStage, false, search, pageable));
  }

  @GetMapping("/{id}")
  @Operation(operationId = "showProgramSubject")
  public ResponseEntity<ProgramSubjectResponse> show(
      @PathVariable String institution, @PathVariable("id") String programSubjectId) {
    return ResponseEntity.ok(programSubjectService.show(institution, programSubjectId));
  }

  @PatchMapping("/{id}")
  @Operation(operationId = "updateDescription")
  public ResponseEntity<ProgramSubjectResponse> updateDescription(
      @RequestBody @Valid
          UpdateProgramSubjectDescriptionRequest updateProgramSubjectDescriptionRequest,
      @PathVariable String institution,
      @PathVariable("id") String programSubjectId) {
    return ResponseEntity.ok(
        programSubjectService.updateDescription(
            updateProgramSubjectDescriptionRequest, institution, programSubjectId));
  }

  @PatchMapping("/{id}/archive")
  @Operation(operationId = "archive")
  public ResponseEntity<ProgramSubjectArchiveResponse> archive(
      @PathVariable String institution, @PathVariable("id") String programSubjectId) {
    return ResponseEntity.ok(programSubjectService.archive(institution, programSubjectId));
  }

  @PatchMapping("/{id}/unarchive")
  @Operation(operationId = "unarchive")
  public ResponseEntity<ProgramSubjectArchiveResponse> unarchive(
      @PathVariable String institution, @PathVariable("id") String programSubjectId) {
    return ResponseEntity.ok(programSubjectService.unarchive(institution, programSubjectId));
  }

  @GetMapping("/list-archived")
  @Operation(operationId = "listArchived")
  public ResponseEntity<PageResponse<ProgramSubjectResponse>> listArchived(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable String academicStage,
      @RequestParam(required = false) String search,
      @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(
        programSubjectService.listByScope(
            institution, program, academicStage, true, search, pageable));
  }
}
