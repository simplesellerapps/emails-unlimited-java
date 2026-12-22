package com.emailingunlimited;

/** The API problem detail may contain personal data. It is excluded from the exception message. */
public final class ApiException extends RuntimeException {
    public final int status;
    public final String code;
    public final String detail;
    public final String idempotencyKey;
    public final Long retryAfter;

    ApiException(int status, String code, String detail, String key, Long retryAfter, Throwable cause) {
        super("Emailing Unlimited: " + code + " (HTTP " + status + ")", cause);
        this.status = status;
        this.code = code;
        this.detail = detail;
        this.idempotencyKey = key;
        this.retryAfter = retryAfter;
    }
}
