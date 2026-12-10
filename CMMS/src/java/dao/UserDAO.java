package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO extends DBContext {

    public User login(String username, String password) {
        String query = "SELECT u.*, r.role_name "
                + "FROM Users u "
                + "INNER JOIN Roles r ON u.role_id = r.role_id "
                + "WHERE u.username = ? AND u.status = 'ACTIVE'";

        DBContext db = new DBContext();

        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    // Thực hiện kiểm tra chuỗi mật khẩu thô và hash lưu trữ qua BCrypt
                    if (BCrypt.checkpw(password, storedHash)) {
                        User user = new User();
                        user.setUserId(rs.getInt("user_id"));
                        user.setRoleId(rs.getInt("role_id"));
                        user.setUsername(rs.getString("username"));
                        user.setFullName(rs.getString("full_name"));
                        user.setEmail(rs.getString("email"));
                        user.setStatus(rs.getString("status"));
                        user.setRoleName(rs.getString("role_name")); // Lấy vai trò để điều hướng
                        return user;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // Ghi nhận vết hệ thống (System Logs)
        }
        return null;
    }

    public User findByUsername(String username) {
        String sql = """
        SELECT u.*, r.role_name
        FROM Users u
        INNER JOIN Roles r ON u.role_id = r.role_id
        WHERE u.username = ?
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setRoleId(rs.getInt("role_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setAddress(rs.getString("address"));
                    user.setStatus(rs.getString("status"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    user.setUpdatedAt(rs.getTimestamp("updated_at"));
                    user.setRoleName(rs.getString("role_name"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updatePassword(String username, String plaintextPassword) {
        // THAY THẾ: Sử dụng BCrypt gốc ở đây luôn cho đồng bộ
        String hashedPassword = BCrypt.hashpw(plaintextPassword, BCrypt.gensalt(12));
        if (hashedPassword == null) {
            return false;
        }

        String sql = "UPDATE Users SET password_hash = ?, status = 'Active' WHERE username = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setString(2, username);

            int rowsUpdated = ps.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Hàm phụ trợ để lấy nhanh role_name của một User phục vụ cho Filter phân quyền
    public String getRoleNameByRoleId(int roleId) {
        String query = "SELECT role_name FROM Roles WHERE role_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role_name");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public User getUserById(int userId) {
        String query = "SELECT u.*, r.role_name "
                + "FROM Users u "
                + "INNER JOIN Roles r ON u.role_id = r.role_id "
                + "WHERE u.user_id = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    // Đổ đầy đủ dữ liệu từ DB vào Object giống như bạn làm ở hàm findByUsername
                    user.setUserId(rs.getInt("user_id"));
                    user.setRoleId(rs.getInt("role_id"));
                    user.setUsername(rs.getString("username"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setAddress(rs.getString("address"));
                    user.setStatus(rs.getString("status"));
                    user.setRoleName(rs.getString("role_name"));

                    System.out.println("Tìm thấy user thành công: " + user.getFullName());
                    return user;
                } else {
                    System.out.println("Không tìm thấy dòng nào trong DB ứng với UserID: " + userId);
                }
            }
        } catch (Exception e) {
            System.out.println("Lỗi truy vấn getUserById: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateProfile(User user) {
        // Trả về dùng GETDATE() chuẩn của SQL Server như lúc đầu của ông
        String sql = """
        UPDATE Users
        SET full_name = ?,
            email = ?,
            phone = ?,
            address = ?,
            updated_at = GETDATE()
        WHERE user_id = ?
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getAddress());
            ps.setInt(5, user.getUserId()); // Có đúng 5 dấu hỏi chấm ứng với 5 tham số

            int rows = ps.executeUpdate();
            System.out.println("👉 [DEBUG UPDATE PROFILE]: Cập nhật thành công " + rows + " dòng.");
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("LỖI UPDATE PROFILE THẬT SỰ: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean checkPassword(String username, String password) {
        User user = findByUsername(username);
        if (user == null) {
            System.out.println(" DEBUG: Không tìm thấy username này trong DB: " + username);
            return false;
        }
        System.out.println(" DEBUG: Mk người dùng gõ: " + password);
        System.out.println(" DEBUG: Mk lấy từ DB lên: " + user.getPasswordHash());

        return BCrypt.checkpw(password, user.getPasswordHash());
    }

    public boolean changePassword(String username, String newPassword) {
        // Dùng GETDATE() đồng bộ hoàn toàn để không lỗi kiểu dữ liệu
        String sql = "UPDATE Users SET password_hash=?, updated_at = GETDATE() WHERE username=?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
            ps.setString(1, hashedPassword);
            ps.setString(2, username.trim()); // Dùng .trim() phòng trường hợp username bị thừa khoảng trắng

            int rows = ps.executeUpdate();
            System.out.println("?[DEBUG CHANGE PASSWORD]: Số dòng cập nhật = " + rows);
            return rows > 0;
        } catch (Exception e) {
            System.out.println("LỖI ĐỔI MẬT KHẨU THẬT SỰ: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    //drop-down cac user hien tai cua role do
    public List<User> getUsersByRole(int roleId) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, r.role_name FROM Users u "
                + "INNER JOIN Roles r ON u.role_id = r.role_id "
                + "WHERE u.role_id = ? ORDER BY u.username";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setRoleId(rs.getInt("role_id"));
                    u.setUsername(rs.getString("username"));
                    u.setFullName(rs.getString("full_name"));
                    u.setRoleName(rs.getString("role_name"));
                    list.add(u);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public java.util.Map<String, Integer> getUserStatistics() {
        java.util.Map<String, Integer> stats = new java.util.LinkedHashMap<>();

        // Câu lệnh SQL group by theo tên Role để đếm số lượng người dùng mỗi nhóm
        String query = "SELECT r.role_name, COUNT(u.user_id) AS total "
                + "FROM Users u "
                + "INNER JOIN Roles r ON u.role_id = r.role_id "
                + "GROUP BY r.role_name";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String roleName = rs.getString("role_name");
                int total = rs.getInt("total");
                stats.put(roleName, total);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

    public int countUsersByRole(int roleId) {
        String sql
                = "SELECT COUNT(*) "
                + "FROM Users "
                + "WHERE role_id = ?";

        try (
                Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roleId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<User> getAllUsers(String keyword, Integer roleId, String status) {
        List<User> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT u.*, r.role_name ");
        sql.append("FROM Users u ");
        sql.append("INNER JOIN Roles r ON u.role_id = r.role_id ");
        sql.append("WHERE 1 = 1");

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasRole = roleId != null && roleId > 0;
        boolean hasStatus = status != null && !status.trim().isEmpty();

        if (hasKeyword) {
            sql.append("AND (u.username LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?) ");
        }
        if (hasRole) {
            sql.append("AND u.role_id = ? ");
        }
        if (hasStatus) {
            sql.append("AND UPPER(u.status) = ? ");
        }

        sql.append("ORDER BY u.created_at DESC, u.user_id DESC");

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;

            if (hasKeyword) {
                String searchValue = "%" + keyword.trim() + "%";
                ps.setString(index++, searchValue);
                ps.setString(index++, searchValue);
                ps.setString(index++, searchValue);
            }
            if (hasRole) {
                ps.setInt(index++, roleId);
            }
            if (hasStatus) {
                ps.setString(index++, status.trim().toUpperCase());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUserWithRole(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean isUsernameExists(String username) {
        String sql = "SELECT 1 FROM Users WHERE username = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username != null ? username.trim() : null);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean isEmailExists(String email) {
        String sql = "SELECT 1 FROM Users WHERE email = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email != null ? email.trim() : null);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public int createUserAndReturnId(User user) {
        String sql = """
            INSERT INTO Users (
                role_id,
                username,
                password_hash,
                full_name,
                email,
                phone,
                address,
                status,
                created_at
            )
            OUTPUT INSERTED.user_id
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE())
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, user.getRoleId());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getPhone());
            ps.setString(7, user.getAddress());
            ps.setString(8, user.getStatus());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public boolean updateUserRole(int userId, int roleId) {
        String sql = """
            UPDATE Users
            SET role_id = ?,
                updated_at = GETDATE()
            WHERE user_id = ?
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateUserStatus(int userId, String status) {
        String sql = """
            UPDATE Users
            SET status = ?,
                updated_at = GETDATE()
            WHERE user_id = ?
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status != null ? status.trim().toUpperCase() : null);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private User mapUserWithRole(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setRoleId(rs.getInt("role_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        user.setRoleName(rs.getString("role_name"));
        return user;
    }

    public Map<String, Integer> getStatusStatisticsByRole(String roleName) {
        java.util.Map<String, Integer> statusStats = new java.util.LinkedHashMap<>();
        statusStats.put("Active", 0);
        statusStats.put("Inactive", 0);

        String query = "SELECT u.status, COUNT(u.user_id) AS total "
                + "FROM Users u "
                + "INNER JOIN Roles r ON u.role_id = r.role_id "
                + "WHERE UPPER(r.role_name) = UPPER(?) "
                + "GROUP BY u.status";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    int total = rs.getInt("total");

                    if ("ACTIVE".equalsIgnoreCase(status)) {
                        statusStats.put("Active", total);
                    } else if ("INACTIVE".equalsIgnoreCase(status)) {
                        statusStats.put("Inactive", total);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return statusStats;
    }

    public Map<String, Integer> getRecentRegistrationStats() {
        java.util.Map<String, Integer> stats = new java.util.LinkedHashMap<>();

        // Câu lệnh SQL lấy ra dữ liệu gom nhóm 6 tháng gần đây (Tháng/Năm) tính từ thời điểm hiện tại
        String query = """
        SELECT 
            FORMAT(created_at, 'MM/yyyy') AS [MonthYear],
            COUNT(user_id) AS total,
            YEAR(created_at) AS [Year],
            MONTH(created_at) AS [Month]
        FROM Users
        WHERE created_at >= DATEADD(month, -5, DATEFROMPARTS(YEAR(GETDATE()), MONTH(GETDATE()), 1))
        GROUP BY FORMAT(created_at, 'MM/yyyy'), YEAR(created_at), MONTH(created_at)
        ORDER BY [Year] ASC, [Month] ASC
    """;

        // Khởi tạo trước cấu trúc 6 tháng gần nhất với giá trị bằng 0 phòng trường hợp tháng đó không có user mới
        java.time.LocalDate currentDate = java.time.LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            java.time.LocalDate targetDate = currentDate.minusMonths(i);
            String label = String.format("%02d/%d", targetDate.getMonthValue(), targetDate.getYear());
            stats.put(label, 0);
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String monthYear = rs.getString("MonthYear");
                int total = rs.getInt("total");
                stats.put(monthYear, total); // Ghi đè số lượng thực tế từ DB vào map
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

    public List<User> getAllUsers(String keyword, Integer roleId, String status, int page, int pageSize) {
        List<User> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT u.*, r.role_name ");
        sql.append("FROM Users u ");
        sql.append("INNER JOIN Roles r ON u.role_id = r.role_id ");
        sql.append("WHERE 1 = 1 ");

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasRole = roleId != null && roleId > 0;
        boolean hasStatus = status != null && !status.trim().isEmpty();

        if (hasKeyword) {
            sql.append("AND (u.username LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?) ");
        }

        if (hasRole) {
            sql.append("AND u.role_id = ? ");
        }

        if (hasStatus) {
            sql.append("AND UPPER(u.status) = ? ");
        }

        sql.append("ORDER BY u.created_at DESC, u.user_id DESC ");
        sql.append("OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (hasKeyword) {
                String searchValue = "%" + keyword.trim() + "%";
                ps.setString(index++, searchValue);
                ps.setString(index++, searchValue);
                ps.setString(index++, searchValue);
            }

            if (hasRole) {
                ps.setInt(index++, roleId);
            }

            if (hasStatus) {
                ps.setString(index++, status.trim().toUpperCase());
            }

            int offset = (page - 1) * pageSize;
            ps.setInt(index++, offset);
            ps.setInt(index++, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUserWithRole(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public int countAllUsers(String keyword, Integer roleId, String status) {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT COUNT(*) ");
        sql.append("FROM Users u ");
        sql.append("INNER JOIN Roles r ON u.role_id = r.role_id ");
        sql.append("WHERE 1 = 1 ");

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasRole = roleId != null && roleId > 0;
        boolean hasStatus = status != null && !status.trim().isEmpty();

        if (hasKeyword) {
            sql.append("AND (u.username LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?) ");
        }

        if (hasRole) {
            sql.append("AND u.role_id = ? ");
        }

        if (hasStatus) {
            sql.append("AND UPPER(u.status) = ? ");
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (hasKeyword) {
                String searchValue = "%" + keyword.trim() + "%";
                ps.setString(index++, searchValue);
                ps.setString(index++, searchValue);
                ps.setString(index++, searchValue);
            }

            if (hasRole) {
                ps.setInt(index++, roleId);
            }

            if (hasStatus) {
                ps.setString(index++, status.trim().toUpperCase());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countAllUsers() {
        String sql = "SELECT COUNT(*) FROM Users";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countUsersByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM Users WHERE UPPER(status) = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.toUpperCase());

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

    public int countUsersByRoleName(String roleName) {
        String sql = """
        SELECT COUNT(*)
        FROM Users u
        INNER JOIN Roles r ON u.role_id = r.role_id
        WHERE UPPER(r.role_name) = ?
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

    public int countUsersByRoleNameAndStatus(String roleName, String status) {
        String sql = """
        SELECT COUNT(*)
        FROM Users u
        INNER JOIN Roles r ON u.role_id = r.role_id
        WHERE UPPER(r.role_name) = ?
          AND UPPER(u.status) = ?
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roleName.toUpperCase());
            ps.setString(2, status.toUpperCase());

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

    public int countUsersCreatedInMonth(int year, int month) {
        String sql = """
        SELECT COUNT(*)
        FROM Users
        WHERE YEAR(created_at) = ?
          AND MONTH(created_at) = ?
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ps.setInt(2, month);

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
