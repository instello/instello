package in.instello.module.admissions.dto.casteCategory;

import java.util.List;
import org.springframework.data.domain.Page;

public record CasteListResponse(
    List<CasteResponse> content, int page, int size, long totalElements, int totalPages) {

  public static CasteListResponse from(Page<CasteResponse> page) {
    return new CasteListResponse(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages());
  }

  public enum StatusFilter {
    ACTIVE,
    TOMBSTONED,
    ALL
  }
}
