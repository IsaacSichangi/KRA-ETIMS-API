package com.kra.oscu.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import com.kra.oscu.model.ApiResponse;
import com.kra.oscu.model.OscuRequest;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Objects;

/** Synchronous JSON client for the KRA OSCU endpoints documented in specification v2.0. */
public final class OscuClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    public static final URI PRODUCTION = URI.create("https://etims-api.kra.go.ke/etims-api/");
    public static final URI SANDBOX = URI.create("https://etims-api-sbx.kra.go.ke/etims-api/");

    public enum Endpoint {
        DEVICE_VERIFICATION("selectInitOsdcInfo"), CODE_LIST("selectCodeList"), CUSTOMER("selectCustomer"), NOTICE_LIST("selectNoticeList"),
        ITEM_CLASS_LIST("selectItemClsList"), ITEM_SAVE("saveItem"), ITEM_LIST("selectItemList"), BRANCH_LIST("selectBhfList"),
        BRANCH_CUSTOMER_SAVE("saveBhfCustomer"), BRANCH_USER_SAVE("saveBhfUser"), BRANCH_INSURANCE_SAVE("saveBhfInsurance"), IMPORT_ITEM_LIST("selectImportItemList"),
        IMPORT_ITEM_UPDATE("updateImportItem"), SALES_SAVE("saveTrnsSalesOsdc"), PURCHASE_SALES_LIST("selectTrnsPurchaseSalesList"),
        PURCHASE_SAVE("insertTrnsPurchase"), STOCK_MOVE_LIST("selectStockMoveList"), STOCK_IO_SAVE("insertStockIO"), STOCK_MASTER_SAVE("saveStockMaster");
        private final String path;
        Endpoint(String path) { this.path = path; }
        public String path() { return path; }
    }

    private final URI baseUri;
    private final OkHttpClient http;
    private final Gson gson;

    public OscuClient(URI baseUri) {
        this(baseUri, new OkHttpClient.Builder().callTimeout(Duration.ofSeconds(30)).build(), new Gson());
    }

    public OscuClient(URI baseUri, OkHttpClient http, Gson gson) {
        String normalized = Objects.requireNonNull(baseUri, "baseUri").toString();
        this.baseUri = URI.create(normalized.endsWith("/") ? normalized : normalized + "/");
        this.http = Objects.requireNonNull(http); this.gson = Objects.requireNonNull(gson);
    }

    public ApiResponse call(Endpoint endpoint, OscuRequest request) throws IOException {
        Objects.requireNonNull(endpoint); Objects.requireNonNull(request);
        Request httpRequest = new Request.Builder()
                .url(baseUri.resolve(endpoint.path()).toString())
                .header("Accept", "application/json")
                .post(RequestBody.create(gson.toJson(request.toJson()), JSON))
                .build();
        try (Response response = http.newCall(httpRequest).execute()) {
            String responseBody = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) throw new OscuHttpException(response.code(), responseBody);
            try {
                JsonElement parsed = JsonParser.parseString(responseBody);
                if (!parsed.isJsonObject()) throw new IOException("KRA response must be a JSON object");
                JsonObject root = parsed.getAsJsonObject();
                return new ApiResponse(text(root, "resultCd"), text(root, "resultMsg"), text(root, "resultDt"), root.get("data"));
            } catch (JsonParseException e) {
                throw new IOException("Unable to parse KRA JSON response", e);
            }
        }
    }

    private static String text(JsonObject root, String name) {
        JsonElement value = root.get(name);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    public ApiResponse verifyDevice(OscuRequest r) throws IOException { return call(Endpoint.DEVICE_VERIFICATION, r); }
    public ApiResponse getCodes(OscuRequest r) throws IOException { return call(Endpoint.CODE_LIST, r); }
    public ApiResponse getCustomer(OscuRequest r) throws IOException { return call(Endpoint.CUSTOMER, r); }
    public ApiResponse getNotices(OscuRequest r) throws IOException { return call(Endpoint.NOTICE_LIST, r); }
    public ApiResponse getItemClassifications(OscuRequest r) throws IOException { return call(Endpoint.ITEM_CLASS_LIST, r); }
    public ApiResponse saveItem(OscuRequest r) throws IOException { return call(Endpoint.ITEM_SAVE, r); }
    public ApiResponse getItems(OscuRequest r) throws IOException { return call(Endpoint.ITEM_LIST, r); }
    public ApiResponse getBranches(OscuRequest r) throws IOException { return call(Endpoint.BRANCH_LIST, r); }
    public ApiResponse saveBranchCustomers(OscuRequest r) throws IOException { return call(Endpoint.BRANCH_CUSTOMER_SAVE, r); }
    public ApiResponse saveBranchUsers(OscuRequest r) throws IOException { return call(Endpoint.BRANCH_USER_SAVE, r); }
    public ApiResponse saveBranchInsurance(OscuRequest r) throws IOException { return call(Endpoint.BRANCH_INSURANCE_SAVE, r); }
    public ApiResponse getImportedItems(OscuRequest r) throws IOException { return call(Endpoint.IMPORT_ITEM_LIST, r); }
    public ApiResponse updateImportedItems(OscuRequest r) throws IOException { return call(Endpoint.IMPORT_ITEM_UPDATE, r); }
    public ApiResponse saveSales(OscuRequest r) throws IOException { return call(Endpoint.SALES_SAVE, r); }
    public ApiResponse getPurchaseSales(OscuRequest r) throws IOException { return call(Endpoint.PURCHASE_SALES_LIST, r); }
    public ApiResponse savePurchase(OscuRequest r) throws IOException { return call(Endpoint.PURCHASE_SAVE, r); }
    public ApiResponse getStockMovements(OscuRequest r) throws IOException { return call(Endpoint.STOCK_MOVE_LIST, r); }
    public ApiResponse saveStockIo(OscuRequest r) throws IOException { return call(Endpoint.STOCK_IO_SAVE, r); }
    public ApiResponse saveStockMaster(OscuRequest r) throws IOException { return call(Endpoint.STOCK_MASTER_SAVE, r); }

    public static OscuRequest request(String... keyValues) {
        if (keyValues.length % 2 != 0) throw new IllegalArgumentException("Supply alternating field names and values");
        JsonObject body = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) body.addProperty(keyValues[i], keyValues[i + 1]);
        return OscuRequest.of(body);
    }
}


