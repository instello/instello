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
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "bank_and_upi_revisions")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BankAndUPiRevisions {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "institution_id", nullable = false, updatable = false)
  private Institution institution;

  @Enumerated(EnumType.STRING)
  @Column(name = "resource_type", nullable = false, length = 24, updatable = false)
  private ResourceType resourceType;

  @Column(name = "resource_id", nullable = false, length = 24, updatable = false)
  private String resourceId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24, updatable = false)
  private Action action;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "actor_id", nullable = false, updatable = false)
  private User actor;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "before_values", nullable = false, columnDefinition = "jsonb", updatable = false)
  private Map<String, Object> beforeValues;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "after_values", nullable = false, columnDefinition = "jsonb", updatable = false)
  private Map<String, Object> afterValues;

  @CreationTimestamp
  @Column(name = "occurred_at", nullable = false, updatable = false)
  private Instant occurredAt;

  public enum ResourceType {
    BANK_ACCOUNT,
    UPI_ACCOUNT
  }

  public enum Action {
    CREATE,
    UPDATE,
    ARCHIVE,
    UNARCHIVE
  }
}
