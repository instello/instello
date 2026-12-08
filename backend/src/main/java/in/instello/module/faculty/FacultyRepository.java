package in.instello.module.faculty;

import in.instello.module.institution.entity.Institution;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FacultyRepository
    extends JpaRepository<Faculty, String>, JpaSpecificationExecutor<Faculty> {
  Optional<Faculty> findByIdOrStaffIdAndInstitution(
      String id, String staffId, Institution institution);

  @Query(
      """
      select f from Faculty f
      where f.institution = :institution
        and (f.id = :identifier or f.staffId = :identifier)
      """)
  Optional<Faculty> findByIdOrStaffIdInInstitution(
      @Param("identifier") String identifier, @Param("institution") Institution institution);

  @Query(
      """
       SELECT CASE WHEN COUNT(f.id) > 0
             THEN true ELSE false END
                   from Faculty f
              WHERE f.email = :email
                     AND f.institution = :institution
      """)
  Boolean existsByEmailInInstitution(
      @Param("email") String email, @Param("institution") Institution institution);

  @Query(
      """
       SELECT CASE WHEN COUNT(f.id) > 0
             THEN true ELSE false END
                   from Faculty f
              WHERE f.primaryPhoneNumber = :primaryPhoneNumber
                     AND f.institution = :institution
      """)
  Boolean existsByPrimaryPhoneNumberInInstitution(
      @Param("primaryPhoneNumber") String primaryPhoneNumber, Institution institution);
}
