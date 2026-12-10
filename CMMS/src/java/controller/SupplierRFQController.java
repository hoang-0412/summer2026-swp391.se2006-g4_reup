package controller;

import model.RFQ;
import model.User;
import service.SupplierRFQService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller xử lý tất cả các trang RFQ dành cho Supplier.
 * URL Patterns:
 *   - /supplier-rfq          : Danh sách RFQ
 *   - /supplier-rfq-detail   : Chi tiết một RFQ (GET) + Từ chối RFQ (POST)
  *   - /supplier-rfq-submit-quotation : Lập báo giá (GET) + Nộp báo giá (POST)
  *   - /supplier-rfq-history  : Lịch sử báo giá
  */
@WebServlet(name = "SupplierRFQController", urlPatterns = {
    "/supplier-rfq",
    "/supplier-rfq-detail",
    "/supplier-rfq-submit-quotation",
    "/supplier-submit-quotation",
    "/supplier-rfq-history",
    "/supplier-rfq-history-detail"
})
public class SupplierRFQController extends HttpServlet {

    private final SupplierRFQService rfqService = new SupplierRFQService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Kiểm tra đăng nhập
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String servletPath = request.getServletPath();

        if ("/supplier-rfq-detail".equals(servletPath)) {
            handleRFQDetailGet(request, response, session, currentUser);
        } else if ("/supplier-rfq-submit-quotation".equals(servletPath) || "/supplier-submit-quotation".equals(servletPath)) {
            handleSubmitQuotationGet(request, response, session, currentUser);
        } else if ("/supplier-rfq-history".equals(servletPath)) {
            handleQuotationHistoryGet(request, response, session, currentUser);
        } else if ("/supplier-rfq-history-detail".equals(servletPath)) {
            handleQuotationHistoryDetailGet(request, response, session, currentUser);
        } else {
            // Mặc định: /supplier-rfq – Danh sách RFQ
            handleRFQListGet(request, response, session, currentUser);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String servletPath = request.getServletPath();

        if ("/supplier-rfq-history".equals(servletPath)) {
            String action = request.getParameter("action");
            if ("delete".equals(action)) {
                handleQuotationDeletePost(request, response, session, currentUser);
            } else {
                doGet(request, response);
            }
        } else if ("/supplier-rfq-detail".equals(servletPath)) {
            handleRFQDetailPost(request, response, session, currentUser);
        } else if ("/supplier-rfq-submit-quotation".equals(servletPath) || "/supplier-submit-quotation".equals(servletPath)) {
            handleSubmitQuotationPost(request, response, session, currentUser);
        } else {
            // /supplier-rfq – fallback về GET
            doGet(request, response);
        }
    }

    // =========================================================================
    // Danh sách RFQ (/supplier-rfq)
    // =========================================================================

    private void handleRFQListGet(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {

        // Đọc thông báo thành công hoặc lỗi từ session (nếu có)
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }
        String errorMsgSession = (String) session.getAttribute("errorMsg");
        if (errorMsgSession != null) {
            request.setAttribute("errorMsg", errorMsgSession);
            session.removeAttribute("errorMsg");
        }

        // Đọc tham số filter & search từ request
        String statusFilter = request.getParameter("status");
        String keyword      = request.getParameter("keyword");
        String pageParam    = request.getParameter("page");
        String itemsSort    = request.getParameter("itemsSort");

        if (statusFilter == null || statusFilter.trim().isEmpty()) {
            statusFilter = "ALL";
        }
        if (keyword == null) {
            keyword = "";
        }
        if (itemsSort == null || itemsSort.trim().isEmpty()) {
            itemsSort = "DEFAULT";
        }

        // Phân trang
        int pageSize    = 5;
        int currentPage = 1;
        try {
            currentPage = Integer.parseInt(pageParam);
            if (currentPage < 1) currentPage = 1;
        } catch (NumberFormatException ignore) {}

        // Lấy supplier_id từ user_id
        int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());

        List<RFQ> allRFQs;
        Map<String, Integer> statusCounts;

        if (supplierId == -1) {
            // Supplier chưa liên kết bảng Suppliers -> hiển thị trang trống
            allRFQs      = new java.util.ArrayList<>();
            statusCounts = new java.util.LinkedHashMap<>();
            statusCounts.put("ALL", 0);
            statusCounts.put("WAITING_QUOTATION", 0);
            statusCounts.put("SENT", 0);
            statusCounts.put("QUOTED", 0);
            statusCounts.put("CLOSED", 0);
            statusCounts.put("CANCELLED", 0);
            request.setAttribute("errorMsg",
                "Tài khoản của bạn chưa được liên kết với nhà cung cấp. Vui lòng liên hệ quản trị viên.");
        } else {
            allRFQs      = rfqService.getRFQs(supplierId, statusFilter, keyword, itemsSort);
            statusCounts = rfqService.getStatusCounts(supplierId);
        }

        // Phân trang
        int totalRecords = allRFQs.size();
        int totalPages   = (int) Math.ceil((double) totalRecords / pageSize);
        if (totalPages < 1) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int fromIndex  = (currentPage - 1) * pageSize;
        int toIndex    = Math.min(fromIndex + pageSize, totalRecords);
        List<RFQ> pagedRFQs = allRFQs.subList(fromIndex, toIndex);

        // Đặt attributes cho JSP
        request.setAttribute("rfqList",      pagedRFQs);
        request.setAttribute("statusCounts", statusCounts);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("totalPages",   totalPages);
        request.setAttribute("currentPage",  currentPage);
        request.setAttribute("pageSize",     pageSize);
        request.setAttribute("statusFilter", statusFilter);
        request.setAttribute("keyword",      keyword);
        request.setAttribute("itemsSort",    itemsSort);

        request.getRequestDispatcher("/view/supplier-rfq.jsp")
               .forward(request, response);
    }

    // =========================================================================
    // Chi tiết RFQ – GET (/supplier-rfq-detail)
    // =========================================================================

    private void handleRFQDetailGet(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {

        // Kiểm tra quyền an toàn (Màn hình này thuộc phân hệ /supplier-)
        if (!"SUPPLIER".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Lấy rfqId từ URL query string (?id=...)
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq");
            return;
        }

        try {
            int rfqId = Integer.parseInt(idParam.trim());

            // Lấy supplier_id dựa trên user_id của tài khoản đang đăng nhập
            int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());

            if (supplierId <= 0) {
                request.setAttribute("errorMsg", "Tài khoản của bạn chưa được liên kết với Nhà cung cấp nào trong hệ thống.");
                request.getRequestDispatcher("/view/supplier-rfq-detail.jsp").forward(request, response);
                return;
            }

            // 1. Lấy thông tin chung của RFQ (Có kiểm tra bảo mật đúng rfq của supplierId này)
            RFQ rfq = rfqService.getRFQDetail(rfqId, supplierId);
            if (rfq == null) {
                // Không tìm thấy hoặc RFQ này không thuộc về nhà cung cấp này
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy yêu cầu báo giá hoặc bạn không có quyền truy cập.");
                return;
            }

            // 2. Lấy danh sách chi tiết các nguyên vật liệu cần báo giá trong RFQ này
            List<Map<String, Object>> rfqItems = rfqService.getRFQItems(rfqId);

            // 3. Đẩy dữ liệu ra Request Scope để hiển thị lên JSP
            request.setAttribute("rfq", rfq);
            request.setAttribute("rfqItems", rfqItems);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Định dạng mã yêu cầu báo giá không hợp lệ.");
            return;
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Đã xảy ra hệ thống: " + e.getMessage());
        }

        // Forward sang giao diện chi tiết nằm trong thư mục view
        request.getRequestDispatcher("/view/supplier-rfq-detail.jsp").forward(request, response);
    }

    // =========================================================================
    // Chi tiết RFQ – POST: Từ chối RFQ (/supplier-rfq-detail)
    // =========================================================================

    private void handleRFQDetailPost(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {

        if (!"SUPPLIER".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action     = request.getParameter("action");
        String rfqIdParam = request.getParameter("rfqId");

        if ("reject".equalsIgnoreCase(action) && rfqIdParam != null && !rfqIdParam.trim().isEmpty()) {
            try {
                int rfqId      = Integer.parseInt(rfqIdParam.trim());
                int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());
                String reason  = request.getParameter("reason");

                if (reason == null || reason.trim().isEmpty()) {
                    session.setAttribute("errorMsg", "Vui lòng không bỏ trống lý do từ chối.");
                    response.sendRedirect(request.getContextPath() + "/supplier-rfq-detail?id=" + rfqIdParam);
                    return;
                }

                // Xác minh quyền sở hữu RFQ và thực hiện từ chối
                boolean success = rfqService.rejectRFQ(rfqId, supplierId, reason, currentUser.getUserId());
                if (success) {
                    session.setAttribute("successMsg", "Đã từ chối yêu cầu báo giá thành công!");
                } else {
                    session.setAttribute("errorMsg", "Không thể từ chối yêu cầu báo giá này.");
                }
                response.sendRedirect(request.getContextPath() + "/supplier-rfq-detail?id=" + rfqIdParam);
                return;
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMsg", "Lỗi hệ thống khi từ chối yêu cầu báo giá: " + e.getMessage());
            }
        }
        if (rfqIdParam != null && !rfqIdParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq-detail?id=" + rfqIdParam);
        } else {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq");
        }
    }

    // =========================================================================
    // Lập báo giá – GET (/supplier-submit-quotation)
    // =========================================================================

    private void handleSubmitQuotationGet(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {

        if (!"SUPPLIER".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq");
            return;
        }

        try {
            int rfqId      = Integer.parseInt(idParam.trim());
            int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());

            if (supplierId <= 0) {
                request.setAttribute("errorMsg", "Tài khoản hiện tại chưa liên kết với Nhà cung cấp nào.");
                request.getRequestDispatcher("/view/supplier-submit-quotation.jsp").forward(request, response);
                return;
            }

            RFQ rfq = rfqService.getRFQDetail(rfqId, supplierId);
            if (rfq == null) {
                request.setAttribute("errorMsg", "Yêu cầu báo giá không tồn tại hoặc bạn không có quyền xử lý.");
                response.sendRedirect(request.getContextPath() + "/supplier-rfq");
                return;
            }

            List<Map<String, Object>> rfqItems = rfqService.getRFQItems(rfqId);

            request.setAttribute("rfq", rfq);
            request.setAttribute("rfqItems", rfqItems);
            request.getRequestDispatcher("/view/supplier-submit-quotation.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/supplier-rfq");
        }
    }

    // =========================================================================
    // Nộp báo giá – POST (/supplier-submit-quotation)
    // =========================================================================

    private void handleSubmitQuotationPost(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {

        if (!"SUPPLIER".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String rfqIdParam = request.getParameter("rfqId");
        if (rfqIdParam == null || rfqIdParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq");
            return;
        }

        try {
            int rfqId            = Integer.parseInt(rfqIdParam.trim());
            String deliveryLeadTime = request.getParameter("deliveryLeadTime");
            String paymentTerms     = request.getParameter("paymentTerms");
            String overallNote      = request.getParameter("overallNote");

            int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());
            List<Map<String, Object>> rfqItems = rfqService.getRFQItems(rfqId);

            List<Map<String, Object>> quoteItems = new ArrayList<>();
            if (rfqItems != null) {
                for (Map<String, Object> item : rfqItems) {

                    // Cơ chế bảo vệ hệ thống khỏi lỗi ép kiểu dữ liệu số lượng (Number -> Integer)
                    int qty = 0;
                    Object qtyObj = item.get("quantity");
                    if (qtyObj instanceof Number) {
                        qty = ((Number) qtyObj).intValue();
                    } else if (qtyObj != null) {
                        qty = Integer.parseInt(qtyObj.toString());
                    }

                    // Đồng bộ cách nhận mã vật tư
                    String mCode = (item.get("material_code") != null) ? item.get("material_code").toString() : "";
                    if (mCode.isEmpty() && item.get("materialCode") != null) {
                        mCode = item.get("materialCode").toString();
                    }

                    // Trích xuất đơn giá từ ô input có thuộc tính name="price_MÃ_VẬT_TƯ"
                    String priceStr = request.getParameter("price_" + mCode);
                    double price = 0;
                    if (priceStr != null && !priceStr.trim().isEmpty()) {
                        price = Double.parseDouble(priceStr.trim());
                    }

                    // Trích xuất ghi chú sản phẩm riêng của dòng này
                    String itemNote = request.getParameter("note_" + mCode);
                    int rfqItemId = 0;
                    Object rfqItemIdObj = item.get("rfq_item_id");
                    if (rfqItemIdObj instanceof Number) {
                        rfqItemId = ((Number) rfqItemIdObj).intValue();
                    } else if (rfqItemIdObj != null) {
                        rfqItemId = Integer.parseInt(rfqItemIdObj.toString());
                    }

                    Map<String, Object> quoteItem = new HashMap<>();
                    quoteItem.put("rfqItemId", rfqItemId);
                    quoteItem.put("qty", qty);
                    quoteItem.put("price", price);
                    quoteItem.put("itemNote", itemNote);
                    quoteItems.add(quoteItem);
                }
            }

            // Gọi Service thực hiện lưu trữ thông tin Báo giá và lưu lịch sử
            int newQuotationId = rfqService.submitQuotation(rfqId, supplierId, deliveryLeadTime, paymentTerms, overallNote, quoteItems, currentUser.getUserId());

            // Đặt thông báo thành công hiển thị lên giao diện chi tiết lịch sử báo giá
            session.setAttribute("successMsg", "Gửi báo giá chính thức thành công cho yêu cầu thầu!");
            response.sendRedirect(request.getContextPath() + "/supplier-rfq-history-detail?id=" + newQuotationId);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Lỗi xử lý hệ thống khi lưu trữ dữ liệu báo giá: " + e.getMessage());
            handleSubmitQuotationGet(request, response, session, currentUser);
        }
    }

    private void handleQuotationHistoryGet(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {

        // Đọc thông báo lỗi hoặc thành công từ session (Flash attribute)
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }
        String errorMsg = (String) session.getAttribute("errorMsg");
        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            session.removeAttribute("errorMsg");
        }

        // Đọc tham số filter & search từ request
        String statusFilter = request.getParameter("status");
        String keyword      = request.getParameter("keyword");
        String pageParam    = request.getParameter("page");
        String sort         = request.getParameter("sort");
        String fromDate     = request.getParameter("fromDate");
        String toDate       = request.getParameter("toDate");

        if (statusFilter == null || statusFilter.trim().isEmpty()) {
            statusFilter = "ALL";
        }
        if (keyword == null) {
            keyword = "";
        }
        if (sort == null || (!"newest".equalsIgnoreCase(sort) && !"oldest".equalsIgnoreCase(sort))) {
            sort = "newest";
        }

        // Phân trang
        int pageSize    = 5;
        int currentPage = 1;
        try {
            currentPage = Integer.parseInt(pageParam);
            if (currentPage < 1) currentPage = 1;
        } catch (NumberFormatException ignore) {}

        // Lấy supplier_id từ user_id
        int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());

        List<Map<String, Object>> allQuotations;

        if (supplierId == -1) {
            allQuotations = new java.util.ArrayList<>();
            request.setAttribute("errorMsg",
                "Tài khoản của bạn chưa được liên kết với nhà cung cấp. Vui lòng liên hệ quản trị viên.");
        } else {
            allQuotations = rfqService.getQuotationHistory(supplierId, statusFilter, keyword, sort, fromDate, toDate);
        }

        // Phân trang
        int totalRecords = allQuotations.size();
        int totalPages   = (int) Math.ceil((double) totalRecords / pageSize);
        if (totalPages < 1) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int fromIndex  = (currentPage - 1) * pageSize;
        int toIndex    = Math.min(fromIndex + pageSize, totalRecords);
        List<Map<String, Object>> pagedQuotations = allQuotations.subList(fromIndex, toIndex);

        // Đặt attributes cho JSP
        request.setAttribute("quotationList", pagedQuotations);
        request.setAttribute("totalRecords",  totalRecords);
        request.setAttribute("totalPages",    totalPages);
        request.setAttribute("currentPage",   currentPage);
        request.setAttribute("pageSize",      pageSize);
        request.setAttribute("statusFilter",  statusFilter);
        request.setAttribute("keyword",       keyword);
        request.setAttribute("sort",          sort);
        request.setAttribute("fromDate",      fromDate);
        request.setAttribute("toDate",        toDate);

        request.getRequestDispatcher("/view/supplier-quotation-history.jsp")
               .forward(request, response);
    }

    private void handleQuotationHistoryDetailGet(HttpServletRequest request, HttpServletResponse response, HttpSession session, User currentUser)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq-history");
            return;
        }

        int quotationId = -1;
        try {
            quotationId = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/supplier-rfq-history");
            return;
        }

        int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());
        if (supplierId == -1) {
            request.setAttribute("errorMsg", "Tài khoản của bạn chưa được liên kết với nhà cung cấp. Vui lòng liên hệ quản trị viên.");
            request.getRequestDispatcher("/view/supplier-quotation-history-detail.jsp").forward(request, response);
            return;
        }

        Map<String, Object> quotation = rfqService.getQuotationDetail(quotationId, supplierId);
        if (quotation == null) {
            request.setAttribute("errorMsg", "Báo giá không tồn tại hoặc bạn không có quyền xem báo giá này.");
            request.getRequestDispatcher("/view/supplier-quotation-history-detail.jsp").forward(request, response);
            return;
        }

        int actualQuotationId = ((Number) quotation.get("quotation_id")).intValue();
        List<Map<String, Object>> quotationItems = rfqService.getQuotationItems(actualQuotationId);

        request.setAttribute("quotation", quotation);
        request.setAttribute("quotationItems", quotationItems);
        request.getRequestDispatcher("/view/supplier-quotation-history-detail.jsp").forward(request, response);
    }

    private void handleQuotationDeletePost(HttpServletRequest request, HttpServletResponse response,
            HttpSession session, User currentUser) throws ServletException, IOException {
        
        int supplierId = rfqService.getSupplierIdByUserId(currentUser.getUserId());
        if (supplierId == -1) {
            session.setAttribute("errorMsg", "Tài khoản của bạn chưa được liên kết với nhà cung cấp.");
            response.sendRedirect(request.getContextPath() + "/supplier-rfq-history");
            return;
        }

        String[] rfqIdsStr = request.getParameterValues("rfqIds");

        if (rfqIdsStr == null || rfqIdsStr.length == 0) {
            session.setAttribute("errorMsg", "Không có nội dung nào được chọn để xóa.");
            response.sendRedirect(request.getContextPath() + "/supplier-rfq-history");
            return;
        }

        try {
            java.util.List<String> keys = java.util.Arrays.asList(rfqIdsStr);
            boolean success = rfqService.deleteQuotationsOrRfqs(keys, supplierId);
            if (success) {
                session.setAttribute("successMsg", "Đã xóa thành công các nội dung báo giá được chọn khỏi CSDL.");
            } else {
                session.setAttribute("errorMsg", "Không thể xóa một số hoặc toàn bộ nội dung được chọn.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Đã xảy ra lỗi khi thực hiện xóa.");
        }
        response.sendRedirect(request.getContextPath() + "/supplier-rfq-history");
    }
}
