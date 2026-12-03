package com.kra.json;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/** Small helper for constructing Gson JSON objects from alternating names and values. */
public final class JsonObjects {
    private static final Gson GSON = new Gson();

    private JsonObjects() { }

    /**
     * Creates a JSON object from alternating field names and values. Values may be strings,
     * numbers, booleans, nulls, collections, maps, or Gson JSON elements.
     */
    public static JsonObject of(Object... nameValues) {
        if (nameValues.length % 2 != 0) {
            throw new IllegalArgumentException("Supply alternating field names and values");
        }
        JsonObject object = new JsonObject();
        for (int i = 0; i < nameValues.length; i += 2) {
            if (!(nameValues[i] instanceof String name)) {
                throw new IllegalArgumentException("JSON field names must be strings");
            }
            object.add(name, GSON.toJsonTree(nameValues[i + 1]));
        }
        return object;
    }
}
