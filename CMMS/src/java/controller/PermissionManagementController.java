package controller;

import service.PermissionService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.AuthService;

@WebServlet(name = "PermissionManagementController", urlPatterns = {"/admin-roles-permissions"})
public class PermissionManagementController extends HttpServlet {

    private PermissionService permissionService = new PermissionService();
    private AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("roles", permissionService.getAssignableRoles());   // nghiệp vụ ở service

        String invalidRole = req.getParameter("invalidRole");
        if (invalidRole != null && !invalidRole.isEmpty()) {
            req.setAttribute("roleNotice", buildRoleNotice(parseIntSafe(invalidRole)));
        }

        String roleIdParam = req.getParameter("roleId");
        if (roleIdParam != null && !roleIdParam.isEmpty()) {
            int roleId = parseIntSafe(roleIdParam);

            if (!permissionService.isAssignableRole(roleId)) {               // luật ở service
                resp.sendRedirect(req.getContextPath()
                        + "/admin-roles-permissions?invalidRole=" + roleId);
                return;
            }

            req.setAttribute("roleId", roleId);
            req.setAttribute("rolePerms", permissionService.getRolePermissionView(roleId));
            req.setAttribute("users", authService.getUsersByRole(roleId));

            String userIdParam = req.getParameter("userId");
            if (userIdParam != null && !userIdParam.isEmpty()) {
                int userId = Integer.parseInt(userIdParam);
                req.setAttribute("userId", userId);
                req.setAttribute("userPerms", permissionService.getUserPermissionView(userId, roleId));
            }
        }
        req.getRequestDispatcher("view/admin-roles-permissions.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        int roleId = parseIntSafe(req.getParameter("roleId"));

        if (!permissionService.isAssignableRole(roleId)) {                   // luật ở service
            resp.sendRedirect(req.getContextPath()
                    + "/admin-roles-permissions?invalidRole=" + roleId);
            return;
        }

        List<Integer> allIds = toIntList(req.getParameterValues("allPermissionIds"));
        List<Integer> grantedIds = toIntList(req.getParameterValues("grantedPermissionIds"));
        String redirect = req.getContextPath() + "/admin-roles-permissions?roleId=" + roleId;

        if ("saveRole".equals(action)) {
            permissionService.saveRolePermissions(roleId, allIds, grantedIds);
        } else if ("saveUser".equals(action)) {
            int userId = Integer.parseInt(req.getParameter("userId"));
            permissionService.saveUserPermissions(userId, allIds, grantedIds);
            redirect += "&userId=" + userId;
        }
        resp.sendRedirect(redirect + "&saved=1");
    }

    private String buildRoleNotice(int roleId) {
        if (roleId == 1) {
            return "Không thể phân chức năng cho vai trò Admin. "
                    + "Admin mặc định có toàn quyền truy cập tất cả chức năng.";
        } else if (roleId == 4) {
            return "Không thể phân chức năng cho vai trò Supplier. "
                    + "Supplier mặc định có toàn quyền truy cập tất cả chức năng.";
        }
        return "Vai trò không hợp lệ để phân chức năng. Chỉ áp dụng cho Manager và Staff.";
    }

    private int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return -1;
        }
    }

    private List<Integer> toIntList(String[] arr) {
        List<Integer> list = new ArrayList<>();
        if (arr != null) {
            for (String s : arr) {
                list.add(Integer.parseInt(s));
            }
        }
        return list;
    }
}
