package in.instello.module.admissions.repository;

import in.instello.module.admissions.entity.AdmissionCasteCategory;
import in.instello.module.admissions.entity.AdmissionCasteCategory.Status;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdmissionCasteCategoryRepository
    extends JpaRepository<AdmissionCasteCategory, String> {
  Page<AdmissionCasteCategory> findByStatus(Status status, Pageable pageable);

  List<AdmissionCasteCategory> findByStatusAndCategoryIgnoreCase(
      Status status, String category, Pageable pageable);

  @Query(
      """
      select caste from AdmissionCasteCategory caste
      where caste.status = :status
        and (lower(caste.category) = lower(:identifier) or lower(caste.name) = lower(:identifier))
      """)
  List<AdmissionCasteCategory> findByCategoryOrName(
      @Param("identifier") String identifier, @Param("status") Status status, Pageable pageable);

  @Query(
      """
      select caste.name from AdmissionCasteCategory caste
      where caste.status = :status
      order by caste.name, caste.id
      """)
  List<String> findNamesByStatus(@Param("status") Status status);

  boolean existsByCategoryIgnoreCaseAndNameIgnoreCase(String category, String name);

  boolean existsByCategoryIgnoreCaseAndNameIgnoreCaseAndIdNot(
      String category, String name, String id);
}
