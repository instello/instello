package in.instello.module.student;

import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import in.instello.module.programClass.ProgramClass;
import in.instello.module.subjectBatch.StudentBatch;
import jakarta.persistence.LockModeType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
  @Query(
      """
      select student from Student student
      where student.programClass = :programClass
        and student.institution = :institution
        and student.program = :program
        and student.active = true
        and (:unassignedOnly = false or student.batch is null)
        and (:firstPage = true or student.usn > :lastUsn
          or (student.usn = :lastUsn and student.id > :lastId))
      order by student.usn asc, student.id asc
      """)
  List<Student> findStudentsForDistribution(
      @Param("programClass") ProgramClass programClass,
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("unassignedOnly") boolean unassignedOnly,
      @Param("firstPage") boolean firstPage,
      @Param("lastUsn") String lastUsn,
      @Param("lastId") String lastId,
      Pageable pageable);

  @Query(
      """
      select count(student) from Student student
      where student.programClass = :programClass
        and student.institution = :institution
        and student.program = :program
        and student.active = true
        and (:unassignedOnly = false or student.batch is null)
      """)
  long countStudentsForDistribution(
      @Param("programClass") ProgramClass programClass,
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("unassignedOnly") boolean unassignedOnly);

  @Query(
      """
      select student from Student student
      where student.programClass = :programClass
        and student.institution = :institution
        and student.program = :program
        and student.batch = :batch
      order by student.usn asc
      """)
  Page<Student> findAssignedStudents(
      @Param("programClass") ProgramClass programClass,
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("batch") StudentBatch batch,
      Pageable pageable);

  long countByBatch(StudentBatch batch);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      select student from Student student
      where student.programClass = :programClass
        and student.institution = :institution
        and student.program = :program
        and (student.id in :ids or lower(student.usn) in :usns)
      order by student.id
      """)
  List<Student> findSelectedStudentsForUpdate(
      @Param("programClass") ProgramClass programClass,
      @Param("institution") Institution institution,
      @Param("program") Program program,
      @Param("ids") List<String> ids,
      @Param("usns") List<String> usns);

  @Query(
      """
      select student from Student student
      where student.programClass = :programClass
        and student.institution = :institution
        and student.program = :program
        and student.batch is null
      order by student.usn asc
      """)
  Page<Student> findUnassignedStudents(
      @Param("programClass") ProgramClass programClass,
      @Param("institution") Institution institution,
      @Param("program") Program program,
      Pageable pageable);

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
