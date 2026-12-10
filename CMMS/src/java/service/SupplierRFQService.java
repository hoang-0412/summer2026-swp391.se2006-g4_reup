package service;

import dao.SupplierRFQDAO;
import model.RFQ;
import java.util.List;
import java.util.Map;

public class SupplierRFQService {

    private final SupplierRFQDAO rfqDAO = new SupplierRFQDAO();

    public int getSupplierIdByUserId(int userId) {
        return rfqDAO.getSupplierIdByUserId(userId);
    }

    public List<RFQ> getRFQs(int supplierId, String statusFilter, String keyword) {
        return getRFQs(supplierId, statusFilter, keyword, null);
    }

    public List<RFQ> getRFQs(int supplierId, String statusFilter, String keyword, String itemsSort) {
        if (supplierId > 0) {
            rfqDAO.autoCancelExpiredRFQs(supplierId);
            return rfqDAO.getRFQsBySupplierId(supplierId, statusFilter, keyword, itemsSort);
        }
        return new java.util.ArrayList<>();
    }

    public Map<String, Integer> getStatusCounts(int supplierId) {
        return rfqDAO.getStatusCounts(supplierId);
    }

    public RFQ getRFQDetail(int rfqId, int supplierId) {
        return rfqDAO.getRFQDetailById(rfqId, supplierId);
    }

    public List<Map<String, Object>> getRFQItems(int rfqId) {
        return rfqDAO.getRFQItemsWithMaterialDetails(rfqId);
    }

    public boolean rejectRFQ(int rfqId, int supplierId) {
        return rejectRFQ(rfqId, supplierId, "Từ chối không có lý do cụ thể", 0);
    }

    public boolean rejectRFQ(int rfqId, int supplierId, String reason, int userId) {
        RFQ rfq = rfqDAO.getRFQDetailById(rfqId, supplierId);
        if (rfq != null) {
            String st = rfq.getStatus() != null ? rfq.getStatus().toUpperCase() : "";
            if ("PENDING".equals(st) || "SENT".equals(st) || "WAITING_QUOTATION".equals(st)) {
                return rfqDAO.updateRFQStatus(rfqId, "REJECTED", reason);
            }
        }
        return false;
    }

    public int submitQuotation(int rfqId, int supplierId, String leadTime, String paymentTerms, String overallNote, List<Map<String, Object>> quoteItems) throws Exception {
        return submitQuotation(rfqId, supplierId, leadTime, paymentTerms, overallNote, quoteItems, 0);
    }

    public int submitQuotation(int rfqId, int supplierId, String leadTime, String paymentTerms, String overallNote, List<Map<String, Object>> quoteItems, int userId) throws Exception {
        int newQuotationId = rfqDAO.insertSupplierQuotation(rfqId, supplierId, leadTime, paymentTerms, overallNote);
        if (newQuotationId <= 0) {
            throw new Exception("Hệ thống cơ sở dữ liệu không thể khởi tạo bản ghi dữ liệu Báo giá mới.");
        }

        for (Map<String, Object> item : quoteItems) {
            int rfqItemId = (int) item.get("rfqItemId");
            int qty = (int) item.get("qty");
            double price = (double) item.get("price");
            String itemNote = (String) item.get("itemNote");
            rfqDAO.insertQuotationItem(newQuotationId, rfqItemId, qty, price, itemNote);
        }

        rfqDAO.updateRFQStatus(rfqId, "QUOTED");
        return newQuotationId;
    }

    public List<Map<String, Object>> getQuotationHistory(int supplierId, String statusFilter, String keyword, String sort) {
        return getQuotationHistory(supplierId, statusFilter, keyword, sort, null, null);
    }

    public List<Map<String, Object>> getQuotationHistory(int supplierId, String statusFilter, String keyword, String sort, String fromDate, String toDate) {
        if (supplierId > 0) {
            return rfqDAO.getQuotationHistory(supplierId, statusFilter, keyword, sort, fromDate, toDate);
        }
        return new java.util.ArrayList<>();
    }

    public Map<String, Integer> getQuotationHistoryStatusCounts(int supplierId) {
        return rfqDAO.getQuotationHistoryStatusCounts(supplierId);
    }

    public Map<String, Object> getQuotationDetail(int quotationId, int supplierId) {
        if (quotationId > 0 && supplierId > 0) {
            return rfqDAO.getQuotationDetailById(quotationId, supplierId);
        }
        return null;
    }

    public List<Map<String, Object>> getQuotationItems(int quotationId) {
        if (quotationId > 0) {
            return rfqDAO.getQuotationItemsByQuotationId(quotationId);
        }
        return new java.util.ArrayList<>();
    }

    public boolean deleteQuotationsOrRfqs(List<String> keys, int supplierId) {
        if (keys == null || keys.isEmpty()) return false;
        boolean allSuccess = true;
        for (String key : keys) {
            if (key.startsWith("Q_")) {
                int qId = Integer.parseInt(key.substring(2).trim());
                Map<String, Object> detail = rfqDAO.getQuotationDetailById(qId, supplierId);
                if (detail != null && !detail.isEmpty()) {
                    boolean ok = rfqDAO.deleteQuotationOrRfq(key);
                    if (!ok) allSuccess = false;
                } else {
                    allSuccess = false;
                }
            } else if (key.startsWith("R_")) {
                int rfqId = Integer.parseInt(key.substring(2).trim());
                RFQ rfq = rfqDAO.getRFQDetailById(rfqId, supplierId);
                if (rfq != null) {
                    boolean ok = rfqDAO.deleteQuotationOrRfq(key);
                    if (!ok) allSuccess = false;
                } else {
                    allSuccess = false;
                }
            } else {
                allSuccess = false;
            }
        }
        return allSuccess;
    }
}
