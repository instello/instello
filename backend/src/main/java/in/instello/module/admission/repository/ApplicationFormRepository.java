package in.instello.module.admission.repository;

import in.instello.module.admission.entity.ApplicationForm;
import in.instello.module.admission.entity.ApplicationForm.Status;
import in.instello.module.admission.entity.FieldGroup;
import in.instello.module.institution.entity.Institution;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationFormRepository extends JpaRepository<ApplicationForm, String> {

  @Query(
      """
      select formField from ApplicationForm formField
      where formField.institution = :institution
        and formField.fieldGroup = :group
        and (formField.id = :identifier or formField.key = :identifier)
      order by case when formField.id = :identifier then 0 else 1 end
      """)
  List<ApplicationForm> findByIdentifier(
      @Param("institution") Institution institution,
      @Param("group") FieldGroup group,
      @Param("identifier") String identifier);

  Optional<ApplicationForm> findByInstitutionAndKey(Institution institution, String key);

  boolean existsByInstitutionAndNameIgnoreCaseAndStatus(
      Institution institution, String name, Status status);

  boolean existsByInstitutionAndNameIgnoreCaseAndStatusAndIdNot(
      Institution institution, String name, Status status, String id);

  @Query(
      """
      select formField from ApplicationForm formField
      where formField.institution = :institution
        and formField.fieldGroup = :group
        and formField.status in :statuses
      order by formField.displayOrder, formField.id
      """)
  List<ApplicationForm> listByGroup(
      @Param("institution") Institution institution,
      @Param("group") FieldGroup group,
      @Param("statuses") Collection<Status> statuses);

  @Query(
      """
      select formField from ApplicationForm formField
      join fetch formField.fieldGroup fieldGroup
      where formField.institution = :institution
        and fieldGroup.status = :groupStatus
        and formField.status = :fieldStatus
      order by fieldGroup.displayOrder, formField.displayOrder, formField.id
      """)
  List<ApplicationForm> findActiveFieldsByInstitution(
      @Param("institution") Institution institution,
      @Param("groupStatus") FieldGroup.Status groupStatus,
      @Param("fieldStatus") Status fieldStatus);

  boolean existsByFieldGroupAndDisplayOrder(FieldGroup fieldGroup, int displayOrder);
}
