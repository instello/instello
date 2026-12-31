package in.instello.module.fee.entity;

import in.instello.annotations.GeneratedCuid;
import in.instello.module.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "fee_plan_revisions")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FeePlanRevision {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "fee_plan_id", nullable = false, updatable = false)
  private FeePlan feePlan;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "fee_type_id", nullable = false, updatable = false)
  private FeeType feeType;

  @Column(name = "fee_type_name_snapshot", nullable = false, length = 120, updatable = false)
  private String feeTypeNameSnapshot;

  @Column(name = "old_value", nullable = false, precision = 12, scale = 2, updatable = false)
  private BigDecimal oldValue;

  @Column(name = "new_value", nullable = false, precision = 12, scale = 2, updatable = false)
  private BigDecimal newValue;

  @Column(name = "update_remarks", nullable = false, columnDefinition = "TEXT", updatable = false)
  private String updateRemarks;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "updated_by", nullable = false, updatable = false)
  private User updatedBy;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;
}
