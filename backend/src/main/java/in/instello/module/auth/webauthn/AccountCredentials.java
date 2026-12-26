package in.instello.module.auth.webauthn;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.webauthn.api.*;
import org.springframework.security.web.webauthn.management.*;

/** Request-local Spring repositories expose only the authenticated account's persisted keys. */
record AccountCredentials(
    Authentication auth,
    Bytes handle,
    List<Passkey> keys,
    MapUserCredentialRepository credentials,
    WebAuthnRelyingPartyOperations operations) {
  static AccountCredentials create(
      Authentication auth,
      String userId,
      List<Passkey> keys,
      String rpId,
      String origin,
      @Nullable Bytes challenge) {
    Bytes handle = new Bytes(userId.getBytes(StandardCharsets.UTF_8));
    var users = new MapPublicKeyCredentialUserEntityRepository();
    users.save(
        ImmutablePublicKeyCredentialUserEntity.builder()
            .name(auth.getName())
            .displayName(auth.getName())
            .id(handle)
            .build());
    var credentials = new MapUserCredentialRepository();
    for (var key : keys) {
      credentials.save(
          ImmutableCredentialRecord.builder()
              .credentialId(Bytes.fromBase64(key.getId()))
              .credentialType(PublicKeyCredentialType.PUBLIC_KEY)
              .userEntityUserId(handle)
              .publicKey(new ImmutablePublicKeyCose(key.getPublicKey()))
              .attestationObject(
                  new Bytes(java.util.Objects.requireNonNull(key.getAttestationObject())))
              .signatureCount(key.getSignatureCount())
              .transports(Set.of(AuthenticatorTransport.INTERNAL))
              .label("Instello")
              .build());
    }
    var rp = PublicKeyCredentialRpEntity.builder().id(rpId).name("Instello").build();
    var operations = new Webauthn4JRelyingPartyOperations(users, credentials, rp, Set.of(origin));
    operations.setCustomizeCreationOptions(
        builder -> {
          builder
              .timeout(Duration.ofSeconds(90))
              .authenticatorSelection(
                  AuthenticatorSelectionCriteria.builder()
                      .authenticatorAttachment(AuthenticatorAttachment.PLATFORM)
                      .userVerification(UserVerificationRequirement.REQUIRED)
                      .build());
          if (challenge != null) builder.challenge(challenge);
        });
    operations.setCustomizeRequestOptions(
        builder -> {
          builder
              .timeout(Duration.ofSeconds(90))
              .userVerification(UserVerificationRequirement.REQUIRED);
          if (challenge != null) builder.challenge(challenge);
        });
    return new AccountCredentials(auth, handle, keys, credentials, operations);
  }

  PublicKeyCredentialCreationOptions registrationOptions() {
    return operations.createPublicKeyCredentialCreationOptions(() -> auth);
  }

  PublicKeyCredentialRequestOptions unlockOptions() {
    return operations.createCredentialRequestOptions(() -> auth);
  }

  Passkey authenticate(PublicKeyCredential<AuthenticatorAssertionResponse> response) {
    var id = response.getRawId();
    Bytes suppliedHandle = response.getResponse().getUserHandle();
    if (suppliedHandle != null && !handle.equals(suppliedHandle)) {
      throw new IllegalArgumentException("Unexpected user handle");
    }
    var key =
        keys.stream()
            .filter(k -> k.getId().equals(id.toBase64UrlString()))
            .findFirst()
            .orElseThrow(IllegalArgumentException::new);
    var verified =
        operations.authenticate(new RelyingPartyAuthenticationRequest(unlockOptions(), response));
    var updated = credentials.findByCredentialId(id);
    if (!handle.equals(verified.getId()) || updated == null)
      throw new IllegalArgumentException("Unexpected account");
    long count = updated.getSignatureCount();
    if (key.getSignatureCount() > 0 && count <= key.getSignatureCount()) {
      throw new IllegalArgumentException("Invalid signature counter");
    }
    key.setSignatureCount(count);
    return key;
  }
}
