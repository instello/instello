package in.instello.module.intakeAndCategories.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.academicYear.AcademicYear;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "admission_intake",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_admission_intake_program_year_category",
            columnNames = {"program_id", "academic_year_id", "admission_category_id"}))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Intake {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "program_id", nullable = false)
  private Program program;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "academic_year_id", nullable = false)
  private AcademicYear academicYear;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "admission_category_id", nullable = false)
  private AdmissionCategory admissionCategory;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal fee;

  @Column(nullable = false)
  private int seats;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;
}
