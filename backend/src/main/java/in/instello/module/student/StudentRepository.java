package in.instello.module.student;

import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.programClass.ProgramClass;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository
    extends JpaRepository<Student, String>, JpaSpecificationExecutor<Student> {

  @Query(
      """
      select case when count(student) > 0 then true else false end
      from Student student
      where student.institution = :institution
        and lower(student.usn) = lower(:usn)
      """)
  boolean existsByUsnInInstitution(
      @Param("usn") String usn, @Param("institution") Institution institution);

  @Query(
      """
      select student from Student student
      where student.institution = :institution
        and (student.id = :id or lower(student.usn) = lower(:usn))
      """)
  Optional<Student> findByIdOrUsnInInstitution(
      @Param("id") String id,
      @Param("usn") String usn,
      @Param("institution") Institution institution);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      select student from Student student
      where student.institution = :institution
        and student.program = :program
        and student.programClass = :programClass
        and (student.id = :identifier or lower(student.usn) = lower(:identifier))
      """)
  Optional<Student> findByIdOrUsn(
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("programClass") ProgramClass programClass,
      @Param("identifier") String identifier);

  boolean existsByUsnIgnoreCaseAndIdNotAndInstitution(
      String usn, String studentId, Institution institution);

  boolean existsByInstitutionAndEmailAndIdNot(
      Institution institution, String email, String studentId);

  boolean existsByInstitutionAndPrimaryPhoneNumberAndIdNot(
      Institution institution, String primaryPhoneNumber, String studentId);
}
