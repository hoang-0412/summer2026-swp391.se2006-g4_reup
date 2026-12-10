package controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Role;
import model.User;
import service.AdminUserService;
import service.AdminUserService.ServiceResult;
import service.AuthService;
import model.Supplier;

/**
 * Controller cho chức năng Admin User Management.
 *
 * URL: /admin-users
 *
 * GET: - Hiển thị danh sách user - Tìm kiếm/lọc theo keyword, roleId, status
 *
 * POST: - action=create : tạo tài khoản mới - action=updateRole : cập nhật vai
 * trò user - action=changeStatus : khóa/mở khóa tài khoản
 *
 * Theo yêu cầu hiện tại, phần xử lý request được viết trực tiếp trong
 * doGet/doPost, không tách ra các private handler nhỏ trong Controller.
 */
@WebServlet(name = "AdminUserController", urlPatterns = {"/admin-users-management"})
public class AdminUsersManagementController extends HttpServlet {

    private final AdminUserService adminUserService = new AdminUserService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String view = request.getParameter("view");
        String keyword = request.getParameter("keyword");
        String roleIdParam = request.getParameter("roleId");
        String status = request.getParameter("status");
        String pageParam = request.getParameter("page");
        String action = request.getParameter("action");

        if ("createForm".equalsIgnoreCase(action)) {
            List<Role> roles = authService.getAllRoles();

            String supplierIdParam = request.getParameter("supplierId");
            int supplierId = -1;

            try {
                if (supplierIdParam != null && !supplierIdParam.trim().isEmpty()) {
                    supplierId = Integer.parseInt(supplierIdParam.trim());
                }
            } catch (NumberFormatException e) {
                supplierId = -1;
            }

            if (supplierId > 0) {
                Supplier supplier = adminUserService.getSupplierAccountRequestById(supplierId);

                if (supplier == null) {
                    String message = URLEncoder.encode(
                            "Nhà cung cấp này không có yêu cầu tạo tài khoản hợp lệ.",
                            StandardCharsets.UTF_8
                    );

                    response.sendRedirect(request.getContextPath()
                            + "/admin-users-management?view=supplierRequests&errorMessage="
                            + message);
                    return;
                }

                request.setAttribute("createSupplier", supplier);
            }

            request.setAttribute("roles", roles);

            request.getRequestDispatcher("/view/admin-user-create.jsp")
                    .forward(request, response);
            return;
        }

        Integer roleId = null;

        try {
            if (roleIdParam != null && !roleIdParam.trim().isEmpty()) {
                int parsedRoleId = Integer.parseInt(roleIdParam.trim());
                if (parsedRoleId > 0) {
                    roleId = parsedRoleId;
                }
            }
        } catch (NumberFormatException e) {
            roleId = null;
        }

        int page = 1;
        int pageSize = 10;

        try {
            if (pageParam != null && !pageParam.trim().isEmpty()) {
                page = Integer.parseInt(pageParam.trim());
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        if (page < 1) {
            page = 1;
        }

        int totalRecords = adminUserService.countUsers(keyword, roleId, status);
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

        if (totalPages == 0) {
            totalPages = 1;
        }

        if (page > totalPages) {
            page = totalPages;
        }

        List<User> users = adminUserService.getUsers(keyword, roleId, status, page, pageSize);
        List<Role> roles = authService.getAllRoles();

        request.setAttribute("roles", roles);
        request.setAttribute("activeUserCount", adminUserService.countUsers(null, null, "ACTIVE"));
        request.setAttribute("inactiveUserCount", adminUserService.countUsers(null, null, "INACTIVE"));
        request.setAttribute("supplierRequestCount", adminUserService.countSupplierAccountRequests());

        if ("supplierRequests".equalsIgnoreCase(view)) {
            totalRecords = adminUserService.countSupplierAccountRequests();
            totalPages = (int) Math.ceil((double) totalRecords / pageSize);

            if (totalPages == 0) {
                totalPages = 1;
            }

            if (page > totalPages) {
                page = totalPages;
            }

            List<Supplier> supplierRequests = adminUserService.getSupplierAccountRequests(page, pageSize);

            int startRecord = totalRecords == 0 ? 0 : ((page - 1) * pageSize) + 1;
            int endRecord = Math.min(page * pageSize, totalRecords);

            request.setAttribute("currentView", "supplierRequests");
            request.setAttribute("supplierRequests", supplierRequests);
            request.setAttribute("currentPage", page);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("totalRecords", totalRecords);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("startRecord", startRecord);
            request.setAttribute("endRecord", endRecord);

            request.getRequestDispatcher("/view/admin-user-management.jsp")
                    .forward(request, response);
            return;
        }

        int startRecord = totalRecords == 0 ? 0 : ((page - 1) * pageSize) + 1;
        int endRecord = Math.min(page * pageSize, totalRecords);

        request.setAttribute("currentView", "users");
        request.setAttribute("users", users);
        request.setAttribute("roles", roles);
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedRoleId", roleId);
        request.setAttribute("selectedStatus", status);

        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("startRecord", startRecord);
        request.setAttribute("endRecord", endRecord);

        request.getRequestDispatcher("/view/admin-user-management.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        ServiceResult result;
        boolean supplierAccountFlow = false;

        if ("create".equals(action)) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");
            String status = request.getParameter("status");

            int roleId;
            try {
                roleId = Integer.parseInt(request.getParameter("roleId"));
            } catch (Exception e) {
                roleId = -1;
            }

            int supplierId;

            try {
                supplierId = Integer.parseInt(request.getParameter("supplierId"));
            } catch (Exception e) {
                supplierId = -1;
            }

            if (supplierId > 0) {
                supplierAccountFlow = true;

                result = adminUserService.createSupplierAccount(
                        supplierId,
                        username,
                        password,
                        status
                );
            } else {
                result = adminUserService.createUser(
                        username,
                        password,
                        fullName,
                        email,
                        phone,
                        address,
                        roleId,
                        status
                );
            }

        } else if ("updateRole".equals(action)) {
            int userId;
            int roleId;

            try {
                userId = Integer.parseInt(request.getParameter("userId"));
            } catch (Exception e) {
                userId = -1;
            }

            try {
                roleId = Integer.parseInt(request.getParameter("roleId"));
            } catch (Exception e) {
                roleId = -1;
            }

            result = adminUserService.updateUserRole(userId, roleId);

        } else if ("changeStatus".equals(action)) {
            int userId;
            String status = request.getParameter("status");

            try {
                userId = Integer.parseInt(request.getParameter("userId"));
            } catch (Exception e) {
                userId = -1;
            }

            result = adminUserService.changeUserStatus(userId, status);

        } else {
            result = ServiceResult.fail("Hành động không hợp lệ.");
        }

        if ("create".equals(action) && !result.isSuccess()) {
            List<Role> roles = authService.getAllRoles();
            request.setAttribute("roles", roles);
            request.setAttribute("errorMessage", result.getMessage());

            int supplierId = -1;

            try {
                supplierId = Integer.parseInt(request.getParameter("supplierId"));
            } catch (Exception e) {
                supplierId = -1;
            }

            if (supplierId > 0) {
                Supplier supplier = adminUserService.getSupplierAccountRequestById(supplierId);

                if (supplier != null) {
                    request.setAttribute("createSupplier", supplier);
                }
            }

            request.getRequestDispatcher("/view/admin-user-create.jsp")
                    .forward(request, response);
            return;
        }

        String paramName = result.isSuccess() ? "successMessage" : "errorMessage";
        String message = URLEncoder.encode(result.getMessage(), StandardCharsets.UTF_8);

        String redirectView = "";

        if (supplierAccountFlow) {
            redirectView = "view=supplierRequests&";
        }

        response.sendRedirect(request.getContextPath()
                + "/admin-users-management?"
                + redirectView
                + paramName
                + "="
                + message);
    }
}
