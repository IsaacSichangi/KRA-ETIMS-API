package com.kra.vscu.client;

/** Thrown when the local VSCU web service responds with a non-2xx HTTP status. */
public final class VscuHttpException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;

    public VscuHttpException(int statusCode, String responseBody) {
        super("VSCU HTTP request failed with status " + statusCode
                + (responseBody == null || responseBody.isBlank() ? "" : ": " + responseBody));
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int statusCode() { return statusCode; }
    public String responseBody() { return responseBody; }
}
