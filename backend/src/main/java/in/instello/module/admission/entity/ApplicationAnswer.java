package in.instello.module.admission.entity;

import in.instello.annotations.GeneratedCuid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "admission_application_field_answers",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_admission_application_field_answer_application_field",
            columnNames = {"application_id", "field_id"}),
    check =
        @jakarta.persistence.CheckConstraint(
            name = ApplicationAnswer.CK_ANSWER_VALUE_PRESENT,
            constraint =
                "answer_text IS NOT NULL OR answer_number IS NOT NULL OR answer_values IS NOT"
                    + " NULL"))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationAnswer {

  public static final String CK_ANSWER_VALUE_PRESENT = "ck_application_answer_value_present";

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "application_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_application_answer_application"))
  @OnDelete(action = OnDeleteAction.RESTRICT)
  private AdmissionApplication applicationId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "field_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_application_answer_field"))
  @OnDelete(action = OnDeleteAction.RESTRICT)
  private ApplicationForm fieldId;

  @Column(columnDefinition = "TEXT")
  private @Nullable String answerText;

  private @Nullable BigDecimal answerNumber;

  @JdbcTypeCode(SqlTypes.ARRAY)
  @Column(name = "answer_values", columnDefinition = "text[]")
  private @Nullable List<String> answerValues;

  @Column(name = "field_type_snapshot", nullable = false, length = 32)
  private String fieldTypeSnapshot;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant submittedAt;
}
