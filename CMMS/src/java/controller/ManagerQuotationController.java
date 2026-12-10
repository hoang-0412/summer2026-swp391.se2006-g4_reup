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
import model.User;
import service.QuotationService;

@WebServlet(name = "ManagerQuotationController", urlPatterns = {"/manager-import-quotation"})
public class ManagerQuotationController extends HttpServlet {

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

        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser != null && request.getSession().getAttribute("sidebarMenus") == null) {
            List<Menu> sidebarMenus = menuDAO.getMenusByRole(currentUser.getRoleId());
            request.getSession().setAttribute("sidebarMenus", sidebarMenus);
        }
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");
        if (status == null || status.trim().isEmpty()) {
            status = "PENDING";
        }
        int page = parsePage(request.getParameter("page"));

        // Gọi service để lấy dữ liệu phân trang
        int pageSize = quotationService.getPageSize();
        int totalRecords = quotationService.getTotalRecords(keyword, status);
        int totalPages = quotationService.getTotalPages(totalRecords);

        if (page > totalPages) {
            page = totalPages;
        }

        // Lấy danh sách báo giá từ service
        List<Map<String, Object>> quotationList = quotationService.getQuotationList(keyword, status, page, pageSize);
        // Chỉ tập trung set attribute liên quan đến Nghiệp vụ Báo giá
        request.setAttribute("quotationList", quotationList);
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.setAttribute("selectedStatus", status != null ? status : "");
        request.setAttribute("supportedStatuses", quotationService.getSupportedStatuses());
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("pageSize", pageSize);

        // Forward tới JSP để hiển thị giao diện
        request.getRequestDispatcher("/view/manager-quotation.jsp").forward(request, response);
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

