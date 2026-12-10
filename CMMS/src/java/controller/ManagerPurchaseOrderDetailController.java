package controller;

import dao.MenuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Menu;
import model.PurchaseOrder;
import model.User;
import service.PurchaseOrderService;

@WebServlet(name = "ManagerPurchaseOrderDetailController", urlPatterns = {"/manager-import-purchase-order-detail"})
public class ManagerPurchaseOrderDetailController extends HttpServlet {

    private final PurchaseOrderService purchaseOrderService = new PurchaseOrderService();
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        loadSidebar(request);

        int poId = parsePoId(request.getParameter("id"));
        if (poId <= 0) {
            response.sendRedirect(request.getContextPath() + "/manager-import-purchase-order");
            return;
        }

        PurchaseOrder purchaseOrder = purchaseOrderService.getPurchaseOrderById(poId);
        if (purchaseOrder == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import-purchase-order");
            return;
        }

        List<Map<String, Object>> itemDetails = purchaseOrderService.getPurchaseOrderItemDetails(poId);

        request.setAttribute("purchaseOrder", purchaseOrder);
        request.setAttribute("itemDetails", itemDetails);
        request.setAttribute("purchaseOrderService", purchaseOrderService);

        request.getRequestDispatcher("/view/manager-purchase-order-detail.jsp").forward(request, response);
    }

    private void loadSidebar(HttpServletRequest request) {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser != null && request.getSession().getAttribute("sidebarMenus") == null) {
            List<Menu> sidebarMenus = menuDAO.getMenusByRole(currentUser.getRoleId());
            request.getSession().setAttribute("sidebarMenus", sidebarMenus);
        }
    }

    private int parsePoId(String idParam) {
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

