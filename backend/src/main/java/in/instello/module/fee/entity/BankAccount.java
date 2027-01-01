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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
    name = "bank_accounts",
    uniqueConstraints =
        @UniqueConstraint(
            name = BankAccount.UNIQUE_INSTITUTION_ACCOUNT_NUMBER,
            columnNames = {"institution_id", "account_number"}))
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankAccount {

  public static final String UNIQUE_INSTITUTION_ACCOUNT_NUMBER =
      "uk_bank_account_institution_number";

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @Column(nullable = false, length = 120)
  private String bankName;

  @Column(nullable = false, length = 160)
  private String accountHolderName;

  @Column(nullable = false, length = 64)
  private String accountNumber;

  @Column(nullable = false, length = 11)
  private String ifsc;

  @Column(nullable = false, length = 32)
  private String type;

  @Column(nullable = false, length = 120)
  private String branchName;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String address;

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

  private @Nullable Instant archivedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "archived_by")
  private @Nullable User archivedBy;

  @OneToMany(mappedBy = "bankAccount", fetch = FetchType.LAZY)
  private Collection<UpiAccount> upiAccounts;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp private @Nullable Instant updatedAt;

  public enum Status {
    ACTIVE,
    ARCHIVED
  }
}
