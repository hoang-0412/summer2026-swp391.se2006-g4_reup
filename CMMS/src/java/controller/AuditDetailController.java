package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.ImportReceipts;
import service.InventoryAuditReportService;

@WebServlet(name = "AuditDetailController", urlPatterns = {"/staff-import-audit-detail"})
public class AuditDetailController extends HttpServlet {

    private final InventoryAuditReportService service = new InventoryAuditReportService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String idRaw = request.getParameter("id");
        if (idRaw == null || idRaw.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/staff-import-audit-report");
            return;
        }

        try {
            int receiptId = Integer.parseInt(idRaw.trim());
            ImportReceipts receipt = service.getAuditReportDetail(receiptId);

            if (receipt == null) {
                response.sendRedirect(request.getContextPath() + "/staff-import-audit-report");
                return;
            }

            request.setAttribute("receipt", receipt);
            request.getRequestDispatcher("/view/staff-import-audit-detail.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/staff-import-audit-report");
        }
    }

  
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idRaw = request.getParameter("receiptId");
        String note = request.getParameter("note");
        String action = request.getParameter("action");

        int receiptId = -1;
        try {
            if (idRaw != null) {
                receiptId = Integer.parseInt(idRaw.trim());
            }
        } catch (NumberFormatException ignored) {}

        if (receiptId <= 0) {
            response.sendRedirect(request.getContextPath() + "/staff-import-audit-report");
            return;
        }

        ImportReceipts receipt = service.getAuditReportDetail(receiptId);
        if (receipt == null || !"ARRIVED".equals(receipt.getPoStatus())) {
            response.sendRedirect(request.getContextPath() + "/staff-import-audit-report");
            return;
        }

        String[] itemIds = request.getParameterValues("receiptItemId");
        String[] quantities = request.getParameterValues("quantityReceived");
        String[] qualityStatuses = request.getParameterValues("qualityStatus");
        String[] qualityNotes = request.getParameterValues("qualityNote");

        model.User currentUser = (model.User) request.getSession().getAttribute("currentUser");
        int userId = (currentUser != null) ? currentUser.getUserId() : -1;

        // 2. Gọi Service xử lý toàn bộ logic nghiệp vụ (bản chất Service tự parse và lưu DB)
        boolean isSuccess = service.processAuditReport(
                idRaw, note, action, 
                itemIds, quantities, qualityStatuses, qualityNotes,
                userId
        );

        // 3. Điều hướng dựa trên kết quả
        if (isSuccess) {
            // Thành công: quay lại trang danh sách báo cáo kiểm kê
            response.sendRedirect(request.getContextPath() + "/staff-import-audit-report?success=true");
        } else {
            // Thất bại: hiển thị lại trang chi tiết kèm thông báo lỗi
            request.setAttribute("error", "Lỗi: Không thể lưu thông tin kiểm kho. Vui lòng kiểm tra lại số liệu.");
            request.setAttribute("receipt", receipt);
            request.getRequestDispatcher("/view/staff-import-audit-detail.jsp").forward(request, response);
        }
    }
}
