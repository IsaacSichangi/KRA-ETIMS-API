# KRA OSCU & VSCU Java API integration guide


## KRA OSCU Java API integration guide

This library provides synchronous Java 17+ clients for the JSON endpoints in the supplied OSCU and VSCU specifications. Both clients use OkHttp for HTTP transport, Gson for JSON, and return the KRA response envelope. Your application remains responsible for creating valid payloads, keeping synchronization timestamps, and storing device credentials securely.

## Networking setup

Gradle brings in OkHttp 5.5.1 and Gson 2.15.0 ([Gson releases](https://github.com/google/gson/releases)). The default OSCU and VSCU clients reuse an `OkHttpClient` instance and set a 30-second overall call timeout. You can inject your own `OkHttpClient` for connection/read/write timeouts, proxies, TLS settings, connection pools, or interceptors, and your own `Gson` with custom type adapters if needed. The clients close each response after reading it. Transport and JSON errors are reported as `IOException`; non-2xx responses throw the service-specific HTTP exception.

## Environments

- Sandbox: `https://etims-api-sbx.kra.go.ke/etims-api/`
- Production: `https://etims-api.kra.go.ke/etims-api/`

Use sandbox while developing. Production use requires KRA OSCU approval and an initialized device. The library does not provision a device or create the communication key.

## Add the library to your project

The library is published on Maven Central as `io.github.isaacsichangi:kra-oscu-api:1.0.0`. It requires Java 17 or newer. Maven Central resolves the declared runtime dependencies, OkHttp and Gson, automatically.

### Gradle (Groovy DSL)

Make sure Maven Central is listed as a repository, then add the library dependency:

```groovy
repositories {
    mavenCentral()
}

dependencies {
    implementation 'io.github.isaacsichangi:kra-oscu-api:1.0.0'
}
```

### Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.isaacsichangi:kra-oscu-api:1.0.0")
}
```

### Maven

Maven Central is enabled by default in Maven. Add this dependency inside your project's `<dependencies>` element:

```xml
<dependency>
    <groupId>io.github.isaacsichangi</groupId>
    <artifactId>kra-oscu-api</artifactId>
    <version>1.0.0</version>
</dependency>
```

After adding it, refresh or reload the Gradle/Maven project in your IDE so it downloads the library.

For release and Maven Central publishing instructions, see [maintainers.md](maintainers.md).

## Make a request

```java
import com.google.gson.JsonObject;
import com.kra.oscu.client.OscuClient;
import com.kra.oscu.model.ApiResponse;

import java.io.IOException;

OscuClient client = new OscuClient(OscuClient.SANDBOX);

JsonObject body = com.kra.json.JsonObjects.of("tin", "A123456789Z", "bhfId", "00", "dvcSrlNo", "your-registered-device-serial");

try {
    ApiResponse response = client.verifyDevice(com.kra.oscu.model.OscuRequest.of(body));
    if (response.succeeded()) {
        System.out.println("KRA accepted the request: " + response.data());
    } else {
        System.err.println(response.resultCd() + ": " + response.resultMsg());
    }
} catch (OscuHttpException e) {
    // HTTP/proxy/server failure (not a KRA business result code).
    System.err.println(e.statusCode() + " " + e.responseBody());
} catch (IOException e) {
    // Transport or JSON failure.
    throw new RuntimeException(e);
}
```

Request fields use the exact JSON names from KRA, such as `tin`, `bhfId`, `cmcKey`, and `lastReqDt`. Use JSON strings for identifiers and date/time values, even when they look numeric. Build nested objects and arrays using Gson `JsonObject`/`JsonArray` to match the relevant request table and sample in the PDF.

## Response handling

`ApiResponse` exposes `resultCd`, `resultMsg`, `resultDt`, and the endpoint-specific `data` JSON. The specification identifies result code `000` as success; check `succeeded()` before treating the operation as accepted. A non-2xx HTTP response throws `OscuHttpException`; network/JSON problems surface as `IOException`. KRA may return a business failure in a normal HTTP response, so always inspect `resultCd`.

For endpoint-specific fields, inspect `response.data()` as JSON. For example, code lookups return classification and detail lists, while initialization returns taxpayer, branch, and device information.

## Endpoint catalogue

Each listed operation sends a JSON `POST` to the relative path shown. Call a method with an `OscuRequest` containing the request fields specified in the matching PDF section.

| Client method | Relative path | What it does |
|---|---|---|
| `verifyDevice` | `/selectInitOsdcInfo` | Initialize/verify the registered device and retrieve taxpayer, branch, and device setup details. |
| `getCodes` | `/selectCodeList` | Retrieve standard code lists changed since `lastReqDt`. |
| `getCustomer` | `/selectCustomer` | Look up taxpayer/customer details by customer PIN. |
| `getNotices` | `/selectNoticeList` | Retrieve notices changed since `lastReqDt`. |
| `getItemClassifications` | `/selectItemClsList` | Retrieve item classification data changed since `lastReqDt`. |
| `saveItem` | `/saveItem` | Register or update item data. |
| `getItems` | `/selectItemList` | Retrieve registered items. |
| `getBranches` | `/selectBhfList` | Retrieve taxpayer branch information. |
| `saveBranchCustomers` | `/saveBhfCustomer` | Store branch customer data for recovery/synchronization. |
| `saveBranchUsers` | `/saveBhfUser` | Store branch user/employee accounts. |
| `saveBranchInsurance` | `/saveBhfInsurance` | Store branch insurance company data (pharmacy use). |
| `getImportedItems` | `/selectImportItemList` | Retrieve imported item declarations. |
| `updateImportedItems` | `/updateImportItem` | Confirm or reject imported items for inventory use. |
| `saveSales` | `/saveTrnsSalesOsdc` | Submit sales transaction and invoice data. |
| `getPurchaseSales` | `/selectTrnsPurchaseSalesList` | Retrieve sales assigned to the taxpayer for purchase confirmation. |
| `savePurchase` | `/insertTrnsPurchase` | Confirm/register a purchase transaction. |
| `getStockMovements` | `/selectStockMoveList` | Retrieve head-office to branch stock movement requests/results. |
| `saveStockIo` | `/insertStockIO` | Submit stock in/out movements. |
| `saveStockMaster` | `/saveStockMaster` | Save stock master/status information. |

The PDF also names item-composition save in its function overview (`saveComposition`), but the supplied specification does not define its URL/request-response schema. This client therefore does not guess that endpoint. Confirm its current contract with KRA before implementing it. The function overview includes branch-user save; the documented `/saveBhfUser` operation is available as `saveBranchUsers`.

## Calling any documented operation

Convenience methods are provided for all operations in the catalogue. Use the generic `call` method when you prefer to select an endpoint enum directly:

```java
ApiResponse response = client.call(
    OscuClient.Endpoint.BRANCH_USER_SAVE,
    OscuRequest.of(body));
```

For incremental code, notice, and item-classification sync, persist the last successful request time per data type and pass it as `lastReqDt` in the format `yyyyMMddHHmmss`. Advance it only after a successful response. Do not reuse one timestamp across unrelated data streams unless your application intentionally coordinates them.

## Function parameters and what they mean

The Java methods take one `OscuRequest` argument named `r`. That object is the complete JSON request body sent to the endpoint. For example, `getCodes(r)` sends the JSON fields described below; the method does not take separate Java arguments for `tin`, `bhfId`, and so on. Build JSON with the exact case-sensitive KRA field names.

### Java method arguments

`new OscuClient(baseUri)` takes the root KRA API URL; select `OscuClient.SANDBOX` for testing or `OscuClient.PRODUCTION` for live use. Each convenience method such as `getCodes(request)` takes a single `OscuRequest`. Here, `request` (named `r` in the method implementation) is the JSON object body containing the fields for that specific endpoint. `client.call(endpoint, request)` takes an `Endpoint` enum selecting the path and the same request body. The response is an `ApiResponse`; response fields are not input parameters.
### Shared fields

These fields appear on many requests. Their required status is per the v2.0 request tables; include a field marked required even if a PDF sample omits it.

| JSON field | Meaning | Notes |
|---|---|---|
| `tin` | Taxpayer PIN that owns the OSCU account. | Required on all requests except purchase-sales lookup, where the PDF table does not mark it required. |
| `bhfId` | Branch identifier sending/receiving the request. | `00` means head office; branch IDs identify branch offices. |
| `cmcKey` | Communication key issued after device initialization. | Include on requests whose schema lists it. Keep it secret. |
| `lastReqDt` | Timestamp cursor for incremental retrieval. | 14-character date/time, commonly `yyyyMMddHHmmss`. Save the last successful cursor separately for each data stream. |
| `regrId`, `regrNm` | ID and display name of the record creator/registrar. | Required on the save schemas that include them. |
| `modrId`, `modrNm` | ID and display name of the last modifier. | Required on the save schemas that include them. |
| `useYn` | Whether the record is active/usable. | Usually `Y` or `N`, subject to KRA codes/schema. |

### Initialization and lookups

| Method / endpoint | Request fields and meaning |
|---|---|
| `verifyDevice` `/selectInitOsdcInfo` | `tin` taxpayer PIN; `bhfId` branch ID; `dvcSrlNo` serial number of the KRA-registered device. All three are required. No communication key is sent because this call initializes the device. |
| `getCodes` `/selectCodeList` | `tin`, `bhfId`, `cmcKey`; `lastReqDt` returns code records created or changed after that timestamp. All are required by the request schema. |
| `getCustomer` `/selectCustomer` | `tin`, `bhfId`, `cmcKey`; `custmTin` is the PIN of the customer/taxpayer to look up. All are required. |
| `getNotices` `/selectNoticeList` | `tin`, `bhfId`, `cmcKey`; `lastReqDt` is the notice synchronization cursor. All are required. |
| `getItemClassifications` `/selectItemClsList` | `tin`, `bhfId`, `cmcKey`; `lastReqDt` is the item-classification synchronization cursor. All are required. |
| `getItems` `/selectItemList` | `tin`, `bhfId`, `cmcKey`, and required `lastReqDt` item synchronization cursor. |
| `getBranches` `/selectBhfList` | `tin`, `bhfId`, `cmcKey`, and required `lastReqDt` branch synchronization cursor. |
| `getImportedItems` `/selectImportItemList` | `tin`, `bhfId`, `cmcKey`, and required `lastReqDt` import synchronization cursor. |
| `getPurchaseSales` `/selectTrnsPurchaseSalesList` | `tin`, `bhfId`, `cmcKey`, and `lastReqDt` purchase/sales cursor. The PDF marks `cmcKey` required; it does not mark the other three required in this request table. |
| `getStockMovements` `/selectStockMoveList` | `tin`, `bhfId`, `cmcKey`, and required `lastReqDt` movement cursor. |

### Save requests

The names below are the actual JSON keys, not Java parameter names. Required (`Y`) and optional (`N`) follow the request tables in the PDF. Code fields must use values from the relevant KRA code list.

#### `saveItem` `/saveItem`

Always send the shared `tin`, `bhfId`, `cmcKey`, registrar/modifier fields and `useYn` specified by the schema.

| Field | Meaning |
|---|---|
| `itemClsCd` | KRA item classification code. |
| `itemCd` | Taxpayer's unique item code. |
| `itemTyCd` | Product/item type code. |
| `itemNm`, `itemStdNm` | Item display name and optional standard name. |
| `orgnNatCd` | Country of origin code. |
| `pkgUnitCd`, `qtyUnitCd` | Packaging unit and quantity unit codes. |
| `taxTyCd` | Tax type code. |
| `btchNo`, `bcd` | Optional batch number and barcode. |
| `dftPrc` | Default unit price. |
| `grpPrcL1` ... `grpPrcL5` | Optional prices for customer price groups 1 through 5. |
| `addInfo`, `sftyQty` | Optional additional information and safety stock quantity. |
| `isrcAplcbYn` | Whether insurance applies to the item (`Y`/`N`). |

Required fields are the identity/type/name, origin, units, tax type, default price, insurance applicability, usage flag, and registrar/modifier fields. Optional fields are standard name, batch/barcode, group prices, extra info and safety quantity.

#### Branch saves

- `saveBranchCustomers` `/saveBhfCustomer`: `custNo` customer number; `custTin` customer PIN; `custNm` name; optional `adrs`, `telNo`, `email`, `faxNo`, `remark`; `useYn`; `regrId`/`regrNm`; `modrId`/`modrNm`; plus required shared `tin`, `bhfId`, `cmcKey`.
- `saveBranchUsers` `/saveBhfUser`: `userId`, `userNm`, `pwd` identify the branch user and password; optional `adrs`, `cntc`, `authCd`, `remark`; `useYn`; registrar/modifier fields; plus required shared fields. The spec marks `pwd` required; supply it using the security rules for your deployment.
- `saveBranchInsurance` `/saveBhfInsurance`: `isrccCd` insurance code, `isrccNm` insurance name, `isrcRt` premium rate, `useYn`, registrar/modifier fields; plus required shared fields.

#### Import decision: `updateImportedItems` `/updateImportItem`

Along with `tin`, `bhfId`, and `cmcKey`, send `taskCd` import task, `dclDe` declaration date (`yyyyMMdd`), `itemSeq` line sequence, `hsCd` customs HS code, `itemClsCd` KRA classification, `itemCd` your item code, and `imptItemSttsCd` import-item decision/status code. `remark` is optional; `modrId` and `modrNm` identify the modifier. These values let KRA match the decision to the imported declaration line.

#### Sales: `saveSales` `/saveTrnsSalesOsdc`

This request is a composite transaction: an invoice/header, receipt information, and an item list. Include the shared fields. Key header parameters are `trdInvcNo` trader's invoice reference, `invcNo` KRA invoice number, `orgInvcNo` original invoice reference when relevant, optional `custTin`/`custNm`, `rcptTyCd` receipt type, optional `pmtTyCd` payment method, `salesSttsCd` transaction status, `cfmDt` validation timestamp, `salesDt` sale date, optional stock-release/cancel/refund timestamps and `rfdRsnCd`, and `totItemCnt` item count. Provide the taxable totals (`taxblAmtA` ... `taxblAmtE`), rates (`taxRtA` ... `taxRtE`), tax amounts (`taxAmtA` ... `taxAmtE`), `totTaxblAmt`, `totTaxAmt`, and `totAmt` as amounts for each tax category and the invoice total. `prchrAcptcYn` indicates purchase acceptance; `remark` is optional. Registrar/modifier fields identify who recorded the invoice.

Receipt fields are `custTin`, `custMblNo`, `rcptPbctDt` receipt publication time, optional `trdeNm`, `adrs`, `topMsg`, and `btmMsg`, plus `prchrAcptcYn`. Each item row describes `itemSeq`, `itemCd`, optional `itemClsCd`, `itemNm`, optional `bcd`, `pkgUnitCd`, `pkg`, `qtyUnitCd`, `qty`, `prc`, `splyAmt`, `dcRt`, `dcAmt`, and the tax/total fields for that line. Follow the complete nested schema in section 3.3.6; do not omit required fields or calculate totals inconsistently.

#### Purchase: `savePurchase` `/insertTrnsPurchase`

This is also a header with item rows. Header fields include optional `spplrTin`, `invcNo`, `orgInvcNo`, optional `spplrBhfId`, `spplrNm`, and `spplrInvcNo`; `regTyCd` registration type; `pchsTyCd` purchase transaction type; `rcptTyCd` purchase receipt type; `pmtTyCd` payment method; `pchsSttsCd` status; optional `cfmDt`, required `pchsDt`, optional `wrhsDt`/cancel/refund dates, and `totItemCnt`. Send the tax-category amounts/rates (`taxblAmtA` ... `taxblAmtE`, `taxRtA` ... `taxRtE`, `taxAmtA` ... `taxAmtE`), `totTaxblAmt`, `totTaxAmt`, and `totAmt`, plus `prchrAcptcYn`, optional `remark`, and registrar/modifier fields. The shared taxpayer, branch, and key fields are required. Dates use the formats shown in the PDF (`yyyyMMdd` for dates and 14 digits for date-times).

Each purchase item row carries its sequence, item/classification codes, name, units and quantities, price/supply/discount, tax type, tax amount, and total. Match the full item row fields in section 3.3.7.2.

#### Stock: `saveStockIo` `/insertStockIO` and `saveStockMaster` `/saveStockMaster`

`saveStockIo` header fields: shared fields; `sarNo` movement number; `orgSarNo` original movement number; `regTyCd` registration type; optional customer PIN/name/branch (`custTin`, `custNm`, `custBhfId`); `sarTyCd` stock-in/out type; `ocrnDt` occurred date (`yyyyMMdd`); `totItemCnt`; `totTaxblAmt`, `totTaxAmt`, `totAmt`; optional `remark`; and registrar/modifier fields. `itemList` contains rows with `itemSeq`, optional `itemCd`, required `itemClsCd` and `itemNm`, optional barcode/expiry date, package and quantity unit codes/amounts, unit price, supply, discount, taxable, tax type, tax and total amounts.

`saveStockMaster` sends shared fields plus `itemCd` item code, `rsdQty` remaining stock quantity, and registrar/modifier identity fields.

### Parameter names, types, and required fields

The descriptions above explain the purpose of each field. The PDF request tables also define exact character/number types, maximum lengths, and required (`Y`/`N`) flags. Check those tables and the code-definition chapter before sending a payload, especially for coded fields and nested `itemList` entries. Response fields such as `resultCd`, `resultMsg`, and `resultDt` are returned by KRA; they are not request parameters.
## Typical integration sequence

1. Obtain KRA approval, register equipment, and verify the device.
2. Store the returned communication key (`cmcKey`) securely and include it in subsequent requests where the request schema requires it.
3. Synchronize reference codes, item classifications, branches, and notices using their documented date filters.
4. Send item and branch information as needed.
5. Submit sales before dependent stock movements. The specification says each stock in/out record must have its sales invoice sent first.
6. Retrieve purchase-side sales, confirm purchases, and synchronize stock master and movement records.

## Important

- Use the field names, required flags, lengths, nested object names, and code definitions in the matching section of `docs/OSCU_Specification_Document_v2.0.pdf`. The spec has operation-specific payloads; do not send the same body shape to every endpoint.
- Treat `cmcKey`, taxpayer PINs, and device identifiers as sensitive configuration. Do not commit real values or log credentials.
- Configure appropriate connection timeouts/retries at your application boundary. Avoid blindly retrying sales or other writes unless the KRA operation is known to be idempotent.
- This library does not persist sync timestamps, retry requests, interpret every KRA code table, or cache credentials.




## Commented dummy calls for every function

The following is the same example as src/main/java/com/kra/oscu/Main.java. All network calls are commented out. Replace the placeholders and complete each request body using the matching PDF schema before enabling a call.

``java
package com.kra.oscu;

import com.kra.oscu.client.OscuClient;
import com.kra.oscu.model.ApiResponse;
import com.kra.oscu.model.OscuRequest;

/** Example entry point. Network calls are commented out so running Main does not contact KRA. */
public class Main {
    public static void main(String[] args) {
        OscuClient client = new OscuClient(OscuClient.SANDBOX);
        String tin = "00000000000", bhfId = "00", cmcKey = "DUMMY-COMMUNICATION-KEY", lastReqDt = "20260101000000";

        // Reference data
        // ApiResponse device = client.verifyDevice(OscuClient.request("tin", tin, "bhfId", bhfId, "dvcSrlNo", "DUMMY-DEVICE-001"));
        // ApiResponse codes = client.getCodes(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "lastReqDt", lastReqDt));
        // ApiResponse customer = client.getCustomer(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "custmTin", "11111111111"));
        // ApiResponse notices = client.getNotices(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "lastReqDt", lastReqDt));
        // ApiResponse itemClasses = client.getItemClassifications(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "lastReqDt", lastReqDt));

        // Items and branches
        // ApiResponse savedItem = client.saveItem(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "itemCd", "DUMMY-ITEM-001", "itemNm", "Sample item")));
        // ApiResponse items = client.getItems(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey));
        // ApiResponse branches = client.getBranches(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey));
        // ApiResponse branchCustomers = client.saveBranchCustomers(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey)));
        // ApiResponse branchUsers = client.saveBranchUsers(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey)));
        // ApiResponse branchInsurance = client.saveBranchInsurance(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey)));

        // Imports, sales, purchases, and stock
        // ApiResponse importedItems = client.getImportedItems(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "lastReqDt", lastReqDt));
        // ApiResponse importDecision = client.updateImportedItems(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "taskCd", "DUMMY-IMPORT-TASK")));
        // ApiResponse sales = client.saveSales(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "invcNo", "DUMMY-INVOICE-001")));
        // ApiResponse purchaseSales = client.getPurchaseSales(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "lastReqDt", lastReqDt));
        // ApiResponse purchase = client.savePurchase(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "spplrTin", "11111111111")));
        // ApiResponse stockMovements = client.getStockMovements(OscuClient.request("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey));
        // ApiResponse stockIo = client.saveStockIo(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "itemCd", "DUMMY-ITEM-001", "sarNo", "DUMMY-STOCK-MOVE-001")));
        // ApiResponse stockMaster = client.saveStockMaster(OscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "cmcKey", cmcKey, "itemCd", "DUMMY-ITEM-001")));

        // VSCU calls target the locally hosted service; VSCU request bodies do not include cmcKey.
        // com.kra.vscu.client.VscuClient vscu = new com.kra.vscu.client.VscuClient(java.net.URI.create("http://localhost:8088/"));
        // String vscuLastReqDt = "20260101000000";
        // vscu.initializeDevice(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "dvcSrlNo", "DUMMY-DEVICE-001"));
        // vscu.getCodes(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.getItemClassifications(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.getCustomer(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "custmTin", "11111111111"));
        // vscu.getBranches(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.getNotices(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.saveBranchCustomers(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "custNo", "DUMMY-CUSTOMER-1", "custTin", "11111111111", "custNm", "Sample customer", "useYn", "Y"));
        // vscu.saveBranchUsers(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "userId", "DUMMY-USER", "userNm", "Sample user", "pwd", "DUMMY-PASSWORD", "useYn", "Y"));
        // vscu.saveBranchInsurance(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "isrccCd", "DUMMY-INS", "isrccNm", "Sample insurer", "isrcRt", 10, "useYn", "Y")));
        // vscu.getItems(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.saveItem(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "itemClsCd", "DUMMY-CLASS", "itemCd", "DUMMY-ITEM-1", "itemNm", "Sample item", "dftPrc", 100.00)));
        // Confirm the request schema for item composition with the deployed VSCU service before enabling.
        // vscu.saveItemComposition(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of()));
        // vscu.getImportedItems(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.updateImportedItems(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "taskCd", "DUMMY-TASK", "dclDe", "20260101", "itemSeq", 1, "hsCd", "DUMMY-HS", "itemCd", "DUMMY-ITEM-1")));
        // vscu.saveSales(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "trdInvcNo", "DUMMY-INVOICE-1")));
        // vscu.getPurchaseSales(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.savePurchase(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "invcNo", 1, "orgInvcNo", 0)));
        // vscu.saveStockMaster(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "itemCd", "DUMMY-ITEM-1", "rsdQty", 10)));
        // vscu.getStockMovements(com.kra.vscu.client.VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // vscu.saveStockIo(com.kra.vscu.model.VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "sarNo", 1, "orgSarNo", 0)));

        // Example response handling after uncommenting a call:
        // if (device.succeeded()) System.out.println(device.data());
        // else System.err.println(device.resultCd() + ": " + device.resultMsg());
    }
}
``
# VSCU Java client

The classes in `com.kra.vscu` implement the **Virtual Sales Control Unit (VSCU)** web-service routes from the attached VSCU Specification Document v2.0. They are separate from `com.kra.oscu`: the VSCU client connects to a locally deployed VSCU JAR, while the OSCU client in this project connects to the KRA eTIMS OSCU API service.

## How VSCU requests work

Deploy and start the KRA VSCU JAR on the taxpayer's server first. Construct `VscuClient` with the local VSCU server's base address, including its configured port. The PDF's example uses port 8088; use the actual configured port in your deployment.

```java
import com.google.gson.JsonObject;
import com.kra.vscu.client.VscuClient;
import com.kra.vscu.model.VscuRequest;
import com.kra.vscu.model.VscuResponse;
import java.net.URI;

public class VscuExample {
  public static void main(String[] args) throws Exception {
    VscuClient client = new VscuClient(URI.create("http://localhost:8088/"));

    JsonObject body = com.kra.json.JsonObjects.of("tin", "00000000000", "bhfId", "00", "dvcSrlNo", "DUMMY-DEVICE-001");

    VscuResponse response = client.initializeDevice(VscuRequest.of(body));
    if (response.succeeded()) {
    System.out.println(response.data());
    } else {
    System.err.println(response.resultCd() + ": " + response.resultMsg());
    }
  }
}
```

The sample values are placeholders. Initialization requires KRA device registration/approval. The initialization response includes the communication key; VSCU manages it internally, and the documented request bodies do not take `cmcKey`. Do not commit real PINs, keys, or user passwords.

Each method takes one `VscuRequest` containing the endpoint's JSON body. The request field names, nesting, types, maximum lengths, required flags, and KRA code values are defined by the VSCU PDF. `VscuResponse` exposes `resultCd`, `resultMsg`, `resultDt`, and endpoint-specific `data`; check `succeeded()` because a business error can arrive in a successful HTTP response. A non-2xx HTTP response throws `VscuHttpException`; transport and JSON errors are reported as `IOException`.

`VscuClient.request("field", "value", ...)` is a convenience for flat string-valued fields. Use Gson `JsonObject` and `JsonArray` directly for numeric values, booleans, and nested request records so the JSON types match the specification.

## VSCU endpoint catalogue

Every route below is relative to the local VSCU base URI. The specification gives route paths and JSON request bodies but does not state a separate HTTP verb for each operation; this client sends JSON POST requests for all routes. Confirm the deployed VSCU JAR uses the same convention.

| Java method | VSCU route | Purpose |
|---|---|---|
| `initializeDevice` | `/initializer/selectInitInfo` | Authenticate/initialize the registered device and receive setup/key information. |
| `getCodes` | `/code/selectCodes` | Retrieve standard KRA codes updated since the supplied cursor. |
| `getItemClassifications` | `/itemClass/selectItemsClass` | Retrieve item classification codes. |
| `getCustomer` | `/customers/selectCustomer` | Retrieve details for a taxpayer PIN. |
| `getBranches` | `/branches/selectBranches` | Retrieve branch details. |
| `getNotices` | `/notices/selectNotices` | Retrieve KRA notices. |
| `saveBranchCustomers` | `/branches/saveBrancheCustomers` | Save branch customer records. |
| `saveBranchUsers` | `/branches/saveBrancheUsers` | Save branch user accounts. |
| `saveBranchInsurance` | `/branches/saveBrancheInsurances` | Save pharmacy/branch insurance company information. |
| `getItems` | `/items/selectItems` | Retrieve registered items. |
| `saveItem` | `/items/saveItems` | Save or update item records. |
| `saveItemComposition` | `/items/saveItemComposition` | Save item composition/BOM details for restoration. |
| `getImportedItems` | `/imports/selectImportItems` | Retrieve import declaration items. |
| `updateImportedItems` | `/imports/updateImportItems` | Confirm/update converted imported item records. |
| `saveSales` | `/trnsSales/saveSales` | Save a sales transaction and receive receipt/signature response data. |
| `getPurchaseSales` | `/trnsPurchase/selectTrnsPurchaseSales` | Retrieve sales transactions awaiting purchase confirmation. |
| `savePurchase` | `/trnsPurchase/savePurchases` | Save/confirm purchase transaction information. |
| `saveStockMaster` | `/stockMaster/saveStockMaster` | Save remaining stock quantity by item. |
| `getStockMovements` | `/stock/selectStockItems` | Retrieve head-office/branch stock movement information. |
| `saveStockIo` | `/stock/saveStockItems` | Save stock in/out transactions. |

The VSCU function overview lists stock-save as `/saveStockItems/saveStockItems`, but detailed request section 3.3.8.2 specifies `/stock/saveStockItems`. This client follows the detailed request section; confirm the route against the deployed VSCU JAR if it differs.

## VSCU request parameters

Every VSCU convenience method accepts one `VscuRequest` (`r` in the implementation). That argument is the JSON body, not a collection of Java method arguments. Use the exact JSON key spelling shown here and in the request schema for the operation.

### Shared fields and lookup requests

| Field | Meaning and where to use it |
|---|---|
| `tin` | Taxpayer PIN whose data is being requested or saved. Required for every VSCU request in the specification. |
| `bhfId` | Branch ID the request belongs to. `00` identifies head office; other registered IDs identify branches. Required for every VSCU request. |
| `lastReqDt` | Incremental-sync cursor for code, classification, branch, notice, item, import, purchase-sales, and stock-movement lookups. The spec defines a 14-character date/time value; persist the last successful cursor separately for each dataset. |
| `custmTin` | Customer/taxpayer PIN being looked up by `getCustomer`. |
| `dvcSrlNo` | Serial number of the registered VSCU device, used by `initializeDevice`. |
| `cmcKey` | Communication key returned in initialization response data. It is managed by the VSCU service; the VSCU request schemas do not list it as an input field. Do not copy OSCU request examples into VSCU calls. |

Lookup methods take these fields:

| Method | Request fields |
|---|---|
| `initializeDevice` | `tin`, `bhfId`, `dvcSrlNo` |
| `getCodes`, `getItemClassifications`, `getBranches`, `getNotices`, `getItems`, `getImportedItems`, `getPurchaseSales`, `getStockMovements` | `tin`, `bhfId`, `lastReqDt` |
| `getCustomer` | `tin`, `bhfId`, `custmTin` |

For lookup methods, `lastReqDt` tells VSCU how far back to return changed/new records. Advance it only after the lookup succeeds. The VSCU service manages its own communication keys; `cmcKey` is response/setup data, not a request parameter in these schemas.

### Branch save methods

All branch save bodies include required `tin` and `bhfId` plus record audit fields (`regrNm`, `regrId`, `modrNm`, `modrId`) when listed.

| Method | Additional fields and meaning |
|---|---|
| `saveBranchCustomers` | Required `custNo` local customer number, `custTin` customer PIN, `custNm` customer name, and `useYn` active flag (`Y`/`N`). Optional `adrs`, `telNo`, `email`, `faxNo`, and `remark` store contact details and notes. |
| `saveBranchUsers` | Required `userId`, `userNm`, `pwd`, and `useYn`; these identify and enable a branch user. Optional `adrs`, `cntc`, `authCd`, and `remark` provide address, contact, authority code, and notes. Treat `pwd` as a secret. |
| `saveBranchInsurance` | Required `isrccCd` insurer code, `isrccNm` insurer name, `isrcRt` premium rate, and `useYn`. This endpoint is primarily for pharmacy insurance records. |

### Item methods

`saveItem` requires `tin`, `bhfId`, `itemClsCd` (item classification), `itemCd` (taxpayer item code), `itemTyCd` (product type), `itemNm`, `orgnNatCd` (origin country), `pkgUnitCd` (package unit), `qtyUnitCd` (quantity unit), `taxTyCd` (tax type), `dftPrc` (default unit price), `isrcAplcbYn` (whether insurance applies), `useYn`, and registrar/modifier fields. Optional `itemStdNm`, `btchNo`, `bcd`, `grpPrcL1` through `grpPrcL5`, `addInfo`, and `sftyQty` mean standard name, batch, barcode, customer-group prices, extra information, and safety stock quantity. Coded fields must use values from the VSCU code lists. Amounts and quantities are JSON numbers.

`getItems` takes `tin`, `bhfId`, and `lastReqDt`. Its response item records include the same item identity, type, units, tax, prices, barcode, and usage fields.

`saveItemComposition` is listed as `/items/saveItemComposition` in the operation list, but the v2.0 PDF does not provide a matching item-composition request table. Its text points to section 3.3.4.2, which is the item lookup schema. The client exposes the route, but confirm the payload fields and shape with the deployed VSCU/KRA contract before sending data.

### Imported-item methods

`getImportedItems` takes `tin`, `bhfId`, and `lastReqDt`. It returns customs declaration rows including task/declaration identifiers, HS code, item name, origin/export country, package and quantity details, weights, supplier/agent names, and foreign-currency invoice values.

`updateImportedItems` requires `tin`, `bhfId`, `taskCd` import task, `dclDe` declaration date (`yyyyMMdd`), `itemSeq` declaration row number, `hsCd` customs code, `itemCd` taxpayer item code, import status, and modifier name/ID. It also needs the item's classification code; the request table spells this `itemClCd`, while its JSON example uses `itemClsCd`. The status field is similarly inconsistent (`imptItemsttsCd` in the table, `imptItemSttsCd` in the JSON sample). The example and `VscuExamples` use `itemClsCd` and `imptItemSttsCd`; verify accepted spellings against the deployed service. Optional `remark` is a note about the decision.

### Sales: `saveSales`

The sales request has invoice-level fields, a nested `receipt` object, and an `itemList` array. Use the complete schema in VSCU PDF section 3.3.6.1.

| Field group | Meaning |
|---|---|
| Header identity | `tin`, `bhfId`, `trdInvcNo` (TIS invoice reference), `invcNo` (invoice sequence), `orgInvcNo` (original invoice number, or applicable original reference). |
| Buyer and sale | Optional `custTin`, `custNm`; `salesTyCd` sale type (the spec says send only `N` type), `rcptTyCd` receipt type, optional `pmtTyCd` payment method, and `salesSttsCd` invoice/transaction status. |
| Dates and adjustments | `cfmDt` validation timestamp (`yyyyMMddhhmmss`), `salesDt` sale date (`yyyyMMdd`), optional `stockRlsDt`, `cnclReqDt`, `cnclDt`, `rfdDt`, and `rfdRsnCd` for stock release, cancellation, and credit note details. |
| Totals | `totItemCnt`; taxable amounts `taxblAmtA`-`taxblAmtE`, tax rates `taxRtA`-`taxRtE`, tax amounts `taxAmtA`-`taxAmtE`, and invoice totals `totTaxblAmt`, `totTaxAmt`, `totAmt`. Values are totals by KRA tax category, and should reconcile with `itemList`. |
| Audit and receipt | `prchrAcptcYn` indicates buyer acceptance; optional `remark`; required `regrNm`, `regrId`, `modrNm`, `modrId`. Nested `receipt` includes `custTin`, `custMblNo`, `rptNo` (receipt/report number), `trdeNm`, `adrs`, `topMsg`, `btmMsg`, and `prchrAcptcYn`. |
| Each `itemList` row | `itemSeq`, `itemCd`, `itemNm`, package and quantity units/values (`pkgUnitCd`, `pkg`, `qtyUnitCd`, `qty`), `prc`, `splyAmt`, `dcRt`, `dcAmt`, `taxTyCd`, `taxblAmt`, `totTaxAmt`, `totAmt`; optional `itemClsCd`, `bcd`, and insurance fields `isrccCd`, `isrccNm`, `isrcRt`, `isrcAmt`. |

The response `data` includes VSCU receipt number/counter values, internal data, receipt signature, receipt publication time, control-unit ID, and MRC number. Keep these response values with the invoice. They are outputs, not request parameters.

### Purchase methods

`getPurchaseSales` takes `tin`, `bhfId`, and `lastReqDt`. It returns unregistered supplier sales available for purchase confirmation, including supplier PIN/name/branch, invoice and receipt/payment types, sale dates, tax totals, and nested sale items.

`savePurchase` has a purchase header and `itemList`. Header fields include `tin`, `bhfId`, optional supplier identity (`spplrTin`, `spplrBhfId`, `spplrNm`, `spplrInvcNo`, `spplrSdcId`), required `invcNo`, `orgInvcNo`, `regTyCd` registration type, `pchsTyCd` purchase type, `rcptTyCd`, `pmtTyCd`, `pchsSttsCd`, `pchsDt`, and `totItemCnt`. Optional dates are `cfmDt`, `wrhsDt`, `cnclReqDt`, `cnclDt`, and `rfdDt`. Required tax totals are `taxblAmtA`-`taxblAmtE`, `taxRtA`-`taxRtE`, `taxAmtA`-`taxAmtE`, `totTaxblAmt`, `totTaxAmt`, and `totAmt`; optional `remark`; and required registrar/modifier fields. Each purchase `itemList` row includes `itemSeq`, optional local `itemCd`, required `itemClsCd`, `itemNm`, optional barcode/supplier item codes and names, package/quantity units and amounts, `prc`, `splyAmt`, `dcRt`, `dcAmt`, `taxblAmt`, `taxTyCd`, `taxAmt`, `totAmt`, and optional `itemExprDt` expiry date. Use `yyyyMMdd` dates and 14-digit date/time values as defined in the schema.

### Stock methods

`getStockMovements` takes `tin`, `bhfId`, and `lastReqDt`; responses group stock movement headers (`custTin`, `custBhfId`, `sarNo`, `ocrnDt`, `totItemCnt`, tax/amount totals, `remark`) with item rows.

`saveStockIo` sends a movement header with `tin`, `bhfId`, `sarNo` movement number, `orgSarNo` original movement number, `regTyCd` registration type, optional customer PIN/name/branch (`custTin`, `custNm`, `custBhfId`), `sarTyCd` stock in/out type, `ocrnDt` occurrence date (`yyyyMMdd`), `totItemCnt`, `totTaxblAmt`, `totTaxAmt`, `totAmt`, optional `remark`, and registrar/modifier fields. Each `itemList` row contains `itemSeq`, optional `itemCd`, required `itemClsCd`/`itemNm`, optional `bcd` and `itemExprDt`, package and quantity units/amounts, `prc`, `splyAmt`, `totDcAmt`, `taxblAmt`, `taxTyCd`, `taxAmt`, and `totAmt`.

`saveStockMaster` takes `tin`, `bhfId`, `itemCd`, `rsdQty` (remaining on-hand quantity), and registrar/modifier names and IDs.

The PDF request tables define required (`Y`/`N`) status, data type, maximum length, and code references for these fields. Check the relevant section (3.3.1-3.3.8) and code definitions (chapter 4) before sending production data. Keep date and numeric values as JSON types required by each table.

## VSCU sample calls for all functions

The project includes commented examples for each of the 20 VSCU methods in [`VscuExamples.java`](src/main/java/com/kra/vscu/VscuExamples.java) and in the main entry point [`Main.java`](src/main/java/com/kra/oscu/Main.java). Calls are commented out so running either example does not send requests. Use the PDF's endpoint request schema to fill in the complete required payload, especially for sales, purchases, item composition, and stock item lists.

## VSCU integration sequence and operational note

1. Get VSCU service approval and register the device with KRA.
2. Deploy/start the VSCU JAR locally, then call `initializeDevice` with `tin`, `bhfId`, and `dvcSrlNo`.
3. Let the VSCU service manage the communication key returned by initialization. Send reference lookups and keep a separate `lastReqDt` cursor for each data category; update a cursor only after successful synchronization.
4. Save sales transaction data before the sale invoice/receipt data as specified, then retain the returned receipt counters, internal data, and signature with the invoice.
5. Submit stock in/out only after the related sales invoice has been submitted. Keep the stock master quantities synchronized after movements.

The VSCU document states that if internet access is unavailable for 24 hours after VSCU issues receipt internal/signature data, it stops issuing receipt numbers. Plan connectivity monitoring and receipt issuance accordingly.

