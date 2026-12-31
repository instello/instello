package in.instello.module.institution.repository;

import in.instello.module.institution.entity.InstitutionMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstitutionMemberRepository extends JpaRepository<InstitutionMember, String> {

  boolean existsByUser_IdAndInstitution_Id(String userId, String institutionId);
}
