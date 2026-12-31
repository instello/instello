package in.instello.module.fee.entity;

import in.instello.annotations.GeneratedCuid;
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
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "fee_plan_components")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeePlanComponent {

  @Id
  @GeneratedCuid
  @Column(length = 24, nullable = false, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "fee_plan_id", nullable = false, updatable = false)
  private FeePlan feePlan;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by_id", nullable = false, updatable = false)
  private User createdBy;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "fee_type_id", nullable = false)
  private FeeType feeType;

  @Column(name = "fee_type_name_snapshot", nullable = false, length = 120)
  private String feeTypeNameSnapshot;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal amount;

  @Column(name = "display_order", nullable = false)
  private int displayOrder;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private Status status = Status.ACTIVE;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tombstoned_by")
  private @Nullable User tombstonedBy;

  private @Nullable Instant tombstonedAt;

  @Column(nullable = false)
  private Instant createdAt;

  public enum Status {
    ACTIVE,
    TOMBSTONED
  }
}
