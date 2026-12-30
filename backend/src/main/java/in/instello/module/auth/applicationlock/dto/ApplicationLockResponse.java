package in.instello.module.auth.applicationlock.dto;

public record ApplicationLockResponse(
    boolean locked, boolean webAuthnConfigured, long inactivityTimeoutSeconds) {}
