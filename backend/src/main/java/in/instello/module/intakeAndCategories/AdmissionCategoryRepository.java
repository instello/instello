package in.instello.module.intakeAndCategories;

import in.instello.module.academicYear.AcademicYear;
import in.instello.module.institution.entity.Institution;
import in.instello.module.intakeAndCategories.entity.AdmissionCategory;
import in.instello.module.program.Program;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdmissionCategoryRepository extends JpaRepository<AdmissionCategory, String> {
  Optional<AdmissionCategory> findByInstitutionAndNameIgnoreCase(
      Institution institution, String name);

  boolean existsByInstitutionAndNameIgnoreCaseAndIdNot(
      Institution institution, String name, String id);

  Optional<AdmissionCategory> findByInstitutionAndId(Institution institution, String id);

  @Query(
      """
      select category from AdmissionCategory category
      where category.institution = :institution
        and (:includeAll = true or category.archive = :archived)
        and (:search = '' or locate(lower(:search), lower(category.name)) > 0)
      order by lower(category.name), category.id
      """)
  List<AdmissionCategory> listByInstitution(
      @Param("institution") Institution institution,
      @Param("search") String search,
      @Param("archived") boolean archived,
      @Param("includeAll") boolean includeAll);

  @Query(
      """
      select category from AdmissionCategory category
      where category.institution = :institution
        and category.archive = false
        and (:search = '' or locate(lower(:search), lower(category.name)) > 0)
        and not exists (
          select 1 from Intake intake
          where intake.institution = :institution
            and intake.program = :program
            and intake.academicYear = :academicYear
            and intake.admissionCategory = category
        )
      order by lower(category.name), category.id
      """)
  List<AdmissionCategory> listUnassignedForIntake(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("academicYear") AcademicYear academicYear,
      @Param("search") String search);
}
