package in.instello.module.auth.webauthn;

import in.instello.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "webauthn_credentials", indexes = @Index(columnList = "user_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Passkey {
  @Id
  @Column(length = 1400)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  private byte[] publicKey;

  // Registrations made before Spring Security WebAuthn have no attestation.
  @Column(name = "attestation_object")
  private byte @org.jspecify.annotations.Nullable [] attestationObject;

  @Setter private long signatureCount;
  @Version private Long version;

  Passkey(String id, User user, byte[] key, byte[] attestationObject, long count) {
    this.id = id;
    this.user = user;
    this.publicKey = key;
    this.attestationObject = attestationObject;
    this.signatureCount = count;
  }
}
