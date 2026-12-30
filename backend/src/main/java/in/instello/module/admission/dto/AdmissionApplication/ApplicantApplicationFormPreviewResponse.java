package in.instello.module.admission.dto.AdmissionApplication;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record ApplicantApplicationFormPreviewResponse(
    String institution,
    String program,
    String entryType,
    String academicYear,
    List<FormGroup> groups,
    Instant expiresAt,
    String email,
    String admissionCategory,
    String admissionCasteCategory) {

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
      @Schema(description = "Ordered choices for OPTIONS and MULTIPLE_OPTIONS fields")
          @Nullable List<String> options,
      @Nullable Object defaultValue) {

    public GroupField(String key, String label, String type, boolean required) {
      this(key, label, type, required, null, null, null);
    }
  }
}
