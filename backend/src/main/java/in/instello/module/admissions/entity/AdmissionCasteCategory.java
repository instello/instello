package in.instello.module.admissions.entity;

import in.instello.annotations.GeneratedCuid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "castes",
    uniqueConstraints =
        @UniqueConstraint(
            name = AdmissionCasteCategory.CATEGORY_NAME_CONSTRAINT,
            columnNames = {"category", "name"}))
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AdmissionCasteCategory {
  public static final String CATEGORY_NAME_CONSTRAINT = "uk_castes_category_name";

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @Column(nullable = false)
  private String category;

  @Column(nullable = false)
  private String name;

  private @Nullable String subName;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @ColumnDefault("'ACTIVE'")
  private Status status = Status.ACTIVE;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  public enum Status {
    ACTIVE,
    TOMBSTONED
  }
}
