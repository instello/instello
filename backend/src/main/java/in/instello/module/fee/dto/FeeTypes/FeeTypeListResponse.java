package in.instello.module.fee.dto.FeeTypes;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record FeeTypeListResponse(
    @Schema(description = "Matching fee types") List<FeeTypeResponse> items,
    int page,
    int size,
    long total) {}
