package service;

import dao.ImportRequestDAO;
import dao.ImportRequestItemDAO;
import dao.RFQDAO;
import dao.RFQHistoryDAO;
import dao.RFQItemDAO;
import dao.SupplierMaterialDAO;

import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.ImportRequest;
import model.ImportRequestItem;
import model.RequestForQuotation;
import model.Supplier;
import model.SupplierMaterial;
import model.User;

public class CreateRFQService {

    private final ImportRequestDAO importRequestDAO = new ImportRequestDAO();
    private final ImportRequestItemDAO importRequestItemDAO = new ImportRequestItemDAO();
    private final SupplierMaterialDAO supplierMaterialDAO = new SupplierMaterialDAO();
    private final RFQDAO rfqDAO = new RFQDAO();
    private final RFQItemDAO rfqItemDAO = new RFQItemDAO();
    private final RFQHistoryDAO rfqHistoryDAO = new RFQHistoryDAO();

    public ImportRequest getImportRequest(int importRequestId) {
        return importRequestDAO.getRequestById(importRequestId);
    }

    public List<ImportRequestItem> getImportRequestItems(int importRequestId) {
        return importRequestItemDAO.getItemsByImportRequestId(importRequestId);
    }

    public Map<Integer, List<SupplierMaterial>> getSupplierMaterialMap(List<ImportRequestItem> items) {
        Map<Integer, List<SupplierMaterial>> map = new HashMap<>();

        for (ImportRequestItem item : items) {
            List<SupplierMaterial> suppliers
                    = supplierMaterialDAO.getByMaterialId(item.getMaterialId());

            map.put(item.getId(), suppliers);
        }

        return map;
    }

    public void createRFQs(
            int importRequestId,
            int createdByUserId,
            Date quotationDeadline,
            String pricingType,
            String supplierMessage,
            Map<Integer, String[]> selectedSuppliersMap) {

        Map<Integer, List<Integer>> supplierToItemIds = new HashMap<>();

        for (Map.Entry<Integer, String[]> entry : selectedSuppliersMap.entrySet()) {
            int importRequestItemId = entry.getKey();
            String[] supplierIds = entry.getValue();

            for (String supplierIdRaw : supplierIds) {
                int supplierId = Integer.parseInt(supplierIdRaw);

                supplierToItemIds
                        .computeIfAbsent(supplierId, k -> new ArrayList<>())
                        .add(importRequestItemId);
            }
        }

        for (Map.Entry<Integer, List<Integer>> entry : supplierToItemIds.entrySet()) {
            int supplierId = entry.getKey();
            List<Integer> itemIds = entry.getValue();

            ImportRequest importRequest = new ImportRequest();
            importRequest.setId(importRequestId);

            Supplier supplier = new Supplier();
            supplier.setSupplierId(supplierId);

            User createdBy = new User();
            createdBy.setUserId(createdByUserId);

            RequestForQuotation rfq = new RequestForQuotation();
            rfq.setRfqCode(rfqDAO.generateNextRFQCode());
            rfq.setImportRequest(importRequest);
            rfq.setSupplier(supplier);
            rfq.setCreatedBy(createdBy);
            rfq.setQuotationDeadline(quotationDeadline);
            rfq.setPricingType(pricingType);
            rfq.setSupplierMessage(supplierMessage);
            rfq.setStatus("SENT");

            int rfqId = rfqDAO.createRFQ(rfq);

            if (rfqId > 0) {
                for (Integer itemId : itemIds) {
                    rfqItemDAO.createRFQItem(rfqId, itemId, null);
                }

                rfqHistoryDAO.createHistory(
                        rfqId,
                        "SENT",
                        "Quản lý tạo và gửi yêu cầu báo giá",
                        createdByUserId
                );
            }
        }
    }

}
