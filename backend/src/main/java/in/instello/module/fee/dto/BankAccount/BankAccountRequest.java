package in.instello.module.fee.dto.BankAccount;

import in.instello.module.fee.entity.BankAccount;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public final class BankAccountRequest {

  private BankAccountRequest() {}

  public record Create(
      @NotBlank @Size(max = 120) String bankName,
      @NotBlank @Size(max = 160) String accountHolderName,
      @NotBlank @Size(max = 64) String accountNumber,
      @NotBlank
          @Pattern(
              regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
              message = "IFSC must contain four letters, zero, and six alphanumeric characters")
          String ifsc,
      @NotBlank @Size(max = 32) String type,
      @NotBlank @Size(max = 120) String branch,
      @NotBlank @Size(max = 1000) String address) {

    public Create {
      bankName = strip(bankName);
      accountHolderName = strip(accountHolderName);
      accountNumber = strip(accountNumber);
      ifsc = uppercase(ifsc);
      type = strip(type);
      branch = strip(branch);
      address = strip(address);
    }
  }

  public record Update(
      @Nullable @Size(max = 120) String bankName,
      @Nullable @Size(max = 160) String accountHolderName,
      @Nullable @Size(max = 64) String accountNumber,
      @Nullable
          @Pattern(
              regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
              message = "IFSC must contain four letters, zero, and six alphanumeric characters")
          String ifsc,
      @Nullable @Size(max = 32) String type,
      @Nullable @Size(max = 120) String branch,
      @Nullable @Size(max = 1000) String address) {

    public Update {
      bankName = stripNullable(bankName);
      accountHolderName = stripNullable(accountHolderName);
      accountNumber = stripNullable(accountNumber);
      ifsc = uppercaseNullable(ifsc);
      type = stripNullable(type);
      branch = stripNullable(branch);
      address = stripNullable(address);
    }

    @AssertTrue(message = "Provide at least one bank account field to update")
    public boolean hasUpdate() {
      return bankName != null
          || accountHolderName != null
          || accountNumber != null
          || ifsc != null
          || type != null
          || branch != null
          || address != null;
    }

    @AssertTrue(message = "Supplied bank account fields cannot be blank")
    public boolean hasNoBlankValues() {
      return notBlank(bankName)
          && notBlank(accountHolderName)
          && notBlank(accountNumber)
          && notBlank(ifsc)
          && notBlank(type)
          && notBlank(branch)
          && notBlank(address);
    }
  }

  public record Archive(BankAccount.Status status) {}

  private static String strip(String value) {
    return value == null ? null : value.strip();
  }

  private static String uppercase(String value) {
    return value == null ? null : value.strip().toUpperCase(Locale.ROOT);
  }

  private static @Nullable String stripNullable(@Nullable String value) {
    return value == null ? null : value.strip();
  }

  private static @Nullable String uppercaseNullable(@Nullable String value) {
    return value == null ? null : value.strip().toUpperCase(Locale.ROOT);
  }

  private static boolean notBlank(@Nullable String value) {
    return value == null || !value.isBlank();
  }
}
