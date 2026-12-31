package in.instello.module.fee.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.institution.entity.Institution;
import in.instello.module.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "fee_categories")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeeCategory {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by_id", nullable = false)
  private User createdBy;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(name = "key", nullable = false, length = 120)
  private String key;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private Type type;

  @Builder.Default
  @Column(name = "is_system", nullable = false)
  private boolean system = false;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private Status status = Status.ACTIVE;

  private @Nullable Instant tombstonedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tombstoned_by")
  private @Nullable User tombstonedBy;

  @Column(nullable = false)
  private Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  public enum Type {
    ACADEMICS,
    HOSTEL,
    TRANSPORTATION,
    OTHERS
  }

  public enum Status {
    ACTIVE,
    TOMBSTONED
  }

  @PrePersist
  @PreUpdate
  private void deriveKey() {
    key = name.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }
}
