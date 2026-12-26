package in.instello.module.admissions.dto.form;

import java.util.List;

public record ApplicationFormFieldGroupResponse(
    String id,
    String key,
    String name,
    int displayOrder,
    List<ApplicationFormFieldResponse> fields) {}
