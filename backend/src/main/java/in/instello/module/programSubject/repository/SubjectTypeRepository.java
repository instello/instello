package in.instello.module.programSubject.repository;

import in.instello.module.institution.entity.Institution;
import in.instello.module.programSubject.entity.SubjectType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubjectTypeRepository
    extends JpaRepository<SubjectType, String>, JpaSpecificationExecutor<SubjectType> {
  @Query(
      """
          SELECT st FROM SubjectType st
          WHERE (st.id = :identifier OR lower(trim(st.name)) = :identifier)
          AND st.institution = :institution
      """)
  Optional<SubjectType> findByIdOrNameInInstitution(
      @Param("identifier") String identifier, @Param("institution") Institution institution);

  @Query(
      """
      select st from SubjectType st
      where st.institution = :institution and lower(trim(st.name)) = lower(trim(:name))
      """)
  List<SubjectType> findByNormalizedName(
      @Param("institution") Institution institution, @Param("name") String name);
}
