package com.kra.vscu;

import com.kra.vscu.client.VscuClient;
import com.kra.vscu.model.VscuRequest;

import java.net.URI;

/** VSCU examples only; all service calls are commented out to prevent accidental requests. */
public class VscuExamples {
    public static void main(String[] args) {
        VscuClient client = new VscuClient(URI.create("http://localhost:8088/"));
        String tin = "00000000000", bhfId = "00", lastReqDt = "20260101000000";

        // Device initialization
        // client.initializeDevice(VscuClient.request("tin", tin, "bhfId", bhfId, "dvcSrlNo", "DUMMY-DEVICE-001"));
        // Reference data
        // client.getCodes(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // client.getItemClassifications(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // client.getCustomer(VscuClient.request("tin", tin, "bhfId", bhfId, "custmTin", "11111111111"));
        // client.getBranches(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // client.getNotices(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // Branch and item management
        // client.saveBranchCustomers(VscuClient.request("tin", tin, "bhfId", bhfId, "custNo", "DUMMY-CUST-01", "custTin", "11111111111", "custNm", "Sample customer"));
        // client.saveBranchUsers(VscuClient.request("tin", tin, "bhfId", bhfId, "userId", "DUMMY-USER", "userNm", "Sample user", "pwd", "DUMMY-PASSWORD"));
        // client.saveBranchInsurance(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "isrccCd", "DUMMY-INS", "isrccNm", "Sample insurer", "isrcRt", 10)));
        // client.getItems(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // client.saveItem(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "itemCd", "DUMMY-ITEM-01", "itemNm", "Sample item")));
        // Item composition payload is not defined in the provided v2.0 PDF.
        // client.saveItemComposition(VscuRequest.of(com.kra.json.JsonObjects.of()));
        // Imports
        // client.getImportedItems(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // client.updateImportedItems(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "taskCd", "DUMMY-TASK", "dclDe", "20260101", "itemSeq", 1, "hsCd", "DUMMY-HS-CODE", "itemCd", "DUMMY-ITEM-01")));
        // Sales and purchase
        // client.saveSales(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "trdInvcNo", "DUMMY-TRADER-INVOICE-01")));
        // client.savePurchase(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "invcNo", 1, "orgInvcNo", 0)));
        // client.getPurchaseSales(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // Stock
        // client.saveStockMaster(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "itemCd", "DUMMY-ITEM-01", "rsdQty", 10)));
        // client.getStockMovements(VscuClient.request("tin", tin, "bhfId", bhfId, "lastReqDt", lastReqDt));
        // client.saveStockIo(VscuRequest.of(com.kra.json.JsonObjects.of("tin", tin, "bhfId", bhfId, "sarNo", 1, "sarTyCd", "11")));
    }
}
