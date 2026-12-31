package in.instello.module.auth;

import in.instello.module.auth.dto.CsrfTokenResponse;
import in.instello.module.auth.dto.OtpRequest;
import in.instello.module.auth.dto.VerifyOtpRequest;
import in.instello.module.auth.otp.OtpService;
import in.instello.security.SessionAuthenticator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "auth", description = "Authentication operations for all users")
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

  private final SecurityContextRepository securityContextRepository;
  private final OtpService otpService;
  private final SessionAuthenticator sessionAuthenticator;

  @PostMapping("/otp")
  @Operation(operationId = "requestLoginOtp", description = "Request a sign-in OTP")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void requestOtp(@Valid @RequestBody OtpRequest body) {
    otpService.requestLoginOtp(body.email());
  }

  @PostMapping("/verify-otp")
  @Operation(
      operationId = "verifyLoginOtp",
      description = "Verify a sign-in OTP and create a session")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void verifyOtp(
      @Valid @RequestBody VerifyOtpRequest body,
      HttpServletRequest request,
      HttpServletResponse response) {
    var user = otpService.verifyLoginOtp(body.email(), body.code());
    sessionAuthenticator.authenticate(request, response, user);
  }

  @GetMapping("/csrf-token")
  @Operation(operationId = "getCsrfToken", description = "Get a CSRF token for this session")
  public ResponseEntity<CsrfTokenResponse> getCsrfToken(CsrfToken csrfToken) {
    return ResponseEntity.ok(
        new CsrfTokenResponse(
            csrfToken.getToken(), csrfToken.getHeaderName(), csrfToken.getParameterName()));
  }

  @PostMapping("/logout")
  @Operation(operationId = "logout", description = "End the current authenticated session")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void logout(
      HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
    SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();
    logoutHandler.setSecurityContextRepository(securityContextRepository);
    logoutHandler.logout(request, response, authentication);
  }
}
