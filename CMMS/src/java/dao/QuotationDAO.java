package dao;

import config.DBContext;
import model.ImportRequest;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuotationDAO extends DBContext {

    private static final String BASE_SELECT = """
            SELECT
                ir.ID,
                ir.RequestCode,
                u.full_name,
                ir.ExpectedDate,
                ir.Status,
                COUNT(DISTINCT rfq.rfq_id) AS quotation_count
            FROM ImportRequests ir
            INNER JOIN Users u ON ir.CreatedBy = u.user_id
            LEFT JOIN RequestForQuotations rfq ON ir.ID = rfq.import_request_id
            LEFT JOIN SupplierQuotations sq ON rfq.rfq_id = sq.rfq_id
            """;

    private static final String BASE_GROUP_BY = """
            GROUP BY
                ir.ID,
                ir.RequestCode,
                u.full_name,
                ir.ExpectedDate,
                ir.Status
            """;

    public int countQuotationList(String keyword, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM (");
        sql.append(BASE_SELECT);
        appendFilters(sql, keyword, status);
        sql.append(BASE_GROUP_BY);
        sql.append(") AS filtered");

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            setFilterParams(ps, keyword, status, 1);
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

    public List<Map<String, Object>> findQuotationList(String keyword, String status, int page, int pageSize) {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        appendFilters(sql, keyword, status);
        sql.append(BASE_GROUP_BY);
        sql.append(" ORDER BY MAX(sq.updated_at) DESC, ir.ID DESC");
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = setFilterParams(ps, keyword, status, 1);
            ps.setInt(index++, (page - 1) * pageSize);
            ps.setInt(index, pageSize);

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

    public ImportRequest getImportRequestById(int requestId) {
        String sql = """
                SELECT ID, RequestCode, ExpectedDate, CreatedAt, UpdatedAt, Status, CreatedBy, Reason
                FROM ImportRequests
                WHERE ID = ?
                """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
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
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getRequestIdByRfqId(int rfqId) {
        String sql = "SELECT import_request_id FROM RequestForQuotations WHERE rfq_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rfqId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("import_request_id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Danh sách RFQ / báo giá theo từng nhà cung cấp cho một đơn yêu cầu nhập
     * kho.
     */
    public List<Map<String, Object>> getQuotationListByRequest(int requestId) {
        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
                SELECT
                    MIN(rfq.rfq_id) AS rfq_id,
                    MIN(rfq.rfq_code) AS rfq_code,
                    MAX(sq.quotation_id) AS quotation_id,
                    MAX(sq.quotation_code) AS quotation_code,
                    s.company_name AS supplier_name,
                    MAX(sq.total_amount) AS total_amount,
                    MAX(sq.status) AS quotation_status,
                    MAX(rfq.status) AS rfq_status,
                    (
                        SELECT SUM(sqi.line_total)
                        FROM SupplierQuotationItems sqi
                        WHERE sqi.quotation_id = MAX(sq.quotation_id)
                    ) AS calculated_total
                FROM RequestForQuotations rfq
                INNER JOIN Suppliers s ON rfq.supplier_id = s.supplier_id
                LEFT JOIN SupplierQuotations sq ON rfq.rfq_id = sq.rfq_id
                WHERE rfq.import_request_id = ?
                GROUP BY s.supplier_id, s.company_name
                ORDER BY s.company_name
                """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("rfqId", rs.getInt("rfq_id"));
                    row.put("rfqCode", rs.getString("rfq_code"));
                    row.put("quotationId", rs.getObject("quotation_id"));
                    row.put("quotationCode", rs.getString("quotation_code"));
                    row.put("supplierName", rs.getString("supplier_name"));
                    row.put("quotationStatus", rs.getString("quotation_status"));
                    row.put("rfqStatus", rs.getString("rfq_status"));

                    BigDecimal total = rs.getBigDecimal("total_amount");
                    if (total == null) {
                        total = rs.getBigDecimal("calculated_total");
                    }
                    row.put("totalAmount", total);
                    list.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Dữ liệu thô để so sánh giá từng vật liệu giữa các nhà cung cấp.
     */
    public List<Map<String, Object>> getComparisonRows(int requestId) {
        String sql = """
        WITH RankedQuotations AS (
            SELECT
                iri.ID AS import_request_item_id,
                iri.material_id,
                m.material_name,
                iri.Quantity AS quantity,
                ISNULL(sm.unit, N'Cái') AS unit,
                rqi.rfq_item_id,
                rfq.supplier_id,
                s.company_name AS supplier_name,
                sqi.quotation_item_id,
                sqi.unit_price,
                sq.delivery_terms,
                sq.created_at,
                (
                    SELECT COUNT(*)
                    FROM PurchaseOrders po
                    INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id
                    WHERE po.note LIKE '%IR #' + CAST(? AS VARCHAR(10))
                      AND po.status <> 'REJECTED'
                      AND po.supplier_id = rfq.supplier_id
                      AND poi.material_id = iri.material_id
                ) AS is_selected,
                ROW_NUMBER() OVER (
                    PARTITION BY iri.ID, rfq.supplier_id 
                    ORDER BY CASE WHEN sqi.quotation_item_id IS NOT NULL THEN 1 ELSE 2 END, sq.quotation_id DESC
                ) AS rn
            FROM ImportRequestItems iri
            INNER JOIN Materials m
                ON iri.material_id = m.material_id
            LEFT JOIN RequestForQuotationItems rqi
                ON rqi.import_request_item_id = iri.ID
            LEFT JOIN RequestForQuotations rfq
                ON rqi.rfq_id = rfq.rfq_id
            LEFT JOIN Suppliers s
                ON rfq.supplier_id = s.supplier_id
            LEFT JOIN SupplierMaterials sm
                ON (sm.material_id = m.material_id AND sm.supplier_id = rfq.supplier_id)
            LEFT JOIN SupplierQuotations sq
                ON rfq.rfq_id = sq.rfq_id
            LEFT JOIN SupplierQuotationItems sqi
                ON rqi.rfq_item_id = sqi.rfq_item_id
                AND sq.quotation_id = sqi.quotation_id
            WHERE iri.ImportRequestID = ?
        )
        SELECT * 
        FROM RankedQuotations
        WHERE rn = 1
        ORDER BY import_request_item_id, supplier_name
    """;

        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            pstmt.setInt(2, requestId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("importRequestItemId", rs.getInt("import_request_item_id"));
                    row.put("materialId", rs.getInt("material_id"));
                    row.put("materialName", rs.getString("material_name"));
                    row.put("quantity", rs.getBigDecimal("quantity"));
                    row.put("unit", rs.getString("unit"));
                    row.put("rfqItemId", rs.getInt("rfq_item_id"));
                    row.put("supplierName", rs.getString("supplier_name"));
                    row.put("quotationItemId", rs.getObject("quotation_item_id"));
                    row.put("unitPrice", rs.getBigDecimal("unit_price"));
                    row.put("deliveryTerms", rs.getString("delivery_terms"));
                    row.put("createdAt", rs.getTimestamp("created_at"));
                    row.put("isSelected", rs.getInt("is_selected") > 0);
                    results.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    /**
     * Kiểm tra xem đã có PO nào được tạo từ so sánh báo giá cho IR này chưa.
     */
    public boolean hasPurchaseOrderForRequest(int requestId) {
        String sql = """
            SELECT COUNT(*)
            FROM ImportRequestItems iri
            LEFT JOIN (
                SELECT poi.material_id, SUM(poi.quantity) AS ordered_qty
                FROM PurchaseOrders po
                INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id
                WHERE po.note LIKE '%IR #' + CAST(? AS VARCHAR(10))
                  AND po.status <> 'REJECTED'
                GROUP BY poi.material_id
            ) ord ON iri.material_id = ord.material_id
            WHERE iri.ImportRequestID = ?
              AND (ord.ordered_qty IS NULL OR ord.ordered_qty < iri.Quantity)
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.setInt(2, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getLastPoIdForRequest(int requestId) {
        String sql = "SELECT TOP 1 po_id FROM PurchaseOrders WHERE note LIKE 'Tự động tạo từ so sánh báo giá IR #' + CAST(? AS VARCHAR(10)) ORDER BY po_id DESC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("po_id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public Map<Integer, BigDecimal> getOrderedQuantities(int requestId) {
        Map<Integer, BigDecimal> map = new HashMap<>();
        String sql = """
            SELECT poi.material_id, SUM(poi.quantity) AS ordered_qty
            FROM PurchaseOrders po
            INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id
            WHERE po.note LIKE '%IR #' + CAST(? AS VARCHAR(10))
              AND po.status <> 'REJECTED'
            GROUP BY poi.material_id
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("material_id"), rs.getBigDecimal("ordered_qty"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Lưu lựa chọn báo giá và tạo PO (mỗi nhà cung cấp một PO).
     *
     * @return số PO đã tạo, hoặc -1 nếu lỗi
     */
    public int saveSelectionsAndCreatePO(int requestId, Map<Integer, Integer> selections, int userId) {
        if (selections == null || selections.isEmpty()) {
            return 0;
        }

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            ImportRequest importRequest = getImportRequestById(requestId);
            java.util.Date utilDate = (importRequest != null) ? importRequest.getExpectedDate() : null;
            java.sql.Date expectedDate = (utilDate != null) ? new java.sql.Date(utilDate.getTime()) : null;

            Map<Integer, List<Map<String, Object>>> itemsBySupplier = new LinkedHashMap<>();

            for (Map.Entry<Integer, Integer> entry : selections.entrySet()) {
                int importRequestItemId = entry.getKey();
                int quotationItemId = entry.getValue();

                Map<String, Object> item = getSelectedItemDetailSimple(quotationItemId, importRequestItemId, conn);
                if (item != null) {
                    int supplierId = (int) item.get("supplierId");
                    itemsBySupplier.computeIfAbsent(supplierId, k -> new ArrayList<>()).add(item);
                }
            }

            if (itemsBySupplier.isEmpty()) {
                conn.rollback();
                return 0;
            }

            int poCount = 0;
            for (Map.Entry<Integer, List<Map<String, Object>>> supplierEntry : itemsBySupplier.entrySet()) {
                int supplierId = supplierEntry.getKey();
                List<Map<String, Object>> items = supplierEntry.getValue();

                BigDecimal total = BigDecimal.ZERO;
                for (Map<String, Object> item : items) {
                    BigDecimal lineTotal = (BigDecimal) item.get("lineTotal");
                    if (lineTotal != null) {
                        total = total.add(lineTotal);
                    }
                }

                int poId = insertPurchaseOrder(supplierId, userId, expectedDate, total, requestId, conn);
                for (Map<String, Object> item : items) {
                    insertPurchaseOrderItem(
                            poId,
                            (int) item.get("materialId"),
                            ((BigDecimal) item.get("quantity")).intValue(),
                            (BigDecimal) item.get("unitPrice"),
                            conn
                    );
                }
                poCount++;
            }

            conn.commit();
            return poCount;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private Map<String, Object> getSelectedItemDetailSimple(int quotationItemId, int importRequestItemId, Connection conn) throws Exception {
        String sql = """
                SELECT 
                    sq.supplier_id,
                    sqi.unit_price,
                    iri.material_id,
                    iri.Quantity AS iri_qty,
                    sqi.quantity AS sqi_qty,
                    sqi.line_total
                FROM SupplierQuotationItems sqi
                INNER JOIN SupplierQuotations sq ON sqi.quotation_id = sq.quotation_id
                LEFT JOIN ImportRequestItems iri ON iri.ID = ?
                WHERE sqi.quotation_item_id = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, importRequestItemId);
            ps.setInt(2, quotationItemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    int supplierId = rs.getInt("supplier_id");
                    int materialId = rs.getInt("material_id");
                    
                    BigDecimal unitPrice = rs.getBigDecimal("unit_price");
                    if (unitPrice == null) unitPrice = BigDecimal.ZERO;

                    BigDecimal qty = rs.getBigDecimal("iri_qty");
                    if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
                        qty = rs.getBigDecimal("sqi_qty");
                    }
                    if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
                        qty = BigDecimal.ONE;
                    }

                    BigDecimal lineTotal = unitPrice.multiply(qty);

                    item.put("supplierId", supplierId);
                    item.put("materialId", materialId);
                    item.put("unitPrice", unitPrice);
                    item.put("quantity", qty);
                    item.put("lineTotal", lineTotal);
                    return item;
                }
            }
        }
        return null;
    }

    private void deleteExistingComparison(int rfqItemId, Connection conn) throws Exception {
        String sql = "DELETE FROM QuotationComparisons WHERE rfq_item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rfqItemId);
            ps.executeUpdate();
        }
    }

    private void insertComparison(int rfqItemId, int quotationItemId, int userId, Connection conn) throws Exception {
        String sql = """
                INSERT INTO QuotationComparisons (rfq_item_id, selected_quotation_item_id, created_by, created_at)
                VALUES (?, ?, ?, GETDATE())
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rfqItemId);
            ps.setInt(2, quotationItemId);
            ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    private int insertPurchaseOrder(int supplierId, int userId, java.sql.Date expectedDate,
            BigDecimal total, int requestId, Connection conn) throws Exception {
        String sql = """
                INSERT INTO PurchaseOrders (supplier_id, created_by, order_date, expected_date, status, total_amount, note)
                VALUES (?, ?, GETDATE(), ?, 'PENDING', ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, supplierId);
            ps.setInt(2, userId);
            if (expectedDate != null) {
                ps.setDate(3, expectedDate);
            } else {
                ps.setNull(3, java.sql.Types.DATE);
            }
            ps.setBigDecimal(4, total);
            ps.setString(5, "Auto-generated from quotation IR #" + requestId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new IllegalStateException("Không tạo được Purchase Order");
    }

    private void insertPurchaseOrderItem(int poId, int materialId, int quantity,
            BigDecimal unitPrice, Connection conn) throws Exception {
        String sql = """
                INSERT INTO PurchaseOrderItems (po_id, material_id, quantity, unit_price)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, poId);
            ps.setInt(2, materialId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, unitPrice);
            ps.executeUpdate();
        }
    }

    private void appendFilters(StringBuilder sql, String keyword, String status) {
        boolean hasWhere = false;

        if (keyword != null && !keyword.isBlank()) {
            sql.append(hasWhere ? " AND" : " WHERE");
            sql.append(" ir.RequestCode LIKE ? ");
            hasWhere = true;
        }

        if (status != null && !status.isBlank()) {
            sql.append(hasWhere ? " AND" : " WHERE");
            if ("PENDING".equalsIgnoreCase(status.trim())) {
                // Đơn chưa đặt đủ hàng (vẫn còn ít nhất 1 vật liệu chưa đủ số lượng PO)
                sql.append("""
                    EXISTS (
                        SELECT 1
                        FROM ImportRequestItems iri
                        LEFT JOIN (
                            SELECT poi.material_id, SUM(poi.quantity) AS ordered_qty
                            FROM PurchaseOrders po
                            INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id
                            WHERE po.note LIKE '%IR #' + CAST(ir.ID AS VARCHAR(10))
                              AND po.status <> 'REJECTED'
                            GROUP BY poi.material_id
                        ) ord ON iri.material_id = ord.material_id
                        WHERE iri.ImportRequestID = ir.ID
                          AND (ord.ordered_qty IS NULL OR ord.ordered_qty < iri.Quantity)
                    )
                """);
            } else if ("APPROVED".equalsIgnoreCase(status.trim())) {
                // Đơn đã đặt đủ hàng cho tất cả mặt hàng
                sql.append("""
                    NOT EXISTS (
                        SELECT 1
                        FROM ImportRequestItems iri
                        LEFT JOIN (
                            SELECT poi.material_id, SUM(poi.quantity) AS ordered_qty
                            FROM PurchaseOrders po
                            INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id
                            WHERE po.note LIKE '%IR #' + CAST(ir.ID AS VARCHAR(10))
                              AND po.status <> 'REJECTED'
                            GROUP BY poi.material_id
                        ) ord ON iri.material_id = ord.material_id
                        WHERE iri.ImportRequestID = ir.ID
                          AND (ord.ordered_qty IS NULL OR ord.ordered_qty < iri.Quantity)
                    )
                """);
            } else {
                sql.append(" ir.Status = ? ");
            }
        }
    }

    private int setFilterParams(PreparedStatement ps, String keyword, String status, int startIndex)
            throws Exception {
        int index = startIndex;

        if (keyword != null && !keyword.isBlank()) {
            ps.setString(index++, "%" + keyword.trim() + "%");
        }

        if (status != null && !status.isBlank() && !"PENDING".equalsIgnoreCase(status.trim()) && !"APPROVED".equalsIgnoreCase(status.trim())) {
            ps.setString(index++, status.trim());
        }

        return index;
    }

    private Map<String, Object> mapRow(ResultSet rs) throws Exception {
        Map<String, Object> row = new HashMap<>();
        row.put("id", rs.getInt("ID"));
        row.put("requestCode", rs.getString("RequestCode"));
        row.put("requesterName", rs.getString("full_name"));
        row.put("expectedDate", rs.getDate("ExpectedDate"));
        row.put("status", rs.getString("Status"));
        row.put("quotationCount", rs.getInt("quotation_count"));
        return row;
    }
}
