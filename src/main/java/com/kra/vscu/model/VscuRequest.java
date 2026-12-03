package com.kra.vscu.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;

/** JSON request body for a VSCU web-service operation. Field names follow the KRA VSCU v2.0 specification. */
public final class VscuRequest {
    private final JsonObject body;

    public VscuRequest(JsonObject body) {
        this.body = Objects.requireNonNull(body, "body").deepCopy();
    }

    public JsonObject toJson() { return body.deepCopy(); }

    public static VscuRequest of(JsonObject body) { return new VscuRequest(body); }

    public static VscuRequest from(JsonElement body) {
        if (body == null || !body.isJsonObject()) {
            throw new IllegalArgumentException("Request body must be a JSON object");
        }
        return new VscuRequest(body.getAsJsonObject());
    }
}
