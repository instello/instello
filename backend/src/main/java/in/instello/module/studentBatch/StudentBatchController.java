package in.instello.module.studentBatch;

import in.instello.common.responses.PageResponse;
import in.instello.module.studentBatch.dto.AssignStudentsRequest;
import in.instello.module.studentBatch.dto.AssignStudentsResponse;
import in.instello.module.studentBatch.dto.BatchResponse;
import in.instello.module.studentBatch.dto.DeleteBatchResponse;
import in.instello.module.studentBatch.dto.EnableRequest;
import in.instello.module.studentBatch.dto.EnableResponse;
import in.instello.module.studentBatch.dto.UpdateBatchStatusRequest;
import in.instello.module.studentBatch.dto.UpdateDisplaySequenceRequest;
import in.instello.module.studentBatch.dto.UpdateDisplaySequenceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Student Batch", description = "Manage batches and student assignments within a class")
@RequestMapping("/student-batches/{institution}/{program}/{class}")
public class StudentBatchController {

  private final StudentBatchService studentBatchService;

  public StudentBatchController(StudentBatchService studentBatchService) {
    this.studentBatchService = studentBatchService;
  }

  @PostMapping("/enable")
  @Operation(
      operationId = "enableStudentBatches",
      description = "Enable batching for a class and create its initial batches")
  @ApiResponse(
      responseCode = "201",
      useReturnTypeSchema = true,
      description = "Class batching enabled")
  public ResponseEntity<EnableResponse> enable(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Valid @RequestBody EnableRequest enableRequest) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(studentBatchService.enable(institution, program, programClass, enableRequest));
  }

  @GetMapping
  @Operation(
      operationId = "listStudentBatches",
      description = "List batches by status. Results are ordered by batch index.")
  @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Student batch page")
  public ResponseEntity<PageResponse<BatchResponse>> list(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Search by batch ID or display label", example = "Batch-A")
          @RequestParam(required = false)
          @Nullable String search,
      @Parameter(description = "Filter batches by status. Defaults to ACTIVE.", example = "ACTIVE")
          @RequestParam(defaultValue = "ACTIVE")
          StudentBatch.Status status,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
    return ResponseEntity.ok(
        studentBatchService.list(institution, program, programClass, search, status, pageable));
  }

  @GetMapping("/{batch}")
  @Operation(
      operationId = "getStudentBatch",
      description = "Get the details of one batch in the class")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Student batch found")
  public ResponseEntity<BatchResponse> show(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Batch ID or display label", example = "Batch-A") @PathVariable
          String batch) {
    return ResponseEntity.ok(studentBatchService.show(institution, program, programClass, batch));
  }

  @PatchMapping("/display-sequence")
  @Operation(
      operationId = "updateDisplaySequence",
      description = "Change how the class displays batch indexes")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Class batch display sequence updated")
  public ResponseEntity<UpdateDisplaySequenceResponse> update(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Valid @RequestBody UpdateDisplaySequenceRequest updateDisplaySequenceRequest) {
    return ResponseEntity.ok(
        studentBatchService.updateDisplaySequence(
            institution, program, programClass, updateDisplaySequenceRequest));
  }

  @PostMapping
  @Operation(
      operationId = "createStudentBatch",
      description = "Create an empty batch at the next available index")
  @ApiResponse(
      responseCode = "201",
      useReturnTypeSchema = true,
      description = "Empty batch created")
  public ResponseEntity<BatchResponse> create(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(studentBatchService.create(institution, program, programClass));
  }

  @PostMapping("/equalize")
  @Operation(
      operationId = "equalizeStudentBatches",
      description = "Balance students across the class's active batches")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Active batches balanced")
  public ResponseEntity<List<BatchResponse>> equalize(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass) {
    return ResponseEntity.ok(studentBatchService.equalize(institution, program, programClass));
  }

  @PostMapping("/{batchId}/students")
  @Operation(
      operationId = "assignBatchStudents",
      description = "Assign selected students from the class to an active batch")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Students assigned to the batch")
  public ResponseEntity<AssignStudentsResponse> assignStudent(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Batch ID or display label", example = "Batch-A")
          @PathVariable("batchId")
          String batch,
      @Valid @RequestBody AssignStudentsRequest assignStudentsRequest) {
    return ResponseEntity.ok(
        studentBatchService.assignStudent(
            institution, program, programClass, batch, assignStudentsRequest));
  }

  @PatchMapping("/{batch}/status")
  @Operation(
      operationId = "updateStatus",
      description = "Change a batch's status. Only an empty batch can be tombstoned.")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Batch status updated")
  public ResponseEntity<BatchResponse> updateStatus(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Batch ID or display label", example = "Batch-A") @PathVariable
          String batch,
      @Valid @RequestBody UpdateBatchStatusRequest updateBatchStatusRequest) {
    return ResponseEntity.ok(
        studentBatchService.updateStatus(
            institution, program, programClass, batch, updateBatchStatusRequest));
  }

  @DeleteMapping("/{batchId}")
  @Operation(
      operationId = "deleteStudentBatch",
      description = "Tombstone an empty batch and renumber the remaining batches")
  @ApiResponse(
      responseCode = "200",
      useReturnTypeSchema = true,
      description = "Empty batch deleted")
  @ApiResponse(responseCode = "409", description = "Batch still has assigned students")
  public ResponseEntity<DeleteBatchResponse> delete(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Batch ID or display label", example = "Batch-A")
          @PathVariable("batchId")
          String batch) {
    return ResponseEntity.ok(studentBatchService.delete(institution, program, programClass, batch));
  }
}
