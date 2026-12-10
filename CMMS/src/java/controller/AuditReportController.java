package controller;

import dao.MenuDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.ImportReceipts;
import model.Menu;
import model.User;
import service.AuditReportService;

@WebServlet(name = "AuditReportController", urlPatterns = {"/staff-import-audit-report"})
public class AuditReportController extends HttpServlet {

    private final AuditReportService service = new AuditReportService();
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser != null && request.getSession().getAttribute("sidebarMenus") == null) {
            MenuDAO menuDAO = new MenuDAO();
            List<Menu> sidebarMenus = menuDAO.getMenusByRole(currentUser.getRoleId());
            request.getSession().setAttribute("sidebarMenus", sidebarMenus);
        }

        String reportTab = request.getParameter("tab");
        if (reportTab == null || reportTab.isBlank()) {
            reportTab = "pending";
        }
        if (!reportTab.equals("pending") && !reportTab.equals("reported")) {
            reportTab = "pending";
        }

        int page = 1;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isBlank()) {
                page = Integer.parseInt(pageParam.trim());
            }
        } catch (NumberFormatException ignored) {
        }
        if (page < 1) {
            page = 1;
        }

        int userId = (currentUser != null) ? currentUser.getUserId() : -1;

        List<ImportReceipts> auditList = service.getAuditReports(reportTab, page, PAGE_SIZE, userId);
        int totalRecord = service.countAuditReports(reportTab, userId);
        int totalPage = totalRecord == 0 ? 1 : (int) Math.ceil((double) totalRecord / PAGE_SIZE);
        if (page > totalPage) {
            page = totalPage;
            auditList = service.getAuditReports(reportTab, page, PAGE_SIZE, userId);
        }

        request.setAttribute("auditList", auditList);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPage", totalPage);
        request.setAttribute("totalRecord", totalRecord);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("reportTab", reportTab);
        request.getRequestDispatcher("/view/staff-import-audit-report.jsp").forward(request, response);
    }
}
