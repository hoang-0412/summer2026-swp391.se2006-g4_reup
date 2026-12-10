package controller;

import dao.MenuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.Menu;
import model.User;
import service.PurchaseOrderService;

@WebServlet(name = "ManagerPurchaseOrderController", urlPatterns = {"/manager-import-purchase-order"})
public class ManagerPurchaseOrderController extends HttpServlet {

    private final PurchaseOrderService purchaseOrderService = new PurchaseOrderService();
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser != null && request.getSession().getAttribute("sidebarMenus") == null) {
            List<Menu> sidebarMenus = menuDAO.getMenusByRole(currentUser.getRoleId());
            request.getSession().setAttribute("sidebarMenus", sidebarMenus);
        }

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        String supplier = request.getParameter("supplier");
        String sortDate = request.getParameter("sortDate");

        int page = parsePage(request.getParameter("page"));
        int pageSize = purchaseOrderService.getPageSize();
        int totalRecords = purchaseOrderService.getTotalRecords(keyword, status, supplier);
        int totalPages = purchaseOrderService.getTotalPages(totalRecords);

        if (page > totalPages && totalPages > 0) {
            page = totalPages;
        }
        if (page < 1) {
            page = 1;
        }

        request.setAttribute("purchaseOrders",
                purchaseOrderService.getPurchaseOrders(keyword, status, supplier, sortDate, page, pageSize));
        request.setAttribute("suppliers", purchaseOrderService.getSuppliers());
        request.setAttribute("supportedStatuses", purchaseOrderService.getSupportedStatuses());
        request.setAttribute("purchaseOrderService", purchaseOrderService);

        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("pageSize", pageSize);

        request.setAttribute("keyword", keyword != null ? keyword : "");

        request.setAttribute("selectedStatus", status != null ? status.trim() : "");
        request.setAttribute("selectedSupplierId", purchaseOrderService.parseSupplierId(supplier));
        request.setAttribute("selectedSortDate", sortDate != null ? sortDate : "");

        request.getRequestDispatcher("/view/manager-purchase-order.jsp").forward(request, response);
    }

    private int parsePage(String pageParam) {
        if (pageParam == null || pageParam.isBlank()) {
            return 1;
        }
        try {
            return Math.max(Integer.parseInt(pageParam), 1);
        } catch (NumberFormatException ex) {
            return 1;
        }
    }
}

