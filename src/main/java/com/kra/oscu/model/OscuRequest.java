package com.kra.oscu.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;

/** A JSON payload sent to an OSCU endpoint. Use the field names from the KRA specification. */
public final class OscuRequest {
    private final JsonObject body;

    public OscuRequest(JsonObject body) {
        this.body = Objects.requireNonNull(body, "body").deepCopy();
    }

    public JsonObject toJson() { return body.deepCopy(); }

    public static OscuRequest of(JsonObject body) { return new OscuRequest(body); }

    public static OscuRequest from(JsonElement body) {
        if (body == null || !body.isJsonObject()) throw new IllegalArgumentException("Request body must be a JSON object");
        return new OscuRequest(body.getAsJsonObject());
    }
}
