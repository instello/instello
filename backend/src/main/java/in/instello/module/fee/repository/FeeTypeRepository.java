package in.instello.module.fee.repository;

import in.instello.module.fee.entity.FeeType;
import in.instello.module.fee.entity.FeeType.Status;
import in.instello.module.institution.entity.Institution;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeeTypeRepository extends JpaRepository<FeeType, String> {

  @Query(
      """
      select feeType from FeeType feeType
      where feeType.institution = :institution
        and (feeType.id = :identifier or lower(feeType.key) = lower(:identifier))
      order by case when feeType.id = :identifier then 0 else 1 end, feeType.id
      """)
  List<FeeType> findByInstitutionAndIdentifier(
      @Param("institution") Institution institution, @Param("identifier") String identifier);

  Optional<FeeType> findFirstByInstitutionAndNameIgnoreCaseAndStatusOrderByTombstonedAtDesc(
      Institution institution, String name, Status status);

  boolean existsByInstitutionAndNameIgnoreCaseAndStatus(
      Institution institution, String name, Status status);

  boolean existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
      Institution institution, String name, Status status, String id);

  @Query(
      """
      select feeType from FeeType feeType
      where feeType.institution = :institution
        and (:status is null or feeType.status = :status)
        and (:search is null or lower(feeType.name) like :search)
      order by lower(feeType.name), feeType.id
      """)
  Page<FeeType> search(
      @Param("institution") Institution institution,
      @Param("status") @Nullable Status status,
      @Param("search") @Nullable String search,
      Pageable pageable);
}
