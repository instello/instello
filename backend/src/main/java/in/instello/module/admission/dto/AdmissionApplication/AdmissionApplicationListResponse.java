package in.instello.module.admission.dto.AdmissionApplication;

import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public record AdmissionApplicationListResponse(List<Item> items, int page, int size, long total) {

  public record Item(
      String id,
      String applicationNumber,
      String applicantName,
      String phoneNumber,
      String fatherName,
      @Nullable String fatherPhoneNumber,
      String email,
      String program,
      String entryType,
      String admissionCategory,
      @Nullable String admissionCasteCategory,
      String status,
      @Nullable Instant submittedAt,
      @Nullable Instant publishedAt) {

    public static Item from(AdmissionApplication application) {
      String applicantName = application.getFirstName() + " " + application.getLastName();
      String fatherName = application.getFatherFirstName() + " " + application.getFatherLastName();
      @Nullable AdmissionCasteCategory casteCategory = application.getAdmissionCasteCategory();
      return new Item(
          application.getId(),
          application.getApplicationNumber().toUpperCase(Locale.ROOT),
          applicantName,
          application.getPrimaryPhone(),
          fatherName,
          application.getFatherPrimaryPhone(),
          application.getEmail(),
          application.getProgram().getName(),
          application.getEntryType().getName(),
          application.getAdmissionCategory().getName(),
          casteCategory == null ? null : casteCategory.getName(),
          application.getStatus().name(),
          application.getSubmittedAt(),
          application.getPublishedAt());
    }
  }
}
