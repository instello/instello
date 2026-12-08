package in.instello.module.student;

import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.programClass.ProgramClass;
import jakarta.persistence.LockModeType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository
    extends JpaRepository<Student, String>, JpaSpecificationExecutor<Student> {

  @FindByIdentifierQuery
  Optional<Student> findByIdentifier(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("programClass") ProgramClass programClass,
      @Param("identifier") String identifier);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @FindByIdentifierQuery
  Optional<Student> findByIdentifierForUpdate(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("programClass") ProgramClass programClass,
      @Param("identifier") String identifier);

  boolean existsByUsnIgnoreCaseAndInstitution(String usn, Institution institution);

  boolean existsByInstitutionAndPrimaryPhoneNumberAndIdNot(
      Institution institution, String primaryPhoneNumber, String studentId);

  @Query(
      """
      select student from Student student
      where student.institution = :institution
        and student.program = :program
        and student.programClass = :programClass
        and (student.id = :identifier or lower(student.usn) = lower(:identifier))
      """)
  @Retention(RetentionPolicy.RUNTIME)
  @interface FindByIdentifierQuery {}
}
