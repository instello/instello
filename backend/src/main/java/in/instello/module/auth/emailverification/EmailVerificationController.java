package in.instello.module.auth.emailverification;

import in.instello.module.auth.emailverification.dto.EmailOtpRequest;
import in.instello.module.auth.emailverification.dto.VerifyEmailRequest;
import in.instello.security.SessionAuthenticator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth/email-verification")
@Tag(name = "auth/email-verification", description = "Verify an account email with a one-time code")
public class EmailVerificationController {

  private final EmailVerificationService emailVerificationService;

  private final SessionAuthenticator sessionAuthenticator;

  @PostMapping("/otp")
  @Operation(operationId = "emailVerificationResendOtp")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void resendOtp(@Valid @RequestBody EmailOtpRequest requestBody) {
    emailVerificationService.resendOtp(requestBody.email());
  }

  @PostMapping("/verify")
  @Operation(operationId = "emailVerificationVerifyOtp")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void verify(
      @Valid @RequestBody VerifyEmailRequest requestBody,
      HttpServletRequest request,
      HttpServletResponse response) {
    var user = emailVerificationService.verify(requestBody.email(), requestBody.code());
    sessionAuthenticator.authenticate(request, response, user);
  }
}
