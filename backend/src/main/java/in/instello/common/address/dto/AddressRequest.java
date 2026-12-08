package in.instello.common.address.dto;

import in.instello.common.address.Address;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import org.jspecify.annotations.Nullable;

public record AddressRequest(
    @Schema(description = "Address line number one")
        @NotNull
        @Valid
        @NotBlank(groups = Create.class)
        @Size(
            max = 255,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class},
            message = "Address line one must not be blank")
        String lineOne,
    @Schema(description = "(optional) Address line number two if any")
        @Nullable
        @Size(
            max = 255,
            groups = {Default.class, Patch.class})
        String lineTwo,
    @Schema(description = "City name")
        @NotBlank(groups = Create.class)
        @Size(
            max = 100,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class},
            message = "City must not be blank")
        String city,
    @Schema(description = "State name")
        @NotBlank(groups = Create.class)
        @Size(
            max = 100,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class},
            message = "State must not be blank")
        String state,
    @Schema(description = "Six digits postal/zip code")
        @NotBlank(groups = Create.class)
        @Pattern(
            regexp = "^[0-9]{6}$",
            groups = {Default.class, Patch.class},
            message = "Postal code must contain exactly 6 digits")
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
