package in.instello.module.accessRequest;

import in.instello.common.responses.PageResponse;
import in.instello.config.web.ApiVersions;
import in.instello.module.accessRequest.dto.AccessRequestDetail;
import in.instello.module.accessRequest.dto.AccessRequestSummary;
import in.instello.module.accessRequest.dto.ApproveAccessRequestRequest;
import in.instello.module.accessRequest.dto.CreateAccessRequestRequest;
import in.instello.module.accessRequest.dto.CreateAccessRequestResponse;
import in.instello.module.accessRequest.dto.RejectAccessRequestRequest;
import in.instello.module.accessRequest.dto.UpdateAccessRequestRequest;
import in.instello.module.accessRequest.entity.AccessRequestStatus;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/access-requests")
@Tag(name = "accessRequests")
public class AccessRequestController {

  private final AccessRequestService accessRequestService;

  public AccessRequestController(AccessRequestService accessRequestService) {
    this.accessRequestService = accessRequestService;
  }

  @PostMapping
  public ResponseEntity<CreateAccessRequestResponse> submit(
      @Valid @RequestBody CreateAccessRequestRequest requestBody, HttpServletRequest request) {

    CreateAccessRequestResponse response =
        accessRequestService.submit(requestBody, request.getRemoteAddr());

    URI location =
        ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/v{version}/access-requests/{id}")
            .buildAndExpand(ApiVersions.V1, response.id())
            .toUri();

    return ResponseEntity.status(HttpStatus.CREATED)
        .header(HttpHeaders.LOCATION, location.toString())
        .body(response);
  }

  @GetMapping
  public ResponseEntity<PageResponse<AccessRequestSummary>> list(
      @RequestParam(required = false) AccessRequestStatus status,
      @RequestParam(required = false) String search,
      @ParameterObject
          @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(accessRequestService.list(status, search, pageable));
  }

  @GetMapping("/{id}")
  public ResponseEntity<AccessRequestDetail> get(@PathVariable String id) {
    return ResponseEntity.ok(accessRequestService.get(id));
  }

  @PatchMapping("/{id}")
  public ResponseEntity<AccessRequestDetail> update(
      @PathVariable String id,
      @Valid @RequestBody UpdateAccessRequestRequest requestBody,
      Authentication authentication) {
    return ResponseEntity.ok(
        accessRequestService.update(id, requestBody, authentication.getName()));
  }

  @PostMapping("/{id}/reject")
  public ResponseEntity<AccessRequestDetail> reject(
      @PathVariable String id,
      @Valid @RequestBody RejectAccessRequestRequest requestBody,
      Authentication authentication) {
    return ResponseEntity.ok(
        accessRequestService.reject(id, requestBody.reason(), authentication.getName()));
  }

  @PostMapping("/{id}/approve")
  public ResponseEntity<AccessRequestDetail> approve(
      @PathVariable String id,
      @Valid @RequestBody(required = false) ApproveAccessRequestRequest requestBody,
      Authentication authentication) {
    return ResponseEntity.ok(
        accessRequestService.approve(id, requestBody, authentication.getName()));
  }

  @PostMapping("/{id}/resend-invitation")
  public ResponseEntity<AccessRequestDetail> resendInvitation(
      @PathVariable String id, Authentication authentication) {
    return ResponseEntity.ok(accessRequestService.resendInvitation(id, authentication.getName()));
  }
}
