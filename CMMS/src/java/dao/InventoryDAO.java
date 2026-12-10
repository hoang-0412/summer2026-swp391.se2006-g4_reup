package dao;

import config.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Inventory;
import model.ImportReceiptHistory;
import model.ExportHistory;

public class InventoryDAO extends DBContext {   

    public List<Inventory> getInventoryList(String keyword, String categoryId,
            String stockStatus, String status, int page, int pageSize) {

        List<Inventory> list = new ArrayList<>();

        String sql = """
            SELECT 
                i.inventory_id,
                i.material_id,
                i.quantity,
                i.average_cost_price,
                i.min_stock,
                i.stock_status,
                i.status,
                i.created_at,
                i.updated_at,

                m.material_code,
                m.material_name,
                N'Cái' AS unit,

                c.category_id,
                c.category_name
            FROM Inventory i
            JOIN Materials m ON i.material_id = m.material_id
            JOIN Categories c ON m.category_id = c.category_id
            WHERE
                (? = '' OR m.material_code LIKE ? OR m.material_name LIKE ?)
                AND (? = '' OR c.category_id = ?)
                AND (? = '' OR i.stock_status = ?)
                AND (? = '' OR i.status = ?)
            ORDER BY m.material_code ASC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            int offset = (page - 1) * pageSize;
            String search = "%" + keyword + "%";

            ps.setString(1, keyword);
            ps.setString(2, search);
            ps.setString(3, search);

            ps.setString(4, categoryId);
            ps.setString(5, categoryId);

            ps.setString(6, stockStatus);
            ps.setString(7, stockStatus);

            ps.setString(8, status);
            ps.setString(9, status);

            ps.setInt(10, offset);
            ps.setInt(11, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Inventory inv = new Inventory();

                inv.setInventoryId(rs.getInt("inventory_id"));
                inv.setMaterialId(rs.getInt("material_id"));
                inv.setCategoryId(rs.getInt("category_id"));

                inv.setMaterialCode(rs.getString("material_code"));
                inv.setMaterialName(rs.getString("material_name"));
                inv.setCategoryName(rs.getString("category_name"));
                inv.setUnit(rs.getString("unit"));

                inv.setQuantity(rs.getBigDecimal("quantity"));
                inv.setAverageCostPrice(rs.getBigDecimal("average_cost_price"));
                inv.setMinStock(rs.getBigDecimal("min_stock"));
                inv.setStockStatus(rs.getString("stock_status"));
                inv.setStatus(rs.getString("status"));
                inv.setCreatedAt(rs.getTimestamp("created_at"));
                inv.setUpdatedAt(rs.getTimestamp("updated_at"));

                list.add(inv);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public int getTotalInventory(String keyword, String categoryId,
            String stockStatus, String status) {

        String sql = """
            SELECT COUNT(*)
            FROM Inventory i
            JOIN Materials m ON i.material_id = m.material_id
            JOIN Categories c ON m.category_id = c.category_id
            WHERE
                (? = '' OR m.material_code LIKE ? OR m.material_name LIKE ?)
                AND (? = '' OR c.category_id = ?)
                AND (? = '' OR i.stock_status = ?)
                AND (? = '' OR i.status = ?)
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, keyword);
            ps.setString(2, search);
            ps.setString(3, search);

            ps.setString(4, categoryId);
            ps.setString(5, categoryId);

            ps.setString(6, stockStatus);
            ps.setString(7, stockStatus);

            ps.setString(8, status);
            ps.setString(9, status);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countActiveInventory() {
        String sql = "SELECT COUNT(*) FROM Inventory WHERE status = 'ACTIVE'";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countByStockStatus(String stockStatus) {
        String sql = "SELECT COUNT(*) FROM Inventory WHERE stock_status = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, stockStatus);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public double getTotalQuantity() {
        String sql = "SELECT ISNULL(SUM(quantity), 0) FROM Inventory WHERE status = 'ACTIVE'";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public double getTotalInventoryValue() {
        String sql = """
            SELECT ISNULL(SUM(quantity * average_cost_price), 0)
            FROM Inventory
            WHERE status = 'ACTIVE'
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public Inventory getInventoryDetailById(int inventoryId) {
        String sql = """
        SELECT 
            i.inventory_id,
            i.material_id,
            i.quantity,
            i.average_cost_price,
            i.min_stock,
            i.stock_status,
            i.status,
            i.created_at,
            i.updated_at,

            m.material_code,
            m.material_name,
            m.unit,
            m.description,

            c.category_id,
            c.category_name,

            (i.quantity * i.average_cost_price) AS inventory_value
        FROM Inventory i
        JOIN Materials m ON i.material_id = m.material_id
        JOIN Categories c ON m.category_id = c.category_id
        WHERE i.inventory_id = ?
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, inventoryId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Inventory inv = new Inventory();

                inv.setInventoryId(rs.getInt("inventory_id"));
                inv.setMaterialId(rs.getInt("material_id"));
                inv.setCategoryId(rs.getInt("category_id"));

                inv.setMaterialCode(rs.getString("material_code"));
                inv.setMaterialName(rs.getString("material_name"));
                inv.setCategoryName(rs.getString("category_name"));
                inv.setUnit(rs.getString("unit"));

                inv.setQuantity(rs.getBigDecimal("quantity"));
                inv.setAverageCostPrice(rs.getBigDecimal("average_cost_price"));
                inv.setMinStock(rs.getBigDecimal("min_stock"));
                inv.setStockStatus(rs.getString("stock_status"));
                inv.setStatus(rs.getString("status"));
                inv.setCreatedAt(rs.getTimestamp("created_at"));
                inv.setUpdatedAt(rs.getTimestamp("updated_at"));
                inv.setInventoryValue(rs.getBigDecimal("inventory_value"));

                return inv;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<ImportReceiptHistory> getReceiptHistoryByMaterialId(int materialId) {
        List<ImportReceiptHistory> list = new ArrayList<>();

        String sql = """
        SELECT
            ir.receipt_id,
            CONCAT('IRCP-', ir.receipt_id) AS receipt_code,
            ir.receipt_date,
            s.company_name AS supplier_name,
            u.full_name AS created_by_name,
            iri.quantity_received,
            iri.unit_price,
            iri.total_amount
        FROM ImportReceiptItems iri
        JOIN ImportReceipts ir
            ON iri.receipt_id = ir.receipt_id
        JOIN PurchaseOrders po
            ON ir.po_id = po.po_id
        JOIN Suppliers s
            ON po.supplier_id = s.supplier_id
        LEFT JOIN Users u
            ON ir.received_by = u.user_id
        WHERE iri.material_id = ?
        ORDER BY ir.receipt_date DESC;
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, materialId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ImportReceiptHistory history = new ImportReceiptHistory();

                history.setReceiptId(rs.getInt("receipt_id"));
                history.setReceiptCode(rs.getString("receipt_code"));
                history.setReceiptDate(rs.getTimestamp("receipt_date"));
                history.setSupplierName(rs.getString("supplier_name"));
                history.setCreatedByName(rs.getString("created_by_name"));
                history.setQuantity(rs.getBigDecimal("quantity_received"));
                history.setUnitPrice(rs.getBigDecimal("unit_price"));
                history.setTotalAmount(rs.getBigDecimal("total_amount"));

                list.add(history);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<ExportHistory> getExportHistoryByMaterialId(int materialId) {
        List<ExportHistory> list = new ArrayList<>();

        String sql = """
            SELECT
                er.export_id,
                er.request_date,
                er.status,
                er.created_at,
                c.company_name AS customer_name,
                u.full_name AS requested_by_name,
                eri.quantity
            FROM ExportRequestItems eri
            JOIN ExportRequests er ON eri.export_id = er.export_id
            JOIN Customers c ON er.customer_id = c.customer_id
            JOIN Users u ON er.requested_by = u.user_id
            WHERE eri.material_id = ?
            ORDER BY er.created_at DESC
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, materialId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ExportHistory h = new ExportHistory();
                h.setExportId(rs.getInt("export_id"));
                h.setExportCode("EXP-" + rs.getInt("export_id"));
                h.setCustomerName(rs.getString("customer_name"));
                h.setRequestDate(rs.getDate("request_date"));
                h.setQuantity(rs.getInt("quantity"));
                h.setRequestedByName(rs.getString("requested_by_name"));
                h.setStatus(rs.getString("status"));
                h.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(h);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void main(String[] args) {
        InventoryDAO dao = new InventoryDAO();

        int materialId = 4;

        List<ImportReceiptHistory> list
                = dao.getReceiptHistoryByMaterialId(materialId);

        System.out.println("===== TEST getReceiptHistoryByMaterialId =====");
        System.out.println("materialId = " + materialId);
        System.out.println("total rows = " + list.size());

        for (ImportReceiptHistory h : list) {
            System.out.println("--------------------------------");
            System.out.println("receiptId       = " + h.getReceiptId());
            System.out.println("receiptCode     = " + h.getReceiptCode());
            System.out.println("receiptDate     = " + h.getReceiptDate());
            System.out.println("supplierName    = " + h.getSupplierName());
            System.out.println("createdByName   = " + h.getCreatedByName());
            System.out.println("quantity        = " + h.getQuantity());
            System.out.println("unitPrice       = " + h.getUnitPrice());
            System.out.println("totalAmount     = " + h.getTotalAmount());
        }
    }
}
