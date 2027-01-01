package in.instello.module.fee.dto.UpiAccount;

import in.instello.module.fee.entity.UpiAccount;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class UpiAccountResponse {

  private UpiAccountResponse() {}

  public record Detail(
      String id,
      String bankAccountId,
      String name,
      String key,
      String upiId,
      @Nullable String upiNumber,
      @Nullable String qrImageUrl,
      UpiAccount.Status status,
      String createdBy,
      @Nullable String updatedBy,
      @Nullable String archivedBy,
      Instant createdAt,
      @Nullable Instant updatedAt) {}

  public record ListItem(
      String id,
      String bankAccountId,
      String name,
      String key,
      String upiId,
      @Nullable String upiNumber,
      @Nullable String qrImageUrl,
      UpiAccount.Status status,
      String createdBy,
      @Nullable String updatedBy,
      @Nullable String archivedBy) {}

  public record ListResponse(List<ListItem> items, int page, int size, long total) {}

  public record Archived(
      String id,
      String bankAccountId,
      UpiAccount.Status status,
      Instant archivedAt,
      String archivedBy) {}
}
