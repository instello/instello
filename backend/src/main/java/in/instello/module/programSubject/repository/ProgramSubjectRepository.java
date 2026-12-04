package in.instello.module.programSubject.repository;

import in.instello.module.institution.entity.Institution;
import in.instello.module.programSubject.entity.ProgramSubject;
import in.instello.module.programSubject.entity.SubjectType;
import in.instello.module.subjectCatalog.Subject;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgramSubjectRepository
    extends JpaRepository<ProgramSubject, String>, JpaSpecificationExecutor<ProgramSubject> {
  @Override
  @EntityGraph(attributePaths = {"subject", "subjectType"})
  Page<ProgramSubject> findAll(@Nullable Specification<ProgramSubject> spec, Pageable pageable);

  interface SubjectTypeUsage {
    String getSubjectTypeId();

    long getProgramSubjectCount();
  }

  @Query(
      """
      select ps.subjectType.id as subjectTypeId, count(ps) as programSubjectCount
      from ProgramSubject ps
      where ps.institution = :institution and ps.subjectType.id in :subjectTypeIds
      group by ps.subjectType.id
      """)
  List<SubjectTypeUsage> countBySubjectTypeIds(
      @Param("institution") Institution institution,
      @Param("subjectTypeIds") List<String> subjectTypeIds);

  long countByInstitutionAndSubjectType(Institution institution, SubjectType subjectType);

  @EntityGraph(attributePaths = {"subject", "subjectType"})
  @Query(
      """
       SELECT st FROM ProgramSubject st
       WHERE st.institution = :institution
       AND (
       st.id = :id
       OR st.subject.name = TRIM(LOWER(:name)))
      """)
  Optional<ProgramSubject> findByIdOrNameInInstitution(
      @Param("id") String id,
      @Param("name") String name,
      @Param("institution") Institution institution);

  boolean existsBySubjectAndSubjectType(Subject subject, SubjectType subjectType);
}
