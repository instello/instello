package in.instello.module.fee.repository;

import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlanComponent;
import in.instello.module.fee.entity.FeePlanComponent.Status;
import in.instello.module.fee.entity.FeeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeePlanComponentRepository extends JpaRepository<FeePlanComponent, String> {

  boolean existsByFeePlanAndFeeTypeAndStatus(FeePlan plan, FeeType feeType, Status status);

  Optional<FeePlanComponent> findFirstByFeePlanAndFeeTypeAndStatusOrderByTombstonedAtDesc(
      FeePlan plan, FeeType feeType, Status status);

  Optional<FeePlanComponent> findByIdAndFeePlan(String id, FeePlan plan);

  List<FeePlanComponent> findByFeePlanAndFeeType_Key(FeePlan plan, String feeTypeKey);

  List<FeePlanComponent> findByFeePlanAndStatusOrderByDisplayOrderAscIdAsc(
      FeePlan plan, Status status);

  @Query(
      """
      select component.feePlan.id as feePlanId, count(component.id) as feeTypeCount
      from FeePlanComponent component
      where component.feePlan.id in :feePlanIds
        and component.status = :status
      group by component.feePlan.id
      """)
  List<PlanFeeTypeCount> countActiveFeeTypesByPlanIds(
      @Param("feePlanIds") List<String> feePlanIds, @Param("status") Status status);

  interface PlanFeeTypeCount {
    String getFeePlanId();

    long getFeeTypeCount();
  }
}
