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
import model.RequestForQuotationItem;
import model.Supplier;
import model.SupplierMaterial;
import model.User;

public class RFQService {

    private final RFQDAO rfqDAO = new RFQDAO();
    private final RFQItemDAO rfqItemDAO = new RFQItemDAO();
    private final RFQHistoryDAO rfqHistoryDAO = new RFQHistoryDAO();
    private final ImportRequestDAO importRequestDAO = new ImportRequestDAO();
    private final ImportRequestItemDAO importRequestItemDAO = new ImportRequestItemDAO();
    private final SupplierMaterialDAO supplierMaterialDAO = new SupplierMaterialDAO();

    // ===== LIST RFQ =====
    public List<RequestForQuotation> getRFQsByPage(
            String rfqCode,
            String irCode,
            String status,
            String deadlineSort,
            int page,
            int pageSize) {

        // Bước 1: Service nhận điều kiện lọc từ Controller
        // Bước 2: Service gọi DAO để lấy dữ liệu từ Database
        return rfqDAO.getRFQsByPage(
                rfqCode,
                irCode,
                status,
                deadlineSort,
                page,
                pageSize
        );
    }

    public int countRFQs(String rfqCode, String irCode, String status) {

        // Bước 1: Service nhận điều kiện lọc từ Controller
        // Bước 2: Service gọi DAO để đếm tổng số bản ghi phù hợp
        return rfqDAO.countRFQs(rfqCode, irCode, status);
    }

    // ===== DETAIL RFQ =====
    public RequestForQuotation getRFQById(int rfqId) {
        // Bước 1: Service nhận rfqId từ Controller

        // Bước 2: Service gọi DAO để lấy thông tin RFQ
        return rfqDAO.getRFQById(rfqId);
    }

    public List<RequestForQuotationItem> getItemsByRFQId(int rfqId) {
        // Bước 1: Service nhận rfqId từ Controller

        // Bước 2: Service gọi DAO để lấy danh sách vật tư trong RFQ
        return rfqItemDAO.getItemsByRFQId(rfqId);
    }

    // ===== CREATE RFQ FORM =====
    public ImportRequest getImportRequest(int importRequestId) {
        // Bước 1: Service nhận importRequestId từ Controller

        // Bước 2: Service gọi DAO để lấy thông tin phiếu yêu cầu nhập
        return importRequestDAO.getRequestById(importRequestId);
    }

    public List<ImportRequestItem> getImportRequestItems(int importRequestId) {
        // Bước 1: Service nhận importRequestId từ Controller

        // Bước 2: Service gọi DAO để lấy danh sách vật tư của phiếu yêu cầu nhập
        return importRequestItemDAO.getItemsByImportRequestId(importRequestId);
    }

    public Map<Integer, List<SupplierMaterial>> getSupplierMaterialMap(List<ImportRequestItem> items) {
        // Bước 1: Tạo Map để lưu danh sách NCC theo từng item
        Map<Integer, List<SupplierMaterial>> map = new HashMap<>();

        // Bước 2: Duyệt từng vật tư trong phiếu yêu cầu nhập
        for (ImportRequestItem item : items) {

            // Bước 3: Lấy danh sách NCC có cung cấp material đó
            List<SupplierMaterial> suppliers
                    = supplierMaterialDAO.getByMaterialId(item.getMaterialId());

            // Bước 4: Đưa danh sách NCC vào Map
            // key = importRequestItemId
            // value = danh sách supplier cung cấp material đó
            map.put(item.getId(), suppliers);
        }

        // Bước 5: Trả Map về Controller để đưa sang View
        return map;
    }

    // ===== CREATE RFQ POST =====
    public void createRFQs(
            int importRequestId,
            int createdByUserId,
            Date quotationDeadline,
            String pricingType,
            String supplierMessage,
            Map<Integer, String[]> selectedSuppliersMap) {

        // Bước 1: Tạo Map để gom item theo từng supplier
        // key = supplierId
        // value = danh sách importRequestItemId mà supplier đó được chọn
        Map<Integer, List<Integer>> supplierToItemIds = new HashMap<>();

        // Bước 2: Duyệt Map từ Controller gửi xuống
        for (Map.Entry<Integer, String[]> entry : selectedSuppliersMap.entrySet()) {

            // importRequestItemId là ID của vật tư trong phiếu yêu cầu nhập
            int importRequestItemId = entry.getKey();

            // supplierIds là danh sách NCC được chọn cho vật tư đó
            String[] supplierIds = entry.getValue();

            // Bước 3: Duyệt từng supplier được chọn
            for (String supplierIdRaw : supplierIds) {

                // Bước 4: Convert supplierId từ String sang int
                int supplierId = Integer.parseInt(supplierIdRaw);

                // Bước 5: Gom item vào đúng supplier
                supplierToItemIds
                        .computeIfAbsent(supplierId, k -> new ArrayList<>())
                        .add(importRequestItemId);
            }
        }

        // Bước 6: Mỗi supplier sẽ tạo 1 RFQ riêng
        for (Map.Entry<Integer, List<Integer>> entry : supplierToItemIds.entrySet()) {

            int supplierId = entry.getKey();
            List<Integer> itemIds = entry.getValue();

            // Bước 7: Tạo object ImportRequest để gắn vào RFQ
            ImportRequest importRequest = new ImportRequest();
            importRequest.setId(importRequestId);

            // Bước 8: Tạo object Supplier để gắn vào RFQ
            Supplier supplier = new Supplier();
            supplier.setSupplierId(supplierId);

            // Bước 9: Tạo object User đại diện cho người tạo RFQ
            User createdBy = new User();
            createdBy.setUserId(createdByUserId);

            // Bước 10: Tạo object RFQ
            RequestForQuotation rfq = new RequestForQuotation();
            rfq.setRfqCode(rfqDAO.generateNextRFQCode());
            rfq.setImportRequest(importRequest);
            rfq.setSupplier(supplier);
            rfq.setCreatedBy(createdBy);
            rfq.setQuotationDeadline(quotationDeadline);
            rfq.setPricingType(pricingType);
            rfq.setSupplierMessage(supplierMessage);
            rfq.setStatus("PENDING");

            // Bước 11: Gọi DAO để insert RFQ vào Database
            int rfqId = rfqDAO.createRFQ(rfq);

            // Bước 12: Nếu tạo RFQ thành công thì tạo RFQ items
            if (rfqId > 0) {

                // Bước 13: Insert từng item vào RequestForQuotationItems
                for (Integer itemId : itemIds) {
                    rfqItemDAO.createRFQItem(rfqId, itemId, null);
                }

                // Bước 14: Lưu lịch sử tạo RFQ
                rfqHistoryDAO.createHistory(
                        rfqId,
                        "PENDING",
                        "Quản lý tạo và gửi yêu cầu báo giá",
                        createdByUserId
                );
            }
        }

        // Bước 15: Tự động cập nhật trạng thái phiếu Yêu cầu nhập thành "Đã duyệt" (Approved)
        importRequestDAO.approveImportRequest(importRequestId);
    }
}
