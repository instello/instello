package in.instello.module.student;

import in.instello.annotations.SanitizePageable;
import in.instello.common.pagination.SortProfile;
import in.instello.common.responses.PageResponse;
import in.instello.module.student.dto.CreateStudentRequest;
import in.instello.module.student.dto.CreateStudentResponse;
import in.instello.module.student.dto.MoveStudentRequest;
import in.instello.module.student.dto.MoveStudentResponse;
import in.instello.module.student.dto.StudentActivationResponse;
import in.instello.module.student.dto.StudentResponse;
import in.instello.module.student.dto.UpdateStudentPhoneRequest;
import in.instello.module.student.dto.UpdateStudentRequest;
import in.instello.module.student.dto.UpdateUsnRequest;
import in.instello.module.student.dto.UpdateUsnResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "students", description = "Student management")
@RequestMapping("/students/{institution}/{program}/{class}")
public class ClassStudentController {

  private final StudentService studentService;

  public ClassStudentController(StudentService studentService) {
    this.studentService = studentService;
  }

  @PostMapping
  @Operation(operationId = "createStudent", description = "Create a student in a program class")
  @ApiResponse(responseCode = "201", useReturnTypeSchema = true, description = "Student created")
  public ResponseEntity<CreateStudentResponse> create(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Valid @RequestBody CreateStudentRequest createStudentRequest) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(studentService.create(institution, program, programClass, createStudentRequest));
  }

  @GetMapping
  @Operation(
      operationId = "listStudents",
      description =
          "List students in a program class. Set active to false to list inactive students."
              + " Defaults to active students.")
  public ResponseEntity<PageResponse<StudentResponse>> list(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Case-insensitive search by USN, name, or email", example = "ananya")
          @RequestParam(required = false)
          @Nullable String search,
      @Parameter(
              description =
                  "Set to true for active students or false for inactive students. Defaults to"
                      + " true.",
              example = "true")
          @RequestParam(required = false)
          @Nullable Boolean active,
      @Parameter(description = "Filter students by batch ID or display label", example = "Batch-A")
          @RequestParam(required = false)
          @Nullable String batch,
      @Parameter(
              description = "Filter by batch assignment when no specific batch is supplied",
              example = "false")
          @RequestParam(required = false)
          @Nullable Boolean batchAssigned,
      @ParameterObject @PageableDefault(size = 10) @SanitizePageable(SortProfile.STUDENT)
          Pageable pageable) {
    return ResponseEntity.ok(
        studentService.list(
            institution,
            program,
            programClass,
            !Boolean.FALSE.equals(active),
            search,
            batch,
            batchAssigned,
            pageable));
  }

  @GetMapping("/{usn}")
  @Operation(
      operationId = "showStudent",
      description = "Get a student by ID or USN within a program class")
  public ResponseEntity<StudentResponse> show(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Student ID or USN", example = "1AB26CS001") @PathVariable
          String usn) {
    return ResponseEntity.ok(studentService.show(institution, program, programClass, usn));
  }

  @PatchMapping("/{usn}")
  @Operation(operationId = "updateStudent", description = "Update the supplied student details")
  public ResponseEntity<StudentResponse> update(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Student ID or USN", example = "1AB26CS001") @PathVariable
          String usn,
      @Valid @RequestBody UpdateStudentRequest updateStudentRequest) {
    return ResponseEntity.ok(
        studentService.update(institution, program, programClass, usn, updateStudentRequest));
  }

  @PatchMapping("/{usn}/phones/{field}")
  @Operation(
      operationId = "updateStudentPhone",
      description = "Update one phone field. Send null to clear an optional number.")
  public ResponseEntity<StudentResponse> update(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Student ID or USN", example = "1AB26CS001") @PathVariable
          String usn,
      @Parameter(
              description = "Phone field to update",
              example = "fatherPrimaryPhoneNumber",
              schema =
                  @Schema(
                      allowableValues = {
                        "primaryPhoneNumber", "secondaryPhoneNumber", "fatherPrimaryPhoneNumber",
                        "fatherSecondaryPhoneNumber", "motherPrimaryPhoneNumber",
                            "motherSecondaryPhoneNumber"
                      }))
          @PathVariable
          String field,
      @Valid @RequestBody UpdateStudentPhoneRequest request) {
    return ResponseEntity.ok(
        studentService.updatePhone(
            institution, program, programClass, usn, field, request.phoneNumber()));
  }

  @PatchMapping("/{usn}/usn")
  @Operation(operationId = "updateStudentUsn", description = "Update a student’s USN")
  public ResponseEntity<UpdateUsnResponse> updateUsn(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Student ID or USN", example = "1AB26CS001") @PathVariable
          String usn,
      @Valid @RequestBody UpdateUsnRequest updateUsnRequest) {
    return ResponseEntity.ok(
        studentService.updateUsn(institution, program, programClass, usn, updateUsnRequest));
  }

  @PostMapping("/move")
  @Operation(
      operationId = "moveStudent",
      description =
          "Move up to 50 students from the source class to another class in the same program,"
              + " to an active batch, or both. Supply a destination class or batch.")
  @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Students moved")
  public ResponseEntity<MoveStudentResponse> moveStudent(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-institute")
          @PathVariable("institution")
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable("program")
          String program,
      @Parameter(description = "Source class ID or alias", example = "section-a")
          @PathVariable("class")
          String sourceClass,
      @Valid @RequestBody MoveStudentRequest request) {
    return ResponseEntity.ok(
        studentService.moveStudent(institution, program, sourceClass, request));
  }

  @PostMapping("/{usn}/activate")
  @Operation(operationId = "activateStudent", description = "Activate a student in a program class")
  public ResponseEntity<StudentActivationResponse> activate(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Student ID or USN", example = "1AB26CS001") @PathVariable
          String usn) {
    return ResponseEntity.ok(studentService.activate(institution, program, programClass, usn));
  }

  @PostMapping("/{usn}/deactivate")
  @Operation(
      operationId = "deactivateStudent",
      description = "Deactivate a student in a program class")
  public ResponseEntity<StudentActivationResponse> deactivate(
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Program ID or alias", example = "computer-engineering")
          @PathVariable
          String program,
      @Parameter(description = "Program class ID or alias", example = "section-a")
          @PathVariable("class")
          String programClass,
      @Parameter(description = "Student ID or USN", example = "1AB26CS001") @PathVariable
          String usn) {
    return ResponseEntity.ok(studentService.deactivate(institution, program, programClass, usn));
  }
}
