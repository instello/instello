package in.instello.security;

import in.instello.common.responses.ApiProblemDetails;
import in.instello.common.responses.ErrorCode;
import in.instello.module.auth.applicationlock.ApplicationLockService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class ApplicationLockFilter extends OncePerRequestFilter {

  private static final String PASSKEY_AUTHENTICATION_OPTIONS = "/webauthn/authenticate/options";
  private static final String PASSKEY_AUTHENTICATION = "/login/webauthn";

  private final ApplicationLockService applicationLockService;
  private final ApiErrorWriter apiErrorWriter;
  private final SecurityContextRepository securityContextRepository;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication == null || !isAuthenticated(authentication)) {
      filterChain.doFilter(request, response);
      return;
    }

    HttpSession session = request.getSession(false);
    if (session == null) {
      filterChain.doFilter(request, response);
      return;
    }

    boolean locked = applicationLockService.isLocked(session);
    boolean passkeyConfigured = applicationLockService.isUnlockConfigured(authentication.getName());
    Object lastActivity = session.getAttribute(ApplicationLockService.LAST_ACTIVITY_ATTRIBUTE);
    if (!locked && passkeyConfigured) {
      if (lastActivity == null) {
        applicationLockService.recordActivity(session);
      } else if (applicationLockService.hasExpired(session, System.currentTimeMillis())) {
        applicationLockService.lock(session);
      }
    }

    locked = applicationLockService.isLocked(session);
    String path = pathWithinApplication(request);
    if (locked && !isAllowedWhileLocked(request.getMethod(), path)) {
      int status = HttpStatus.LOCKED.value();
      apiErrorWriter.write(
          request,
          response,
          status,
          ApiProblemDetails.of(
              status, ErrorCode.APPLICATION_LOCKED, "Application is locked", path, null));
      return;
    }

    filterChain.doFilter(request, response);

    if (HttpMethod.POST.matches(request.getMethod()) && path.equals("/webauthn/register")) {
      applicationLockService.recordActivity(session);
    }

    if (isPasskeyAuthentication(request.getMethod(), path)) {
      finishPasskeyAuthentication(request, response, session, authentication, locked);
    }
  }

  private void finishPasskeyAuthentication(
      HttpServletRequest request,
      HttpServletResponse response,
      HttpSession session,
      Authentication previousAuthentication,
      boolean wasLocked) {
    Authentication authenticated = SecurityContextHolder.getContext().getAuthentication();
    if (wasLocked) {
      if (authenticated != null
          && isAuthenticated(authenticated)
          && authenticated != previousAuthentication
          && sameUser(authenticated.getName(), previousAuthentication.getName())) {
        applicationLockService.unlock(session);
        restoreAuthentication(previousAuthentication, request, response);
      } else {
        restoreAuthentication(previousAuthentication, request, response);
      }
      return;
    }

    if (authenticated != null
        && isAuthenticated(authenticated)
        && authenticated != previousAuthentication) {
      var normalizedAuthentication =
          UsernamePasswordAuthenticationToken.authenticated(
              authenticated.getName(), null, authenticated.getAuthorities());
      SecurityContext context =
          SecurityContextHolder.getContextHolderStrategy().createEmptyContext();
      context.setAuthentication(normalizedAuthentication);
      SecurityContextHolder.getContextHolderStrategy().setContext(context);
      saveContext(request, response);
    }
  }

  private void restoreAuthentication(
      Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
    SecurityContext context = SecurityContextHolder.getContextHolderStrategy().createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.getContextHolderStrategy().setContext(context);
    saveContext(request, response);
  }

  private void saveContext(HttpServletRequest request, HttpServletResponse response) {
    securityContextRepository.saveContext(SecurityContextHolder.getContext(), request, response);
  }

  private static boolean isAuthenticated(Authentication authentication) {
    return authentication.isAuthenticated()
        && !(authentication instanceof AnonymousAuthenticationToken);
  }

  private static boolean sameUser(String left, String right) {
    return left.equalsIgnoreCase(right);
  }

  private static boolean isPasskeyAuthentication(String method, String path) {
    return HttpMethod.POST.matches(method) && path.equals(PASSKEY_AUTHENTICATION);
  }

  private static boolean isAllowedWhileLocked(String method, String path) {
    return (HttpMethod.GET.matches(method)
            && (isVersionedAuthPath(path, "/auth/lock")
                || isVersionedAuthPath(path, "/auth/csrf-token")))
        || (HttpMethod.POST.matches(method)
            && (path.equals(PASSKEY_AUTHENTICATION_OPTIONS)
                || path.equals(PASSKEY_AUTHENTICATION)
                || isVersionedAuthPath(path, "/auth/logout")));
  }

  private static boolean isVersionedAuthPath(String path, String suffix) {
    int versionEnd = path.indexOf('/', 1);
    return path.equals(suffix)
        || (path.startsWith("/v") && versionEnd > 1 && path.substring(versionEnd).equals(suffix));
  }

  private static String pathWithinApplication(HttpServletRequest request) {
    String requestUri = request.getRequestURI();
    String contextPath = request.getContextPath();
    String path = requestUri.substring(contextPath.length());
    return path.isEmpty() ? "/" : path;
  }
}
