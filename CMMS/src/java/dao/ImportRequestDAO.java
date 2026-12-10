package dao;

import config.DBContext;
import model.ImportRequest;
import model.ImportRequestItem;
import model.Material;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ImportRequestDAO extends DBContext {

    public ImportRequest getRequestById(int id) {
        String sql = "SELECT * FROM ImportRequests WHERE ID = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ImportRequest(
                            rs.getInt("ID"),
                            rs.getString("RequestCode"),
                            rs.getDate("ExpectedDate"),
                            rs.getTimestamp("CreatedAt"),
                            rs.getTimestamp("UpdatedAt"),
                            rs.getString("Status"),
                            rs.getInt("CreatedBy"),
                            rs.getString("Reason")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getNextRequestCode(Connection conn) {
        int currentYear = LocalDate.now().getYear();
        String prefix = "IR-" + currentYear + "-";
        String sql = "SELECT TOP 1 RequestCode FROM ImportRequests WHERE RequestCode LIKE ? ORDER BY RequestCode DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastCode = rs.getString("RequestCode");
                    try {
                        String suffixStr = lastCode.substring(prefix.length());
                        int lastNum = Integer.parseInt(suffixStr);
                        return prefix + String.format("%04d", lastNum + 1);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prefix + "0001";
    }

    public boolean createImportRequest(String date, String reason, int createdBy, String[] mIds, String[] qtys, int userId) {
        if (date == null || date.trim().isEmpty()) {
            System.err.println("Error: Expected date cannot be null or empty");
            return false;
        }
        if (mIds == null || qtys == null || mIds.length != qtys.length) {
            System.err.println("Error: Material IDs and quantities must have matching lengths");
            return false;
        }

        String sqlReq = """
                        INSERT INTO ImportRequests (RequestCode, ExpectedDate, CreatedAt, Status, CreatedBy, Reason, [user_id]) 
                        VALUES (?, ?, GETDATE(), 'Pending', ?, ?, ?)
                        """;
        String sqlItem = "INSERT INTO ImportRequestItems (ImportRequestID, material_id, Quantity) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            String code = getNextRequestCode(conn);

            try (PreparedStatement psReq = conn.prepareStatement(sqlReq, Statement.RETURN_GENERATED_KEYS)) {
                psReq.setString(1, code);
                java.sql.Date expDate = null;
                if (date != null && !date.trim().isEmpty()) {
                    try {
                        expDate = java.sql.Date.valueOf(LocalDate.parse(date.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    } catch (Exception ex) {
                        try {
                            expDate = java.sql.Date.valueOf(date.trim());
                        } catch (Exception ignored) {}
                    }
                }
                if (expDate == null) {
                    expDate = new java.sql.Date(System.currentTimeMillis());
                }
                psReq.setDate(2, expDate);
                psReq.setInt(3, createdBy);
                psReq.setString(4, reason);
                psReq.setInt(5, userId);
                psReq.executeUpdate();

                try (ResultSet rs = psReq.getGeneratedKeys()) {
                    if (rs.next()) {
                        int requestId = rs.getInt(1);
                        if (mIds.length > 0) {
                            try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                                for (int i = 0; i < mIds.length; i++) {
                                    try {
                                        int materialId = Integer.parseInt(mIds[i]);
                                        int quantity = Integer.parseInt(qtys[i]);
                                        if (quantity <= 0) {
                                            throw new NumberFormatException("Quantity must be greater than 0");
                                        }
                                        psItem.setInt(1, requestId);
                                        psItem.setInt(2, materialId);
                                        psItem.setInt(3, quantity);
                                        psItem.addBatch();
                                    } catch (Exception e) {
                                        System.out.println("Invalid material id or quantity id");
                                        throw e;
                                    }
                                }
                                psItem.executeBatch();
                            }
                        }
                    }
                }
            }
            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<ImportRequestItem> getRequestDetails(int requestId) {
        List<ImportRequestItem> details = new ArrayList<>();
        String sql = """
                     SELECT d.ID, d.ImportRequestID, d.material_id, m.material_name, d.Quantity, N'Cái' AS unit 
                     FROM dbo.ImportRequestItems d 
                     JOIN dbo.Materials m ON d.material_id = m.material_id 
                     WHERE d.ImportRequestID = ?
                     """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportRequestItem item = new ImportRequestItem(
                            rs.getString("material_name"),
                            rs.getInt("Quantity"),
                            rs.getString("unit")
                    );
                    item.setId(rs.getInt("ID"));
                    item.setImportRequestId(rs.getInt("ImportRequestID"));
                    item.setMaterialId(rs.getInt("material_id"));
                    details.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }

    public List<Material> getAllMaterials() {
        List<Material> list = new ArrayList<>();
        String sql = "SELECT material_id, material_name, unit FROM Materials";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Material(
                        rs.getInt("material_id"),
                        rs.getString("material_name"),
                        rs.getString("unit")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ImportRequest> getAllRequestsForManager(String keyword, String status) {
        List<ImportRequest> list = new ArrayList<>();

        String sql = """
        SELECT 
            ir.ID,
            ir.RequestCode,
            ir.ExpectedDate,
            ir.CreatedAt,
            ir.UpdatedAt,
            ir.Status,
            ir.CreatedBy,
            ir.Reason,
            u.full_name AS CreatedByName
        FROM ImportRequests ir
        LEFT JOIN Users u ON ir.CreatedBy = u.user_id
        WHERE 1 = 1
    """;

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND ir.RequestCode LIKE ? ";
        }

        if (status != null && !status.trim().isEmpty()) {
            sql += " AND ir.Status = ? ";
        }

        sql += " ORDER BY ir.CreatedAt DESC ";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(index++, "%" + keyword.trim() + "%");
            }

            if (status != null && !status.trim().isEmpty()) {
                ps.setString(index++, status.trim());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportRequest request = new ImportRequest(
                            rs.getInt("ID"),
                            rs.getString("RequestCode"),
                            rs.getDate("ExpectedDate"),
                            rs.getTimestamp("CreatedAt"),
                            rs.getTimestamp("UpdatedAt"),
                            rs.getString("Status"),
                            rs.getInt("CreatedBy"),
                            rs.getString("Reason")
                    );

                    request.setCreatedByName(rs.getString("CreatedByName"));

                    list.add(request);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean rejectImportRequest(int requestId, String reason) {
        String sql = """
        UPDATE ImportRequests
        SET Status = 'Rejected',
            Reason = ?,
            UpdatedAt = GETDATE()
        WHERE ID = ? AND Status = 'Pending'
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reason);
            ps.setInt(2, requestId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean approveImportRequest(int requestId) {
        String sql = """
            UPDATE ImportRequests
            SET Status = 'Approved',
                UpdatedAt = GETDATE()
            WHERE ID = ?
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public int countImportRequestsForManager(String keyword, String status) {
        String sql = """
        SELECT COUNT(*)
        FROM ImportRequests ir
        WHERE 
            (? = '' OR ir.RequestCode LIKE ?)
            AND (? = '' OR ir.Status = ?)
    """;

        if (keyword == null) {
            keyword = "";
        }

        if (status == null) {
            status = "";
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");

            ps.setString(3, status);
            ps.setString(4, status);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }
    public List<ImportRequest> getImportRequestsForManager(String keyword, String status, int page, int pageSize) {
        List<ImportRequest> list = new ArrayList<>();

        String sql = """
        SELECT 
            ir.ID,
            ir.RequestCode,
            ir.ExpectedDate,
            ir.CreatedAt,
            ir.UpdatedAt,
            ir.Status,
            ir.CreatedBy,
            ir.Reason,
            ir.Notes,
            u.full_name AS CreatedByName
        FROM ImportRequests ir
        LEFT JOIN Users u ON ir.CreatedBy = u.user_id
        WHERE 
            (? = '' OR ir.RequestCode LIKE ?)
            AND (? = '' OR ir.Status = ?)
        ORDER BY ir.CreatedAt DESC
        OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
    """;

        if (keyword == null) {
            keyword = "";
        }

        if (status == null) {
            status = "";
        }

        int offset = (page - 1) * pageSize;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, keyword);
            ps.setString(2, "%" + keyword + "%");

            ps.setString(3, status);
            ps.setString(4, status);

            ps.setInt(5, offset);
            ps.setInt(6, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ImportRequest ir = new ImportRequest();

                ir.setId(rs.getInt("ID"));
                ir.setRequestCode(rs.getString("RequestCode"));
                ir.setExpectedDate(rs.getDate("ExpectedDate"));
                ir.setCreatedAt(rs.getTimestamp("CreatedAt"));
                ir.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                ir.setStatus(rs.getString("Status"));
                ir.setCreatedBy(rs.getInt("CreatedBy"));
                ir.setReason(rs.getString("Reason"));
                ir.setNotes(rs.getString("Notes"));
                ir.setCreatedByName(rs.getString("CreatedByName"));

                list.add(ir);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean updateImportRequest(int id, String date, String reason, String[] mIds, String[] qtys) {
        if (id <= 0 || date == null || date.trim().isEmpty() || mIds == null || qtys == null || mIds.length != qtys.length) {
            return false;
        }

        String sqlReq = "UPDATE ImportRequests SET ExpectedDate = ?, Reason = ?, UpdatedAt = GETDATE() WHERE ID = ? AND LOWER(Status) = 'pending'";
        String sqlDeleteItems = "DELETE FROM ImportRequestItems WHERE ImportRequestID = ?";
        String sqlInsertItem = "INSERT INTO ImportRequestItems (ImportRequestID, material_id, Quantity) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psReq = conn.prepareStatement(sqlReq)) {
                java.sql.Date expDate = null;
                try {
                    expDate = java.sql.Date.valueOf(LocalDate.parse(date.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                } catch (Exception ex) {
                    try {
                        expDate = java.sql.Date.valueOf(date.trim());
                    } catch (Exception ignored) {}
                }
                if (expDate == null) {
                    expDate = new java.sql.Date(System.currentTimeMillis());
                }
                psReq.setDate(1, expDate);
                psReq.setString(2, reason);
                psReq.setInt(3, id);
                int rowsUpdated = psReq.executeUpdate();
                if (rowsUpdated == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(sqlDeleteItems)) {
                psDel.setInt(1, id);
                psDel.executeUpdate();
            }

            try (PreparedStatement psItem = conn.prepareStatement(sqlInsertItem)) {
                for (int i = 0; i < mIds.length; i++) {
                    int matId = Integer.parseInt(mIds[i]);
                    int qty = Integer.parseInt(qtys[i]);
                    psItem.setInt(1, id);
                    psItem.setInt(2, matId);
                    psItem.setInt(3, qty);
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
}