package in.instello.module.admission.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import in.instello.utils.ColumnTransformers;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "application_form",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_application_form_institution_key",
          columnNames = {"institution_id", "key"}),
      @UniqueConstraint(
          name = "uk_application_form_group_display_order",
          columnNames = {"group_id", "display_order"})
    })
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationForm {
  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "group_id", nullable = false, updatable = false)
  private FieldGroup fieldGroup;

  @Column(nullable = false)
  private String key;

  @Column(nullable = false)
  @ColumnTransformer(write = ColumnTransformers.TRIM)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private FieldType fieldType;

  @Builder.Default
  @JdbcTypeCode(SqlTypes.ARRAY)
  @Column(nullable = false, columnDefinition = "varchar[]")
  @ColumnDefault("'{}'::varchar[]")
  private List<String> options = new ArrayList<>();

  @Column(nullable = false)
  private boolean required;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status = Status.ACTIVE;

  @Column(nullable = false)
  private int displayOrder;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  private @Nullable Instant tombstonedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tombstoned_by")
  private @Nullable User tombstonedBy;

  @OneToMany(mappedBy = "fieldId", fetch = FetchType.LAZY)
  private List<ApplicationAnswer> answers;

  public enum FieldType {
    DIGIT,
    DOUBLE,
    ALPHABETS,
    SINGLE_SELECT,
    MULTI_SELECT
  }

  public enum Status {
    ACTIVE,
    TOMBSTONE
  }
}
