package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Permission;
import model.RolePermission;
import model.UserPermission;

/**
 * DAO xử lý phân quyền theo module (chức năng lớn).
 *
 * Bảng liên quan: - Permissions(id, code, label, module, created_at) -
 * RolePermissions(id, role_id, permission_id, granted, created_at) -
 * UserPermissions(id, user_id, permission_id, granted, updated_at)
 *
 * Quy ước: - RolePermissions = danh sách module role được phép có (mặc định). -
 * UserPermissions = module thực tế đang bật/tắt cho từng user.
 */
public class PermissionsDAO extends DBContext {

    /* =========================================================
     * 1. LẤY MODULE ĐANG BẬT CỦA USER (dùng khi LOGIN)
     *    Trả về list code để lưu vào session "enabledModules".
     * ========================================================= */
    public List<String> getGrantedPermissionCodesByUserId(int userId) {
        List<String> codes = new ArrayList<>();
        String sql
                = "SELECT p.code "
                + "FROM UserPermissions up "
                + "JOIN Permissions p ON up.permission_id = p.id "
                + "JOIN Users u ON u.user_id = up.user_id "
                + "JOIN RolePermissions rp "
                + "     ON rp.permission_id = up.permission_id AND rp.role_id = u.role_id "
                + "WHERE up.user_id = ? "
                + "  AND up.granted = 1 "
                + "  AND rp.granted = 1 "
                + // <-- cha phải bật thì con mới tính
                "ORDER BY p.module, p.label";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    codes.add(rs.getString("code"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return codes;
    }

    /* =========================================================
     * 2. LẤY TẤT CẢ MODULE TRONG HỆ THỐNG
     * ========================================================= */
    public List<Permission> getAllPermissions() {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT id AS permission_id, code, label, module, created_at "
                + "FROM Permissions "
                + "ORDER BY module, label";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapPermission(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /* =========================================================
     * 3. LẤY MODULE THEO ROLE (dùng khi Admin chọn role)
     *    Chỉ lấy những module RolePermissions.granted = 1.
     * ========================================================= */
    public List<Permission> getPermissionsByRoleId(int roleId) {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT p.id AS permission_id, p.code, p.label, p.module, p.created_at "
                + "FROM RolePermissions rp "
                + "INNER JOIN Permissions p ON rp.permission_id = p.id "
                + "WHERE rp.role_id = ? AND rp.granted = 1 "
                + "ORDER BY p.module, p.label";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPermission(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /* =========================================================
     * 4. LẤY MODULE CỦA USER KÈM TRẠNG THÁI BẬT/TẮT
     *    Dùng cho màn Admin phân chức năng:
     *    Lấy theo phạm vi module của ROLE, và đánh dấu user đã bật cái nào.
     * ========================================================= */
    public List<UserPermission> getUserPermissionView(int userId, int roleId) {
        List<UserPermission> list = new ArrayList<>();
        String sql = "SELECT p.id AS permission_id, p.code, p.label, p.module, p.created_at, "
                + "       COALESCE(up.id, 0) AS up_id, "
                + "       COALESCE(up.granted, 0) AS granted, "
                + "       up.updated_at "
                + "FROM RolePermissions rp "
                + "INNER JOIN Permissions p ON rp.permission_id = p.id "
                + "LEFT JOIN UserPermissions up "
                + "       ON up.permission_id = p.id AND up.user_id = ? "
                + "WHERE rp.role_id = ? AND rp.granted = 1 "
                + "ORDER BY p.module, p.label";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Permission p = new Permission();
                    p.setId(rs.getInt("permission_id"));
                    p.setCode(rs.getString("code"));
                    p.setLabel(rs.getString("label"));
                    p.setModule(rs.getString("module"));
                    p.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));

                    UserPermission up = new UserPermission();
                    up.setId(rs.getInt("up_id"));
                    up.setUserId(userId);
                    up.setPermissionId(rs.getInt("permission_id"));
                    up.setGranted(rs.getInt("granted") == 1);
                    up.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
                    up.setPermission(p);

                    list.add(up);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /* =========================================================
     * 5. KIỂM TRA USER CÓ 1 MODULE CỤ THỂ KHÔNG (theo code)
     * ========================================================= */
    public boolean hasPermission(int userId, String permissionCode) {
        String sql = "SELECT 1 "
                + "FROM UserPermissions up "
                + "INNER JOIN Permissions p ON up.permission_id = p.id "
                + "WHERE up.user_id = ? AND p.code = ? AND up.granted = 1";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, permissionCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /* =========================================================
     * 6. BẬT/TẮT 1 MODULE CHO USER (upsert)
     *    Có dòng -> update granted. Chưa có -> insert mới.
     * ========================================================= */
    public boolean upsertUserPermission(int userId, int permissionId, boolean granted) {
        String sql = "MERGE UserPermissions AS target "
                + "USING (SELECT ? AS user_id, ? AS permission_id) AS source "
                + "ON target.user_id = source.user_id AND target.permission_id = source.permission_id "
                + "WHEN MATCHED THEN "
                + "   UPDATE SET granted = ?, updated_at = SYSDATETIME() "
                + "WHEN NOT MATCHED THEN "
                + "   INSERT (user_id, permission_id, granted, updated_at) "
                + "   VALUES (source.user_id, source.permission_id, ?, SYSDATETIME());";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            int g = granted ? 1 : 0;
            ps.setInt(1, userId);
            ps.setInt(2, permissionId);
            ps.setInt(3, g);
            ps.setInt(4, g);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /* =========================================================
     * 7. LƯU PHÂN QUYỀN CHO USER (dùng khi Admin bấm SAVE)
     *    - allPermissionIds: toàn bộ module thuộc phạm vi role (hiện trên UI)
     *    - grantedPermissionIds: những module được tick
     *    Module trong allPermissionIds nhưng không tick -> granted = 0.
     *    Chạy trong 1 transaction.
     * ========================================================= */
    public boolean saveUserPermissions(int userId,
            List<Integer> allPermissionIds,
            List<Integer> grantedPermissionIds) {
        String merge = "MERGE UserPermissions AS target "
                + "USING (SELECT ? AS user_id, ? AS permission_id) AS source "
                + "ON target.user_id = source.user_id AND target.permission_id = source.permission_id "
                + "WHEN MATCHED THEN "
                + "   UPDATE SET granted = ?, updated_at = SYSDATETIME() "
                + "WHEN NOT MATCHED THEN "
                + "   INSERT (user_id, permission_id, granted, updated_at) "
                + "   VALUES (source.user_id, source.permission_id, ?, SYSDATETIME());";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(merge)) {
                for (Integer pid : allPermissionIds) {
                    int g = (grantedPermissionIds != null && grantedPermissionIds.contains(pid)) ? 1 : 0;
                    ps.setInt(1, userId);
                    ps.setInt(2, pid);
                    ps.setInt(3, g);
                    ps.setInt(4, g);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    /* =========================================================
     * 8. TẠO QUYỀN MẶC ĐỊNH CHO USER MỚI (copy từ RolePermissions)
     *    Gọi sau khi Admin tạo user mới.
     *    Chỉ insert những module chưa có trong UserPermissions.
     * ========================================================= */
    public boolean initDefaultPermissionsForUser(int userId, int roleId) {
        String sql = "INSERT INTO UserPermissions (user_id, permission_id, granted, updated_at) "
                + "SELECT ?, rp.permission_id, 1, SYSDATETIME() "
                + "FROM RolePermissions rp "
                + "WHERE rp.role_id = ? AND rp.granted = 1 "
                + "AND NOT EXISTS ( "
                + "    SELECT 1 FROM UserPermissions up "
                + "    WHERE up.user_id = ? AND up.permission_id = rp.permission_id "
                + ")";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, roleId);
            ps.setInt(3, userId);

            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /* XEM: tất cả module + role này đang bật cái nào (để sửa mặc định role) */
    public List<RolePermission> getRolePermissionView(int roleId) {
        List<RolePermission> list = new ArrayList<>();
        String sql = "SELECT p.id AS permission_id, p.code, p.label, p.module, p.created_at, "
                + "       COALESCE(rp.granted, 0) AS granted "
                + "FROM Permissions p " // <-- vũ trụ = TẤT CẢ module
                + "JOIN RolePermissions rp "
                + "       ON rp.permission_id = p.id AND rp.role_id = ? "
                + "ORDER BY p.module, p.label";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Permission p = mapPermission(rs);                // tái dùng helper sẵn có
                    RolePermission rp = new RolePermission();
                    rp.setRoleId(roleId);
                    rp.setPermissionId(rs.getInt("permission_id"));
                    rp.setGranted(rs.getInt("granted") == 1);
                    rp.setPermission(p);
                    list.add(rp);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /* LƯU: mặc định quyền cho cả role (MERGE giống saveUserPermissions) */
    public boolean saveRolePermissions(int roleId, List<Integer> allPermissionIds,
            List<Integer> grantedPermissionIds) {
        String merge = "MERGE RolePermissions AS target "
                + "USING (SELECT ? AS role_id, ? AS permission_id) AS source "
                + "ON target.role_id = source.role_id AND target.permission_id = source.permission_id "
                + "WHEN MATCHED THEN UPDATE SET granted = ? "
                + "WHEN NOT MATCHED THEN "
                + "   INSERT (role_id, permission_id, granted, created_at) "
                + "   VALUES (source.role_id, source.permission_id, ?, SYSDATETIME());";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(merge)) {
                for (Integer pid : allPermissionIds) {
                    int g = (grantedPermissionIds != null && grantedPermissionIds.contains(pid)) ? 1 : 0;
                    ps.setInt(1, roleId);
                    ps.setInt(2, pid);
                    ps.setInt(3, g);
                    ps.setInt(4, g);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            if (conn != null) try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    /* =========================================================
     * HELPER
     * ========================================================= */
    private Permission mapPermission(ResultSet rs) throws SQLException {
        Permission p = new Permission();
        p.setId(rs.getInt("permission_id"));
        p.setCode(rs.getString("code"));
        p.setLabel(rs.getString("label"));
        p.setModule(rs.getString("module"));
        p.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return p;
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }

    public int countAllPermissions() {
        String sql = "SELECT COUNT(*) FROM Permissions";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countGrantedPermissionsByRoleName(String roleName) {
        String sql = """
        SELECT COUNT(*)
        FROM RolePermissions rp
        INNER JOIN Roles r ON rp.role_id = r.role_id
        WHERE UPPER(r.role_name) = ?
          AND rp.granted = 1
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roleName.toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }
}
