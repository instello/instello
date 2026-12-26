package in.instello.security;

import in.instello.common.responses.ApiProblemDetails;
import in.instello.common.responses.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
final class ApplicationLockFilter extends OncePerRequestFilter {
  private static final Set<String> ALLOWED =
      Set.of(
          "GET /v1/auth/csrf-token", "GET /v1/auth/lock/status",
          "POST /v1/auth/lock", "POST /v1/auth/logout",
          "POST /v1/auth/unlock/options", "POST /v1/auth/unlock/verify");
  private final ApplicationLock locks;
  private final ApiErrorWriter errors;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    var session = request.getSession(false);
    if (session != null
        && session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY)
            != null) {
      ApplicationLock.Status status;
      try {
        status = locks.status(session);
      } catch (ResponseStatusException expired) {
        session.invalidate();
        SecurityContextHolder.clearContext();
        errors.write(
            request,
            response,
            401,
            ApiProblemDetails.of(
                401,
                ErrorCode.AUTHENTICATION_REQUIRED,
                "Sign in again",
                request.getRequestURI(),
                null));
        return;
      }
      String path = request.getRequestURI().substring(request.getContextPath().length());
      if (status.locked() && !ALLOWED.contains(request.getMethod() + " " + path)) {
        errors.write(
            request,
            response,
            423,
            ApiProblemDetails.of(
                423,
                ErrorCode.APPLICATION_LOCKED,
                "Unlock your application to continue",
                path,
                null));
        return;
      }
    }
    chain.doFilter(request, response);
  }
}
