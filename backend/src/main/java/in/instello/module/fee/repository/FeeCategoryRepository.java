package in.instello.module.fee.repository;

import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Status;
import in.instello.module.fee.entity.FeeCategory.Type;
import in.instello.module.institution.entity.Institution;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeeCategoryRepository extends JpaRepository<FeeCategory, String> {

  @Query(
      """
      select category from FeeCategory category
      where category.institution = :institution
        and (:identifier = category.id or lower(category.key) = lower(:identifier))
      order by case when category.id = :identifier then 0 else 1 end
      """)
  Optional<FeeCategory> findByInstitutionAndIdentifier(
      @Param("institution") Institution institution, @Param("identifier") String identifier);

  @Query(
      """
      select category from FeeCategory category
      where category.institution = :institution
        and (:identifier = category.id or lower(category.key) = lower(:identifier))
      order by case when category.id = :identifier then 0 else 1 end
      """)
  List<FeeCategory> findAllByInstitutionAndIdentifier(
      @Param("institution") Institution institution, @Param("identifier") String identifier);

  Optional<FeeCategory>
      findFirstByInstitutionAndNameIgnoreCaseAndTypeAndStatusOrderByTombstonedAtDesc(
          Institution institution, String name, Type type, Status status);

  boolean existsByInstitutionAndNameIgnoreCaseAndTypeAndStatus(
      Institution institution, String name, Type type, Status status);

  boolean existsByInstitutionAndNameIgnoreCaseAndTypeAndStatusAndIdNot(
      Institution institution, String name, Type type, Status status, String id);

  @Query(
      """
      select category from FeeCategory category
      where category.institution = :institution
        and (:status is null or category.status = :status)
        and (:type is null or category.type = :type)
        and (:search is null or lower(category.name) like :search)
      order by lower(category.name), category.id
      """)
  Page<FeeCategory> search(
      @Param("institution") Institution institution,
      @Param("status") @Nullable Status status,
      @Param("type") @Nullable Type type,
      @Param("search") @Nullable String search,
      Pageable pageable);
}
