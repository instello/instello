package in.instello.security;

import in.instello.module.user.entity.User;
import in.instello.redis.RedisService;
import jakarta.servlet.http.HttpSession;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ApplicationLock {
  private static final String LOGIN = ApplicationLock.class.getName();
  private static final Duration LIFETIME = Duration.ofDays(7);
  private static final RedisScript<String> SCRIPT =
      RedisScript.of(new ClassPathResource("redis/application-lock.lua"), String.class);
  private final RedisService redis;

  public record Status(int timeoutMinutes, long remainingMillis, int generation) {
    public boolean locked() {
      return remainingMillis == 0;
    }
  }

  public void start(HttpSession session, User user) {
    session.setAttribute(LOGIN + ".user", user.getId());
    session.setAttribute(LOGIN + ".time", System.currentTimeMillis());
    session.setAttribute(LOGIN, UUID.randomUUID().toString());
    session.setMaxInactiveInterval((int) LIFETIME.toSeconds());
    Integer minutes = user.getLockTimeoutMinutes();
    transition(session, "start", minutes == null ? 10 : minutes);
  }

  public String userId(HttpSession session) {
    if (session.getAttribute(LOGIN + ".user") instanceof String id) return id;
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  }

  public void requireRecentLogin(HttpSession session) {
    if (!(session.getAttribute(LOGIN + ".time") instanceof Long time)
        || System.currentTimeMillis() - time > Duration.ofMinutes(5).toMillis()) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Sign in again to register a passkey");
    }
  }

  public String binding(HttpSession session, Status status) {
    return session.getAttribute(LOGIN) + ":" + status.generation();
  }

  public Status status(HttpSession session) {
    return transition(session, "status", 0);
  }

  public Status lock(HttpSession session) {
    return transition(session, "lock", 0);
  }

  public Status activity(HttpSession session) {
    return transition(session, "activity", 0);
  }

  public Status settings(HttpSession session, int minutes) {
    return transition(session, "settings", minutes);
  }

  public Status unlock(HttpSession session, Status locked) {
    return transition(session, "unlock", locked.generation());
  }

  private Status transition(HttpSession session, String action, int value) {
    Object login = session.getAttribute(LOGIN);
    if (login == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    String result =
        redis.execute(
            SCRIPT,
            List.of("app-lock:" + login),
            action,
            Integer.toString(value),
            Long.toString(LIFETIME.toSeconds()));
    if (result == null || result.equals("expired"))
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    if (result.equals("stale")) throw new ResponseStatusException(HttpStatus.CONFLICT);
    String[] fields = result.split(":");
    return new Status(
        Integer.parseInt(fields[0]), Long.parseLong(fields[1]), Integer.parseInt(fields[2]));
  }
}
