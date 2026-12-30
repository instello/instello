package in.instello.module.admission.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "admission_application_form_links",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_admission_application_form_link_token_hash",
          columnNames = "token_hash"),
      @UniqueConstraint(name = "uk_admission_application_form_link_email", columnNames = "email")
    })
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdmissionApplicationFormLink {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false)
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
  @JoinColumn(name = "admission_category_id", nullable = false)
  private AdmissionCategory admissionCategory;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "admission_caste_category_id", nullable = false)
  private AdmissionCasteCategory admissionCasteCategory;

  @Column(nullable = false, length = 320, updatable = false)
  private String email;

  @Column(name = "token_hash", nullable = false, length = 64)
  private String tokenHash;

  @Column(nullable = false)
  private Instant expiresAt;

  @Column(name = "last_idempotency_key", length = 128)
  private @Nullable String lastIdempotencyKey;

  private @Nullable Instant consumedAt;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;
}
