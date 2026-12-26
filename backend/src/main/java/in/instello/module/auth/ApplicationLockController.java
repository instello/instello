package in.instello.module.auth;

import in.instello.module.user.repository.UserRepository;
import in.instello.security.ApplicationLock;
import in.instello.security.ApplicationLock.Status;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class ApplicationLockController {
  private final ApplicationLock locks;
  private final UserRepository users;

  public record Settings(@Min(1) @Max(60) int timeoutMinutes) {}

  @GetMapping("/lock/status")
  public Status lockStatus(HttpSession session) {
    return locks.status(session);
  }

  @PostMapping("/lock")
  public Status lockApplication(HttpSession session) {
    return locks.lock(session);
  }

  @PostMapping("/lock/activity")
  public Status recordActivity(HttpSession session) {
    return locks.activity(session);
  }

  @Transactional
  @PatchMapping("/lock/settings")
  public Status updateLockSettings(
      HttpSession session, Authentication auth, @Valid @RequestBody Settings settings) {
    var user =
        users
            .findByEmailIgnoreCase(auth.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    Status status = locks.settings(session, settings.timeoutMinutes());
    if (!status.locked()) user.setLockTimeoutMinutes(settings.timeoutMinutes());
    return status;
  }
}
