package in.instello.common.address.dto;

import in.instello.annotations.validations.NullOrNotBlank;
import in.instello.common.address.Address;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateAddressRequest(
    @Nullable @NullOrNotBlank @Size(max = 255) String lineOne,
    @Nullable @NullOrNotBlank @Size(max = 255) String lineTwo,
    @Nullable @NullOrNotBlank @Size(max = 100) String city,
    @Nullable @NullOrNotBlank @Size(max = 100) String state,
    @Nullable @Pattern(regexp = "[0-9]{6}", message = "Postal code must contain exactly 6 digits")
        String postalCode) {

  public void applyTo(Address address) {
    if (lineOne != null) {
      address.setLineOne(lineOne.strip());
    }
    if (lineTwo != null) {
      address.setLineTwo(lineTwo.strip());
    }
    if (city != null) {
      address.setCity(city.strip());
    }
    if (state != null) {
      address.setState(state.strip());
    }
    if (postalCode != null) {
      address.setPostalCode(postalCode);
    }
  }
}
