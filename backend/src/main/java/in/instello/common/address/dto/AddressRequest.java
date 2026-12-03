package in.instello.common.address.dto;

import in.instello.common.address.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import org.jspecify.annotations.Nullable;

public record AddressRequest(
    @NotBlank(groups = Create.class)
        @Size(max = 255)
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class},
            message = "Address line one must not be blank")
        String lineOne,
    @Nullable @Size(max = 255) String lineTwo,
    @NotBlank(groups = Create.class)
        @Size(max = 100)
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class},
            message = "City must not be blank")
        String city,
    @NotBlank(groups = Create.class)
        @Size(max = 100)
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class},
            message = "State must not be blank")
        String state,
    @NotBlank(groups = Create.class)
        @Pattern(regexp = "^[0-9]{6}$", message = "Postal code must contain exactly 6 digits")
        String postalCode) {
  public Address toAddress() {
    return Address.builder()
        .lineOne(lineOne().trim())
        .lineTwo(lineTwo() == null ? null : lineTwo().trim())
        .city(city().trim())
        .country(Address.DEFAULT_COUNTRY)
        .state(state().trim())
        .postalCode(postalCode().trim())
        .build();
  }
}
