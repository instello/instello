package in.instello.module.academicYear;

import in.instello.module.institution.entity.Institution;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AcademicYearRepository
    extends JpaRepository<AcademicYear, String>, JpaSpecificationExecutor<AcademicYear> {

  @Query(
      """
      select ay from AcademicYear ay
      where ay.institution = :institution
        and (ay.id = :identifier or cast(ay.academicYear as string) = :identifier)
      order by case when ay.id = :identifier then 0
                    when cast(ay.academicYear as string) = :identifier then 1
                    else 2 end
      """)
  List<AcademicYear> findByIdentifier(
      @Param("institution") Institution institution, @Param("identifier") String identifier);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from Institution i where i.id = :institution")
  Optional<Institution> lockInstitution(@Param("institution") Institution institution);

  List<AcademicYear> findAllByInstitutionAndStatusIn(
      Institution institution, List<AcademicYear.Status> statuses);

  boolean existsByInstitutionAndAcademicYear(Institution institution, int academicYear);

  boolean existsByInstitutionAndLabel(Institution institution, String label);

  boolean existsByInstitutionAndLabelAndIdNot(
      Institution institution, String label, String academicYearId);
}
