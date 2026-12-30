package in.instello.module.admission.dto.AdmissionApplication;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public record AdmissionApplicationDetailResponse(
    String id,
    String applicationNumber,
    String email,
    String program,
    String academicYear,
    String entryType,
    @Nullable CasteCategory admissionCasteCategory,
    String admissionCategory,
    List<FormGroup> groups,
    String status,
    @Nullable String remarks,
    @Nullable String reviewNote,
    @Nullable String updateReason,
    List<StateChange> stateHistory) {

  public static AdmissionApplicationDetailResponse from(
      AdmissionApplication application, List<FormGroup> groups) {
    @Nullable AdmissionCasteCategory savedCasteCategory = application.getAdmissionCasteCategory();

    return new AdmissionApplicationDetailResponse(
        application.getId(),
        application.getApplicationNumber().toUpperCase(Locale.ROOT),
        application.getEmail(),
        application.getProgram().getName(),
        Integer.toString(application.getAcademicYear().getAcademicYear()),
        application.getEntryType().getName(),
        savedCasteCategory == null
            ? null
            : new CasteCategory(savedCasteCategory.getId(), savedCasteCategory.getName()),
        application.getAdmissionCategory().getName(),
        groups,
        application.getStatus().name(),
        application.getRemarks(),
        application.getReviewNote(),
        application.getUpdateReason(),
        List.of());
  }

  public record CasteCategory(String id, String name) {}

  public record Address(
      String addressLine1,
      @Nullable String addressLine2,
      String city,
      String state,
      String postalCode,
      String country) {}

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
      @Nullable Object defaultValue,
      @Nullable Object answer) {

    public GroupField(String key, String label, String type, boolean required, Object answer) {
      this(key, label, type, required, null, null, null, answer);
    }
  }

  public record StateChange(String from, String to, Instant changedAt) {}
}
