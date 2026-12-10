package dao;

import config.DBContext;
import model.PurchaseOrder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Statement;

public class PurchaseOrderDAO extends DBContext {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_ABANDON = "ABANDON";
    
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_DELIVERIED = "DELIVERIED";
    public static final String STATUS_ARRIVED = "ARRIVED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    public int countAll() {
        return countByStatus(null);
    }

    public int countByStatus(String status) {
        String sql = """
                SELECT COUNT(*)
                FROM PurchaseOrders
                """;

        if (status != null) {
            sql += " WHERE status = ? ";
        }

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (status != null) {
                ps.setString(1, status);
            }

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

    public int countByFilter(String keyword, String status, Integer supplierId) {
        return countByFilter(keyword, status, supplierId, null, null);
    }

    public int countByFilter(String keyword, String status, Integer supplierId, String fromDate, String toDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM PurchaseOrders p LEFT JOIN Suppliers s ON p.supplier_id = s.supplier_id WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (s.company_name LIKE ? OR p.note LIKE ? OR CAST(p.po_id AS VARCHAR(20)) LIKE ?)");
            String search = "%" + keyword.trim() + "%";
            params.add(search);
            params.add(search);
            params.add(search);
        }

        if ("HISTORY_ALL".equals(status)) {
            sql.append(" AND p.status IN ('COMPLETED', 'REJECTED', 'OVERDUO', 'ARRIVED') ");
        } else if ("PENDING".equalsIgnoreCase(status)) {
            sql.append(" AND p.status = 'PENDING' AND (p.expected_date >= CAST(GETDATE() AS Date) OR p.expected_date IS NULL) ");
        } else if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND p.status = ? ");
            params.add(status.trim());
        }

        if (supplierId != null && supplierId > 0) {
            sql.append(" AND p.supplier_id = ? ");
            params.add(supplierId);
        }

        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND CAST(p.order_date AS Date) >= CAST(? AS Date) ");
            params.add(fromDate.trim());
        }

        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND CAST(p.order_date AS Date) <= CAST(? AS Date) ");
            params.add(toDate.trim());
        }

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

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

    public List<PurchaseOrder> findByFilter(String keyword, String status, Integer supplierId, String sortDate, int page, int pageSize) {
        return findByFilter(keyword, status, supplierId, sortDate, null, null, page, pageSize);
    }

    public List<PurchaseOrder> findByFilter(String keyword, String status, Integer supplierId, String sortDate, String fromDate, String toDate, int page, int pageSize) {
        List<PurchaseOrder> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT
                    p.po_id,
                    p.supplier_id,
                    p.created_by,
                    p.order_date,
                    p.expected_date,
                    p.status,
                    p.total_amount,
                    p.note,
                    p.created_at,
                    p.reject_reason,
                    s.company_name
                FROM PurchaseOrders p
                LEFT JOIN Suppliers s ON p.supplier_id = s.supplier_id
                WHERE 1 = 1
                """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
                    AND (
                        s.company_name LIKE ?
                        OR p.note LIKE ?
                        OR CAST(p.po_id AS VARCHAR(20)) LIKE ?
                    )
                    """);
            String search = "%" + keyword.trim() + "%";
            params.add(search);
            params.add(search);
            params.add(search);
        }

        if ("HISTORY_ALL".equals(status)) {
            sql.append(" AND p.status IN ('COMPLETED', 'REJECTED', 'OVERDUO', 'ARRIVED') ");
        } else if ("PENDING".equalsIgnoreCase(status)) {
            sql.append(" AND p.status = 'PENDING' AND (p.expected_date >= CAST(GETDATE() AS Date) OR p.expected_date IS NULL) ");
        } else if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND p.status = ? ");
            params.add(status.trim());
        }

        if (supplierId != null && supplierId > 0) {
            sql.append(" AND p.supplier_id = ? ");
            params.add(supplierId);
        }

        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND CAST(p.order_date AS Date) >= CAST(? AS Date) ");
            params.add(fromDate.trim());
        }

        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND CAST(p.order_date AS Date) <= CAST(? AS Date) ");
            params.add(toDate.trim());
        }

        appendOrderBy(sql, sortDate);

        int safePageSize = pageSize > 0 ? pageSize : 10;
        int safePage = page > 0 ? page : 1;
        int offset = (safePage - 1) * safePageSize;

        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ");
        params.add(offset);
        params.add(safePageSize);

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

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

    public PurchaseOrder findById(int poId) {
        String sql = """
                SELECT
                    p.po_id,
                    p.supplier_id,
                    p.created_by,
                    p.order_date,
                    p.expected_date,
                    p.status,
                    p.total_amount,
                    p.note,
                    p.created_at,
                    p.reject_reason,
                    s.company_name,
                    u.full_name AS created_by_name
                FROM PurchaseOrders p
                LEFT JOIN Suppliers s ON p.supplier_id = s.supplier_id
                LEFT JOIN Users u ON p.created_by = u.user_id
                WHERE p.po_id = ?
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, poId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDetailRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Map<String, Object>> findItemDetailsByPoId(int poId) {
        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
                SELECT
                    poi.po_item_id,
                    poi.po_id,
                    poi.material_id,
                    poi.quantity,
                    poi.unit_price,
                    m.material_name,
                    ISNULL(sm.unit, N'Cái') AS unit
                FROM PurchaseOrderItems poi
                INNER JOIN Materials m ON poi.material_id = m.material_id
                INNER JOIN PurchaseOrders po ON poi.po_id = po.po_id
                LEFT JOIN SupplierMaterials sm ON (sm.material_id = m.material_id AND sm.supplier_id = po.supplier_id)
                WHERE poi.po_id = ?
                ORDER BY poi.po_item_id
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, poId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("poItemId", rs.getInt("po_item_id"));
                    row.put("poId", rs.getInt("po_id"));
                    row.put("materialId", rs.getInt("material_id"));
                    row.put("quantity", rs.getInt("quantity"));
                    row.put("unitPrice", rs.getBigDecimal("unit_price"));
                    row.put("materialName", rs.getString("material_name"));
                    row.put("unit", rs.getString("unit"));
                    list.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private void appendOrderBy(StringBuilder sql, String sortDate) {
        if ("asc".equalsIgnoreCase(sortDate)) {
            sql.append(" ORDER BY ISNULL(p.updated_at, p.created_at) ASC, p.created_at ASC, p.po_id ASC ");
        } else if ("desc".equalsIgnoreCase(sortDate)) {
            sql.append(" ORDER BY ISNULL(p.updated_at, p.created_at) DESC, p.created_at DESC, p.po_id DESC ");
        } else if ("expected".equalsIgnoreCase(sortDate)) {
            sql.append(" ORDER BY CASE WHEN p.expected_date IS NULL THEN 1 ELSE 0 END, p.expected_date ASC, p.po_id DESC ");
        } else {
            sql.append(" ORDER BY ISNULL(p.updated_at, p.created_at) DESC, p.created_at DESC, p.po_id DESC ");
        }
    }

    private PurchaseOrder mapRow(ResultSet rs) throws SQLException {
        PurchaseOrder po = new PurchaseOrder();

        po.setPoId(rs.getInt("po_id"));
        po.setSupplierId(rs.getInt("supplier_id"));
        po.setCreatedBy(rs.getInt("created_by"));

        if (rs.getDate("order_date") != null) {
            po.setOrderDate(rs.getDate("order_date").toLocalDate());
        }

        if (rs.getDate("expected_date") != null) {
            po.setExpectedDate(rs.getDate("expected_date").toLocalDate());
        }

        po.setStatus(rs.getString("status"));
        po.setTotalAmount(rs.getBigDecimal("total_amount"));
        po.setNote(rs.getString("note"));
        po.setRejectReason(rs.getString("reject_reason"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            po.setCreatedAt(createdAt.toLocalDateTime());
            po.setUpdatedAt(createdAt.toLocalDateTime());
        }

        po.setSupplierName(rs.getString("company_name"));

        return po;
    }

    private PurchaseOrder mapDetailRow(ResultSet rs) throws SQLException {
        PurchaseOrder po = mapRow(rs);
        po.setCreatedByName(rs.getString("created_by_name"));
        return po;
    }

    public boolean updateStatus(int poId, String status, String note) {
        StringBuilder sql = new StringBuilder("UPDATE PurchaseOrders SET status = ?");
        if ("REJECTED".equalsIgnoreCase(status)) {
            sql.append(", reject_reason = ?");
        } else {
            sql.append(", reject_reason = NULL");
            if (note != null) {
                sql.append(", note = ?");
            }
        }
        sql.append(" WHERE po_id = ?");

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                int index = 1;
                ps.setString(index++, status);
                
                if ("REJECTED".equalsIgnoreCase(status)) {
                    ps.setString(index++, note);
                } else {
                    if (note != null) {
                        ps.setString(index++, note);
                    }
                }
                ps.setInt(index, poId);

                boolean updated = ps.executeUpdate() > 0;
                if (updated && "ARRIVED".equalsIgnoreCase(status)) {
                    initializeImportReceipt(con, poId);
                }
                con.commit();
                return updated;
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void initializeImportReceipt(Connection con, int poId) throws SQLException {
        // 1. Check if an ImportReceipt already exists for this poId to avoid duplicate creation
        String checkSql = "SELECT COUNT(*) FROM ImportReceipts WHERE po_id = ?";
        try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {
            checkPs.setInt(1, poId);
            try (ResultSet checkRs = checkPs.executeQuery()) {
                if (checkRs.next() && checkRs.getInt(1) > 0) {
                    return; // Already exists, do not duplicate
                }
            }
        }

        // 2. Insert into ImportReceipts
        String insertReceiptSql = "INSERT INTO ImportReceipts (po_id, received_by, receipt_date, status) VALUES (?, NULL, GETDATE(), 'PENDING')";
        int receiptId = -1;
        try (PreparedStatement psReceipt = con.prepareStatement(insertReceiptSql, Statement.RETURN_GENERATED_KEYS)) {
            psReceipt.setInt(1, poId);
            psReceipt.executeUpdate();
            try (ResultSet rsKeys = psReceipt.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    receiptId = rsKeys.getInt(1);
                }
            }
        }

        if (receiptId == -1) {
            throw new SQLException("Failed to create ImportReceipt, no ID obtained.");
        }

        // 3. Insert into ImportReceiptItems from PurchaseOrderItems
        String insertItemsSql = """
            INSERT INTO ImportReceiptItems (receipt_id, material_id, quantity_received, unit_price, quality_status, quality_note)
            SELECT ?, material_id, quantity, unit_price, 'GOOD', ''
            FROM PurchaseOrderItems
            WHERE po_id = ?
        """;
        try (PreparedStatement psItems = con.prepareStatement(insertItemsSql)) {
            psItems.setInt(1, receiptId);
            psItems.setInt(2, poId);
            psItems.executeUpdate();
        }
    }

    public boolean deleteById(int poId) {
        String deletePayments = "DELETE FROM SupplierPayments WHERE po_id = ?";
        String deletePO = "DELETE FROM PurchaseOrders WHERE po_id = ?";
        
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(deletePayments)) {
                    ps.setInt(1, poId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(deletePO)) {
                    ps.setInt(1, poId);
                    int affected = ps.executeUpdate();
                    con.commit();
                    return affected > 0;
                }
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void updateOverduePOs() {
        String sql = """
            UPDATE PurchaseOrders
            SET status = 'OVERDUO'
            WHERE status = 'PENDING' AND expected_date < CAST(GETDATE() AS Date)
            """;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
