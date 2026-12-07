package in.instello.module.programClass;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.academicPattern.entity.AcademicStage;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.student.Student;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "program_classes",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_program_class_and_program_name",
          columnNames = {"program_id", "academic_stage_id", "name"}),
      @UniqueConstraint(
          name = ProgramClass.UNIQUE_PROGRAM_CLASS_PROGRAM_ALIAS,
          columnNames = {"program_id", "alias"})
    },
    check =
        @CheckConstraint(
            name = "ck_program_class_alias_lowercase",
            constraint = "alias = lower(alias)"))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProgramClass {

  public static final String UNIQUE_PROGRAM_CLASS_PROGRAM_ALIAS = "uk_program_class_program_alias";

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
  @JoinColumn(name = "academic_stage_id", nullable = false)
  private AcademicStage academicStage;

  @OneToMany(mappedBy = "programClass", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Collection<Student> student;

  @Column(nullable = false, length = 30)
  private String name;

  @Column(nullable = false, length = 30)
  private String alias;

  @Builder.Default
  @Column(nullable = false, options = "DEFAULT false")
  private boolean batchesEnabled = false;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, options = "DEFAULT 'NUMBERING'")
  private BatchDisplaySequence batchDisplaySequence = BatchDisplaySequence.NUMBERING;

  @Builder.Default
  @Column(nullable = false, options = "DEFAULT 1")
  private int firstBatchNumIdx = 1;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  public enum BatchDisplaySequence {
    NUMBERING,
    ALPHABETICAL,
    ROMAN
  }
}
