package in.instello.module.institution.repository;

import in.instello.module.institution.entity.Institution;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InstitutionRepository extends JpaRepository<Institution, String> {

  /** Find an institution by {@code id} or {@code slug} or {@code code} */
  @Query(
      """
      select ins from Institution ins
           where ins.id = :identifier or ins.slug = :identifier or ins.code = :identifier
      """)
  Optional<Institution> findByIdentifier(@Param("identifier") String identifier);

  boolean existsByAcademicPatternId(String patternId);

  @Query(
      """
      select distinct institution.academicPattern.id from Institution institution
      where institution.academicPattern.id in :patternIds
      """)
  Set<String> findReferencedAcademicPatternIds(@Param("patternIds") Collection<String> patternIds);
}
