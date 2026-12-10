package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;
import service.AdminDashBoardService;
import service.AdminDashBoardService.AccessResult;

@WebServlet(name = "AdminDashBoardController", urlPatterns = {"/admin-dashboard"})
public class AdminDashBoardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (session != null)
                ? (User) session.getAttribute("currentUser")
                : null;

        AdminDashBoardService dashboardService = new AdminDashBoardService();
        AccessResult access = dashboardService.validateAccess(currentUser);

        switch (access) {
            case LOGIN_REQUIRED:
                response.sendRedirect(request.getContextPath() + "/login");
                return;

            case FORBIDDEN:
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Bạn không có quyền truy cập vào trang quản trị này!"
                );
                return;

            case ALLOWED:
                break;
        }

        /*
         * 1. Overview cards
         */
        request.setAttribute("totalUsers", dashboardService.getTotalUsers());
        request.setAttribute("activeUsers", dashboardService.getActiveUsers());
        request.setAttribute("inactiveUsers", dashboardService.getInactiveUsers());
        request.setAttribute("totalManagers", dashboardService.getTotalManagers());
        request.setAttribute("totalStaff", dashboardService.getTotalStaff());
        request.setAttribute("totalSuppliers", dashboardService.getTotalSuppliers());

        /*
         * 2. User account summary
         */
        request.setAttribute("managerTotal", dashboardService.getManagerTotal());
        request.setAttribute("managerActive", dashboardService.getManagerActive());
        request.setAttribute("managerInactive", dashboardService.getManagerInactive());

        request.setAttribute("staffTotal", dashboardService.getStaffTotal());
        request.setAttribute("staffActive", dashboardService.getStaffActive());
        request.setAttribute("staffInactive", dashboardService.getStaffInactive());

        request.setAttribute("supplierTotal", dashboardService.getSupplierTotal());
        request.setAttribute("supplierActive", dashboardService.getSupplierActive());
        request.setAttribute("supplierInactive", dashboardService.getSupplierInactive());

        /*
         * 3. Access & security summary
         */
        request.setAttribute("loginToday", dashboardService.getLoginToday());
        request.setAttribute("activeUsersToday", dashboardService.getActiveUsersToday());
        request.setAttribute("logoutToday", dashboardService.getLogoutToday());
        request.setAttribute("blockedLoginToday", dashboardService.getBlockedLoginToday());

        /*
         * 5. Recent activities
         */
        request.setAttribute("recentActivities", dashboardService.getRecentActivities());

        /*
         * 6. Account creation trend 
         */
        int maxAccountCreation = dashboardService.getMaxAccountCreationInLast6Months();

        int month1Total = dashboardService.getNewAccountsByMonth(5);
        int month2Total = dashboardService.getNewAccountsByMonth(4);
        int month3Total = dashboardService.getNewAccountsByMonth(3);
        int month4Total = dashboardService.getNewAccountsByMonth(2);
        int month5Total = dashboardService.getNewAccountsByMonth(1);
        int month6Total = dashboardService.getNewAccountsByMonth(0);

        request.setAttribute("month1Label", dashboardService.getMonthLabel(5));
        request.setAttribute("month1Total", month1Total);
        request.setAttribute("month1Percent", dashboardService.calculatePercent(month1Total, maxAccountCreation));

        request.setAttribute("month2Label", dashboardService.getMonthLabel(4));
        request.setAttribute("month2Total", month2Total);
        request.setAttribute("month2Percent", dashboardService.calculatePercent(month2Total, maxAccountCreation));

        request.setAttribute("month3Label", dashboardService.getMonthLabel(3));
        request.setAttribute("month3Total", month3Total);
        request.setAttribute("month3Percent", dashboardService.calculatePercent(month3Total, maxAccountCreation));

        request.setAttribute("month4Label", dashboardService.getMonthLabel(2));
        request.setAttribute("month4Total", month4Total);
        request.setAttribute("month4Percent", dashboardService.calculatePercent(month4Total, maxAccountCreation));

        request.setAttribute("month5Label", dashboardService.getMonthLabel(1));
        request.setAttribute("month5Total", month5Total);
        request.setAttribute("month5Percent", dashboardService.calculatePercent(month5Total, maxAccountCreation));

        request.setAttribute("month6Label", dashboardService.getMonthLabel(0));
        request.setAttribute("month6Total", month6Total);
        request.setAttribute("month6Percent", dashboardService.calculatePercent(month6Total, maxAccountCreation));

        request.getRequestDispatcher("/view/admin-dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    }

    @Override
    public String getServletInfo() {
        return "Admin Dashboard Controller";
    }
}