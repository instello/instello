package in.instello.module.auth.webauthn;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface PasskeyRepository extends JpaRepository<Passkey, String> {
  boolean existsByUserIdAndAttestationObjectIsNotNull(String userId);

  List<Passkey> findByUserIdAndAttestationObjectIsNotNull(String userId);
}
