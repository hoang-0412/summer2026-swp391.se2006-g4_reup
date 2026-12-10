package controller;

import dao.MenuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.ImportRequest;
import model.Menu;
import model.User;
import service.QuotationService;

@WebServlet(name = "ManagerQuotationCompareController", urlPatterns = {"/manager-import-quotation-compare"})
public class ManagerQuotationCompareController extends HttpServlet {

    private QuotationService quotationService;
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    public void init() {
        quotationService = new QuotationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        loadSidebar(request);

        int rawId = parseRequestId(request.getParameter("id"));
        if (rawId <= 0) {
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation");
            return;
        }

        ImportRequest importRequest = quotationService.getImportRequestById(rawId);
        int requestId = rawId;
        if (importRequest == null) {
            int mappedRequestId = quotationService.getRequestIdByRfqId(rawId);
            if (mappedRequestId > 0) {
                requestId = mappedRequestId;
                importRequest = quotationService.getImportRequestById(requestId);
            }
        }

        if (importRequest == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation");
            return;
        }

        if (quotationService.hasPurchaseOrder(requestId)) {
            request.getSession().setAttribute("errorMessage",
                    "Đã đặt đủ hàng cho tất cả mặt hàng trong đơn này. Không thể xem so sánh báo giá nữa.");
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation-detail?id=" + requestId);
            return;
        }

        List<Map<String, Object>> materialList = quotationService.getComparisonData(requestId);

        request.setAttribute("importRequest", importRequest);
        request.setAttribute("materialList", materialList);
        request.setAttribute("requestId", requestId);

        request.getRequestDispatcher("/view/manager-quotation-compare.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        int requestId = parseRequestId(request.getParameter("requestId"));
        if (requestId <= 0) {
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation");
            return;
        }

        if (quotationService.hasPurchaseOrder(requestId)) {
            request.getSession().setAttribute("errorMessage",
                    "Đã đặt đủ hàng cho tất cả mặt hàng trong đơn này. Không thể thao tác nữa.");
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation-detail?id=" + requestId);
            return;
        }

        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Map<Integer, Integer> selections = new HashMap<>();
        for (String paramName : request.getParameterMap().keySet()) {
            if (paramName.startsWith("item_")) {
                try {
                    int itemId = Integer.parseInt(paramName.substring(5));
                    String valStr = request.getParameter(paramName);
                    if (valStr != null && !valStr.isBlank()) {
                        int quotationItemId = Integer.parseInt(valStr.trim());
                        selections.put(itemId, quotationItemId);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        int poCount = quotationService.confirmSelection(requestId, selections, currentUser.getUserId());

        if (poCount > 0) {
            int lastPoId = quotationService.getLastPoIdForRequest(requestId);
            request.getSession().setAttribute("successMessage",
                    "Đã xác nhận lựa chọn và tạo thành công đơn mua hàng (PO).");
            if (lastPoId > 0) {
                response.sendRedirect(request.getContextPath() + "/manager-import-purchase-order-detail?id=" + lastPoId);
                return;
            }
        } else {
            request.getSession().setAttribute("errorMessage",
                    "Không thể tạo PO. Vui lòng chọn nhà cung cấp cho ít nhất một vật liệu hợp lệ.");
        }

        response.sendRedirect(request.getContextPath() + "/manager-import-quotation-detail?id=" + requestId);
    }

    private void loadSidebar(HttpServletRequest request) {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser != null && request.getSession().getAttribute("sidebarMenus") == null) {
            List<Menu> sidebarMenus = menuDAO.getMenusByRole(currentUser.getRoleId());
            request.getSession().setAttribute("sidebarMenus", sidebarMenus);
        }
    }

    private int parseRequestId(String idParam) {
        if (idParam == null || idParam.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(idParam.trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}

