package in.instello.module.admissions.controller;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.admissions.dto.entryType.AdmissionEntryTypeResponse;
import in.instello.module.admissions.dto.entryType.CreateAdmissionEntryTypeRequest;
import in.instello.module.admissions.dto.entryType.UpdateAdmissionEntryTypeRequest;
import in.instello.module.admissions.service.AdmissionEntryTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admissions/entry-types/{institution}")
@Tag(name = "admissionEntryTypes", description = "Admission entry type management")
@CommonErrorResponses
public class AdmissionEntryTypeController {
  private static final String INSTITUTION_IDENTIFIER = "Institution ID, slug, or code";
  private static final String ENTRY_TYPE_ID = "Entry type ID";
  private static final String ENTRY_TYPE_EXAMPLE = "ex8j5gy8ns64jqe7vzu0ptfw";

  private final AdmissionEntryTypeService service;

  public AdmissionEntryTypeController(AdmissionEntryTypeService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create an active entry type")
  @ApiResponse(responseCode = "201", description = "Entry type created", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or academic stage not found")
  @ApiResponse(responseCode = "409", description = "Entry type name is already in use")
  public AdmissionEntryTypeResponse create(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody CreateAdmissionEntryTypeRequest request) {
    return service.create(institution, request);
  }

  @GetMapping
  @Operation(summary = "List active entry types ordered by name")
  @ApiResponse(responseCode = "200", description = "Active entry types", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public List<AdmissionEntryTypeResponse> list(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution) {
    return service.list(institution);
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Update the name or academic stage of an active entry type")
  @ApiResponse(responseCode = "200", description = "Entry type updated", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "404",
      description = "Institution, active entry type, or academic stage not found")
  @ApiResponse(responseCode = "409", description = "Entry type name is already in use")
  public AdmissionEntryTypeResponse update(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = ENTRY_TYPE_ID, example = ENTRY_TYPE_EXAMPLE) @PathVariable String id,
      @Valid @RequestBody UpdateAdmissionEntryTypeRequest request) {
    return service.update(institution, id, request);
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Tombstone an entry type")
  @ApiResponse(responseCode = "200", description = "Entry type deleted", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or entry type not found")
  public Map<String, String> delete(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = ENTRY_TYPE_ID, example = ENTRY_TYPE_EXAMPLE) @PathVariable
          String id) {
    service.delete(institution, id);
    return Map.of("message", "Entry type deleted successfully");
  }
}
