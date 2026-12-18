package in.instello.module.invitation.repository;

import in.instello.module.invitation.entity.Invitation;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface InvitationRepository extends JpaRepository<Invitation, String> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  List<Invitation> findByAccessRequestIdAndAcceptedAtIsNullAndRevokedAtIsNull(
      String accessRequestId);

  Optional<Invitation> findFirstByAccessRequestIdOrderByCreatedAtDesc(String accessRequestId);

  Optional<Invitation> findByTokenHash(String tokenHash);

  Optional<Invitation> findFirstByEmailAndAcceptedAtIsNullAndRevokedAtIsNullOrderByCreatedAtDesc(
      String email);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Invitation> findByIdAndEmailAndAcceptedAtIsNullAndRevokedAtIsNull(
      String id, String email);

  List<Invitation> findByAcceptedAtIsNotNull();
}
