package in.instello.module.fee.dto.FeeCategory;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record FeeCategoryListResponse(
    @Schema(description = "Matching fee categories") List<FeeCategoryResponse> items,
    int page,
    int size,
    long total) {}
