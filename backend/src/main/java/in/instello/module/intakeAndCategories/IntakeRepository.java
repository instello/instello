package in.instello.module.intakeAndCategories;

import in.instello.module.academicYear.AcademicYear;
import in.instello.module.institution.entity.Institution;
import in.instello.module.intakeAndCategories.entity.AdmissionCategory;
import in.instello.module.intakeAndCategories.entity.Intake;
import in.instello.module.program.Program;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IntakeRepository extends JpaRepository<Intake, String> {

  boolean existsByProgramAndAcademicYearAndAdmissionCategory(
      Program program, AcademicYear academicYear, AdmissionCategory admissionCategory);

  Optional<Intake> findByInstitutionAndProgramAndAcademicYearAndAdmissionCategory(
      Institution institution,
      Program program,
      AcademicYear academicYear,
      AdmissionCategory admissionCategory);

  boolean existsByInstitutionAndProgramAndAcademicYear(
      Institution institution, Program program, AcademicYear academicYear);

  @Query(
      """
      select intake from Intake intake
      join fetch intake.admissionCategory category
      where intake.institution = :institution
        and intake.program = :program
        and intake.academicYear = :academicYear
        and (:search = '' or locate(lower(:search), lower(category.name)) > 0)
      order by lower(category.name), intake.id
      """)
  List<Intake> listByProgramAndAcademicYear(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("academicYear") AcademicYear academicYear,
      @Param("search") String search);
}
