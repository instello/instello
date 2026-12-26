package in.instello.module.admissions.controller;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.admissions.dto.casteCategory.CasteListResponse;
import in.instello.module.admissions.dto.casteCategory.CasteListResponse.StatusFilter;
import in.instello.module.admissions.dto.casteCategory.CasteResponse;
import in.instello.module.admissions.dto.casteCategory.CreateCasteRequest;
import in.instello.module.admissions.dto.casteCategory.UpdateCasteRequest;
import in.instello.module.admissions.service.AdmissionCasteCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/castes")
@Tag(name = "castes", description = "Admission caste category management")
@CommonErrorResponses
public class AdmissionCasteCategoryController {
  private final AdmissionCasteCategoryService service;

  public AdmissionCasteCategoryController(AdmissionCasteCategoryService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create an active caste")
  @ApiResponse(responseCode = "201", description = "Caste created", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "409", description = "The category and name are already in use")
  public CasteResponse create(@Valid @RequestBody CreateCasteRequest request) {
    return service.create(request);
  }

  @GetMapping
  @Operation(
      summary = "List castes",
      description = "Returns a page ordered by category, name, and ID.")
  @ApiResponse(responseCode = "200", description = "Page of castes", useReturnTypeSchema = true)
  public CasteListResponse list(
      @Parameter(description = "Filter by ACTIVE, TOMBSTONED, or ALL")
          @RequestParam(defaultValue = "ACTIVE")
          StatusFilter status,
      @Parameter(description = "Zero-based page number") @RequestParam(defaultValue = "0") @Min(0)
          int page,
      @Parameter(description = "Number of records per page")
          @RequestParam(defaultValue = "10")
          @Min(1)
          @Max(100)
          int size) {
    return service.list(status, page, size);
  }

  @GetMapping("/names")
  @Operation(
      summary = "List caste names",
      description = "Returns only active caste names in name order.")
  @ApiResponse(responseCode = "200", description = "Caste names", useReturnTypeSchema = true)
  public List<String> listNames() {
    return service.listNames();
  }

  @GetMapping("/{identifier}")
  @Operation(
      summary = "Get an active caste by ID, category, or name",
      description = "Checks the ID first, then matches category or name without regard to case.")
  @ApiResponse(responseCode = "200", description = "Caste details", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Active caste not found")
  @ApiResponse(responseCode = "409", description = "Multiple castes match. Use the caste ID.")
  public CasteResponse get(
      @Parameter(description = "Caste ID, category, or name") @PathVariable String identifier) {
    return service.get(identifier);
  }

  @PatchMapping("/{identifier}")
  @Operation(
      summary = "Update an active caste by ID or category",
      description =
          "Checks the ID first, then matches the current category without regard to case.")
  @ApiResponse(responseCode = "200", description = "Caste updated", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Active caste not found")
  @ApiResponse(
      responseCode = "409",
      description =
          "Multiple castes match the category, or the category and name are already in use")
  public CasteResponse update(
      @Parameter(description = "Caste ID or current category") @PathVariable String identifier,
      @Valid @RequestBody UpdateCasteRequest request) {
    return service.update(identifier, request);
  }

  @DeleteMapping("/{identifier}")
  @Operation(
      summary = "Tombstone a caste by ID or category",
      description =
          "Checks the ID first, then matches the current category without regard to case.")
  @ApiResponse(responseCode = "200", description = "Caste deleted", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Caste not found")
  @ApiResponse(responseCode = "409", description = "Multiple castes match. Use the caste ID.")
  public Map<String, String> delete(
      @Parameter(description = "Caste ID or current category") @PathVariable String identifier) {
    service.delete(identifier);
    return Map.of("message", "Caste deleted successfully");
  }
}
