package service;

import dao.PermissionsDAO;
import java.util.ArrayList;
import java.util.List;
import model.Permission;
import model.Role;
import model.RolePermission;
import model.UserPermission;

/**
 * Tầng nghiệp vụ cho phân quyền theo module. Bọc PermissionDAO lại, thêm vài
 * quy tắc nghiệp vụ (kiểm tra null, admin bypass...). Controller và Filter chỉ
 * gọi Service, không gọi thẳng DAO.
 */
public class PermissionService {

    private PermissionsDAO permissionDAO = new PermissionsDAO();

    // role_id của Admin (admin được full quyền, bỏ qua kiểm tra module)
    private static final int ROLE_ADMIN = 1;

    /* =========================================================
     * 1. LẤY DANH SÁCH MODULE BẬT CỦA USER (dùng lúc LOGIN)
     *    Controller sẽ lấy kết quả này nhét vào session.
     * ========================================================= */
    public List<String> getEnabledModuleCodes(int userId) {
        List<String> codes = permissionDAO.getGrantedPermissionCodesByUserId(userId);
        return codes != null ? codes : new ArrayList<>();
    }

    /* =========================================================
     * 2. KIỂM TRA QUYỀN TỪ SESSION (nhanh, không đụng DB)
     *    Dùng trong AuthenticationFilter cho mỗi request.
     * ========================================================= */
    public boolean hasModule(int roleId, List<String> enabledModules, String moduleCode) {
        // Admin luôn được phép, khỏi cần kiểm tra
        if (roleId == ROLE_ADMIN) {
            return true;
        }
        if (moduleCode == null || moduleCode.isEmpty()) {
            return true; // path không cần quyền
        }
        return enabledModules != null && enabledModules.contains(moduleCode);
    }

    /* =========================================================
     * 3. KIỂM TRA QUYỀN TRỰC TIẾP TỪ DB (chắc chắn)
     *    Dùng cho thao tác nhạy cảm, không tin session cũ.
     * ========================================================= */
    public boolean hasModuleFromDb(int userId, int roleId, String moduleCode) {
        if (roleId == ROLE_ADMIN) {
            return true;
        }
        return permissionDAO.hasPermission(userId, moduleCode);
    }

    /* =========================================================
     * 4. DỮ LIỆU CHO MÀN ADMIN PHÂN QUYỀN
     *    Danh sách module trong phạm vi role + đánh dấu user bật/tắt.
     * ========================================================= */
    public List<UserPermission> getUserPermissionView(int userId, int roleId) {
        return permissionDAO.getUserPermissionView(userId, roleId);
    }

    /* =========================================================
     * 5. LẤY MODULE THEO ROLE (nếu cần hiển thị riêng)
     * ========================================================= */
    public List<Permission> getRolePermissions(int roleId) {
        return permissionDAO.getPermissionsByRoleId(roleId);
    }

    /* =========================================================
     * 6. LƯU PHÂN QUYỀN KHI ADMIN BẤM SAVE
     * ========================================================= */
    public boolean saveUserPermissions(int userId,
            List<Integer> allPermissionIds,
            List<Integer> grantedPermissionIds) {
        if (allPermissionIds == null) {
            allPermissionIds = new ArrayList<>();
        }
        if (grantedPermissionIds == null) {
            grantedPermissionIds = new ArrayList<>();
        }
        return permissionDAO.saveUserPermissions(userId, allPermissionIds, grantedPermissionIds);
    }

    /* =========================================================
     * 7. CẤP QUYỀN MẶC ĐỊNH CHO USER MỚI (gọi sau khi tạo user)
     * ========================================================= */
    public boolean initDefaultPermissions(int userId, int roleId) {
        return permissionDAO.initDefaultPermissionsForUser(userId, roleId);
    }

    public List<RolePermission> getRolePermissionView(int roleId) {
        return permissionDAO.getRolePermissionView(roleId);
    }

    public boolean saveRolePermissions(int roleId, List<Integer> allIds, List<Integer> grantedIds) {
        if (allIds == null) {
            allIds = new ArrayList<>();
        }
        if (grantedIds == null) {
            grantedIds = new ArrayList<>();
        }
        return permissionDAO.saveRolePermissions(roleId, allIds, grantedIds);
    }

    private static final int ROLE_MANAGER = 2;
    private static final int ROLE_STAFF = 3;

    /**
     * Danh sách role được phép phân chức năng (Manager, Staff)
     */
    public List<Role> getAssignableRoles() {
        List<Role> result = new ArrayList<>();
        for (Role r : new AuthService().getAllRoles()) {   // hoặc inject AuthService/RoleDAO
            if (r.getRoleId() == ROLE_MANAGER || r.getRoleId() == ROLE_STAFF) {
                result.add(r);
            }
        }
        return result;
    }

    /**
     * Role này có được phép phân chức năng không?
     */
    public boolean isAssignableRole(int roleId) {
        return roleId == ROLE_MANAGER || roleId == ROLE_STAFF;
    }
}
