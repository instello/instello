package in.instello.module.studentBatch;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.student.Student;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "student_batches",
    check = {
      @CheckConstraint(name = "ck_student_batches_num_idx_positive", constraint = "num_idx > 0")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudentBatch {

  private static final int[] ROMAN_VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
  private static final String[] ROMAN_SYMBOLS = {
    "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"
  };

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private @Nullable String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "program_class_id", nullable = false, updatable = false)
  private ProgramClass programClass;

  @OneToMany(mappedBy = "batch", fetch = FetchType.LAZY)
  private List<Student> students = new ArrayList<>();

  @Column(nullable = false)
  private int numIdx;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status = Status.ACTIVE;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private @Nullable Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  public StudentBatch(ProgramClass programClass, int numIdx) {
    this.programClass = programClass;
    this.numIdx = numIdx;
  }

  void changeStatus(Status status) {
    if (this.status == Status.TOMBSTONE && status != Status.TOMBSTONE) {
      throw new IllegalStateException("A tombstoned batch cannot change status");
    }
    this.status = status;
  }

  void renumber(int numIdx) {
    this.numIdx = numIdx;
  }

  public String getDisplayName() {
    return switch (programClass.getBatchDisplaySequence()) {
      case NUMBERING -> Integer.toString(numIdx);
      case ALPHABETICAL -> alphabeticalLabel(numIdx);
      case ROMAN -> romanLabel(numIdx);
    };
  }

  private static String alphabeticalLabel(int index) {
    StringBuilder label = new StringBuilder();
    while (index > 0) {
      index--;
      label.append((char) ('A' + index % 26));
      index /= 26;
    }
    return label.reverse().toString();
  }

  private static String romanLabel(int index) {
    if (index < 1 || index > 3999) {
      throw new IllegalStateException("Roman batch indexes must be between 1 and 3999");
    }

    StringBuilder label = new StringBuilder();
    for (int position = 0; position < ROMAN_VALUES.length; position++) {
      int value = ROMAN_VALUES[position];
      label.append(ROMAN_SYMBOLS[position].repeat(index / value));
      index %= value;
    }
    return label.toString();
  }

  public enum Status {
    ACTIVE,
    DELETION_PENDING,
    TOMBSTONE
  }
}
