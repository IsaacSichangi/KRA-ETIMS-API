package com.kra.oscu.client;

/** Thrown when KRA responds with a non-2xx HTTP status. */
public final class OscuHttpException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;
    public OscuHttpException(int statusCode, String responseBody) {
        super("OSCU HTTP request failed with status " + statusCode + (responseBody == null || responseBody.isBlank() ? "" : ": " + responseBody));
        this.statusCode = statusCode; this.responseBody = responseBody;
    }
    public int statusCode() { return statusCode; }
    public String responseBody() { return responseBody; }
}
