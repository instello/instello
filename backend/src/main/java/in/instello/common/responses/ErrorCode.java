package in.instello.common.responses;

/** Stable machine-readable codes returned in API problem responses. */
public enum ErrorCode {
  NOT_FOUND,
  CONFLICT,
  VALIDATION_FAILED,
  INVALID_CREDENTIALS,
  AUTHENTICATION_REQUIRED,
  APPLICATION_LOCKED,
  FORBIDDEN,
  RATE_LIMITED,
  BAD_REQUEST,
  INTERNAL_ERROR
}
