package in.instello.module.admission.dto.AdmissionApplication;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record StaffAdmissionApplicationFormResponse(
    String institution,
    String program,
    String academicYear,
    String entryType,
    String admissionCategory,
    String admissionCasteCategory,
    List<FormGroup> groups) {

  public record FormGroup(
      String groupKey,
      String groupLabel,
      String fieldNamespace,
      @Nullable String groupDescription,
      List<GroupField> groupFields) {}

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record GroupField(
      String key,
      String label,
      String type,
      boolean required,
      @Nullable Integer displayOrder,
      @Nullable List<String> options,
      @Nullable Object defaultValue) {

    public GroupField(String key, String label, String type, boolean required) {
      this(key, label, type, required, null, null, null);
    }
  }
}
