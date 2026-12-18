package in.instello.module.invitation;

import in.instello.module.invitation.dto.AcceptInvitationRequest;
import in.instello.module.invitation.dto.AcceptInvitationResponse;
import in.instello.module.invitation.dto.InvitationPreviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/organizations/invitations")
@Tag(
    name = "organizations/invitations",
    description = "Accept an owner invitation and create an account")
@RequiredArgsConstructor
public class InvitationController {

  private final InvitationService invitationService;

  @GetMapping
  @Operation(operationId = "previewInvitation")
  public ResponseEntity<InvitationPreviewResponse> preview(@RequestParam String token) {
    return ResponseEntity.ok(invitationService.preview(token));
  }

  @PostMapping("/accept")
  @Operation(operationId = "acceptInvitation")
  public ResponseEntity<AcceptInvitationResponse> accept(
      @Valid @RequestBody AcceptInvitationRequest requestBody) {
    return ResponseEntity.ok(invitationService.accept(requestBody.token()));
  }
}
