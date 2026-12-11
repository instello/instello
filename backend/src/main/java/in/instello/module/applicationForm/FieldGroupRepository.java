package in.instello.module.applicationForm;

import in.instello.module.applicationForm.entity.ApplicationForm;
import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.applicationForm.entity.FieldGroup.Status;
import in.instello.module.institution.entity.Institution;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FieldGroupRepository extends JpaRepository<FieldGroup, String> {

  boolean existsByInstitutionAndNameIgnoreCaseAndStatus(
      Institution institution, String name, Status status);

  @Query(
      """
      select fieldGroup from FieldGroup fieldGroup
      where fieldGroup.institution = :institution
        and (fieldGroup.id = :identifier or fieldGroup.key = :identifier)
      order by case when fieldGroup.id = :identifier then 0 else 1 end
      """)
  List<FieldGroup> findByIdentifier(
      @Param("institution") Institution institution, @Param("identifier") String identifier);

  Optional<FieldGroup> findByInstitutionAndKey(Institution institution, String key);

  boolean existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
      Institution institution, String name, Status status, String id);

  Optional<FieldGroup> findByInstitutionAndDisplayOrder(Institution institution, int displayOrder);

  Page<FieldGroup> findByInstitutionAndStatus(
      Institution institution, Status status, Pageable pageable);

  Page<FieldGroup> findByInstitution(Institution institution, Pageable pageable);

  @Query(
      """
      select (count(formField) > 0)
      from ApplicationForm formField
      where formField.fieldGroup = :fieldGroup
        and formField.status <> :retiredStatus
      """)
  boolean hasFieldsOtherThanStatus(
      @Param("fieldGroup") FieldGroup fieldGroup,
      @Param("retiredStatus") ApplicationForm.Status retiredStatus);
}
