package in.instello.security;

import in.instello.module.auth.applicationlock.ApplicationLockService;
import in.instello.module.user.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

/** Establishes an authenticated, session-backed security context for the current request. */
@Component
@RequiredArgsConstructor
public class SessionAuthenticator {

  private final SecurityContextRepository securityContextRepository;
  private final ApplicationLockService applicationLockService;

  /**
   * The principal is the user's email, which controllers read via {@code Authentication#getName()}.
   */
  public void authenticate(HttpServletRequest request, HttpServletResponse response, User user) {
    var roles = user.getAuthorities();
    var authorities =
        roles == null
            ? List.<GrantedAuthority>of()
            : roles.stream().map(role -> role.getAuthority().toGrantedAuthority()).toList();
    UsernamePasswordAuthenticationToken authentication =
        UsernamePasswordAuthenticationToken.authenticated(user.getEmail(), null, authorities);

    var session = request.getSession(true);
    request.changeSessionId();
    applicationLockService.initialize(session);

    SecurityContext context = SecurityContextHolder.getContextHolderStrategy().createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.getContextHolderStrategy().setContext(context);
    securityContextRepository.saveContext(context, request, response);
  }
}
