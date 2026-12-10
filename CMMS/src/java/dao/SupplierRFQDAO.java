package dao;

import config.DBContext;
import model.RFQ;

import java.sql.*;
import java.util.*;

/**
 * DAO để lấy danh sách Yêu Cầu Báo Giá (RequestForQuotations) gửi tới Supplier.
 */
public class SupplierRFQDAO extends DBContext {

    public int getSupplierIdByUserId(int userId) {
        String sql = "SELECT supplier_id FROM Suppliers WHERE user_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("supplier_id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String sql2 = "SELECT s.supplier_id FROM Suppliers s "
                + "JOIN Users u ON u.email = s.email "
                + "WHERE u.user_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql2)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("supplier_id");
                }
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return -1;
    }

    public List<RFQ> getRFQsBySupplierId(int supplierId, String statusFilter, String keyword) {
        return getRFQsBySupplierId(supplierId, statusFilter, keyword, null);
    }

    public List<RFQ> getRFQsBySupplierId(int supplierId, String statusFilter, String keyword, String itemsSort) {
        List<RFQ> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT r.rfq_id, r.rfq_code, r.import_request_id, r.supplier_id, "
                + "       r.created_by, r.quotation_deadline, r.pricing_type, "
                + "       r.supplier_message, r.status, r.sent_at, r.created_at, r.updated_at, r.reject_reason, "
                + "       u.full_name  AS manager_name, "
                + "       s.company_name AS supplier_name, "
                + "       ir.RequestCode AS import_request_code, "
                + "       ir.Reason      AS import_request_reason, "
                + "       (SELECT COUNT(*) FROM RequestForQuotationItems ri "
                + "        WHERE ri.rfq_id = r.rfq_id) AS total_items "
                + "FROM RequestForQuotations r "
                + "LEFT JOIN Users u        ON r.created_by    = u.user_id "
                + "LEFT JOIN Suppliers s    ON r.supplier_id   = s.supplier_id "
                + "LEFT JOIN ImportRequests ir ON r.import_request_id = ir.ID "
                + "WHERE r.supplier_id = ? "
        );

        sql.append("AND r.status = 'PENDING' ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND r.rfq_code LIKE ? ");
        }

        String urgentPriority = "CASE WHEN r.quotation_deadline IS NOT NULL AND DATEDIFF(day, CAST(GETDATE() AS Date), CAST(r.quotation_deadline AS Date)) BETWEEN 0 AND 3 THEN 0 ELSE 1 END ASC, ";
        String nullDeadlineLast = "CASE WHEN r.quotation_deadline IS NULL THEN 1 ELSE 0 END ASC, ";

        if ("MOST".equalsIgnoreCase(itemsSort)) {
            sql.append("ORDER BY ").append(urgentPriority)
               .append("(SELECT COUNT(*) FROM RequestForQuotationItems ri WHERE ri.rfq_id = r.rfq_id) DESC, ")
               .append(nullDeadlineLast).append("r.quotation_deadline ASC, r.created_at DESC");
        } else if ("LEAST".equalsIgnoreCase(itemsSort)) {
            sql.append("ORDER BY ").append(urgentPriority)
               .append("(SELECT COUNT(*) FROM RequestForQuotationItems ri WHERE ri.rfq_id = r.rfq_id) ASC, ")
               .append(nullDeadlineLast).append("r.quotation_deadline ASC, r.created_at DESC");
        } else {
            sql.append("ORDER BY ").append(urgentPriority).append(nullDeadlineLast)
               .append("r.quotation_deadline ASC, r.created_at DESC");
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            ps.setInt(idx++, supplierId);

            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(idx++, "%" + keyword.trim() + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RFQ rfq = mapRow(rs);
                    list.add(rfq);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Map<String, Integer> getStatusCounts(int supplierId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("ALL", 0);
        counts.put("PENDING", 0);
        counts.put("QUOTED", 0);
        counts.put("REJECTED", 0);
        counts.put("OVERDUE", 0);

        String sql = "SELECT status, COUNT(*) AS cnt "
                + "FROM RequestForQuotations "
                + "WHERE supplier_id = ? "
                + "GROUP BY status";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                int total = 0;
                while (rs.next()) {
                    String st = rs.getString("status");
                    int cnt = rs.getInt("cnt");
                    counts.put(st, cnt);
                    total += cnt;
                }
                counts.put("ALL", total);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return counts;
    }

    public RFQ getRFQDetailById(int rfqId, int supplierId) {
        String sql = "SELECT r.rfq_id, r.rfq_code, r.import_request_id, r.supplier_id, "
                + "       r.created_by, r.quotation_deadline, r.pricing_type, "
                + "       r.supplier_message, r.status, r.sent_at, r.created_at, r.updated_at, r.reject_reason, "
                + "       u.full_name  AS manager_name, "
                + "       s.company_name AS supplier_name, "
                + "       ir.RequestCode AS import_request_code, "
                + "       ir.Reason      AS import_request_reason, "
                + "       (SELECT COUNT(*) FROM RequestForQuotationItems ri WHERE ri.rfq_id = r.rfq_id) AS total_items "
                + "FROM RequestForQuotations r "
                + "LEFT JOIN Users u        ON r.created_by    = u.user_id "
                + "LEFT JOIN Suppliers s    ON r.supplier_id   = s.supplier_id "
                + "LEFT JOIN ImportRequests ir ON r.import_request_id = ir.ID "
                + "WHERE r.rfq_id = ? AND r.supplier_id = ? AND r.status <> 'DRAFT'";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rfqId);
            ps.setInt(2, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Map<String, Object>> getRFQItemsWithMaterialDetails(int rfqId) {
        List<Map<String, Object>> items = new ArrayList<>();
        String sql = "SELECT ri.rfq_item_id, m.material_code, m.material_name, ISNULL(sm.unit, N'Cái') AS unit, ir.Quantity AS quantity, ri.note AS item_note, "
                + "ISNULL(tm.tax_VAT, 10.00) AS tax_vat, tm.display_name AS type_display_name "
                + "FROM RequestForQuotationItems ri "
                + "JOIN ImportRequestItems ir ON ri.import_request_item_id = ir.ID "
                + "JOIN Materials m ON ir.material_id = m.material_id "
                + "LEFT JOIN TypeMaterial tm ON m.type_id = tm.type_id "
                + "LEFT JOIN RequestForQuotations rfq ON ri.rfq_id = rfq.rfq_id "
                + "LEFT JOIN SupplierMaterials sm ON (sm.material_id = m.material_id AND sm.supplier_id = rfq.supplier_id) "
                + "WHERE ri.rfq_id = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rfqId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("rfq_item_id", rs.getInt("rfq_item_id"));
                    item.put("material_code", rs.getString("material_code"));
                    item.put("material_name", rs.getString("material_name"));
                    item.put("unit", rs.getString("unit"));
                    item.put("quantity", rs.getInt("quantity"));
                    item.put("item_note", rs.getString("item_note"));
                    item.put("tax_vat", rs.getBigDecimal("tax_vat"));
                    item.put("type_display_name", rs.getString("type_display_name"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public String generateNextQuotationCode() {
        int currentYear = java.time.LocalDate.now().getYear();
        String prefix = "SQ-" + currentYear + "-";
        String sql = "SELECT quotation_code FROM SupplierQuotations WHERE quotation_code LIKE ?";

        int maxNum = 0;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("quotation_code");
                    if (code != null && code.startsWith(prefix)) {
                        try {
                            int num = Integer.parseInt(code.substring(prefix.length()).trim());
                            if (num > maxNum) {
                                maxNum = num;
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return prefix + String.format("%04d", maxNum + 1);
    }

    public int insertSupplierQuotation(int rfqId, int supplierId, String leadTime, String paymentTerms, String note) {
        String quotationCode = generateNextQuotationCode();
        String sql = "INSERT INTO SupplierQuotations (rfq_id, supplier_id, quotation_code, total_amount, delivery_terms, payment_terms, note, status, created_at, updated_at) "
                + "OUTPUT INSERTED.quotation_id "
                + "VALUES (?, ?, ?, 0, ?, ?, ?, 'PENDING', GETDATE(), GETDATE())";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rfqId);
            ps.setInt(2, supplierId);
            ps.setString(3, quotationCode);
            ps.setString(4, leadTime);
            ps.setString(5, paymentTerms);
            ps.setString(6, note);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void insertQuotationItem(int quotationId, int rfqItemId, int quantity, double price, String itemNote) {
        String insertItemSql = "INSERT INTO SupplierQuotationItems (quotation_id, rfq_item_id, quantity, unit_price, discount_percent, tax_percent, note) VALUES (?, ?, ?, ?, 0.00, 0.00, ?)";
        String updateGrandTotalSql = "UPDATE SupplierQuotations SET total_amount = (SELECT SUM(line_total) FROM SupplierQuotationItems WHERE quotation_id = ?) WHERE quotation_id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psItem = conn.prepareStatement(insertItemSql); PreparedStatement psTotal = conn.prepareStatement(updateGrandTotalSql)) {

                psItem.setInt(1, quotationId);
                psItem.setInt(2, rfqItemId);
                psItem.setDouble(3, quantity);
                psItem.setDouble(4, price);
                psItem.setString(5, itemNote);
                psItem.executeUpdate();

                psTotal.setInt(1, quotationId);
                psTotal.setInt(2, quotationId);
                psTotal.executeUpdate();

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Ảnh 6: Thực hiện câu lệnh cập nhật chính xác trạng thái phiếu RFQ gốc
     * sang 'QUOTED'
     */
    public boolean updateRFQStatus(int rfqId, String newStatus) {
        return updateRFQStatus(rfqId, newStatus, null);
    }

    public boolean updateRFQStatus(int rfqId, String newStatus, String rejectReason) {
        String sql;
        boolean hasReason = (rejectReason != null && !rejectReason.trim().isEmpty() && "REJECTED".equalsIgnoreCase(newStatus));
        if (hasReason) {
            sql = "UPDATE RequestForQuotations SET status = ?, reject_reason = ?, updated_at = GETDATE() WHERE rfq_id = ?";
        } else {
            sql = "UPDATE RequestForQuotations SET status = ?, reject_reason = NULL, updated_at = GETDATE() WHERE rfq_id = ?";
        }
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.trim().toUpperCase());
            if (hasReason) {
                ps.setString(2, rejectReason.trim());
                ps.setInt(3, rfqId);
            } else {
                ps.setInt(2, rfqId);
            }
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void autoCancelExpiredRFQs(int supplierId) {
        String sql = "UPDATE RequestForQuotations "
                + "SET status = 'OVERDUE', updated_at = GETDATE() "
                + "WHERE supplier_id = ? "
                + "  AND status = 'PENDING' "
                + "  AND quotation_deadline < CAST(GETDATE() AS Date)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private RFQ mapRow(ResultSet rs) throws SQLException {
        RFQ rfq = new RFQ();
        rfq.setRfqId(rs.getInt("rfq_id"));
        rfq.setRfqCode(rs.getString("rfq_code"));
        rfq.setSupplierId(rs.getInt("supplier_id"));
        rfq.setCreatedBy(rs.getInt("created_by"));
        rfq.setDeadlineDate(rs.getDate("quotation_deadline"));
        rfq.setStatus(rs.getString("status"));
        rfq.setCreatedAt(rs.getTimestamp("created_at"));
        rfq.setUpdatedAt(rs.getTimestamp("updated_at"));
        rfq.setSentAt(rs.getTimestamp("sent_at"));
        rfq.setRejectReason(rs.getString("reject_reason"));
        rfq.setTotalItems(rs.getInt("total_items"));

        String managerName = rs.getString("manager_name");
        rfq.setManagerName(managerName != null ? managerName : "Manager");

        String supplierName = rs.getString("supplier_name");
        rfq.setSupplierName(supplierName != null ? supplierName : "");

        String importCode = rs.getString("import_request_code");
        if (importCode != null && !importCode.isEmpty()) {
            rfq.setTitle("Báo giá cho phiếu " + importCode);
        } else {
            rfq.setTitle(rfq.getRfqCode());
        }

        String reason = rs.getString("import_request_reason");
        String supplierMsg = rs.getString("supplier_message");
        String pricingType = rs.getString("pricing_type");
        rfq.setPricingType(pricingType != null ? pricingType : "Giá chưa bao gồm VAT");

        if (reason != null && !reason.trim().isEmpty()) {
            rfq.setDescription(reason.trim());
        } else if (supplierMsg != null && !supplierMsg.trim().isEmpty()) {
            rfq.setDescription(supplierMsg.trim());
        } else {
            rfq.setDescription("—");
        }

        return rfq;
    }

    public List<Map<String, Object>> getQuotationHistory(int supplierId, String statusFilter, String keyword, String sort) {
        return getQuotationHistory(supplierId, statusFilter, keyword, sort, null, null);
    }

    public List<Map<String, Object>> getQuotationHistory(int supplierId, String statusFilter, String keyword, String sort, String fromDate, String toDate) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT sq.quotation_id, sq.quotation_code, sq.quotation_date, sq.total_amount, sq.status, " +
            "       sq.delivery_terms, sq.payment_terms, sq.note AS quotation_note, sq.reject_reason AS quotation_reject_reason, " +
            "       r.rfq_code, r.rfq_id, r.quotation_deadline, r.status AS rfq_status, r.created_at AS rfq_created_at, r.reject_reason AS rfq_reject_reason, ir.RequestCode AS import_request_code " +
            "FROM RequestForQuotations r " +
            "LEFT JOIN SupplierQuotations sq ON sq.rfq_id = r.rfq_id " +
            "LEFT JOIN ImportRequests ir ON r.import_request_id = ir.ID " +
            "WHERE r.supplier_id = ? " +
            "  AND r.status <> 'PENDING' "
        );

        if (statusFilter != null && !statusFilter.equals("ALL") && !statusFilter.trim().isEmpty()) {
            sql.append("AND r.status = ? ");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (sq.quotation_code LIKE ? OR r.rfq_code LIKE ? OR ir.RequestCode LIKE ?) ");
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append("AND CAST(ISNULL(r.updated_at, r.created_at) AS Date) >= CAST(? AS Date) ");
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append("AND CAST(ISNULL(r.updated_at, r.created_at) AS Date) <= CAST(? AS Date) ");
        }

        if ("oldest".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY ISNULL(r.updated_at, r.created_at) ASC");
        } else {
            sql.append("ORDER BY ISNULL(r.updated_at, r.created_at) DESC");
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, supplierId);
            if (statusFilter != null && !statusFilter.equals("ALL") && !statusFilter.trim().isEmpty()) {
                ps.setString(idx++, statusFilter.trim().toUpperCase());
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                String lk = "%" + keyword.trim() + "%";
                ps.setString(idx++, lk);
                ps.setString(idx++, lk);
                ps.setString(idx++, lk);
            }
            if (fromDate != null && !fromDate.trim().isEmpty()) {
                ps.setString(idx++, fromDate.trim());
            }
            if (toDate != null && !toDate.trim().isEmpty()) {
                ps.setString(idx++, toDate.trim());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("quotation_id", rs.getObject("quotation_id"));
                    map.put("quotation_code", rs.getString("quotation_code"));
                    map.put("quotation_date", rs.getTimestamp("quotation_date"));
                    map.put("total_amount", rs.getBigDecimal("total_amount"));
                    map.put("status", rs.getString("status"));
                    map.put("delivery_terms", rs.getString("delivery_terms"));
                    map.put("payment_terms", rs.getString("payment_terms"));
                    map.put("quotation_note", rs.getString("quotation_note"));
                    map.put("quotation_reject_reason", rs.getString("quotation_reject_reason"));
                    map.put("rfq_code", rs.getString("rfq_code"));
                    map.put("rfq_id", rs.getInt("rfq_id"));
                    map.put("quotation_deadline", rs.getDate("quotation_deadline"));
                    map.put("rfq_status", rs.getString("rfq_status"));
                    map.put("rfq_created_at", rs.getTimestamp("rfq_created_at"));
                    map.put("rfq_reject_reason", rs.getString("rfq_reject_reason"));
                    map.put("import_request_code", rs.getString("import_request_code"));
                    list.add(map);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Map<String, Integer> getQuotationHistoryStatusCounts(int supplierId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("ALL", 0);
        counts.put("QUOTED", 0);
        counts.put("REJECTED", 0);
        counts.put("OVERDUE", 0);

        String sql = "SELECT status, COUNT(*) AS cnt "
                + "FROM RequestForQuotations "
                + "WHERE supplier_id = ? AND status <> 'PENDING' "
                + "GROUP BY status";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                int total = 0;
                while (rs.next()) {
                    String st = rs.getString("status").toUpperCase();
                    int cnt = rs.getInt("cnt");
                    if (counts.containsKey(st)) {
                        counts.put(st, cnt);
                    }
                    total += cnt;
                }
                counts.put("ALL", total);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return counts;
    }

    public Map<String, Object> getQuotationDetailById(int id, int supplierId) {
        String sql = "SELECT sq.quotation_id, sq.quotation_code, sq.quotation_date, sq.valid_until, "
                + "       sq.payment_terms, sq.delivery_terms, sq.note AS quotation_note, "
                + "       sq.total_amount, sq.status, sq.reject_reason, r.rfq_code, r.rfq_id, r.quotation_deadline, "
                + "       r.status AS rfq_status, r.supplier_message AS manager_message, "
                + "       u.full_name AS manager_name "
                + "FROM SupplierQuotations sq "
                + "JOIN RequestForQuotations r ON sq.rfq_id = r.rfq_id "
                + "LEFT JOIN Users u ON r.created_by = u.user_id "
                + "WHERE (sq.quotation_id = ? OR sq.rfq_id = ?) AND sq.supplier_id = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            ps.setInt(3, supplierId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("quotation_id", rs.getInt("quotation_id"));
                    map.put("quotation_code", rs.getString("quotation_code"));
                    map.put("quotation_date", rs.getTimestamp("quotation_date"));
                    map.put("valid_until", rs.getDate("valid_until"));
                    map.put("payment_terms", rs.getString("payment_terms"));
                    map.put("delivery_terms", rs.getString("delivery_terms"));
                    map.put("quotation_note", rs.getString("quotation_note"));
                    map.put("total_amount", rs.getBigDecimal("total_amount"));
                    map.put("status", rs.getString("status"));
                    map.put("reject_reason", rs.getString("reject_reason"));
                    map.put("rfq_code", rs.getString("rfq_code"));
                    map.put("rfq_id", rs.getInt("rfq_id"));
                    map.put("quotation_deadline", rs.getDate("quotation_deadline"));
                    map.put("rfq_status", rs.getString("rfq_status"));
                    map.put("manager_message", rs.getString("manager_message"));
                    map.put("manager_name", rs.getString("manager_name"));
                    return map;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Map<String, Object>> getQuotationItemsByQuotationId(int quotationId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT qi.quotation_item_id, m.material_code, m.material_name, "
                + "       ISNULL(sm.unit, N'Cái') AS unit, "
                + "       qi.quantity, qi.unit_price, qi.discount_percent, qi.tax_percent, "
                + "       qi.line_total, qi.note AS item_note "
                + "FROM SupplierQuotationItems qi "
                + "JOIN RequestForQuotationItems ri ON qi.rfq_item_id = ri.rfq_item_id "
                + "JOIN ImportRequestItems ir ON ri.import_request_item_id = ir.ID "
                + "JOIN Materials m ON ir.material_id = m.material_id "
                + "JOIN SupplierQuotations sq ON qi.quotation_id = sq.quotation_id "
                + "LEFT JOIN SupplierMaterials sm ON sm.material_id = m.material_id AND sm.supplier_id = sq.supplier_id "
                + "WHERE qi.quotation_id = ? "
                + "ORDER BY m.material_name";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quotationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("quotation_item_id", rs.getInt("quotation_item_id"));
                    map.put("material_code", rs.getString("material_code"));
                    map.put("material_name", rs.getString("material_name"));
                    map.put("unit", rs.getString("unit"));
                    map.put("quantity", rs.getBigDecimal("quantity"));
                    map.put("unit_price", rs.getBigDecimal("unit_price"));
                    map.put("discount_percent", rs.getBigDecimal("discount_percent"));
                    map.put("tax_percent", rs.getBigDecimal("tax_percent"));
                    map.put("line_total", rs.getBigDecimal("line_total"));
                    map.put("item_note", rs.getString("item_note"));
                    list.add(map);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean deleteQuotationOrRfq(String key) {
        if (key == null || key.length() < 3) return false;
        String type = key.substring(0, 2);
        int id;
        try {
            id = Integer.parseInt(key.substring(2).trim());
        } catch (NumberFormatException e) {
            return false;
        }

        if ("Q_".equals(type)) {
            String deleteItems = "DELETE FROM SupplierQuotationItems WHERE quotation_id = ?";
            String deleteQuote = "DELETE FROM SupplierQuotations WHERE quotation_id = ?";
            try (Connection con = getConnection()) {
                con.setAutoCommit(false);
                try {
                    try (PreparedStatement ps = con.prepareStatement(deleteItems)) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement(deleteQuote)) {
                        ps.setInt(1, id);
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
        } else if ("R_".equals(type)) {
            String deleteItems = "DELETE FROM RequestForQuotationItems WHERE rfq_id = ?";
            String deleteRfq = "DELETE FROM RequestForQuotations WHERE rfq_id = ?";
            try (Connection con = getConnection()) {
                con.setAutoCommit(false);
                try {
                    try (PreparedStatement ps = con.prepareStatement(deleteItems)) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement(deleteRfq)) {
                        ps.setInt(1, id);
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
        }
        return false;
    }
}
