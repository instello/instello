package in.instello.module.program;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.admission.entity.AdmissionApplication;
import in.instello.module.admission.entity.Intake;
import in.instello.module.institution.entity.Institution;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.programSubject.entity.ProgramSubject;
import in.instello.module.student.Student;
import in.instello.utils.ColumnTransformers;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Collection;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "programs",
    uniqueConstraints = {
      @UniqueConstraint(
          name = Program.UNIQUE_PROGRAM_ALIAS,
          columnNames = {"institution_id", "alias"}),
    },
    check =
        @CheckConstraint(name = "ck_program_alias_lower_case", constraint = "alias = lower(alias)"))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Program {

  public static final String UNIQUE_PROGRAM_ALIAS = "uk_program_institution_alias";

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "institution_id", nullable = false)
  private Institution institution;

  @OneToMany(mappedBy = "program", fetch = FetchType.LAZY)
  private Collection<Intake> intakes;

  @OneToMany(mappedBy = "program", fetch = FetchType.LAZY)
  private Collection<AdmissionApplication> admissionApplications;

  @OneToMany(mappedBy = "program", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<ProgramSubject> programSubjects;

  @OneToMany(mappedBy = "program", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<ProgramClass> programClasses;

  @OneToMany(mappedBy = "program", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<Student> student;

  @Column(nullable = false, length = 60)
  @ColumnTransformer(write = ColumnTransformers.TRIM)
  private String name;

  @Column(nullable = false)
  private String alias;

  @Column(nullable = false)
  @Builder.Default
  private boolean archive = false;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;
}
