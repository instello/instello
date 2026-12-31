package in.instello.module.auth.passkey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;

class PasskeyControllerTest {

  private static final String EMAIL = "owner@example.com";
  private static final Bytes USER_ID = new Bytes("user-handle".getBytes());
  private static final Bytes FIRST_CREDENTIAL_ID = new Bytes("credential-one".getBytes());
  private static final Bytes SECOND_CREDENTIAL_ID = new Bytes("credential-two".getBytes());

  private final PublicKeyCredentialUserEntityRepository userEntities =
      mock(PublicKeyCredentialUserEntityRepository.class);
  private final UserCredentialRepository credentials = mock(UserCredentialRepository.class);
  private final PasskeyController controller = new PasskeyController(userEntities, credentials);
  private final Authentication authentication =
      UsernamePasswordAuthenticationToken.authenticated(EMAIL, null, List.of());
  private final PublicKeyCredentialUserEntity userEntity =
      mock(PublicKeyCredentialUserEntity.class);
  private CredentialRecord firstCredential;
  private CredentialRecord secondCredential;

  @BeforeEach
  void setUp() {
    when(userEntity.getId()).thenReturn(USER_ID);
    when(userEntities.findByUsername(EMAIL)).thenReturn(userEntity);
    firstCredential = credential(FIRST_CREDENTIAL_ID, "Laptop passkey");
    secondCredential = credential(SECOND_CREDENTIAL_ID, "Phone passkey");
  }

  @Test
  void listsAllCredentialsForCurrentAccount() {
    when(credentials.findByUserId(USER_ID)).thenReturn(List.of(firstCredential, secondCredential));

    var result = controller.list(authentication);

    assertThat(result)
        .extracting("credentialId")
        .containsExactly(
            FIRST_CREDENTIAL_ID.toBase64UrlString(), SECOND_CREDENTIAL_ID.toBase64UrlString());
    assertThat(result).extracting("label").containsExactly("Laptop passkey", "Phone passkey");
  }

  @Test
  void accountWithoutPasskeysGetsAnEmptyList() {
    when(userEntities.findByUsername(EMAIL)).thenReturn(null);

    assertThat(controller.list(authentication)).isEmpty();
  }

  @Test
  void removesOneOwnedCredentialWhenAnotherPasskeyRemains() {
    when(credentials.findByCredentialId(FIRST_CREDENTIAL_ID)).thenReturn(firstCredential);
    when(credentials.findByUserId(USER_ID)).thenReturn(List.of(firstCredential, secondCredential));

    controller.delete(FIRST_CREDENTIAL_ID.toBase64UrlString(), authentication);

    verify(credentials).delete(FIRST_CREDENTIAL_ID);
  }

  @Test
  void rejectsRemovalOfLastPasskey() {
    when(credentials.findByCredentialId(FIRST_CREDENTIAL_ID)).thenReturn(firstCredential);
    when(credentials.findByUserId(USER_ID)).thenReturn(List.of(firstCredential));

    assertThatThrownBy(
            () -> controller.delete(FIRST_CREDENTIAL_ID.toBase64UrlString(), authentication))
        .isInstanceOf(ConflictException.class);
  }

  @Test
  void accountCannotRemoveAnotherUsersPasskey() {
    when(credentials.findByCredentialId(FIRST_CREDENTIAL_ID)).thenReturn(firstCredential);
    when(firstCredential.getUserEntityUserId()).thenReturn(new Bytes("other-user".getBytes()));

    assertThatThrownBy(
            () -> controller.delete(FIRST_CREDENTIAL_ID.toBase64UrlString(), authentication))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void malformedCredentialIdReturnsNotFound() {
    assertThatThrownBy(() -> controller.delete("not a base64 id", authentication))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  private static CredentialRecord credential(Bytes credentialId, String label) {
    CredentialRecord credential = mock(CredentialRecord.class);
    when(credential.getCredentialId()).thenReturn(credentialId);
    when(credential.getUserEntityUserId()).thenReturn(USER_ID);
    when(credential.getLabel()).thenReturn(label);
    when(credential.getCreated()).thenReturn(Instant.parse("2026-01-01T00:00:00Z"));
    when(credential.getLastUsed()).thenReturn(Instant.parse("2026-01-02T00:00:00Z"));
    return credential;
  }
}
