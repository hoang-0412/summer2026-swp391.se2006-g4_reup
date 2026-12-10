package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.AccessLog;

public class AccessLogDAO {

    public boolean insertAccessLog(AccessLog log) {
        String sql = """
            INSERT INTO [dbo].[AccessLogs]
                ([user_id], [action], [description], [ip_address])
            VALUES
                (?, ?, ?, ?)
            """;

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, log.getUserId());
            ps.setString(2, log.getAction());
            ps.setString(3, log.getDescription());
            ps.setString(4, log.getIpAddress());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<AccessLog> getAccessLogs(
            String keyword,
            String action,
            String fromDate,
            String toDate,
            int page,
            int pageSize
    ) {
        List<AccessLog> list = new ArrayList<>();

        if (page < 1) {
            page = 1;
        }

        if (pageSize <= 0) {
            pageSize = 10;
        }

        int offset = (page - 1) * pageSize;

        StringBuilder sql = new StringBuilder("""
            SELECT
                al.access_log_id,
                al.user_id,
                u.username,
                u.full_name,
                r.role_name,
                al.[action],
                al.[description],
                al.created_at,
                al.ip_address
            FROM [dbo].[AccessLogs] al
            INNER JOIN [dbo].[Users] u ON al.user_id = u.user_id
            INNER JOIN [dbo].[Roles] r ON u.role_id = r.role_id
            WHERE 1 = 1
            """);

        List<Object> params = new ArrayList<>();

        appendCommonFilters(sql, params, keyword, action, fromDate, toDate);

        sql.append("""
            ORDER BY al.created_at DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        params.add(offset);
        params.add(pageSize);

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            setParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    /*
     * Dùng cho card "Người dùng hoạt động".
     *
     * Mục tiêu:
     * - Không list tất cả LOGIN bị lặp.
     * - Mỗi user chỉ xuất hiện 1 dòng.
     * - Lấy lần LOGIN gần nhất của từng user.
     *
     * Nhờ vậy nếu card hiển thị "3 người dùng hoạt động",
     * khi click card thì bảng sẽ cho biết 3 user đó là ai.
     */
    public List<AccessLog> getLatestLoginLogsByUsers(
            String keyword,
            String fromDate,
            String toDate,
            int page,
            int pageSize
    ) {
        List<AccessLog> list = new ArrayList<>();

        if (page < 1) {
            page = 1;
        }

        if (pageSize <= 0) {
            pageSize = 10;
        }

        int offset = (page - 1) * pageSize;

        StringBuilder sql = new StringBuilder("""
            SELECT
                access_log_id,
                user_id,
                username,
                full_name,
                role_name,
                [action],
                [description],
                created_at,
                ip_address
            FROM (
                SELECT
                    al.access_log_id,
                    al.user_id,
                    u.username,
                    u.full_name,
                    r.role_name,
                    al.[action],
                    al.[description],
                    al.created_at,
                    al.ip_address,
                    ROW_NUMBER() OVER (
                        PARTITION BY al.user_id
                        ORDER BY al.created_at DESC, al.access_log_id DESC
                    ) AS rn
                FROM [dbo].[AccessLogs] al
                INNER JOIN [dbo].[Users] u ON al.user_id = u.user_id
                INNER JOIN [dbo].[Roles] r ON u.role_id = r.role_id
                WHERE al.[action] = 'LOGIN'
            """);

        List<Object> params = new ArrayList<>();

        appendKeywordFilter(sql, params, keyword);
        appendDateFilter(sql, params, fromDate, toDate);

        sql.append("""
            ) latest_login
            WHERE rn = 1
            ORDER BY created_at DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        params.add(offset);
        params.add(pageSize);

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            setParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int countAccessLogs(
            String keyword,
            String action,
            String fromDate,
            String toDate
    ) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) AS total
            FROM [dbo].[AccessLogs] al
            INNER JOIN [dbo].[Users] u ON al.user_id = u.user_id
            INNER JOIN [dbo].[Roles] r ON u.role_id = r.role_id
            WHERE 1 = 1
            """);

        List<Object> params = new ArrayList<>();

        appendCommonFilters(sql, params, keyword, action, fromDate, toDate);

        return executeCountQuery(sql.toString(), params);
    }

    /*
     * Tổng lượt truy cập hệ thống.
     * Trong phạm vi AccessLogs hiện tại, "lượt truy cập" = số lần LOGIN thành công.
     */
    public int countTotalLogin(String keyword, String fromDate, String toDate) {
        return countByAction(keyword, "LOGIN", fromDate, toDate);
    }

    /*
     * Số user khác nhau đã LOGIN trong khoảng thời gian lọc.
     */
    public int countUniqueLoginUsers(String keyword, String fromDate, String toDate) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(DISTINCT al.user_id) AS total
            FROM [dbo].[AccessLogs] al
            INNER JOIN [dbo].[Users] u ON al.user_id = u.user_id
            INNER JOIN [dbo].[Roles] r ON u.role_id = r.role_id
            WHERE al.[action] = 'LOGIN'
            """);

        List<Object> params = new ArrayList<>();

        appendKeywordFilter(sql, params, keyword);
        appendDateFilter(sql, params, fromDate, toDate);

        return executeCountQuery(sql.toString(), params);
    }

    public int countTotalLogout(String keyword, String fromDate, String toDate) {
        return countByAction(keyword, "LOGOUT", fromDate, toDate);
    }

    public int countLoginBlocked(String keyword, String fromDate, String toDate) {
        return countByAction(keyword, "LOGIN_BLOCKED", fromDate, toDate);
    }

    private int countByAction(
            String keyword,
            String action,
            String fromDate,
            String toDate
    ) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) AS total
            FROM [dbo].[AccessLogs] al
            INNER JOIN [dbo].[Users] u ON al.user_id = u.user_id
            INNER JOIN [dbo].[Roles] r ON u.role_id = r.role_id
            WHERE al.[action] = ?
            """);

        List<Object> params = new ArrayList<>();
        params.add(action);

        appendKeywordFilter(sql, params, keyword);
        appendDateFilter(sql, params, fromDate, toDate);

        return executeCountQuery(sql.toString(), params);
    }

    private void appendCommonFilters(
            StringBuilder sql,
            List<Object> params,
            String keyword,
            String action,
            String fromDate,
            String toDate
    ) {
        if (action != null && !action.isBlank() && !"ALL".equalsIgnoreCase(action)) {
            sql.append(" AND al.[action] = ? ");
            params.add(action.trim());
        }

        appendKeywordFilter(sql, params, keyword);
        appendDateFilter(sql, params, fromDate, toDate);
    }

    private void appendKeywordFilter(StringBuilder sql, List<Object> params, String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
                AND (
                    u.username LIKE ?
                    OR u.full_name LIKE ?
                    OR r.role_name LIKE ?
                )
                """);

            String searchValue = "%" + keyword.trim() + "%";
            params.add(searchValue);
            params.add(searchValue);
            params.add(searchValue);
        }
    }

    /*
     * Không dùng BETWEEN để tránh mất dữ liệu trong ngày toDate.
     *
     * Ví dụ:
     * toDate = 2026-07-22
     *
     * Điều kiện:
     * created_at < 2026-07-23
     *
     * Như vậy lấy đủ log cả ngày 22/07.
     */
    private void appendDateFilter(
            StringBuilder sql,
            List<Object> params,
            String fromDate,
            String toDate
    ) {
        if (fromDate != null && !fromDate.isBlank()) {
            sql.append(" AND al.created_at >= CAST(? AS DATE) ");
            params.add(fromDate.trim());
        }

        if (toDate != null && !toDate.isBlank()) {
            sql.append(" AND al.created_at < DATEADD(DAY, 1, CAST(? AS DATE)) ");
            params.add(toDate.trim());
        }
    }

    private int executeCountQuery(String sql, List<Object> params) {
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    private void setParams(PreparedStatement ps, List<Object> params) throws Exception {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private AccessLog mapRow(ResultSet rs) throws Exception {
        AccessLog log = new AccessLog();

        log.setAccessLogId(rs.getInt("access_log_id"));
        log.setUserId(rs.getInt("user_id"));
        log.setUsername(rs.getString("username"));
        log.setFullName(rs.getString("full_name"));
        log.setRoleName(rs.getString("role_name"));
        log.setAction(rs.getString("action"));
        log.setDescription(rs.getString("description"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        log.setIpAddress(rs.getString("ip_address"));

        return log;
    }
}