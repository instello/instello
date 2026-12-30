package in.instello.module.academicYear;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.institution.entity.Institution;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "academic_years",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_academic_year_institution_year",
          columnNames = {"institution_id", "academic_year"}),
      @UniqueConstraint(
          name = "uk_academic_year_institution_label",
          columnNames = {"institution_id", "label"})
    })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AcademicYear {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @OneToMany(mappedBy = "academicYear", fetch = FetchType.LAZY)
  private java.util.Collection<AdmissionApplication> admissionApplications;

  @Column(nullable = false, updatable = false)
  private int academicYear;

  @Column(nullable = false)
  private String label;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Status status = Status.UPCOMING;

  private LocalDate startDate;

  private LocalDate endDate;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  public enum Status {
    UPCOMING,
    ACTIVE,
    COMPLETED
  }
}
