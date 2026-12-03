package com.kra.vscu.model;

import com.google.gson.JsonElement;

/** Common response envelope returned by VSCU. Endpoint-specific fields are available in {@code data}. */
public record VscuResponse(String resultCd, String resultMsg, String resultDt, JsonElement data) {
    public boolean succeeded() { return "000".equals(resultCd); }
}
