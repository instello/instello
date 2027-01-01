package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.BankAndUPiRevisions.BankAndUPiRevisionsResponse.Revision;
import in.instello.module.fee.dto.BankAndUPiRevisions.BankAndUPiRevisionsResponse.RevisionListResponse;
import in.instello.module.fee.entity.BankAndUPiRevisions.ResourceType;
import in.instello.module.fee.service.BankAndUPiRevisionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fees/bank-and-upi-revisions/{institution}")
@Tag(name = "feeBankAndUpiRevisions", description = "Read-only bank and UPI account history")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class BankAndUPiRevisionsController {

  private final BankAndUPiRevisionsService revisionsService;

  public BankAndUPiRevisionsController(BankAndUPiRevisionsService revisionsService) {
    this.revisionsService = revisionsService;
  }

  @GetMapping
  @Operation(
      operationId = "listBankAndUpiRevisions",
      summary = "List bank and UPI account revisions")
  @ApiResponse(
      responseCode = "200",
      description = "Bank and UPI revision history",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid filters or pagination")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public ResponseEntity<RevisionListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @RequestParam(required = false) @Nullable ResourceType resourceType,
      @RequestParam(required = false) @Nullable String resourceId,
      @RequestParam(required = false) @Nullable String actorId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(
        revisionsService.list(institution, resourceType, resourceId, actorId, page, size));
  }

  @GetMapping("/{revision}")
  @Operation(operationId = "getBankAndUpiRevision", summary = "Get one bank or UPI revision")
  @ApiResponse(
      responseCode = "200",
      description = "Bank or UPI revision",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or revision not found")
  public ResponseEntity<Revision> get(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Parameter(description = "Revision ID") @PathVariable String revision) {
    return ResponseEntity.ok(revisionsService.get(institution, revision));
  }
}
