package in.instello.module.fee.dto.BankAccount;

import in.instello.module.fee.entity.BankAccount;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class BankAccountResponse {

  private BankAccountResponse() {}

  public record Detail(
      String id,
      String bankName,
      String accountHolderName,
      String accountNumber,
      String ifsc,
      String type,
      String branch,
      String address,
      BankAccount.Status status,
      String createdBy,
      @Nullable String updatedBy,
      @Nullable String archivedBy,
      Instant createdAt,
      @Nullable Instant updatedAt) {}

  public record ListItem(
      String id,
      String bankName,
      String accountHolderName,
      String accountNumber,
      String ifsc,
      String type,
      String branch,
      String address,
      BankAccount.Status status,
      String createdBy,
      @Nullable String updatedBy,
      @Nullable String archivedBy) {}

  public record ListResponse(List<ListItem> items, int page, int size, long total) {}

  public record Archived(
      String id, BankAccount.Status status, Instant archivedAt, String archivedBy) {}
}
