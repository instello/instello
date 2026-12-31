package in.instello.module.fee.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.admission.entity.AdmissionCasteCategory;
import in.instello.module.admission.entity.AdmissionCategory;
import in.instello.module.admission.entity.AdmissionEntryType;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Collection;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "fee_plans",
    uniqueConstraints =
        @UniqueConstraint(
            name = FeePlan.UNIQUE_INSTITUTION_KEY,
            columnNames = {"institution_id", "key"}))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeePlan {

  public static final String UNIQUE_INSTITUTION_KEY = "uk_fee_plan_institution_key";

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by_id", nullable = false, updatable = false)
  private User createdBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "program_id")
  private @Nullable Program program;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "academic_year_id")
  private @Nullable AcademicYear academicYear;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "academic_stage_id")
  private @Nullable AcademicStage academicStage;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "entry_type_id")
  private @Nullable AdmissionEntryType entryType;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "admission_category_id")
  private @Nullable AdmissionCategory admissionCategory;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "caste_category_id")
  private @Nullable AdmissionCasteCategory casteCategory;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false, length = 120)
  private String key;

  @Column(columnDefinition = "TEXT")
  private @Nullable String description;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "fee_category_id", nullable = false)
  private FeeCategory feeCategory;

  @Column(name = "fee_category_name_snapshot", nullable = false, length = 120)
  private String feeCategoryNameSnapshot;

  @OneToMany(mappedBy = "feePlan", fetch = FetchType.LAZY)
  private Collection<FeePlanComponent> components;

  @OneToMany(mappedBy = "feePlan", fetch = FetchType.LAZY)
  private Collection<FeePlanRevision> revisions;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private Status status = Status.DRAFT;

  private @Nullable Instant publishedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "published_by")
  private @Nullable User publishedBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "archived_by")
  private @Nullable User archivedBy;

  private @Nullable Instant archivedAt;

  @Column(nullable = false)
  private Instant createdAt;

  public enum Status {
    DRAFT,
    PUBLISHED,
    ARCHIVED
  }

  @PrePersist
  @PreUpdate
  private void deriveKey() {
    key = name.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }
}
