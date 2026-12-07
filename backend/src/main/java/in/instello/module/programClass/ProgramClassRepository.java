package in.instello.module.programClass;

import in.instello.module.institution.entity.Institution;
import in.instello.module.program.Program;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgramClassRepository
    extends JpaRepository<ProgramClass, String>, JpaSpecificationExecutor<ProgramClass> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select pc from ProgramClass pc where pc.id = :id")
  Optional<ProgramClass> findForBatchUpdate(@Param("id") String id);

  @Query(
      """
          SELECT pc FROM ProgramClass pc
          WHERE pc.institution = :institution
            AND pc.program = :program
            AND (pc.id = :id OR lower(pc.alias) = lower(:alias))
      """)
  Optional<ProgramClass> findByIdOrAliasInInstitution(
      @Param("id") String id,
      @Param("alias") String alias,
      @Param("institution") Institution institution,
      @Param("program") Program program);

  @Query(
      """
          SELECT CASE WHEN COUNT(pc) > 0 THEN true ELSE false END FROM ProgramClass pc
          WHERE lower(pc.name) = :name
            AND pc.institution = :institution
            AND pc.program = :program
      """)
  boolean existsByNameInProgramAndInstitution(
      @Param("name") String name,
      @Param("program") Program program,
      @Param("institution") Institution institution);

  @Query(
      """
          SELECT CASE WHEN COUNT(pc) > 0 THEN true ELSE false END FROM ProgramClass pc
          WHERE lower(pc.alias) = :alias
            AND pc.institution = :institution
            AND pc.program = :program
      """)
  boolean existsByAliasInProgramAndInstitution(
      @Param("alias") String alias,
      @Param("program") Program program,
      @Param("institution") Institution institution);
}
