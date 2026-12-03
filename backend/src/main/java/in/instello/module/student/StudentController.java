package in.instello.module.student;

import in.instello.common.address.dto.Patch;
import in.instello.common.responses.PageResponse;
import in.instello.module.student.dto.CheckUsnRequest;
import in.instello.module.student.dto.CheckUsnResponse;
import in.instello.module.student.dto.CreateStudentRequest;
import in.instello.module.student.dto.CreateStudentResponse;
import in.instello.module.student.dto.StudentActivationResponse;
import in.instello.module.student.dto.StudentResponse;
import in.instello.module.student.dto.UpdateStudentRequest;
import in.instello.module.student.dto.UpdateUsnRequest;
import in.instello.module.student.dto.UpdateUsnResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Student")
@RequestMapping("/students/{institution}/{program}/{class}")
public class StudentController {

  private final StudentService studentService;

  public StudentController(StudentService studentService) {
    this.studentService = studentService;
  }

  @PostMapping("/usn/check")
  @Operation(operationId = "checkUsn")
  public ResponseEntity<CheckUsnResponse> checkUsn(
      @RequestBody @Valid CheckUsnRequest checkUsnRequest, @PathVariable String institution) {
    return ResponseEntity.ok(studentService.checkUsn(institution, checkUsnRequest));
  }

  @PostMapping
  @Operation(operationId = "createStudent")
  public ResponseEntity<CreateStudentResponse> create(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @Valid @RequestBody CreateStudentRequest createStudentRequest) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(studentService.create(institution, program, programClass, createStudentRequest));
  }

  @GetMapping
  @Operation(operationId = "listActiveStudents")
  public ResponseEntity<PageResponse<StudentResponse>> listActive(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @RequestParam(required = false) @Nullable String search,
      @PageableDefault(size = 10, sort = "usn") Pageable pageable) {
    return ResponseEntity.ok(
        studentService.listByScope(institution, program, programClass, true, search, pageable));
  }

  @GetMapping("/inactive")
  @Operation(operationId = "listInactiveStudents")
  public ResponseEntity<PageResponse<StudentResponse>> listInactive(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @RequestParam(required = false) @Nullable String search,
      @PageableDefault(size = 10, sort = "usn") Pageable pageable) {
    return ResponseEntity.ok(
        studentService.listByScope(institution, program, programClass, false, search, pageable));
  }

  @GetMapping("/{usn}")
  @Operation(operationId = "showStudent")
  public ResponseEntity<StudentResponse> show(
      @PathVariable String institution, @PathVariable String usn) {
    return ResponseEntity.ok(studentService.show(institution, usn));
  }

  @PatchMapping("/{usn}")
  @Operation(operationId = "updateStudent")
  public ResponseEntity<StudentResponse> update(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String usn,
      @Validated({Default.class, Patch.class}) @RequestBody
          UpdateStudentRequest updateStudentRequest) {
    return ResponseEntity.ok(
        studentService.update(institution, program, programClass, usn, updateStudentRequest));
  }

  @PatchMapping("/{usn}/usn")
  @Operation(operationId = "updateStudentUsn")
  public ResponseEntity<UpdateUsnResponse> updateUsn(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String usn,
      @Valid @RequestBody UpdateUsnRequest updateUsnRequest) {
    return ResponseEntity.ok(
        studentService.updateUsn(institution, program, programClass, usn, updateUsnRequest));
  }

  @PostMapping("/{usn}/activate")
  @Operation(operationId = "activateStudent")
  public ResponseEntity<StudentActivationResponse> activate(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String usn) {
    return ResponseEntity.ok(studentService.activate(institution, program, programClass, usn));
  }

  @PostMapping("/{usn}/deactivate")
  @Operation(operationId = "deactivateStudent")
  public ResponseEntity<StudentActivationResponse> deactivate(
      @PathVariable String institution,
      @PathVariable String program,
      @PathVariable("class") String programClass,
      @PathVariable String usn) {
    return ResponseEntity.ok(studentService.deactivate(institution, program, programClass, usn));
  }
}
