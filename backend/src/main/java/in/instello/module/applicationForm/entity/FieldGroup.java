package in.instello.module.applicationForm.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import in.instello.utils.ColumnTransformers;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Collection;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "application_form_groups",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_application_form_group_institution_key",
          columnNames = {"institution_id", "key"}),
      @UniqueConstraint(
          name = "uk_application_form_group_institution_display_order",
          columnNames = {"institution_id", "display_order"})
    })
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FieldGroup {
  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @Column(nullable = false)
  private String key;

  @OneToMany(mappedBy = "fieldGroup", fetch = FetchType.LAZY)
  private Collection<ApplicationForm> applicationForm;

  @Column(nullable = false)
  @ColumnTransformer(write = ColumnTransformers.TRIM)
  private String name;

  @Column(length = 2000)
  private @Nullable String description;

  @Column(nullable = false)
  private int displayOrder;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status = Status.ACTIVE;

  @Column(nullable = false)
  private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  private @Nullable Instant tombstonedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tombstoned_by")
  private @Nullable User tombstonedBy;

  @PrePersist
  private void initializeCreatedAt() {
    createdAt = Instant.now();
  }

  public enum Status {
    ACTIVE,
    TOMBSTONE
  }
}
