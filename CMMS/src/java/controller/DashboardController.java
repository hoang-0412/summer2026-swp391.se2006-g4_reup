package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import model.User;
import dao.MenuDAO;
import dao.SupplierDashboardDAO;
import model.Menu;
import service.StaffDashboardService;

@WebServlet(name = "DashboardController", urlPatterns = {"/dashboard"})
public class DashboardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser == null) {
            response.sendRedirect("login");
            return;
        }

        int roleId = currentUser.getRoleId();
        List<Menu> sidebarMenus = new MenuDAO().getMenusByRole(roleId);
        request.getSession().setAttribute("sidebarMenus", sidebarMenus);

        switch (roleId) {
            case 1:
                request.getRequestDispatcher("/admin-dashboard").forward(request, response);
                break;

            case 2:
                request.getRequestDispatcher("/view/manager-dashboard.jsp").forward(request, response);
                break;

            case 3:
                Map<String, Object> staffData = new StaffDashboardService().getViewData();
                staffData.forEach(request::setAttribute);
                request.getRequestDispatcher("/view/staff-dashboard.jsp").forward(request, response);
                break;

            case 4:
                Map<String, Object> supplierData = new SupplierDashboardDAO().getSupplierDashboardData(currentUser.getEmail());
                request.setAttribute("dashboardData", supplierData);
                request.getRequestDispatcher("/view/supplier-dashboard.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    }

}
