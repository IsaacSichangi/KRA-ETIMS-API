package com.kra.vscu.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import com.kra.vscu.model.VscuRequest;
import com.kra.vscu.model.VscuResponse;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Objects;

/**
 * Synchronous JSON client for the local KRA VSCU web service defined by VSCU Specification v2.0.
 * Point this client at the host and port where the VSCU JAR is running (for example http://localhost:8088/).
 */
public final class VscuClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    public enum Endpoint {
        DEVICE_INITIALIZATION("initializer/selectInitInfo"),
        CODE_LIST("code/selectCodes"),
        ITEM_CLASSIFICATIONS("itemClass/selectItemsClass"),
        CUSTOMER("customers/selectCustomer"),
        BRANCH_LIST("branches/selectBranches"),
        NOTICE_LIST("notices/selectNotices"),
        BRANCH_CUSTOMERS_SAVE("branches/saveBrancheCustomers"),
        BRANCH_USERS_SAVE("branches/saveBrancheUsers"),
        BRANCH_INSURANCE_SAVE("branches/saveBrancheInsurances"),
        ITEM_LIST("items/selectItems"),
        ITEM_SAVE("items/saveItems"),
        ITEM_COMPOSITION_SAVE("items/saveItemComposition"),
        IMPORT_ITEM_LIST("imports/selectImportItems"),
        IMPORT_ITEM_UPDATE("imports/updateImportItems"),
        SALES_SAVE("trnsSales/saveSales"),
        PURCHASE_SALES_LIST("trnsPurchase/selectTrnsPurchaseSales"),
        PURCHASE_SAVE("trnsPurchase/savePurchases"),
        STOCK_MASTER_SAVE("stockMaster/saveStockMaster"),
        STOCK_MOVEMENT_LIST("stock/selectStockItems"),
        STOCK_IO_SAVE("stock/saveStockItems");

        private final String path;
        Endpoint(String path) { this.path = path; }
        public String path() { return path; }
    }

    private final URI baseUri;
    private final OkHttpClient http;
    private final Gson gson;

    /** Creates a client for a locally deployed VSCU service. */
    public VscuClient(URI baseUri) {
        this(baseUri, new OkHttpClient.Builder().callTimeout(Duration.ofSeconds(30)).build(), new Gson());
    }

    /** Allows callers to supply a reusable OkHttp client and JSON mapper. */
    public VscuClient(URI baseUri, OkHttpClient http, Gson gson) {
        String normalized = Objects.requireNonNull(baseUri, "baseUri").toString();
        this.baseUri = URI.create(normalized.endsWith("/") ? normalized : normalized + "/");
        this.http = Objects.requireNonNull(http, "http");
        this.gson = Objects.requireNonNull(gson, "gson");
    }

    /** Sends a JSON POST to the selected local VSCU route. */
    public VscuResponse call(Endpoint endpoint, VscuRequest request) throws IOException {
        Objects.requireNonNull(endpoint, "endpoint");
        Objects.requireNonNull(request, "request");
        Request httpRequest = new Request.Builder()
                .url(baseUri.resolve(endpoint.path()).toString())
                .header("Accept", "application/json")
                .post(RequestBody.create(gson.toJson(request.toJson()), JSON))
                .build();

        try (Response response = http.newCall(httpRequest).execute()) {
            String responseBody = response.body() == null ? "" : response.body().string();
            if (!response.isSuccessful()) {
                throw new VscuHttpException(response.code(), responseBody);
            }
            try {
                JsonElement parsed = JsonParser.parseString(responseBody);
                if (!parsed.isJsonObject()) throw new IOException("VSCU response must be a JSON object");
                JsonObject root = parsed.getAsJsonObject();
                return new VscuResponse(text(root, "resultCd"), text(root, "resultMsg"), text(root, "resultDt"), root.get("data"));
            } catch (JsonParseException e) {
                throw new IOException("Unable to parse VSCU JSON response", e);
            }
        }
    }

    private static String text(JsonObject root, String field) {
        JsonElement value = root.get(field);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    public VscuResponse initializeDevice(VscuRequest r) throws IOException { return call(Endpoint.DEVICE_INITIALIZATION, r); }
    public VscuResponse getCodes(VscuRequest r) throws IOException { return call(Endpoint.CODE_LIST, r); }
    public VscuResponse getItemClassifications(VscuRequest r) throws IOException { return call(Endpoint.ITEM_CLASSIFICATIONS, r); }
    public VscuResponse getCustomer(VscuRequest r) throws IOException { return call(Endpoint.CUSTOMER, r); }
    public VscuResponse getBranches(VscuRequest r) throws IOException { return call(Endpoint.BRANCH_LIST, r); }
    public VscuResponse getNotices(VscuRequest r) throws IOException { return call(Endpoint.NOTICE_LIST, r); }
    public VscuResponse saveBranchCustomers(VscuRequest r) throws IOException { return call(Endpoint.BRANCH_CUSTOMERS_SAVE, r); }
    public VscuResponse saveBranchUsers(VscuRequest r) throws IOException { return call(Endpoint.BRANCH_USERS_SAVE, r); }
    public VscuResponse saveBranchInsurance(VscuRequest r) throws IOException { return call(Endpoint.BRANCH_INSURANCE_SAVE, r); }
    public VscuResponse getItems(VscuRequest r) throws IOException { return call(Endpoint.ITEM_LIST, r); }
    public VscuResponse saveItem(VscuRequest r) throws IOException { return call(Endpoint.ITEM_SAVE, r); }
    public VscuResponse saveItemComposition(VscuRequest r) throws IOException { return call(Endpoint.ITEM_COMPOSITION_SAVE, r); }
    public VscuResponse getImportedItems(VscuRequest r) throws IOException { return call(Endpoint.IMPORT_ITEM_LIST, r); }
    public VscuResponse updateImportedItems(VscuRequest r) throws IOException { return call(Endpoint.IMPORT_ITEM_UPDATE, r); }
    public VscuResponse saveSales(VscuRequest r) throws IOException { return call(Endpoint.SALES_SAVE, r); }
    public VscuResponse getPurchaseSales(VscuRequest r) throws IOException { return call(Endpoint.PURCHASE_SALES_LIST, r); }
    public VscuResponse savePurchase(VscuRequest r) throws IOException { return call(Endpoint.PURCHASE_SAVE, r); }
    public VscuResponse saveStockMaster(VscuRequest r) throws IOException { return call(Endpoint.STOCK_MASTER_SAVE, r); }
    public VscuResponse getStockMovements(VscuRequest r) throws IOException { return call(Endpoint.STOCK_MOVEMENT_LIST, r); }
    public VscuResponse saveStockIo(VscuRequest r) throws IOException { return call(Endpoint.STOCK_IO_SAVE, r); }

    /** Convenience builder for flat string-valued request fields; use JsonObject for nested records. */
    public static VscuRequest request(String... keyValues) {
        if (keyValues.length % 2 != 0) throw new IllegalArgumentException("Supply alternating field names and values");
        JsonObject body = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) body.addProperty(keyValues[i], keyValues[i + 1]);
        return VscuRequest.of(body);
    }
}
