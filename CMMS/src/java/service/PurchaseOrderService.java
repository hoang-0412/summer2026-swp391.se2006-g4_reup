package service;

import dao.PurchaseOrderDAO;
import dao.SupplierDAO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import model.PurchaseOrder;
import model.Supplier;

public class PurchaseOrderService {

    private final PurchaseOrderDAO purchaseOrderDAO = new PurchaseOrderDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    private static final int DEFAULT_PAGE_SIZE = 10;

    public List<PurchaseOrder> getPurchaseOrders(String keyword, String status, String supplierParam, String sortDate, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safePageSize = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;

        return purchaseOrderDAO.findByFilter(
                trimToNull(keyword),
                normalizeStatus(status),
                parseSupplierId(supplierParam),
                trimToNull(sortDate),
                safePage,
                safePageSize
        );
    }

    public int getPageSize() {
        return DEFAULT_PAGE_SIZE;
    }

    public int getTotalRecords(String keyword, String status, String supplierParam) {
        String normStatus = normalizeStatus(status);
        return purchaseOrderDAO.countByFilter(
                trimToNull(keyword),
                normStatus,
                parseSupplierId(supplierParam)
        );
    }

    public int getTotalPages(int totalRecords) {
        if (totalRecords <= 0) {
            return 1;
        }
        return (int) Math.ceil((double) totalRecords / DEFAULT_PAGE_SIZE);
    }

    public PurchaseOrder getPurchaseOrderById(int poId) {
        if (poId <= 0) {
            return null;
        }
        return purchaseOrderDAO.findById(poId);
    }

    public List<Map<String, Object>> getPurchaseOrderItemDetails(int poId) {
        List<Map<String, Object>> items = purchaseOrderDAO.findItemDetailsByPoId(poId);
        for (Map<String, Object> item : items) {
            int quantity = (int) item.get("quantity");
            BigDecimal unitPrice = (BigDecimal) item.get("unitPrice");
            item.put("lineTotal", calculateLineTotal(quantity, unitPrice));
        }
        return items;
    }

    public List<Supplier> getSuppliers() {
        return supplierDAO.getAllSuppliers();
    }

    public int getTotalCount() {
        return purchaseOrderDAO.countAll();
    }

    public int getPendingCount() {
        return purchaseOrderDAO.countByStatus(PurchaseOrderDAO.STATUS_PENDING);
    }

    public int getDoneCount() {
        return purchaseOrderDAO.countByStatus(PurchaseOrderDAO.STATUS_DONE);
    }

    public int getAbandonCount() {
        return purchaseOrderDAO.countByStatus(PurchaseOrderDAO.STATUS_ABANDON);
    }

    public List<String> getSupportedStatuses() {
        return List.of(
                PurchaseOrderDAO.STATUS_PENDING,
                "ARRIVED",
                "DELIVERIED",
                "APPROVED",
                PurchaseOrderDAO.STATUS_DONE,
                "COMPLETED",
                PurchaseOrderDAO.STATUS_REJECTED,
                "CANCELLED",
                PurchaseOrderDAO.STATUS_ABANDON,
                "OVERDUO"
        );
    }

    public String getStatusLabel(String status) {
        if (status == null) {
            return "Không xác định";
        }

        String upper = status.toUpperCase();
        if (PurchaseOrderDAO.STATUS_PENDING.equals(upper)) {
            return "Chờ xử lý";
        }
        if (PurchaseOrderDAO.STATUS_DONE.equals(upper)) {
            return "Đã giao hàng";
        }
        if (PurchaseOrderDAO.STATUS_ABANDON.equals(upper)) {
            return "Đã hủy đơn";
        }
        if ("APPROVED".equals(upper)) {
            return "Đã phê duyệt";
        }
        if ("COMPLETED".equals(upper)) {
            return "Hoàn thành";
        }
        if ("REJECTED".equals(upper)) {
            return "Đã từ chối";
        }
        if ("CANCELLED".equals(upper)) {
            return "Đã hủy đơn";
        }
        if ("ARRIVED".equals(upper)) {
            return "Hàng đã tới kho";
        }
        if ("DELIVERIED".equals(upper)) {
            return "Đã giao hàng";
        }
        if ("OVERDUO".equals(upper) || "OVERDUE".equals(upper)) {
            return "Quá hạn";
        }
        return status;
    }

    public String getStatusCssClass(String status) {
        if (status == null) {
            return "unknown";
        }

        String upper = status.toUpperCase();
        if (PurchaseOrderDAO.STATUS_PENDING.equals(upper)) {
            return "pending";
        }
        if (PurchaseOrderDAO.STATUS_DONE.equals(upper)) {
            return "done";
        }
        if (PurchaseOrderDAO.STATUS_ABANDON.equals(upper)) {
            return "abandon";
        }
        if ("APPROVED".equals(upper)) {
            return "approved";
        }
        if ("COMPLETED".equals(upper)) {
            return "done";
        }
        if ("REJECTED".equals(upper)) {
            return "rejected";
        }
        if ("CANCELLED".equals(upper)) {
            return "abandon";
        }
        if ("ARRIVED".equals(upper)) {
            return "approved";
        }
        if ("DELIVERIED".equals(upper)) {
            return "done";
        }
        if ("OVERDUO".equals(upper) || "OVERDUE".equals(upper)) {
            return "abandon";
        }
        return "unknown";
    }

    public String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return String.format("%02d/%02d/%04d", date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    public String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public BigDecimal calculateLineTotal(int quantity, BigDecimal unitPrice) {
        if (unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public String normalizeStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status.trim())) {
            return null;
        }

        return status.trim().toUpperCase();
    }

    public Integer parseSupplierId(String supplierParam) {
        if (supplierParam == null || supplierParam.isBlank()) {
            return null;
        }

        try {
            int id = Integer.parseInt(supplierParam.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
