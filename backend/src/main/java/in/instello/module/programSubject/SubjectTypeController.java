package in.instello.module.programSubject;

import in.instello.annotations.SanitizePageable;
import in.instello.common.pagination.SortProfile;
import in.instello.common.responses.PageResponse;
import in.instello.module.programSubject.dto.CreateSubjectTypeRequest;
import in.instello.module.programSubject.dto.CreateSubjectTypeResponse;
import in.instello.module.programSubject.dto.SubjectTypeArchiveResponse;
import in.instello.module.programSubject.dto.SubjectTypeResponse;
import in.instello.module.programSubject.dto.UpdateSubjectTypeNameRequest;
import in.instello.module.programSubject.service.SubjectTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "subjectType")
@RequestMapping("/program-subjects/{institution}")
public class SubjectTypeController {

  private final SubjectTypeService subjectTypeService;

  public SubjectTypeController(SubjectTypeService subjectTypeService) {
    this.subjectTypeService = subjectTypeService;
  }

  @PostMapping("/subject-types")
  @Operation(operationId = "createSubjectType")
  public ResponseEntity<CreateSubjectTypeResponse> createSubjectType(
      @RequestBody @Valid CreateSubjectTypeRequest createSubjectTypeRequest,
      @PathVariable String institution) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(subjectTypeService.create(createSubjectTypeRequest, institution));
  }

  @GetMapping("/subject-types")
  @Operation(operationId = "listSubjectTypes")
  public ResponseEntity<PageResponse<SubjectTypeResponse>> list(
      @PathVariable String institution,
      @RequestParam(required = false) String search,
      @SanitizePageable(SortProfile.SUBJECT_TYPE) Pageable pageable) {
    return ResponseEntity.ok(
        subjectTypeService.listByScope(institution, Boolean.FALSE, search, pageable));
  }

  @GetMapping("/subject-types/{subjectType}")
  @Operation(operationId = "showSubjectType")
  public ResponseEntity<SubjectTypeResponse> show(
      @PathVariable String institution, @PathVariable String subjectType) {
    return ResponseEntity.ok(subjectTypeService.show(institution, subjectType));
  }

  @PatchMapping("/subject-types/{subjectType}")
  @Operation(operationId = "updateName")
  public ResponseEntity<SubjectTypeResponse> updateName(
      @RequestBody @Valid UpdateSubjectTypeNameRequest updateSubjectTypeNameRequest,
      @PathVariable String institution,
      @PathVariable String subjectType) {
    return ResponseEntity.ok(
        subjectTypeService.updateName(updateSubjectTypeNameRequest, institution, subjectType));
  }

  @PatchMapping("/subject-types/{subjectType}/archive")
  @Operation(operationId = "archiveSubjectType")
  public ResponseEntity<SubjectTypeArchiveResponse> archive(
      @PathVariable String institution, @PathVariable String subjectType) {
    return ResponseEntity.ok(subjectTypeService.archive(institution, subjectType));
  }

  @PatchMapping("/subject-types/{subjectType}/unarchive")
  @Operation(operationId = "unarchiveSubjectType")
  public ResponseEntity<SubjectTypeArchiveResponse> unarchive(
      @PathVariable String institution, @PathVariable String subjectType) {
    return ResponseEntity.ok(subjectTypeService.unarchive(institution, subjectType));
  }

  @GetMapping("/subject-types/archived")
  @Operation(operationId = "listArchivedSubjectTypes")
  public ResponseEntity<PageResponse<SubjectTypeResponse>> listArchived(
      @PathVariable String institution,
      @RequestParam(required = false) String search,
      @SanitizePageable(SortProfile.SUBJECT_TYPE) Pageable pageable) {
    return ResponseEntity.ok(
        subjectTypeService.listByScope(institution, Boolean.TRUE, search, pageable));
  }
}
