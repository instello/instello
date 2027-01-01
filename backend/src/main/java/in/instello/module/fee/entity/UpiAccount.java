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
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "upi_accounts")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpiAccount {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "bank_account_id", nullable = false, updatable = false)
  private BankAccount bankAccount;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false, length = 120)
  private String key;

  @Column(nullable = false, length = 255)
  private String upiId;

  @Column(length = 32)
  private @Nullable String upiNumber;

  @Column(columnDefinition = "TEXT")
  private @Nullable String qrImageUrl;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private Status status = Status.ACTIVE;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by", nullable = false, updatable = false)
  private User createdBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "updated_by")
  private @Nullable User updatedBy;

  @Column private @Nullable Instant archivedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "archived_by")
  private @Nullable User archivedBy;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  public enum Status {
    ACTIVE,
    ARCHIVED
  }

  @PrePersist
  @PreUpdate
  private void deriveKey() {
    key = name.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }
}
