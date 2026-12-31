package in.instello.module.auth.passkey;

import in.instello.common.exceptions.ConflictException;
import in.instello.common.exceptions.ResourceNotFoundException;
import in.instello.module.auth.passkey.dto.PasskeyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "auth/passkeys", description = "Application lock's passkeys operations")
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/passkeys")
public class PasskeyController {

  private final PublicKeyCredentialUserEntityRepository userEntities;
  private final UserCredentialRepository credentials;

  @GetMapping
  @Operation(
      operationId = "listPasskeys",
      description = "List passkeys registered to the current account")
  public List<PasskeyResponse> list(Authentication authentication) {
    var userEntity = userEntities.findByUsername(authentication.getName());
    if (userEntity == null) {
      return List.of();
    }

    return credentials.findByUserId(userEntity.getId()).stream()
        .map(PasskeyController::response)
        .toList();
  }

  @DeleteMapping("/{credentialId}")
  @Operation(
      operationId = "deletePasskey",
      description = "Delete a passkey from the current account")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String credentialId, Authentication authentication) {
    Bytes id;
    try {
      id = Bytes.fromBase64(credentialId);
    } catch (IllegalArgumentException exception) {
      throw new ResourceNotFoundException("Passkey not found");
    }

    CredentialRecord credential = credentials.findByCredentialId(id);
    var userEntity = userEntities.findByUsername(authentication.getName());
    if (credential == null
        || userEntity == null
        || !credential.getUserEntityUserId().equals(userEntity.getId())) {
      throw new ResourceNotFoundException("Passkey not found");
    }

    if (credentials.findByUserId(userEntity.getId()).size() == 1) {
      throw new ConflictException("A passkey is required to unlock an application lock");
    }

    credentials.delete(id);
  }

  private static PasskeyResponse response(CredentialRecord credential) {
    return new PasskeyResponse(
        credential.getCredentialId().toBase64UrlString(),
        credential.getLabel(),
        credential.getCreated(),
        credential.getLastUsed());
  }
}
