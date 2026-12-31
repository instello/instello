package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.FeeCategory.CreateFeeCategoryRequest;
import in.instello.module.fee.dto.FeeCategory.FeeCategoryListResponse;
import in.instello.module.fee.dto.FeeCategory.FeeCategoryResponse;
import in.instello.module.fee.dto.FeeCategory.UpdateFeeCategoryRequest;
import in.instello.module.fee.entity.FeeCategory.Status;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.fee.service.FeeCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fees/categories/{institution}")
@Tag(name = "feeCategories", description = "Institution fee category management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class FeeCategoryController {

  private final FeeCategoryService feeCategoryService;

  public FeeCategoryController(FeeCategoryService feeCategoryService) {
    this.feeCategoryService = feeCategoryService;
  }

  @GetMapping
  @Operation(operationId = "listFeeCategories", summary = "List fee categories")
  @ApiResponse(
      responseCode = "200",
      description = "Matching fee categories",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid filter or pagination")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public ResponseEntity<FeeCategoryListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @RequestParam(required = false) @Nullable String search,
      @RequestParam(defaultValue = "ACTIVE") Status status,
      @RequestParam(required = false) @Nullable Type type,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(
        feeCategoryService.list(institution, search, status, type, page, size));
  }

  @PostMapping
  @Operation(operationId = "createFeeCategory", summary = "Create a fee category")
  @ApiResponse(
      responseCode = "201",
      description = "Fee category created",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid name or type")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  @ApiResponse(responseCode = "409", description = "Active category name already exists")
  public ResponseEntity<FeeCategoryResponse> create(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody CreateFeeCategoryRequest request,
      Authentication authentication) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(feeCategoryService.create(institution, request, authentication.getName()));
  }

  @PatchMapping("/{feeCategory}")
  @Operation(operationId = "updateFeeCategory", summary = "Update a fee category")
  @ApiResponse(
      responseCode = "200",
      description = "Fee category updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid name or type")
  @ApiResponse(responseCode = "404", description = "Institution or fee category not found")
  @ApiResponse(responseCode = "409", description = "Duplicate name or system category")
  public ResponseEntity<FeeCategoryResponse> update(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feeCategory,
      @Valid @RequestBody UpdateFeeCategoryRequest request) {
    return ResponseEntity.ok(feeCategoryService.update(institution, feeCategory, request));
  }

  @DeleteMapping("/{feeCategory}")
  @Operation(operationId = "deleteFeeCategory", summary = "Retire a fee category")
  @ApiResponse(
      responseCode = "200",
      description = "Category deleted successfully",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee category not found")
  @ApiResponse(responseCode = "409", description = "Category is in use or system-maintained")
  public ResponseEntity<Map<String, String>> delete(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feeCategory,
      Authentication authentication) {
    feeCategoryService.delete(institution, feeCategory, authentication.getName());
    return ResponseEntity.ok(Map.of("message", "Category is deleted Successfully"));
  }
}
