package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.FeeTypes.CreateFeeTypeRequest;
import in.instello.module.fee.dto.FeeTypes.FeeTypeListResponse;
import in.instello.module.fee.dto.FeeTypes.FeeTypeResponse;
import in.instello.module.fee.dto.FeeTypes.UpdateFeeTypeRequest;
import in.instello.module.fee.entity.FeeType.Status;
import in.instello.module.fee.service.FeeTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/fees/types/{institution}")
@Tag(name = "feeTypes", description = "Institution fee type management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class FeeTypeController {

  private final FeeTypeService feeTypeService;

  public FeeTypeController(FeeTypeService feeTypeService) {
    this.feeTypeService = feeTypeService;
  }

  @GetMapping
  @Operation(operationId = "listFeeTypes", summary = "List fee types")
  @ApiResponse(responseCode = "200", description = "Matching fee types", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid filter or pagination")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public ResponseEntity<FeeTypeListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @RequestParam(required = false) @Nullable String search,
      @RequestParam(defaultValue = "ACTIVE") Status status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(feeTypeService.list(institution, search, status, page, size));
  }

  @PostMapping
  @Operation(operationId = "createFeeType", summary = "Create a fee type")
  @ApiResponse(responseCode = "201", description = "Fee type created", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid name")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  @ApiResponse(responseCode = "409", description = "Duplicate type name")
  public ResponseEntity<FeeTypeResponse> create(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody CreateFeeTypeRequest request,
      Authentication authentication) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(feeTypeService.create(institution, request, authentication.getName()));
  }

  @PatchMapping("/{feeType}")
  @Operation(operationId = "updateFeeType", summary = "Rename a fee type")
  @ApiResponse(responseCode = "200", description = "Fee type updated", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Empty or invalid name")
  @ApiResponse(responseCode = "404", description = "Institution or fee type not found")
  @ApiResponse(responseCode = "409", description = "Duplicate name or retired/system type")
  public ResponseEntity<FeeTypeResponse> update(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feeType,
      @Valid @RequestBody UpdateFeeTypeRequest request) {
    return ResponseEntity.ok(feeTypeService.update(institution, feeType, request));
  }

  @DeleteMapping("/{feeType}")
  @Operation(operationId = "deleteFeeType", summary = "Retire a fee type")
  @ApiResponse(
      responseCode = "200",
      description = "Type deleted successfully",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or fee type not found")
  @ApiResponse(responseCode = "409", description = "Type is in use or system-maintained")
  public ResponseEntity<Map<String, String>> delete(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String feeType,
      Authentication authentication) {
    feeTypeService.delete(institution, feeType, authentication.getName());
    return ResponseEntity.ok(Map.of("message", "Type is deleted Successfully"));
  }
}
