package in.instello.module.fee.repository;

import in.instello.module.fee.entity.FeePlan;
import in.instello.module.fee.entity.FeePlanRevision;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeePlanRevisionRepository extends JpaRepository<FeePlanRevision, String> {

  Page<FeePlanRevision> findByFeePlanOrderByCreatedAtDescIdDesc(FeePlan feePlan, Pageable pageable);

  Optional<FeePlanRevision> findByIdAndFeePlan(String id, FeePlan feePlan);
}
