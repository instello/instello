package in.instello.module.subjectBatch;

import in.instello.common.responses.PageResponse;
import in.instello.module.subjectBatch.dto.AssignStudentsRequest;
import in.instello.module.subjectBatch.dto.AssignStudentsResponse;
import in.instello.module.subjectBatch.dto.BatchResponse;
import in.instello.module.subjectBatch.dto.DeleteBatchResponse;
import in.instello.module.subjectBatch.dto.EnableRequest;
import in.instello.module.subjectBatch.dto.EnableResponse;
import in.instello.module.subjectBatch.dto.MoveStudentsRequest;
import in.instello.module.subjectBatch.dto.MoveStudentsResponse;
import in.instello.module.subjectBatch.dto.StudentBatchResponse;
import in.instello.module.subjectBatch.dto.UpdateBatchStatusRequest;
import in.instello.module.subjectBatch.dto.UpdateDisplaySequenceRequest;
import in.instello.module.subjectBatch.dto.UpdateDisplaySequenceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Student Batch")
@RequestMapping("/student-batches/{institution}/{program}/{class}")
public class StudentBatchController {

  private final SubjectBatchService subjectBatchService;

  public StudentBatchController(SubjectBatchService subjectBatchService) {
    this.subjectBatchService = subjectBatchService;
  }

  @PostMapping("/enable")
  @Operation(operationId = "enableStudentBatches")
  public ResponseEntity<EnableResponse> enable(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @Valid @RequestBody EnableRequest enableRequest) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(subjectBatchService.enable(institution, program, programClass, enableRequest));
  }

  @GetMapping
  @Operation(operationId = "listStudentBatches")
  public ResponseEntity<PageResponse<BatchResponse>> list(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @RequestParam(required = false) @Nullable String search,
      @PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(
        subjectBatchService.list(institution, program, programClass, search, pageable));
  }

  @GetMapping("/{batch}")
  @Operation(operationId = "getStudentBatch")
  public ResponseEntity<BatchResponse> show(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String batch) {
    return ResponseEntity.ok(subjectBatchService.show(institution, program, programClass, batch));
  }

  @GetMapping("/{batch}/students")
  @Operation(operationId = "listAssignedBatchStudents")
  public ResponseEntity<PageResponse<StudentBatchResponse>> listAssignedStudents(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String batch,
      @PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(
        subjectBatchService.listAssignedStudents(
            institution, program, programClass, batch, pageable));
  }

  @PatchMapping("/display-sequence")
  @Operation(operationId = "updateDisplaySequence")
  @ApiResponse(responseCode = "200", description = "Class batch display sequence updated")
  public ResponseEntity<UpdateDisplaySequenceResponse> update(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @Valid @RequestBody UpdateDisplaySequenceRequest updateDisplaySequenceRequest) {
    return ResponseEntity.ok(
        subjectBatchService.updateDisplaySequence(
            institution, program, programClass, updateDisplaySequenceRequest));
  }

  @PostMapping
  @Operation(operationId = "createStudentBatch")
  @ApiResponse(responseCode = "201", description = "Empty batch created")
  public ResponseEntity<BatchResponse> create(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(subjectBatchService.create(institution, program, programClass));
  }

  @PostMapping("/equalize")
  @Operation(operationId = "equalizeStudentBatches")
  public ResponseEntity<List<BatchResponse>> equalize(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass) {
    return ResponseEntity.ok(subjectBatchService.equalize(institution, program, programClass));
  }

  @GetMapping("/students/unassigned")
  @Operation(operationId = "listUnassignedBatchStudents")
  public ResponseEntity<PageResponse<StudentBatchResponse>> listUnassignedStudents(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(
        subjectBatchService.listUnassignedStudents(institution, program, programClass, pageable));
  }

  @PostMapping("/{batchId}/students")
  @Operation(operationId = "assignBatchStudents")
  public ResponseEntity<AssignStudentsResponse> assignStudent(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable("batchId") String batch,
      @Valid @RequestBody AssignStudentsRequest assignStudentsRequest) {
    return ResponseEntity.ok(
        subjectBatchService.assignStudent(
            institution, program, programClass, batch, assignStudentsRequest));
  }

  @PostMapping("/{batchId}/move")
  @Operation(operationId = "moveStudents")
  public ResponseEntity<List<MoveStudentsResponse>> move(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String sourceClassIdOrAlias,
      @PathVariable("batchId") String sourcebatch,
      @Valid @RequestBody MoveStudentsRequest moveStudentsRequest) {
    return ResponseEntity.ok(
        subjectBatchService.move(
            institution, program, sourceClassIdOrAlias, sourcebatch, moveStudentsRequest));
  }

  @PatchMapping("/{batch}/status")
  @Operation(operationId = "updateStatus")
  public ResponseEntity<BatchResponse> updateStatus(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String batch,
      @Valid @RequestBody UpdateBatchStatusRequest updateBatchStatusRequest) {
    return ResponseEntity.ok(
        subjectBatchService.updateStatus(
            institution, program, programClass, batch, updateBatchStatusRequest));
  }

  @DeleteMapping("/{batchId}")
  @Operation(operationId = "deleteStudentBatch")
  @ApiResponse(responseCode = "200", description = "Empty batch deleted")
  @ApiResponse(responseCode = "409", description = "Batch still has assigned students")
  public ResponseEntity<DeleteBatchResponse> delete(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable("batchId") String batch) {
    return ResponseEntity.ok(subjectBatchService.delete(institution, program, programClass, batch));
  }
}
