package in.instello.module.fee;

import in.instello.config.openApi.annotation.CommonErrorResponses;
import in.instello.module.fee.dto.BankAccount.BankAccountRequest.Create;
import in.instello.module.fee.dto.BankAccount.BankAccountRequest.Update;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.Archived;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.Detail;
import in.instello.module.fee.dto.BankAccount.BankAccountResponse.ListResponse;
import in.instello.module.fee.entity.BankAccount.Status;
import in.instello.module.fee.service.BankAccountService;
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
@RequestMapping("/fees/bank-accounts/{institution}")
@Tag(name = "feeBankAccounts", description = "Institution receiving bank account management")
@CommonErrorResponses
@ApiResponse(responseCode = "401", description = "Authentication is required")
@ApiResponse(responseCode = "403", description = "Insufficient permissions for this institution")
public class BankAccountController {

  private final BankAccountService bankAccountService;

  public BankAccountController(BankAccountService bankAccountService) {
    this.bankAccountService = bankAccountService;
  }

  @GetMapping
  @Operation(operationId = "listFeeBankAccounts", summary = "List receiving bank accounts")
  @ApiResponse(
      responseCode = "200",
      description = "Receiving bank accounts",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Invalid status or pagination")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  public ResponseEntity<ListResponse> list(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @RequestParam(defaultValue = "ACTIVE") Status status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ResponseEntity.ok(bankAccountService.list(institution, status, page, size));
  }

  @PostMapping
  @Operation(operationId = "createFeeBankAccount", summary = "Create a receiving bank account")
  @ApiResponse(
      responseCode = "201",
      description = "Bank account created",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid bank account details")
  @ApiResponse(responseCode = "404", description = "Institution not found")
  @ApiResponse(
      responseCode = "409",
      description = "Account number already exists in this institution")
  public ResponseEntity<Detail> create(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @Valid @RequestBody Create request,
      Authentication authentication) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(bankAccountService.create(institution, request, authentication.getName()));
  }

  @GetMapping("/{bankAccountId}")
  @Operation(operationId = "getFeeBankAccount", summary = "Inspect a bank account")
  @ApiResponse(
      responseCode = "200",
      description = "Bank account details",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or bank account not found")
  public ResponseEntity<Detail> get(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId) {
    return ResponseEntity.ok(bankAccountService.get(institution, bankAccountId));
  }

  @PatchMapping("/{bankAccountId}")
  @Operation(operationId = "updateFeeBankAccount", summary = "Edit a bank account")
  @ApiResponse(
      responseCode = "200",
      description = "Bank account updated",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "400", description = "Missing or invalid bank account details")
  @ApiResponse(responseCode = "404", description = "Institution or bank account not found")
  @ApiResponse(responseCode = "409", description = "Archived or conflicting bank account")
  public ResponseEntity<Detail> update(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      @Valid @RequestBody Update request,
      Authentication authentication) {
    return ResponseEntity.ok(
        bankAccountService.update(institution, bankAccountId, request, authentication.getName()));
  }

  @DeleteMapping("/{bankAccountId}")
  @Operation(operationId = "deleteFeeBankAccount", summary = "Archive a bank account")
  @ApiResponse(
      responseCode = "200",
      description = "Bank account archived",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or bank account not found")
  @ApiResponse(responseCode = "409", description = "Bank account is already archived")
  public ResponseEntity<Archived> delete(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      Authentication authentication) {
    return ResponseEntity.ok(
        bankAccountService.archive(institution, bankAccountId, authentication.getName()));
  }

  @PostMapping("/{bankAccountId}/unarchive")
  @Operation(operationId = "unarchiveFeeBankAccount", summary = "Unarchive a bank account")
  @ApiResponse(
      responseCode = "200",
      description = "Bank account unarchived",
      useReturnTypeSchema = true)
  @ApiResponse(responseCode = "404", description = "Institution or bank account not found")
  @ApiResponse(responseCode = "409", description = "Only archived bank accounts can be unarchived")
  public ResponseEntity<Detail> unarchive(
      @Parameter(description = "Institution ID, slug, or code", example = "ksdc") @PathVariable
          String institution,
      @PathVariable String bankAccountId,
      Authentication authentication) {
    return ResponseEntity.ok(
        bankAccountService.unarchive(institution, bankAccountId, authentication.getName()));
  }
}
