package in.instello.module.admission.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.common.address.Address;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.user.entity.User;
import in.instello.utils.ColumnTransformers;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "admission_applications",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_admission_application_number",
          columnNames = "application_number"),
      @UniqueConstraint(
          name = "uk_admission_application_institution_year_email",
          columnNames = {"institution_id", "academic_year_id", "email"})
    },
    indexes = {
      @Index(
          name = "ix_admission_application_institution_program_year_status",
          columnList = "institution_id, program_id, academic_year_id, status"),
      @Index(name = "ix_admission_application_email", columnList = "email")
    },
    check =
        @CheckConstraint(
            name = AdmissionApplication.CK_PARENT_PRIMARY_PHONE,
            constraint = "father_primary_phone IS NOT NULL OR mother_primary_phone IS NOT NULL"))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdmissionApplication {

  public static final String CK_PARENT_PRIMARY_PHONE =
      "ck_admission_application_parent_primary_phone";

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "program_id", nullable = false)
  private Program program;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "academic_year_id", nullable = false)
  private AcademicYear academicYear;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "entry_type_id", nullable = false)
  private AdmissionEntryType entryType;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "target_academic_stage_id", nullable = false)
  private AcademicStage targetAcademicStage;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "admission_category_id", nullable = false)
  private AdmissionCategory admissionCategory;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "caste_category_id")
  private @Nullable AdmissionCasteCategory admissionCasteCategory;

  @Builder.Default
  @Column(nullable = false)
  @ColumnDefault("false")
  private boolean hostelRequired = false;

  @Builder.Default
  @Column(nullable = false)
  @ColumnDefault("false")
  private boolean transportationRequired = false;

  @Column(nullable = false, length = 32, updatable = false)
  private String applicationNumber;

  @Column(nullable = false, length = 320)
  @ColumnTransformer(write = ColumnTransformers.NORMALIZE)
  private String email;

  private @Nullable Instant emailVerifiedAt;

  @Column(nullable = false, length = 120)
  private String firstName;

  @Column(nullable = false, length = 120)
  private String lastName;

  @Column(nullable = false)
  private LocalDate dateOfBirth;

  @Column(columnDefinition = "TEXT")
  private @Nullable String aadhaarNumber;

  @Column(columnDefinition = "TEXT")
  private @Nullable String panNumber;

  @Column(nullable = false, length = 30)
  private String gender;

  @Column(nullable = false, length = 40)
  private String primaryPhone;

  @Column(length = 40)
  private @Nullable String secondaryPhone;

  @Column(nullable = false, length = 120)
  private String fatherFirstName;

  @Column(nullable = false, length = 120)
  private String fatherLastName;

  @Column(length = 40)
  private @Nullable String fatherPrimaryPhone;

  @Column(length = 40)
  private @Nullable String fatherSecondaryPhone;

  @Column(nullable = false, length = 120)
  private String motherFirstName;

  @Column(nullable = false, length = 120)
  private String motherLastName;

  @Column(length = 40)
  private @Nullable String motherPrimaryPhone;

  @Column(length = 40)
  private @Nullable String motherSecondaryPhone;

  @Embedded private Address address;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private Status status = Status.FORM_LINK_SENT;

  @Column(length = 160)
  private @Nullable String remarks;

  @Column(columnDefinition = "TEXT")
  private @Nullable String reviewNote;

  @Column(columnDefinition = "TEXT")
  private @Nullable String updateReason;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "counselled_by")
  private @Nullable User counselledBy;

  @Enumerated(EnumType.STRING)
  @Column(name = "submitted_by_type", length = 24)
  private @Nullable SubmittedByType submittedByType;

  private @Nullable Instant submittedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reviewed_by")
  private @Nullable User reviewedBy;

  private @Nullable Instant reviewedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "unapproved_by")
  private @Nullable User unapprovedBy;

  private @Nullable Instant unapprovedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "approved_by")
  private @Nullable User approvedBy;

  private @Nullable Instant approvedAt;

  @Column(columnDefinition = "TEXT")
  private @Nullable String rejectionReason;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "rejected_by")
  private @Nullable User rejectedBy;

  private @Nullable Instant rejectedAt;

  @Column(columnDefinition = "TEXT")
  private @Nullable String withdrawnReason;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "withdrawn_by")
  private @Nullable User withdrawnBy;

  private @Nullable Instant withdrawnAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "published_by")
  private @Nullable User publishedBy;

  private @Nullable Instant publishedAt;

  @Builder.Default
  @OneToMany(mappedBy = "applicationId", fetch = FetchType.LAZY)
  private List<ApplicationAnswer> answers = new ArrayList<>();

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  public enum Status {
    FORM_LINK_SENT,
    REQUIRE_REVIEW,
    UNAPPROVED,
    APPROVED,
    REJECTED,
    WITHDRAWN
  }

  public enum SubmittedByType {
    APPLICANT,
    STAFF
  }
}
