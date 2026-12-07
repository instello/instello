package in.instello.module.student;

import in.instello.annotations.GeneratedCuid;
import in.instello.common.address.Address;
import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.subjectBatch.StudentBatch;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "students",
    check =
        @CheckConstraint(
            name = "ck_students_parent_primary_phone",
            constraint =
                "father_primary_phone_number IS NOT NULL OR mother_primary_phone_number IS NOT"
                    + " NULL"),
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_students_institution_usn",
          columnNames = {"institution_id", "usn"}),
      @UniqueConstraint(
          name = "uk_students_institution_email",
          columnNames = {"institution_id", "email"}),
      @UniqueConstraint(
          name = "uk_students_institution_primary_phone",
          columnNames = {"institution_id", "primary_phone_number"})
    })
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Student {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "program_id", nullable = false, updatable = false)
  private Program program;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "program_class_id", nullable = false)
  private ProgramClass programClass;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "batch_id")
  private @Nullable StudentBatch batch;

  @Column(nullable = false, length = 30)
  private String usn;

  @Column(nullable = false, length = 60)
  private String firstName;

  @Column(nullable = false, length = 60)
  private String lastName;

  @Column(nullable = false)
  private String email;

  @Embedded private Address address;

  @Column(nullable = false, length = 60)
  private String fatherName;

  @Column(length = 15)
  private @Nullable String fatherPrimaryPhoneNumber;

  @Column(length = 15)
  private @Nullable String fatherSecondaryPhoneNumber;

  @Column(nullable = false, length = 60)
  private String motherName;

  @Column(length = 15)
  private @Nullable String motherPrimaryPhoneNumber;

  @Column(length = 15)
  private @Nullable String motherSecondaryPhoneNumber;

  @Column(nullable = false, length = 15)
  private String primaryPhoneNumber;

  @Column(length = 15)
  private @Nullable String secondaryPhoneNumber;

  private @Nullable String profilePhoto;

  @Builder.Default
  @Column(nullable = false)
  private boolean active = true;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  @PrePersist
  @PreUpdate
  private void validateBatchAssignment() {
    if (batch == null) {
      return;
    }

    ProgramClass assignedClass = programClass;
    ProgramClass batchClass = batch.getProgramClass();
    @Nullable String batchClassId = batchClass.getId();
    if (assignedClass != batchClass
        && (batchClassId == null || !batchClassId.equals(assignedClass.getId()))) {
      throw new IllegalStateException("Student batch must belong to the student's assigned class");
    }
  }
}
