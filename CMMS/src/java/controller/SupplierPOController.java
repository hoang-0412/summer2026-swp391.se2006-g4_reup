package controller;

import model.PurchaseOrder;
import model.User;
import service.SupplierPOService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller xử lý tất cả các yêu cầu liên quan đến Đơn nhập hàng (Purchase Order) của Supplier.
 * URL Patterns:
 *   - /supplier-po          : Danh sách các đơn nhập hàng gửi cho Supplier hiện tại (GET)
 *   - /supplier-po-detail   : Xem chi tiết vật tư trong đơn PO (GET)    
 */
@WebServlet(name = "SupplierPOController", urlPatterns = {
    "/supplier-po",
    "/supplier-po-detail",
    "/supplier-po-history",
    "/supplier-po-delivery"
})
public class SupplierPOController extends HttpServlet {

    private final SupplierPOService supplierPOService = new SupplierPOService();
    private static final int PAGE_SIZE = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);

        // 1. Kiểm tra đăng nhập
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        
        // 2. Lấy ID nhà cung cấp liên kết với tài khoản
        int supplierId = supplierPOService.getSupplierIdByUserId(currentUser.getUserId());
        if (supplierId == -1) {
            request.setAttribute("errorMsg", "Tài khoản của bạn hiện chưa được liên kết với bất kỳ Nhà cung cấp nào trong hệ thống. Vui lòng liên hệ Quản trị viên.");
            request.getRequestDispatcher("/view/403.jsp").forward(request, response);
            return;
        }

        // Tự động kiểm tra và cập nhật các đơn hàng quá hạn (PENDING quá expected_date) sang trạng thái OVERDUO
        supplierPOService.checkAndUpdateOverduePOs();

        String servletPath = request.getServletPath();

        // 3. Phân luồng điều hướng dựa trên URL
        if ("/supplier-po-detail".equals(servletPath)) {
            handlePoDetail(request, response, session, supplierId);
        } else if ("/supplier-po-history".equals(servletPath)) {
            handlePoHistory(request, response, session, supplierId);
        } else if ("/supplier-po-delivery".equals(servletPath)) {
            handlePoDelivery(request, response, session, supplierId);
        } else {
            handlePoList(request, response, session, supplierId);
        }
    }

    /**
     * Xử lý luồng xem danh sách đơn hàng (/supplier-po)
     */
    private void handlePoList(HttpServletRequest request, HttpServletResponse response, HttpSession session, int supplierId)
            throws ServletException, IOException {
        
        // Đọc thông báo lỗi hoặc thành công chuyển tiếp từ session (Flash attribute)
        String errorMsg = (String) session.getAttribute("errorMsg");
        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            session.removeAttribute("errorMsg");
        }
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }

        // Cố định bộ lọc: Chỉ lấy đơn hàng ở trạng thái 'PENDING' (Chờ giao hàng) và sắp xếp theo hạn giao gần nhất
        String status = "PENDING";
        String sortDate = "expected";
        String keyword = null;

        int page = 1;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isBlank()) {
                page = Math.max(Integer.parseInt(pageParam.trim()), 1);
            }
        } catch (NumberFormatException ignored) {}

        // Gọi Service thực hiện nghiệp vụ đếm số trang và lấy dữ liệu
        int totalRecords = supplierPOService.getTotalRecords(supplierId, keyword, status);
        int totalPages = supplierPOService.getTotalPages(totalRecords, PAGE_SIZE);

        if (page > totalPages) {
            page = totalPages;
        }
        if (page < 1) {
            page = 1;
        }

        List<PurchaseOrder> purchaseOrders = supplierPOService.getSupplierPurchaseOrders(
                supplierId, keyword, status, sortDate, page, PAGE_SIZE
        );

        // Gửi dữ liệu ra tầng hiển thị (JSP)
        request.setAttribute("purchaseOrders", purchaseOrders);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("supplierPOService", supplierPOService);

        request.getRequestDispatcher("/view/supplier-po.jsp").forward(request, response);
    }

    /**
     * Xử lý luồng xem danh sách đơn hàng đang vận chuyển (/supplier-po-delivery)
     */
    private void handlePoDelivery(HttpServletRequest request, HttpServletResponse response, HttpSession session, int supplierId)
            throws ServletException, IOException {
        
        String errorMsg = (String) session.getAttribute("errorMsg");
        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            session.removeAttribute("errorMsg");
        }
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }

        // Lọc các đơn hàng đang vận chuyển (status = DELIVERIED)
        String status = "DELIVERIED";
        String sortDate = "expected";
        String keyword = null;

        int page = 1;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isBlank()) {
                page = Math.max(Integer.parseInt(pageParam.trim()), 1);
            }
        } catch (NumberFormatException ignored) {}

        int totalRecords = supplierPOService.getTotalRecords(supplierId, keyword, status);
        int totalPages = supplierPOService.getTotalPages(totalRecords, PAGE_SIZE);

        if (page > totalPages) {
            page = totalPages;
        }
        if (page < 1) {
            page = 1;
        }

        List<PurchaseOrder> purchaseOrders = supplierPOService.getSupplierPurchaseOrders(
                supplierId, keyword, status, sortDate, page, PAGE_SIZE
        );

        request.setAttribute("purchaseOrders", purchaseOrders);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("supplierPOService", supplierPOService);

        request.getRequestDispatcher("/view/supplier-po-delivery.jsp").forward(request, response);
    }

    /**
     * Xử lý luồng xem danh sách đơn hàng lịch sử (/supplier-po-history)
     */
    private void handlePoHistory(HttpServletRequest request, HttpServletResponse response, HttpSession session, int supplierId)
            throws ServletException, IOException {
        
        String errorMsg = (String) session.getAttribute("errorMsg");
        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            session.removeAttribute("errorMsg");
        }
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }

        // Đọc tham số filter & search từ request
        String status = request.getParameter("status");
        String keyword = request.getParameter("keyword");
        String sort = request.getParameter("sort");
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        String period = request.getParameter("period");

        if (period != null && !period.isBlank()) {
            java.time.LocalDate now = java.time.LocalDate.now();
            java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
            if ("week".equalsIgnoreCase(period)) {
                fromDate = now.minusDays(7).format(dtf);
                toDate = now.format(dtf);
            } else if ("month".equalsIgnoreCase(period)) {
                fromDate = now.withDayOfMonth(1).format(dtf);
                toDate = now.format(dtf);
            } else if ("year".equalsIgnoreCase(period)) {
                fromDate = now.withDayOfYear(1).format(dtf);
                toDate = now.format(dtf);
            }
        }

        if (status == null || status.isBlank()) {
            status = "ALL";
        }
        if (sort == null || (!"asc".equalsIgnoreCase(sort) && !"desc".equalsIgnoreCase(sort))) {
            sort = "desc";
        }

        int page = 1;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isBlank()) {
                page = Math.max(Integer.parseInt(pageParam.trim()), 1);
            }
        } catch (NumberFormatException ignored) {}

        String queryStatus = "ALL".equalsIgnoreCase(status) ? "HISTORY_ALL" : status;

        int totalRecords = supplierPOService.getTotalRecords(supplierId, keyword, queryStatus, fromDate, toDate);
        int totalPages = supplierPOService.getTotalPages(totalRecords, PAGE_SIZE);

        if (page > totalPages) {
            page = totalPages;
        }
        if (page < 1) {
            page = 1;
        }

        List<PurchaseOrder> purchaseOrders = supplierPOService.getSupplierPurchaseOrders(
                supplierId, keyword, queryStatus, sort, fromDate, toDate, page, PAGE_SIZE
        );

        request.setAttribute("purchaseOrders", purchaseOrders);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("statusFilter", status);
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.setAttribute("sort", sort);
        request.setAttribute("fromDate", fromDate != null ? fromDate : "");
        request.setAttribute("toDate", toDate != null ? toDate : "");
        request.setAttribute("supplierPOService", supplierPOService);

        request.getRequestDispatcher("/view/supplier-po-history.jsp").forward(request, response);
    }

    private void handlePoDetail(HttpServletRequest request, HttpServletResponse response, HttpSession session, int supplierId)
            throws ServletException, IOException {
        
        // Đọc thông báo lỗi hoặc thành công chuyển tiếp từ session
        String errorMsg = (String) session.getAttribute("errorMsg");
        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            session.removeAttribute("errorMsg");
        }
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }

        int poId = -1;
        try {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isBlank()) {
                poId = Integer.parseInt(idParam.trim());
            }
        } catch (NumberFormatException ignored) {}

        if (poId <= 0) {
            session.setAttribute("errorMsg", "Mã đơn hàng không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/supplier-po");
            return;
        }

        // Gọi Service lấy thông tin PO kèm kiểm tra bảo mật quyền sở hữu (chặn IDOR)
        PurchaseOrder purchaseOrder = supplierPOService.getSupplierPoDetail(poId, supplierId);
        if (purchaseOrder == null) {
            session.setAttribute("errorMsg", "Đơn hàng không tồn tại hoặc bạn không có quyền truy cập vào đơn hàng này.");
            response.sendRedirect(request.getContextPath() + "/supplier-po");
            return;
        }

        // Lấy danh sách các mặt hàng chi tiết trong đơn hàng
        List<Map<String, Object>> itemDetails = supplierPOService.getPoItemDetails(poId);

        // Gửi dữ liệu ra tầng hiển thị (JSP)
        request.setAttribute("purchaseOrder", purchaseOrder);
        request.setAttribute("itemDetails", itemDetails);
        request.setAttribute("supplierPOService", supplierPOService);

        request.getRequestDispatcher("/view/supplier-po-detail.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);

        // 1. Kiểm tra đăng nhập
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        
        // 2. Lấy ID nhà cung cấp liên kết với tài khoản
        int supplierId = supplierPOService.getSupplierIdByUserId(currentUser.getUserId());
        if (supplierId == -1) {
            request.setAttribute("errorMsg", "Tài khoản của bạn hiện chưa được liên kết với bất kỳ Nhà cung cấp nào trong hệ thống. Vui lòng liên hệ Quản trị viên.");
            request.getRequestDispatcher("/view/403.jsp").forward(request, response);
            return;
        }

        // Tự động kiểm tra và cập nhật các đơn hàng quá hạn (PENDING quá expected_date) sang trạng thái OVERDUO
        supplierPOService.checkAndUpdateOverduePOs();

        String action = request.getParameter("action");
        String servletPath = request.getServletPath();

        if ("/supplier-po-history".equals(servletPath) && "delete".equals(action)) {
            String[] poIdsStr = request.getParameterValues("poIds");
            
            if (poIdsStr == null || poIdsStr.length == 0) {
                session.setAttribute("errorMsg", "Không có đơn hàng nào được chọn để xóa.");
                response.sendRedirect(request.getContextPath() + "/supplier-po-history");
                return;
            }
            
            try {
                java.util.List<Integer> poIds = new java.util.ArrayList<>();
                for (String idStr : poIdsStr) {
                    poIds.add(Integer.parseInt(idStr.trim()));
                }
                
                boolean success = supplierPOService.deletePurchaseOrders(poIds, supplierId);
                if (success) {
                    session.setAttribute("successMsg", "Đã xóa thành công các đơn nhập được chọn khỏi CSDL.");
                } else {
                    session.setAttribute("errorMsg", "Không thể xóa các đơn nhập được chọn.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMsg", "Đã xảy ra lỗi khi thực hiện xóa.");
            }
            response.sendRedirect(request.getContextPath() + "/supplier-po-history");
            return;
        }

        String idParam = request.getParameter("id");
        int poId = -1;
        try {
            if (idParam != null && !idParam.isBlank()) {
                poId = Integer.parseInt(idParam.trim());
            }
        } catch (NumberFormatException ignored) {}

        if (poId <= 0) {
            session.setAttribute("errorMsg", "Mã đơn hàng không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/supplier-po");
            return;
        }

        if ("confirm".equals(action)) {
            boolean success = supplierPOService.confirmPurchaseOrder(poId, supplierId);
            if (success) {
                session.setAttribute("successMsg", "Đơn hàng PO-" + poId + " đã được xác nhận thành công.");
                response.sendRedirect(request.getContextPath() + "/supplier-po-detail?id=" + poId + "&from=delivery");
            } else {
                session.setAttribute("errorMsg", "Không thể xác nhận đơn hàng này.");
                response.sendRedirect(request.getContextPath() + "/supplier-po-detail?id=" + poId);
            }
            return;
        } else if ("reject".equals(action)) {
            String reason = request.getParameter("reason");
            if (reason == null || reason.isBlank()) {
                session.setAttribute("errorMsg", "Lý do từ chối không được để trống.");
                response.sendRedirect(request.getContextPath() + "/supplier-po-detail?id=" + poId);
                return;
            }
            boolean success = supplierPOService.rejectPurchaseOrder(poId, supplierId, reason);
            if (success) {
                session.setAttribute("successMsg", "Đơn hàng PO-" + poId + " đã bị từ chối.");
            } else {
                session.setAttribute("errorMsg", "Không thể từ chối đơn hàng này.");
            }
            response.sendRedirect(request.getContextPath() + "/supplier-po-detail?id=" + poId);
        } else if ("arrived".equals(action)) {
            boolean success = supplierPOService.arrivedPurchaseOrder(poId, supplierId);
            if (success) {
                session.setAttribute("successMsg", "Đơn hàng PO-" + poId + " đã cập nhật trạng thái: Đã đến nơi.");
                response.sendRedirect(request.getContextPath() + "/supplier-po-detail?id=" + poId + "&from=history");
            } else {
                session.setAttribute("errorMsg", "Không thể cập nhật trạng thái đơn hàng này.");
                response.sendRedirect(request.getContextPath() + "/supplier-po-detail?id=" + poId + "&from=delivery");
            }
            return;
        } else {
            doGet(request, response);
        }
    }
}
