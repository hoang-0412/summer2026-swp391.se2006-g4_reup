/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.ImportReceipts;

/**
 *
 * @author Admin
 */
public class ImportReceiptDAO extends DBContext {

    public int countByReportStatus(String status, Integer userId) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*)
            FROM ImportReceipts ir
            JOIN PurchaseOrders po ON ir.po_id = po.po_id
            JOIN Suppliers s ON po.supplier_id = s.supplier_id
            WHERE ir.status = ?
            """);

        if ("APPROVED".equals(status)) {
            sql.append(" AND po.status IN ('ARRIVED', 'COMPLETED') ");
            if (userId != null && userId > 0) {
                sql.append(" AND ir.received_by = ? ");
            }
        } else {
            sql.append(" AND po.status = 'ARRIVED' ");
        }

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, status);
            if ("APPROVED".equals(status) && userId != null && userId > 0) {
                ps.setInt(2, userId);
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

    public List<ImportReceipts> findByReportStatus(String status, Integer userId, int page, int pageSize) {
        List<ImportReceipts> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT
                ir.receipt_id,
                ir.po_id,
                ir.received_by,
                ir.receipt_date,
                ir.status,
                s.company_name AS supplier_name,
                (SELECT COUNT(*) FROM ImportReceiptItems iri
                 WHERE iri.receipt_id = ir.receipt_id) AS total_items,
                po.status AS po_status
            FROM ImportReceipts ir
            JOIN PurchaseOrders po ON ir.po_id = po.po_id
            JOIN Suppliers s ON po.supplier_id = s.supplier_id
            WHERE ir.status = ?
            """);

        if ("APPROVED".equals(status)) {
            sql.append(" AND po.status IN ('ARRIVED', 'COMPLETED') ");
            if (userId != null && userId > 0) {
                sql.append(" AND ir.received_by = ? ");
            }
        } else {
            sql.append(" AND po.status = 'ARRIVED' ");
        }

        sql.append("""
            ORDER BY ir.receipt_id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            ps.setString(paramIndex++, status);
            if ("APPROVED".equals(status) && userId != null && userId > 0) {
                ps.setInt(paramIndex++, userId);
            }
            ps.setInt(paramIndex++, (page - 1) * pageSize);
            ps.setInt(paramIndex++, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapListRow(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private ImportReceipts mapListRow(ResultSet rs) throws SQLException {
        ImportReceipts ir = new ImportReceipts();
        ir.setReceipt_id(rs.getInt("receipt_id"));
        ir.setPo_id(rs.getInt("po_id"));
        ir.setReceived_by(rs.getInt("received_by"));
        ir.setReceipt_date(rs.getTimestamp("receipt_date"));
        ir.setStatus(rs.getString("status"));
        ir.setSupplier_name(rs.getString("supplier_name"));
        ir.setTotalItems(rs.getInt("total_items"));
        try {
            ir.setPoStatus(rs.getString("po_status"));
        } catch (SQLException e) {
            // ignore if po_status column is not fetched in some other queries
        }
        return ir;
    }

    public int countForManager(String tab, String search) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*)
            FROM ImportReceipts ir
            JOIN PurchaseOrders po ON ir.po_id = po.po_id
            JOIN Suppliers s ON po.supplier_id = s.supplier_id
            WHERE 1=1
            """);

        if ("processed".equalsIgnoreCase(tab)) {
            sql.append(" AND ir.status IN ('APPROVED', 'REJECTED') ");
        } else {
            sql.append(" AND ir.status = 'PENDING' ");
        }

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (CAST(ir.receipt_id AS VARCHAR) LIKE ? OR CAST(ir.po_id AS VARCHAR) LIKE ? OR s.company_name LIKE ?) ");
        }

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (search != null && !search.trim().isEmpty()) {
                String keyword = "%" + search.trim() + "%";
                ps.setString(paramIndex++, keyword);
                ps.setString(paramIndex++, keyword);
                ps.setString(paramIndex++, keyword);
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

    public List<ImportReceipts> findForManager(String tab, String search, int page, int pageSize) {
        List<ImportReceipts> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT
                ir.receipt_id,
                ir.po_id,
                ir.received_by,
                ir.receipt_date,
                ir.status,
                ir.reject_reason,
                s.company_name AS supplier_name,
                (SELECT COUNT(*) FROM ImportReceiptItems iri WHERE iri.receipt_id = ir.receipt_id) AS total_items,
                po.status AS po_status,
                u.full_name AS account_owner_name
            FROM ImportReceipts ir
            JOIN PurchaseOrders po ON ir.po_id = po.po_id
            JOIN Suppliers s ON po.supplier_id = s.supplier_id
            LEFT JOIN Users u ON ir.received_by = u.user_id
            WHERE 1=1
            """);

        if ("processed".equalsIgnoreCase(tab)) {
            sql.append(" AND ir.status IN ('APPROVED', 'REJECTED') ");
        } else {
            sql.append(" AND ir.status = 'PENDING' ");
        }

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (CAST(ir.receipt_id AS VARCHAR) LIKE ? OR CAST(ir.po_id AS VARCHAR) LIKE ? OR s.company_name LIKE ?) ");
        }

        sql.append("""
            ORDER BY ir.receipt_id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (search != null && !search.trim().isEmpty()) {
                String keyword = "%" + search.trim() + "%";
                ps.setString(paramIndex++, keyword);
                ps.setString(paramIndex++, keyword);
                ps.setString(paramIndex++, keyword);
            }
            ps.setInt(paramIndex++, (page - 1) * pageSize);
            ps.setInt(paramIndex++, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportReceipts ir = mapListRow(rs);
                    try {
                        ir.setAccount_owner_name(rs.getString("account_owner_name"));
                        ir.setReject_reason(rs.getString("reject_reason"));
                    } catch (SQLException ignored) {}
                    list.add(ir);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
