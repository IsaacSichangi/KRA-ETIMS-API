package com.kra.oscu.model;

import com.google.gson.JsonElement;

/** Common KRA response envelope. Endpoint-specific data is available in {@code data}. */
public record ApiResponse(String resultCd, String resultMsg, String resultDt, JsonElement data) {
    public boolean succeeded() { return "000".equals(resultCd); }
}
