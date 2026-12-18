package in.instello.module.auth.otp;

public enum OtpPurpose {
  LOGIN("login"),
  EMAIL_VERIFICATION("email_verification");

  private final String key;

  OtpPurpose(String key) {
    this.key = key;
  }

  public String key() {
    return key;
  }
}
