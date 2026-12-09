package in.instello.module.intakeAndCategories.controller;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.intakeAndCategories.dto.AdmissionCategoryArchiveResponse;
import in.instello.module.intakeAndCategories.dto.AdmissionCategoryResponse;
import in.instello.module.intakeAndCategories.dto.CreateAdmissionCategoryRequest;
import in.instello.module.intakeAndCategories.dto.UpdateAdmissionCategoryRequest;
import in.instello.module.intakeAndCategories.dto.UpdateAdmissionCategoryResponse;
import in.instello.module.intakeAndCategories.service.AdmissionCategoryService;
import in.instello.module.intakeAndCategories.service.AdmissionCategoryService.CreateResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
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
@RequestMapping("/admission-categories/{institution}")
@Tag(name = "admissionCategories", description = "Institution admission category management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class AdmissionCategoryController {

  private static final String INSTITUTION_IDENTIFIER = "Institution ID, slug, or code";
  private static final String CATEGORY_IDENTIFIER = "Admission category ID";

  private final AdmissionCategoryService admissionCategoryService;

  public AdmissionCategoryController(AdmissionCategoryService admissionCategoryService) {
    this.admissionCategoryService = admissionCategoryService;
  }

  @GetMapping
  @Operation(
      operationId = "listAdmissionCategories",
      summary = "List admission categories",
      description = "Returns matching categories as a JSON object with a categories field.")
  @ApiResponse(
      responseCode = "200",
      description = "Matching categories",
      useReturnTypeSchema = true,
      content =
          @Content(
              mediaType = "application/json",
              examples =
                  @ExampleObject(
                      value =
                          """
                          {
                            "categories": [
                              {
                                "id": "r5v28pt0jm28bw2b7t7tz4ud",
                                "name": "Management",
                                "archived": false,
                                "createdAt": "2026-12-09T08:00:00Z",
                                "updatedAt": "2026-12-09T08:00:00Z"
                              }
                            ]
                          }
                          """)))
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public ResponseEntity<Map<String, List<AdmissionCategoryResponse>>> list(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = "Case-insensitive search by category name", example = "management")
          @RequestParam(required = false)
          @Nullable String search) {
    return ResponseEntity.ok(
        Map.of("categories", admissionCategoryService.list(institution, search)));
  }

  @PostMapping
  @Operation(
      operationId = "createAdmissionCategory",
      summary = "Create or restore an admission category",
      description =
          "Creates a category or restores an archived category with the same name within the"
              + " institution, ignoring case and surrounding whitespace. Restoration keeps the"
              + " existing ID and refreshes both timestamps.")
  @ApiResponse(responseCode = "201", description = "Category created", useReturnTypeSchema = true)
  @ApiResponse(
      responseCode = "200",
      description = "Archived category restored",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution not found")
  @ApiResponse(responseCode = "409", description = "An active category uses this name")
  public ResponseEntity<AdmissionCategoryResponse> create(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Valid @RequestBody CreateAdmissionCategoryRequest createAdmissionCategoryRequest) {
    CreateResult result =
        admissionCategoryService.create(createAdmissionCategoryRequest, institution);
    return ResponseEntity.status(result.restored() ? HttpStatus.OK : HttpStatus.CREATED)
        .body(result.category());
  }

  @GetMapping("/{category}")
  @Operation(operationId = "getAdmissionCategory", summary = "Get an admission category")
  @ApiResponse(responseCode = "200", description = "Category details", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or category not found")
  public ResponseEntity<AdmissionCategoryResponse> get(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = CATEGORY_IDENTIFIER) @PathVariable String category) {
    return ResponseEntity.ok(admissionCategoryService.get(institution, category));
  }

  @PatchMapping("/{category}")
  @Operation(
      operationId = "updateAdmissionCategory",
      summary = "Update an admission category",
      description = "Updates the category name.")
  @ApiResponse(responseCode = "200", description = "Category updated", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or category not found")
  @ApiResponse(responseCode = "409", description = "Another category already uses this name")
  public ResponseEntity<UpdateAdmissionCategoryResponse> update(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = CATEGORY_IDENTIFIER) @PathVariable String category,
      @Valid @RequestBody UpdateAdmissionCategoryRequest updateAdmissionCategoryRequest) {
    return ResponseEntity.ok(
        admissionCategoryService.update(updateAdmissionCategoryRequest, institution, category));
  }

  @PostMapping("/{category}/archive")
  @Operation(
      operationId = "archiveAdmissionCategory",
      summary = "Archive an admission category",
      description = "Disables new allocations and preserves the category's allocation history.")
  @ApiResponse(responseCode = "200", description = "Category archived", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or category not found")
  @ApiResponse(responseCode = "409", description = "Category is linked to an intake")
  public ResponseEntity<AdmissionCategoryArchiveResponse> archive(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = CATEGORY_IDENTIFIER) @PathVariable String category) {
    return ResponseEntity.ok(admissionCategoryService.archive(institution, category));
  }

  @PostMapping("/{category}/unarchive")
  @Operation(
      operationId = "unarchiveAdmissionCategory",
      summary = "Restore an archived admission category")
  @ApiResponse(responseCode = "200", description = "Category restored", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or category not found")
  public ResponseEntity<AdmissionCategoryArchiveResponse> unarchive(
      @Parameter(description = INSTITUTION_IDENTIFIER, example = "mahishmathi-polytechnic")
          @PathVariable
          String institution,
      @Parameter(description = CATEGORY_IDENTIFIER) @PathVariable String category) {
    return ResponseEntity.ok(admissionCategoryService.unarchive(institution, category));
  }
}
