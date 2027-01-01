package in.instello.module.fee.dto.UpiAccount;

import in.instello.module.fee.entity.UpiAccount;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public final class UpiAccountRequest {

  private UpiAccountRequest() {}

  public record Create(
      @NotBlank @Size(max = 120) String name,
      @NotBlank
          @Pattern(
              regexp = "^[A-Za-z0-9][A-Za-z0-9._-]*@[A-Za-z0-9][A-Za-z0-9.-]*$",
              message = "UPI ID must contain a valid address and handle")
          @Size(max = 255)
          String upiId,
      @Nullable @Size(max = 32) String upiNumber,
      @Nullable @Size(max = 2048) String qrImageUrl) {

    public Create {
      name = strip(name);
      upiId = strip(upiId);
      upiNumber = stripNullable(upiNumber);
      qrImageUrl = stripNullable(qrImageUrl);
    }
  }

  public record Update(
      @Nullable @Size(max = 120) String name,
      @Nullable
          @Pattern(
              regexp = "^[A-Za-z0-9][A-Za-z0-9._-]*@[A-Za-z0-9][A-Za-z0-9.-]*$",
              message = "UPI ID must contain a valid address and handle")
          @Size(max = 255)
          String upiId,
      @Nullable @Size(max = 32) String upiNumber,
      @Nullable @Size(max = 2048) String qrImageUrl) {

    public Update {
      name = stripNullable(name);
      upiId = stripNullable(upiId);
      upiNumber = stripNullable(upiNumber);
      qrImageUrl = stripNullable(qrImageUrl);
    }

    @AssertTrue(message = "Provide at least one UPI account field to update")
    public boolean hasUpdate() {
      return name != null || upiId != null || upiNumber != null || qrImageUrl != null;
    }

    @AssertTrue(message = "Supplied UPI account fields cannot be blank")
    public boolean hasNoBlankValues() {
      return notBlank(name) && notBlank(upiId) && notBlank(upiNumber) && notBlank(qrImageUrl);
    }
  }

  public record Archive(UpiAccount.Status status) {}

  private static String strip(String value) {
    return value == null ? null : value.strip();
  }

  private static @Nullable String stripNullable(@Nullable String value) {
    return value == null ? null : value.strip();
  }

  private static boolean notBlank(@Nullable String value) {
    return value == null || !value.isBlank();
  }
}
