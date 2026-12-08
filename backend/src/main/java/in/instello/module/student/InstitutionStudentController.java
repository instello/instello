package in.instello.module.student;

import in.instello.module.student.dto.CheckUsnRequest;
import in.instello.module.student.dto.CheckUsnResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "students", description = "Student management")
@RequestMapping("/students/{institution}")
public class InstitutionStudentController {

  private final StudentService studentService;

  public InstitutionStudentController(StudentService studentService) {
    this.studentService = studentService;
  }

  @PostMapping("/usn/check")
  @Operation(
      operationId = "checkUsn",
      description = "Check whether a USN is available across the entire institution.")
  public ResponseEntity<CheckUsnResponse> checkUsn(
      @RequestBody @Valid CheckUsnRequest checkUsnRequest,
      @Parameter(description = "Institution ID, slug, or code", example = "mahishmathi-polytechnic")
          @PathVariable
          String institution) {
    return ResponseEntity.ok(studentService.checkUsn(institution, checkUsnRequest));
  }
}
