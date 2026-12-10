package controller;

import model.User;
import model.PackingChecklist;
import service.PackingChecklistService;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "StaffPackingChecklistController", urlPatterns = {"/staff-export-packing-checklist"})
public class StaffPackingChecklistController extends HttpServlet {

    private final PackingChecklistService service = new PackingChecklistService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser == null) {
            response.sendRedirect("login");
            return;
        }

        // Only allow Warehouse Staff (role 3) or Manager (role 2)
        if (currentUser.getRoleId() != 3 && currentUser.getRoleId() != 2) {
            response.sendRedirect("dashboard");
            return;
        }

        showList(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String status = request.getParameter("status");
        if (status == null || status.isBlank()) {
            status = "NOT_STARTED";
        }
        if (!status.equals("NOT_STARTED") && !status.equals("IN_PROGRESS") && !status.equals("COMPLETED")) {
            status = "NOT_STARTED";
        }

        int page = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageParam.trim());
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        int pageSize = 10;
        List<PackingChecklist> list = service.getPackingChecklists("", status, page, pageSize);
        int totalPages = service.getTotalPages("", status, pageSize);

        request.setAttribute("checklists", list);
        request.setAttribute("status", status);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        request.getRequestDispatcher("/view/staff-packing-checklist-list.jsp").forward(request, response);
    }
}
