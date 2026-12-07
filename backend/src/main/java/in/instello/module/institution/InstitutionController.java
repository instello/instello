package in.instello.module.institution;

import in.instello.module.institution.dto.CreateInstitutionRequest;
import in.instello.module.institution.dto.CreateInstitutionResponse;
import in.instello.module.institution.dto.InstitutionResponse;
import in.instello.module.institution.dto.UpdateInstitutionDetailsRequest;
import in.instello.module.institution.dto.UpdateInstitutionSlugRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "institutions", description = "Institution management")
@RequestMapping("/institutions")
public class InstitutionController {

  private final InstitutionService institutionService;

  public InstitutionController(InstitutionService institutionService) {
    this.institutionService = institutionService;
  }

  @PostMapping("/{organizationId}")
  @Operation(operationId = "createInstitution", summary = "Create an institution in organization")
  public ResponseEntity<CreateInstitutionResponse> create(
      @Parameter(description = "Organization `id`") @PathVariable String organizationId,
      @RequestBody @Valid CreateInstitutionRequest createInstitutionRequest) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(institutionService.create(createInstitutionRequest, organizationId));
  }

  @GetMapping("/{institution}")
  @Operation(operationId = "getInstitution", summary = "Get an institution.")
  public ResponseEntity<InstitutionResponse> get(
      @Parameter(
              description = "Institution's `id` or `slug` or `code`",
              example = "mahishmathi-polytechnic")
          @PathVariable
          String institution) {
    return ResponseEntity.ok(institutionService.get(institution));
  }

  @PatchMapping("/{institution}")
  @Operation(operationId = "updateInstitutionDetails", summary = "Update institution basic details")
  public ResponseEntity<InstitutionResponse> update(
      @RequestBody @Valid UpdateInstitutionDetailsRequest request,
      @Parameter(
              description = "Institution's `id` or `slug` or `code`",
              example = "mahishmathi-polytechnic")
          @PathVariable
          String institution) {
    return ResponseEntity.ok(institutionService.updateDetails(request, institution));
  }

  @PatchMapping("/{institution}/slug")
  @Operation(operationId = "updateInstitutionSlug", summary = "Update institution's slug")
  public ResponseEntity<InstitutionResponse> updateSlug(
      @RequestBody @Valid UpdateInstitutionSlugRequest request, @PathVariable String institution) {
    return ResponseEntity.ok(institutionService.updateSlug(request, institution));
  }
}
