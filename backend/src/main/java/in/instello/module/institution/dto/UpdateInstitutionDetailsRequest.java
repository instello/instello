package in.instello.module.institution.dto;

import in.instello.annotations.validations.NullOrNotBlank;
import in.instello.common.address.dto.UpdateAddressRequest;
import in.instello.module.institution.entity.Institution;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateInstitutionDetailsRequest(
    @Nullable @NullOrNotBlank @Size(max = 255) String name,
    @Nullable @Valid UpdateAddressRequest address) {

  public void applyTo(Institution institution) {
    if (name != null) {
      institution.setName(name.strip());
    }
    if (address != null) {
      address.applyTo(institution.getAddress());
    }
  }
}
