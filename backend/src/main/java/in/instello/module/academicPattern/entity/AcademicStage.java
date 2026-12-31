package in.instello.module.academicPattern.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.programSubject.entity.ProgramSubject;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Collection;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(
    name = "academic_stages",
    uniqueConstraints = {
      @UniqueConstraint(columnNames = {"academic_pattern_id", "sequence_number"}),
      @UniqueConstraint(columnNames = {"academic_pattern_id", "alias"})
    })
public class AcademicStage {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "academic_pattern_id", nullable = false)
  private AcademicPattern academicPattern;

  @Column(nullable = false, length = 200)
  private String name;

  /** URL-friendly stage code generated from the system type and sequence number. */
  @Column(nullable = false, length = 100)
  private String alias;

  @Column(length = 2000)
  private @Nullable String description;

  @Column(nullable = false)
  private int sequenceNumber;

  @Column(nullable = false)
  private int yearNumber;

  @OneToMany(mappedBy = "academicStage", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<ProgramSubject> programSubjects;

  @OneToMany(mappedBy = "academicStage", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<ProgramClass> programClasses;

  @OneToMany(mappedBy = "targetAcademicStage", fetch = FetchType.LAZY)
  private Collection<AdmissionApplication> admissionApplications;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;
}
