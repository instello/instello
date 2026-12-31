package in.instello.module.admission.dto.form;

import java.util.List;

public record ApplicationFormFieldListResponse(List<ApplicationFormFieldGroupResponse> groups) {
  public enum StatusFilter {
    ACTIVE,
    TOMBSTONE,
    ALL
  }
}
