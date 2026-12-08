package in.instello.module.organization.repository;

import in.instello.module.organization.entity.Organization;
import in.instello.module.user.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, String> {
  Optional<Organization> findByCreatedByAndEmail(User createdBy, String email);
}
