package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.ImportRequest;
import model.ImportRequestItem;
import model.RequestForQuotation;
import model.RequestForQuotationItem;
import model.SupplierMaterial;
import model.User;
import service.RFQService;

@WebServlet(name = "ManagerRFQController", urlPatterns = {"/manager-import/rfqs"})
public class ManagerRFQController extends HttpServlet {

    private RFQService rfqService;
    private static final int PAGE_SIZE = 5;

    @Override
    public void init() {
        // Bước 1: Khởi tạo Service
        rfqService = new RFQService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 1: Lấy action từ URL
        String action = request.getParameter("action");

        // Bước 2: Nếu không có action thì mặc định là list
        if (action == null || action.trim().isEmpty()) {
            action = "list";
        }

        // Bước 3: Phân nhánh xử lý theo action
        switch (action) {
            case "detail":
                showRFQDetail(request, response);
                break;

            case "create":
                showCreateRFQForm(request, response);
                break;

            default:
                showRFQList(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 1: Set UTF-8 để xử lý tiếng Việt
        request.setCharacterEncoding("UTF-8");

        // Bước 2: Lấy action từ form
        String action = request.getParameter("action");

        // Bước 3: Nếu không có action thì quay về danh sách RFQ
        if (action == null || action.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/manager-import/rfqs");
            return;
        }

        // Bước 4: Phân nhánh POST theo action
        switch (action) {
            case "create":
                createRFQ(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/manager-import/rfqs");
                break;
        }
    }

    private void showRFQList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 1: Mặc định trang hiện tại là 1
        int page = 1;

        // Bước 2: Số bản ghi mỗi trang
        int pageSize = 5;

        // Bước 3: Lấy page từ URL
        String pageRaw = request.getParameter("page");

        // Bước 4: Convert page sang int
        if (pageRaw != null && !pageRaw.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageRaw);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        // Bước 5: Không cho page nhỏ hơn 1
        if (page < 1) {
            page = 1;
        }

        // Bước 6: Lấy điều kiện tìm kiếm/lọc từ request
        String rfqCode = request.getParameter("rfqCode");
        String irCode = request.getParameter("irCode");
        String status = request.getParameter("status");
        String deadlineSort = request.getParameter("deadlineSort");

        // Bước 7: Gọi Service đếm tổng số RFQ theo điều kiện lọc
        int totalRecords = rfqService.countRFQs(rfqCode, irCode, status);

        // Bước 8: Tính tổng số trang
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

        // Bước 9: Nếu không có dữ liệu thì vẫn để totalPages = 1
        if (totalPages == 0) {
            totalPages = 1;
        }

        // Bước 10: Nếu page vượt quá tổng trang thì đưa về trang cuối
        if (page > totalPages) {
            page = totalPages;
        }

        // Bước 11: Gọi Service lấy danh sách RFQ theo tìm kiếm/lọc/sắp xếp/phân trang
        List<RequestForQuotation> rfqs = rfqService.getRFQsByPage(
                rfqCode,
                irCode,
                status,
                deadlineSort,
                page,
                pageSize
        );

        // Bước 12: Gửi danh sách RFQ sang View
        request.setAttribute("rfqs", rfqs);

        // Bước 13: Gửi thông tin phân trang sang View
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalRecords);

        // Bước 14: Gửi lại điều kiện lọc để View giữ nguyên dữ liệu trên form
        request.setAttribute("rfqCode", rfqCode);
        request.setAttribute("irCode", irCode);
        request.setAttribute("status", status);
        request.setAttribute("deadlineSort", deadlineSort);

        // Bước 15: Forward sang trang danh sách RFQ
        request.getRequestDispatcher("/view/manager-rfqs.jsp")
                .forward(request, response);
    }

    private void showRFQDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 1: Lấy rfqId từ URL
        Integer rfqId = getIntParameter(request, "id");

        // Bước 2: Nếu id không hợp lệ thì quay về danh sách
        if (rfqId == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import/rfqs");
            return;
        }

        // Bước 3: Gọi Service lấy thông tin RFQ
        RequestForQuotation rfq = rfqService.getRFQById(rfqId);

        // Bước 4: Nếu không tìm thấy RFQ thì quay về danh sách
        if (rfq == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import/rfqs");
            return;
        }

        // Bước 5: Gọi Service lấy danh sách item trong RFQ
        List<RequestForQuotationItem> items
                = rfqService.getItemsByRFQId(rfqId);

        // Bước 6: Gửi dữ liệu sang View
        request.setAttribute("rfq", rfq);
        request.setAttribute("items", items);

        // Bước 7: Forward sang trang chi tiết RFQ
        request.getRequestDispatcher("/view/manager-rfq-detail.jsp")
                .forward(request, response);
    }

    private void showCreateRFQForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 1: Lấy importRequestId từ URL
        Integer importRequestId = getImportRequestId(request);

        // Bước 2: Nếu không có importRequestId thì quay về danh sách yêu cầu nhập
        if (importRequestId == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import/irs");
            return;
        }

        // Bước 3: Gọi Service lấy thông tin phiếu yêu cầu nhập
        ImportRequest importRequest
                = rfqService.getImportRequest(importRequestId);

        // Bước 4: Nếu không tìm thấy phiếu thì quay về danh sách
        if (importRequest == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import/irs");
            return;
        }

        // Bước 5: Gọi Service lấy danh sách vật tư trong phiếu
        List<ImportRequestItem> items
                = rfqService.getImportRequestItems(importRequestId);

        // Bước 6: Gọi Service lấy danh sách NCC theo từng vật tư
        Map<Integer, List<SupplierMaterial>> supplierMaterialMap
                = rfqService.getSupplierMaterialMap(items);

        // Bước 7: Gửi dữ liệu sang View
        request.setAttribute("importRequest", importRequest);
        request.setAttribute("items", items);
        request.setAttribute("supplierMaterialMap", supplierMaterialMap);

        // Bước 8: Forward sang form tạo RFQ
        request.getRequestDispatcher("/view/manager-create-rfq.jsp")
                .forward(request, response);
    }

    private void createRFQ(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        // Bước 1: Lấy importRequestId từ form
        Integer importRequestId = getImportRequestId(request);

        // Bước 2: Nếu không hợp lệ thì quay về danh sách yêu cầu nhập
        if (importRequestId == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import/irs");
            return;
        }

        // Bước 3: Lấy hạn báo giá
        String deadlineRaw = request.getParameter("quotationDeadline");

        // Bước 4: Validate hạn báo giá không được rỗng
        if (deadlineRaw == null || deadlineRaw.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath()
                    + "/manager-import/rfqs?action=create&id=" + importRequestId
                    + "&error=emptyDeadline");
            return;
        }

        Date quotationDeadline;
        java.time.LocalDate deadlineLocalDate;

        // Bước 5: Convert deadline sang Date & Validate phạm vi ngày (Hôm nay -> tối đa 7 ngày tới)
        try {
            quotationDeadline = Date.valueOf(deadlineRaw);
            deadlineLocalDate = quotationDeadline.toLocalDate();
        } catch (IllegalArgumentException e) {
            response.sendRedirect(request.getContextPath()
                    + "/manager-import/rfqs?action=create&id=" + importRequestId
                    + "&error=invalidDeadline");
            return;
        }

        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate maxDeadline = today.plusDays(7);

        if (deadlineLocalDate.isBefore(today)) {
            response.sendRedirect(request.getContextPath()
                    + "/manager-import/rfqs?action=create&id=" + importRequestId
                    + "&error=pastDeadline");
            return;
        }

        if (deadlineLocalDate.isAfter(maxDeadline)) {
            response.sendRedirect(request.getContextPath()
                    + "/manager-import/rfqs?action=create&id=" + importRequestId
                    + "&error=exceedDeadline");
            return;
        }

        // Bước 6: Lấy user đăng nhập
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        // Bước 7: Nếu chưa đăng nhập thì quay về login
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Bước 8: Lấy id người tạo RFQ
        int createdByUserId = currentUser.getUserId();

        // Bước 9: Lấy dữ liệu khác từ form
        String pricingType = request.getParameter("pricingType");
        String supplierMessage = request.getParameter("supplierMessage");

        // Bước 10: Lấy danh sách item của phiếu yêu cầu nhập
        List<ImportRequestItem> items
                = rfqService.getImportRequestItems(importRequestId);

        // Bước 11: Tạo Map lưu supplier được chọn theo từng item
        Map<Integer, String[]> selectedSuppliersMap = new HashMap<>();

        // Bước 12: Duyệt item để lấy checkbox supplier
        for (ImportRequestItem item : items) {
            String paramName = "supplier_" + item.getId();
            String[] supplierIds = request.getParameterValues(paramName);

            if (supplierIds != null && supplierIds.length > 0) {
                selectedSuppliersMap.put(item.getId(), supplierIds);
            }
        }

        // Bước 13: Nếu chưa chọn NCC nào thì báo lỗi
        if (selectedSuppliersMap.isEmpty()) {
            response.sendRedirect(request.getContextPath()
                    + "/manager-import/rfqs?action=create&id=" + importRequestId
                    + "&error=noSupplier");
            return;
        }

        // Bước 14: Gọi Service tạo RFQ
        rfqService.createRFQs(
                importRequestId,
                createdByUserId,
                quotationDeadline,
                pricingType,
                supplierMessage,
                selectedSuppliersMap
        );

        // Bước 15: Tạo thành công thì quay về danh sách RFQ
        response.sendRedirect(request.getContextPath() + "/manager-import/rfqs");
    }

    private Integer getImportRequestId(HttpServletRequest request) {
        // Bước 1: Lấy id từ URL
        String idRaw = request.getParameter("id");

        // Bước 2: Nếu không có id thì lấy từ hidden input
        if (idRaw == null || idRaw.trim().isEmpty()) {
            idRaw = request.getParameter("importRequestId");
        }

        // Bước 3: Nếu vẫn không có thì trả null
        if (idRaw == null || idRaw.trim().isEmpty()) {
            return null;
        }

        // Bước 4: Convert String sang Integer
        try {
            return Integer.parseInt(idRaw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer getIntParameter(HttpServletRequest request, String name) {
        // Bước 1: Lấy parameter theo tên
        String raw = request.getParameter(name);

        // Bước 2: Nếu rỗng thì trả null
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }

        // Bước 3: Convert String sang Integer
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
