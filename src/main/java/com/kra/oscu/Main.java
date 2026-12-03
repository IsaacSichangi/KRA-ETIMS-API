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
