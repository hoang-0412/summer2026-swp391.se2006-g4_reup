package dao;

import config.DBContext;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ImportReceiptItems;
import model.ImportReceipts;

public class InventoryAuditReportDAO extends DBContext {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    public static final String QUALITY_GOOD = "GOOD";
    public static final String QUALITY_POOR = "POOR";
    public static final String QUALITY_DAMAGED = "DAMAGED";

    public ImportReceipts findByReceiptId(int receiptId) {
        String sql = """
            SELECT
                ir.receipt_id,
                ir.po_id,
                CAST(ir.po_id AS VARCHAR(20)) AS po_code,
                u.full_name AS account_owner_name,
                ir.receipt_date,
                N'đồng' AS currency_unit,
                ir.note,
                ir.status,
                ir.received_by,
                ir.image_url,
                ir.reject_reason,
                ir.approved_by,
                ir.approved_at,
                s.company_name AS supplier_name,
                po.status AS po_status
            FROM ImportReceipts ir
            JOIN PurchaseOrders po ON ir.po_id = po.po_id
            JOIN Suppliers s ON po.supplier_id = s.supplier_id
            LEFT JOIN Users u ON ir.received_by = u.user_id
            WHERE ir.receipt_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, receiptId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapReceiptRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<ImportReceiptItems> findItemsByReceiptId(int receiptId) {
        List<ImportReceiptItems> list = new ArrayList<>();

        String sql = """
            SELECT
                iri.receipt_item_id,
                iri.receipt_id,
                ROW_NUMBER() OVER (ORDER BY iri.receipt_item_id) AS line_number,
                iri.material_id,
                m.material_name,
                m.material_code,
                N'Cái' AS unit,
                ISNULL(iri.unit_price, poi.unit_price) AS unit_price,
                poi.quantity AS po_quantity,
                iri.quantity_received,
                iri.quality_status,
                iri.quality_note
            FROM ImportReceiptItems iri
            JOIN ImportReceipts ir ON iri.receipt_id = ir.receipt_id
            JOIN PurchaseOrderItems poi
                ON poi.po_id = ir.po_id
               AND poi.material_id = iri.material_id
            JOIN Materials m ON iri.material_id = m.material_id
            WHERE iri.receipt_id = ?
            ORDER BY iri.receipt_item_id ASC
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, receiptId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapItemRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean updateReceiptNoteAndStatus(int receiptId, String note, String status, int receivedBy) {
        String sql = """
            UPDATE ImportReceipts
            SET note = ?,
                status = ?,
                received_by = ?
            WHERE receipt_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, note);
            ps.setString(2, status);
            if (receivedBy > 0) {
                ps.setInt(3, receivedBy);
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            ps.setInt(4, receiptId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateReceiptItem(ImportReceiptItems item) {
        String sql = """
            UPDATE ImportReceiptItems
            SET quantity_received = ?,
                unit_price = ?,
                quality_status = ?,
                quality_note = ?
            WHERE receipt_item_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getQuantity_received());
            ps.setBigDecimal(2, item.getUnit_price());
            ps.setString(3, item.getQuality_status());
            ps.setString(4, item.getQuality_note());
            ps.setInt(5, item.getReceipt_item_id());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }



    private ImportReceipts mapReceiptRow(ResultSet rs) throws SQLException {
        ImportReceipts receipt = new ImportReceipts();

        receipt.setReceipt_id(rs.getInt("receipt_id"));
        receipt.setPo_id(rs.getInt("po_id"));
        receipt.setPo_code(rs.getString("po_code"));
        receipt.setAccount_owner_name(rs.getString("account_owner_name"));
        receipt.setReceipt_date(rs.getTimestamp("receipt_date"));
        receipt.setCurrency_unit(rs.getString("currency_unit"));
        receipt.setNote(rs.getString("note"));
        receipt.setStatus(rs.getString("status"));
        receipt.setReceived_by(rs.getInt("received_by"));
        receipt.setImage_url(rs.getString("image_url"));
        receipt.setReject_reason(rs.getString("reject_reason"));
        receipt.setApproved_by(rs.getInt("approved_by"));
        receipt.setApproved_at(rs.getTimestamp("approved_at"));
        receipt.setSupplier_name(rs.getString("supplier_name"));
        receipt.setPoStatus(rs.getString("po_status"));

        return receipt;
    }

    private ImportReceiptItems mapItemRow(ResultSet rs) throws SQLException {
        ImportReceiptItems item = new ImportReceiptItems();

        item.setReceipt_item_id(rs.getInt("receipt_item_id"));
        item.setReceipt_id(rs.getInt("receipt_id"));
        item.setLine_number(rs.getInt("line_number"));
        item.setMaterial_id(rs.getInt("material_id"));
        item.setMaterial_name(rs.getString("material_name"));
        item.setMaterial_code(rs.getString("material_code"));
        item.setUnit(rs.getString("unit"));
        item.setUnit_price(rs.getBigDecimal("unit_price"));
        item.setPo_quantity(BigDecimal.valueOf(rs.getInt("po_quantity")));
        item.setQuantity_received(rs.getInt("quantity_received"));
        item.setQuality_status(rs.getString("quality_status"));
        item.setQuality_note(rs.getString("quality_note"));

        return item;
    }

    public int getReceiptIdByPoId(int poId) {
        String sql = "SELECT receipt_id FROM ImportReceipts WHERE po_id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, poId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("receipt_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean updatePoStatus(int poId, String status) {
        String sql = "UPDATE PurchaseOrders SET status = ? WHERE po_id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, poId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateInventoryQuantity(int materialId, int qtyReceived) {
        String sql = """
            UPDATE Inventory
            SET quantity = quantity + ?,
                inventory_value = (quantity + ?) * average_cost_price,
                stock_status = CASE
                    WHEN (quantity + ?) <= 0 THEN 'OUT_OF_STOCK'
                    WHEN (quantity + ?) < min_stock THEN 'LOW_STOCK'
                    ELSE 'IN_STOCK'
                END,
                updated_at = GETDATE()
            WHERE material_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, qtyReceived);
            ps.setInt(2, qtyReceived);
            ps.setInt(3, qtyReceived);
            ps.setInt(4, qtyReceived);
            ps.setInt(5, materialId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
