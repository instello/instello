package in.instello.module.program;

import in.instello.module.institution.entity.Institution;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgramRepository
    extends JpaRepository<Program, String>, JpaSpecificationExecutor<Program> {
  @Query(
      """
      SELECT p FROM Program p
      WHERE p.institution = :institution AND (p.id = :identifier OR lower(p.alias) = lower(:identifier))
      """)
  Optional<Program> findByIdentifierInInstitution(
      @Param("identifier") String identifier, @Param("institution") Institution institution);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select program from Program program where program.id = :id")
  Optional<Program> lockById(@Param("id") String id);

  boolean existsByInstitutionAndAliasIgnoreCase(Institution institution, String alias);
}
