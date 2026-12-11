package in.instello.module.applicationForm.dto;

import java.util.List;

public record ApplicationFormFieldListResponse(List<ApplicationFormFieldGroupResponse> groups) {
  public enum StatusFilter {
    ACTIVE,
    TOMBSTONE,
    ALL
  }
}
