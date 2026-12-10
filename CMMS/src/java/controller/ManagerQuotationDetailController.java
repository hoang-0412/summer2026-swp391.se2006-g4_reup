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
import model.ImportRequest;
import model.Menu;
import model.User;
import service.QuotationService;

@WebServlet(name = "ManagerQuotationDetailController", urlPatterns = {"/manager-import-quotation-detail"})
public class ManagerQuotationDetailController extends HttpServlet {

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

        int requestId = parseRequestId(request.getParameter("id"));
        if (requestId <= 0) {
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation");
            return;
        }

        ImportRequest importRequest = quotationService.getImportRequestById(requestId);
        if (importRequest == null) {
            response.sendRedirect(request.getContextPath() + "/manager-import-quotation");
            return;
        }

        List<Map<String, Object>> quotationList = quotationService.getQuotationListByRequest(requestId);
        boolean hasPO = quotationService.hasPurchaseOrder(requestId);

        request.setAttribute("importRequest", importRequest);
        request.setAttribute("quotationList", quotationList);
        request.setAttribute("requestId", requestId);
        request.setAttribute("hasPO", hasPO);

        request.getRequestDispatcher("/view/manager-quotation-detail.jsp").forward(request, response);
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

