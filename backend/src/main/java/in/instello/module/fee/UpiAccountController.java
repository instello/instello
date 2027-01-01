package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.UpiAccount.UpiAccountRequest.Create;
import in.instello.module.fee.dto.UpiAccount.UpiAccountRequest.Update;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.Archived;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.Detail;
import in.instello.module.fee.dto.UpiAccount.UpiAccountResponse.ListResponse;
import in.instello.module.fee.entity.UpiAccount.Status;
import in.instello.module.fee.service.UpiAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/fees/bank-accounts/{institution}/{bankAccountId}/upi-accounts")
@Tag(name = "feeUpiAccounts", description = "Bank-linked receiving UPI account management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class UpiAccountController {

  private final UpiAccountService upiAccountService;

  public UpiAccountController(UpiAccountService upiAccountService) {
    this.upiAccountService = upiAccountService;
  }

  @GetMapping
  @Operation(operationId = "listFeeUpiAccounts", summary = "List UPI accounts for a bank")
  @ApiResponse(responseCode = "200", description = "UPI accounts", useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid status or pagination")
  @ApiResponse(responseCode = "404", description = "Institution or bank account not found")
  public ResponseEntity<ListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @RequestParam(defaultValue = "ACTIVE") Status status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(
        upiAccountService.list(institution, bankAccountId, status, page, size));
  }

  @PostMapping
  @Operation(operationId = "createFeeUpiAccount", summary = "Create a UPI account for a bank")
  @ApiResponse(
      responseCode = "201",
      description = "UPI account created",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid UPI account details or QR asset")
  @ApiResponse(responseCode = "404", description = "Institution or bank account not found")
  @ApiResponse(responseCode = "409", description = "Duplicate UPI ID or archived bank account")
  public ResponseEntity<Detail> create(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @Valid @RequestBody Create request,
      Authentication authentication) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            upiAccountService.create(
                institution, bankAccountId, request, authentication.getName()));
  }

  @GetMapping("/{upiAccountId}")
  @Operation(operationId = "getFeeUpiAccount", summary = "Inspect a UPI account")
  @ApiResponse(
      responseCode = "200",
      description = "UPI account details",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution, bank, or UPI account not found")
  public ResponseEntity<Detail> get(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @PathVariable String upiAccountId) {
    return ResponseEntity.ok(upiAccountService.get(institution, bankAccountId, upiAccountId));
  }

  @PatchMapping("/{upiAccountId}")
  @Operation(operationId = "updateFeeUpiAccount", summary = "Edit a UPI account")
  @ApiResponse(
      responseCode = "200",
      description = "UPI account updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid UPI account details or QR asset")
  @ApiResponse(responseCode = "404", description = "Institution, bank, or UPI account not found")
  @ApiResponse(
      responseCode = "409",
      description = "Archived, duplicate, or conflicting UPI account")
  public ResponseEntity<Detail> update(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @PathVariable String upiAccountId,
      @Valid @RequestBody Update request,
      Authentication authentication) {
    return ResponseEntity.ok(
        upiAccountService.update(
            institution, bankAccountId, upiAccountId, request, authentication.getName()));
  }

  @DeleteMapping("/{upiAccountId}")
  @Operation(operationId = "deleteFeeUpiAccount", summary = "Archive a UPI account")
  @ApiResponse(
      responseCode = "200",
      description = "UPI account archived",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution, bank, or UPI account not found")
  @ApiResponse(responseCode = "409", description = "UPI account is already archived")
  public ResponseEntity<Archived> delete(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @PathVariable String upiAccountId,
      Authentication authentication) {
    return ResponseEntity.ok(
        upiAccountService.archive(
            institution, bankAccountId, upiAccountId, authentication.getName()));
  }

  @PostMapping("/{upiAccountId}/unarchive")
  @Operation(operationId = "unarchiveFeeUpiAccount", summary = "Unarchive a UPI account")
  @ApiResponse(
      responseCode = "200",
      description = "UPI account unarchived",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution, bank, or UPI account not found")
  @ApiResponse(responseCode = "409", description = "Only archived UPI accounts can be unarchived")
  public ResponseEntity<Detail> unarchive(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @PathVariable String upiAccountId,
      Authentication authentication) {
    return ResponseEntity.ok(
        upiAccountService.unarchive(
            institution, bankAccountId, upiAccountId, authentication.getName()));
  }
}
