package service;

import dao.PurchaseOrderDAO;
import dao.SupplierRFQDAO;
import model.PurchaseOrder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Lớp dịch vụ xử lý logic nghiệp vụ và bảo mật liên quan đến Đơn nhập hàng (Purchase Order) của Supplier.
 */
public class SupplierPOService {

    private final PurchaseOrderDAO purchaseOrderDAO = new PurchaseOrderDAO();
    private final SupplierRFQDAO supplierRFQDAO = new SupplierRFQDAO();

    private static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * Lấy supplier_id từ user_id của tài khoản đăng nhập.
     * 
     * @param userId ID người dùng
     * @return ID nhà cung cấp tương ứng, hoặc -1 nếu không tìm thấy
     */
    public int getSupplierIdByUserId(int userId) {
        return supplierRFQDAO.getSupplierIdByUserId(userId);
    }

    /**
     * Lấy danh sách các đơn nhập hàng của nhà cung cấp hiện tại, hỗ trợ tìm kiếm, lọc, sắp xếp và phân trang.
     */
    public List<PurchaseOrder> getSupplierPurchaseOrders(int supplierId, String keyword, String status, String sortDate, int page, int pageSize) {
        return getSupplierPurchaseOrders(supplierId, keyword, status, sortDate, null, null, page, pageSize);
    }

    /**
     * Lấy danh sách các đơn nhập hàng của nhà cung cấp hiện tại, hỗ trợ tìm kiếm, lọc, sắp xếp và phân trang kèm lọc khoảng ngày.
     */
    public List<PurchaseOrder> getSupplierPurchaseOrders(int supplierId, String keyword, String status, String sortDate, String fromDate, String toDate, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safePageSize = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;

        return purchaseOrderDAO.findByFilter(
                trimToNull(keyword),
                normalizeStatus(status),
                supplierId, // Lọc nghiêm ngặt theo ID của Supplier để đảm bảo tính riêng tư dữ liệu
                trimToNull(sortDate),
                trimToNull(fromDate),
                trimToNull(toDate),
                safePage,
                safePageSize
        );
    }

    public int getTotalRecords(int supplierId, String keyword, String status) {
        return getTotalRecords(supplierId, keyword, status, null, null);
    }

    /**
     * Lấy tổng số lượng đơn hàng khớp bộ lọc của nhà cung cấp để phục vụ tính số trang phân trang kèm lọc khoảng ngày.
     */
    public int getTotalRecords(int supplierId, String keyword, String status, String fromDate, String toDate) {
        return purchaseOrderDAO.countByFilter(
                trimToNull(keyword),
                normalizeStatus(status),
                supplierId,
                trimToNull(fromDate),
                trimToNull(toDate)
        );
    }

    /**
     * Lấy thống kê số lượng đơn hàng theo từng trạng thái của nhà cung cấp.
     */
    public java.util.Map<String, Integer> getStatusCounts(int supplierId) {
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        int all = purchaseOrderDAO.countByFilter(null, null, supplierId);
        int pending = purchaseOrderDAO.countByFilter(null, "PENDING", supplierId);
        int rejected = purchaseOrderDAO.countByFilter(null, "REJECTED", supplierId);
        int deliveried = purchaseOrderDAO.countByFilter(null, "DELIVERIED", supplierId);
        int arrived = purchaseOrderDAO.countByFilter(null, "ARRIVED", supplierId);
        int completed = purchaseOrderDAO.countByFilter(null, "COMPLETED", supplierId);
        int overduo = purchaseOrderDAO.countByFilter(null, "OVERDUO", supplierId);
        
        counts.put("ALL", all);
        counts.put("PENDING", pending);
        counts.put("REJECTED", rejected);
        counts.put("CANCELLED", rejected); // Dự phòng cho JSP cũ
        counts.put("ABANDON", rejected); // Dự phòng cho JSP cũ
        counts.put("DELIVERIED", deliveried);
        counts.put("APPROVED", deliveried); // Dự phòng cho JSP cũ
        counts.put("DELIVERY", deliveried); // Dự phòng cho JSP cũ
        counts.put("ARRIVED", arrived);
        counts.put("COMPLETED", completed);
        counts.put("DONE", completed); // Dự phòng cho JSP cũ
        counts.put("OVERDUO", overduo);
        return counts;
    }


    /**
     * Tính toán tổng số trang dựa trên tổng số bản ghi và kích thước trang.
     */
    public int getTotalPages(int totalRecords, int pageSize) {
        int size = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;
        if (totalRecords <= 0) {
            return 1;
        }
        return (int) Math.ceil((double) totalRecords / size);
    }

    /**
     * Lấy chi tiết đơn PO và kiểm tra quyền sở hữu đơn hàng để ngăn chặn lỗ hổng IDOR.
     * 
     * @param poId ID của đơn hàng
     * @param supplierId ID nhà cung cấp đang yêu cầu truy cập
     * @return Đối tượng PurchaseOrder nếu hợp lệ, ngược lại trả về null
     */
    public PurchaseOrder getSupplierPoDetail(int poId, int supplierId) {
        if (poId <= 0 || supplierId <= 0) {
            return null;
        }
        PurchaseOrder po = purchaseOrderDAO.findById(poId);
        // Kiểm tra bảo mật: PO phải tồn tại và có supplier_id khớp với nhà cung cấp đang đăng nhập
        if (po != null && po.getSupplierId() == supplierId) {
            return po;
        }
        return null;
    }

    /**
     * Lấy danh sách các mặt hàng chi tiết trong đơn PO kèm theo thành tiền đã được tính toán.
     */
    public List<Map<String, Object>> getPoItemDetails(int poId) {
        List<Map<String, Object>> items = purchaseOrderDAO.findItemDetailsByPoId(poId);
        for (Map<String, Object> item : items) {
            int quantity = (int) item.get("quantity");
            BigDecimal unitPrice = (BigDecimal) item.get("unitPrice");
            item.put("lineTotal", calculateLineTotal(quantity, unitPrice));
        }
        return items;
    }

    /**
     * Tính thành tiền cho dòng vật tư.
     */
    public BigDecimal calculateLineTotal(int quantity, BigDecimal unitPrice) {
        if (unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Định dạng LocalDate sang chuỗi hiển thị dd/MM/yyyy.
     */
    public String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return String.format("%02d/%02d/%04d", date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    /**
     * Định dạng LocalDateTime sang chuỗi hiển thị dd/MM/yyyy HH:mm.
     */
    public String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    /**
     * Lấy tên nhãn hiển thị trực quan cho trạng thái PO.
     */
    public String getStatusLabel(String status) {
        if (status == null) {
            return "Không xác định";
        }
        String upper = status.toUpperCase();
        if ("PENDING".equals(upper)) {
            return "Chờ xử lý";
        }
        if ("DELIVERIED".equals(upper) || "APPROVED".equals(upper) || "DELIVERY".equals(upper)) {
            return "Đang vận chuyển";
        }
        if ("ARRIVED".equals(upper)) {
            return "Đã đến nơi";
        }
        if ("COMPLETED".equals(upper) || "DONE".equals(upper)) {
            return "Đã hoàn thành";
        }
        if ("REJECTED".equals(upper) || "CANCELLED".equals(upper) || "ABANDON".equals(upper)) {
            return "Đã từ chối";
        }
        if ("OVERDUO".equals(upper)) {
            return "Quá hạn";
        }
        return status;
    }

    /**
     * Lấy lớp CSS tương ứng để tô màu nhãn trạng thái đơn hàng.
     */
    public String getStatusCssClass(String status) {
        if (status == null) {
            return "unknown";
        }
        String upper = status.toUpperCase();
        if ("PENDING".equals(upper)) {
            return "pending";
        }
        if ("DELIVERIED".equals(upper) || "APPROVED".equals(upper) || "DELIVERY".equals(upper)) {
            return "delivery";
        }
        if ("ARRIVED".equals(upper)) {
            return "arrived";
        }
        if ("COMPLETED".equals(upper) || "DONE".equals(upper)) {
            return "done";
        }
        if ("REJECTED".equals(upper) || "CANCELLED".equals(upper) || "ABANDON".equals(upper)) {
            return "rejected";
        }
        if ("OVERDUO".equals(upper)) {
            return "overduo";
        }
        return "unknown";
    }

    /**
     * Danh sách các trạng thái được hệ thống hỗ trợ thực tế.
     */
    public List<String> getSupportedStatuses() {
        return List.of(
                "PENDING",
                "REJECTED",
                "DELIVERIED",
                "ARRIVED",
                "COMPLETED",
                "OVERDUO"
        );
    }

    /**
     * Chuẩn hóa và làm sạch trạng thái đầu vào.
     */
    public String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String upper = status.trim().toUpperCase();
        if ("HISTORY_ALL".equals(upper) || "PENDING_ALL".equals(upper)) {
            return upper;
        }
        if (getSupportedStatuses().contains(upper) || "DONE".equals(upper) || "ABANDON".equals(upper) || "APPROVED".equals(upper) || "DELIVERY".equals(upper) || "CANCELLED".equals(upper)) {
            if ("DONE".equals(upper)) return "COMPLETED";
            if ("ABANDON".equals(upper) || "CANCELLED".equals(upper)) return "REJECTED";
            if ("APPROVED".equals(upper) || "DELIVERY".equals(upper)) return "DELIVERIED";
            return upper;
        }
        return null;
    }

    /**
     * Xác nhận đơn hàng (chuyển sang trạng thái APPROVED - Đang vận chuyển).
     */
    public boolean confirmPurchaseOrder(int poId, int supplierId) {
        PurchaseOrder po = getSupplierPoDetail(poId, supplierId);
        if (po != null && "PENDING".equalsIgnoreCase(po.getStatus())) {
            return purchaseOrderDAO.updateStatus(poId, "DELIVERIED", null);
        }
        return false;
    }

    /**
     * Báo hàng đã đến nơi (chuyển sang trạng thái ARRIVED).
     */
    public boolean arrivedPurchaseOrder(int poId, int supplierId) {
        PurchaseOrder po = getSupplierPoDetail(poId, supplierId);
        if (po != null && "DELIVERIED".equalsIgnoreCase(po.getStatus())) {
            return purchaseOrderDAO.updateStatus(poId, "ARRIVED", null);
        }
        return false;
    }

    /**
     * Từ chối đơn hàng (chuyển sang trạng thái REJECTED - Bị từ chối và lưu lý do từ chối).
     */
    public boolean rejectPurchaseOrder(int poId, int supplierId, String reason) {
        PurchaseOrder po = getSupplierPoDetail(poId, supplierId);
        if (po != null && "PENDING".equalsIgnoreCase(po.getStatus())) {
            String safeReason = (reason == null || reason.isBlank()) ? "Từ chối bởi nhà cung cấp" : reason.trim();
            return purchaseOrderDAO.updateStatus(poId, "REJECTED", safeReason);
        }
        return false;
    }

    public boolean deletePurchaseOrders(List<Integer> poIds, int supplierId) {
        if (poIds == null || poIds.isEmpty()) return false;
        boolean allSuccess = true;
        for (int poId : poIds) {
            PurchaseOrder po = purchaseOrderDAO.findById(poId);
            if (po != null && po.getSupplierId() == supplierId) {
                boolean ok = purchaseOrderDAO.deleteById(poId);
                if (!ok) {
                    allSuccess = false;
                }
            } else {
                allSuccess = false;
            }
        }
        return allSuccess;
    }

    public boolean isExpectedDateWarning(LocalDate expectedDate) {
        if (expectedDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(today, expectedDate);
        return daysDiff <= 3;
    }

    public void checkAndUpdateOverduePOs() {
        purchaseOrderDAO.updateOverduePOs();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
