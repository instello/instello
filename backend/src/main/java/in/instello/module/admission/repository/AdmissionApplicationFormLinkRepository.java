package in.instello.module.admission.repository;

import in.instello.module.admission.entity.AdmissionApplicationFormLink;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdmissionApplicationFormLinkRepository
    extends JpaRepository<AdmissionApplicationFormLink, String> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      "select formLink from AdmissionApplicationFormLink formLink "
          + "where formLink.tokenHash = :tokenHash")
  Optional<AdmissionApplicationFormLink> findByTokenHashForUpdate(
      @Param("tokenHash") String tokenHash);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      "select formLink from AdmissionApplicationFormLink formLink "
          + "where lower(formLink.email) = lower(:email)")
  Optional<AdmissionApplicationFormLink> findByEmailIgnoreCaseForUpdate(
      @Param("email") String email);

  @Query(
      "select formLink from AdmissionApplicationFormLink formLink "
          + "where formLink.tokenHash = :tokenHash")
  Optional<AdmissionApplicationFormLink> findByTokenHash(@Param("tokenHash") String tokenHash);
}
