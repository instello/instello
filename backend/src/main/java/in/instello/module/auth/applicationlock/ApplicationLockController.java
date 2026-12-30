package in.instello.module.auth.applicationlock;

import in.instello.module.auth.applicationlock.dto.ApplicationLockResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "auth/applicationLock",
    description = "Lock and activity operations for the current session")
@RestController
@RequestMapping("/auth/lock")
@RequiredArgsConstructor
public class ApplicationLockController {

  private final ApplicationLockService applicationLockService;

  @Operation(operationId = "getApplicationLockStatus", description = "Get application lock status")
  @GetMapping
  public ApplicationLockResponse status(HttpServletRequest request, Authentication authentication) {
    HttpSession session = request.getSession(true);
    return new ApplicationLockResponse(
        applicationLockService.isLocked(session),
        applicationLockService.isUnlockConfigured(authentication.getName()),
        applicationLockService.timeoutSeconds());
  }

  @Operation(operationId = "lockApplication", description = "Lock the application")
  @PostMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void lock(HttpServletRequest request, Authentication authentication) {
    applicationLockService.requireUnlockConfigured(authentication.getName());
    applicationLockService.lock(request.getSession(true));
  }

  @Operation(
      operationId = "recordApplicationActivity",
      description = "Record the application activity to decide weather to lock or not")
  @PostMapping("/activity")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void recordActivity(HttpServletRequest request) {
    applicationLockService.recordActivity(request.getSession(true));
  }
}
