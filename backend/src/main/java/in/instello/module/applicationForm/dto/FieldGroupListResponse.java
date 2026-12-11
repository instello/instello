package in.instello.module.applicationForm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.data.domain.Page;

public record FieldGroupListResponse(
    @Schema(description = "Groups on the requested page") List<FieldGroupResponse> items,
    @Schema(description = "Total matching groups across all pages") long total) {

  public enum StatusFilter {
    ACTIVE,
    TOMBSTONE,
    ALL
  }

  public static FieldGroupListResponse from(Page<FieldGroupResponse> page) {
    return new FieldGroupListResponse(page.getContent(), page.getTotalElements());
  }
}
