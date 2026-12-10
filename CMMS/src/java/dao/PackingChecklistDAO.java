package dao;

import config.DBContext;
import model.PackingChecklist;
import model.PackingChecklistDetail;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PackingChecklistDAO extends DBContext {

    public List<PackingChecklist> getPackingChecklistList(
            String keyword,
            String status,
            int page,
            int pageSize
    ) {
        List<PackingChecklist> list = new ArrayList<>();
        String sql = """
            SELECT 
                er.export_id,
                er.request_code,
                er.expected_export_date,
                er.destination,
                er.status AS export_status,
                pc.PackingChecklistID,
                pc.CheckedBy,
                u.full_name AS CheckedByName,
                pc.CheckedAt,
                COALESCE(pc.Status, 'NOT_STARTED') AS ChecklistStatus,
                pc.Notes,
                (SELECT COUNT(*) FROM ExportRequestItems WHERE export_id = er.export_id) AS item_count
            FROM ExportRequests er
            LEFT JOIN PackingChecklists pc ON er.export_id = pc.export_id
            LEFT JOIN Users u ON pc.CheckedBy = u.user_id
            WHERE (er.status = 'APPROVED' OR pc.PackingChecklistID IS NOT NULL)
              AND (
                  ? = '' 
                  OR er.request_code LIKE ? 
                  OR er.destination LIKE ?
              )
              AND (
                  ? = '' OR ? = 'ALL' 
                  OR (? = 'NOT_STARTED' AND pc.PackingChecklistID IS NULL AND er.status = 'APPROVED')
                  OR (? = 'IN_PROGRESS' AND pc.Status = 'IN_PROGRESS')
                  OR (? = 'COMPLETED' AND pc.Status = 'COMPLETED')
              )
            ORDER BY 
                COALESCE(pc.CheckedAt, er.created_at) DESC,
                er.export_id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        String searchPattern = "%" + keyword.trim() + "%";
        int offset = (page - 1) * pageSize;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, keyword.trim());
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, status);
            ps.setString(5, status);
            ps.setString(6, status);
            ps.setString(7, status);
            ps.setString(8, status);
            ps.setInt(9, offset);
            ps.setInt(10, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PackingChecklist pc = new PackingChecklist();
                    pc.setExportId(rs.getInt("export_id"));
                    pc.setRequestCode(rs.getString("request_code"));
                    pc.setExpectedExportDate(rs.getDate("expected_export_date"));
                    pc.setDestination(rs.getString("destination"));
                    pc.setPackingChecklistId(rs.getInt("PackingChecklistID"));
                    pc.setCheckedBy(rs.getInt("CheckedBy"));
                    pc.setCheckedByName(rs.getString("CheckedByName"));
                    pc.setCheckedAt(rs.getTimestamp("CheckedAt"));
                    pc.setStatus(rs.getString("ChecklistStatus"));
                    pc.setNotes(rs.getString("Notes"));
                    pc.setItemCount(rs.getInt("item_count"));
                    list.add(pc);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countPackingChecklists(String keyword, String status) {
        String sql = """
            SELECT COUNT(*)
            FROM ExportRequests er
            LEFT JOIN PackingChecklists pc ON er.export_id = pc.export_id
            WHERE (er.status = 'APPROVED' OR pc.PackingChecklistID IS NOT NULL)
              AND (
                  ? = '' 
                  OR er.request_code LIKE ? 
                  OR er.destination LIKE ?
              )
              AND (
                  ? = '' OR ? = 'ALL' 
                  OR (? = 'NOT_STARTED' AND pc.PackingChecklistID IS NULL AND er.status = 'APPROVED')
                  OR (? = 'IN_PROGRESS' AND pc.Status = 'IN_PROGRESS')
                  OR (? = 'COMPLETED' AND pc.Status = 'COMPLETED')
              )
            """;

        String searchPattern = "%" + keyword.trim() + "%";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, keyword.trim());
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, status);
            ps.setString(5, status);
            ps.setString(6, status);
            ps.setString(7, status);
            ps.setString(8, status);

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

    public PackingChecklist getPackingChecklistById(int checklistId) {
        String sql = """
            SELECT 
                pc.PackingChecklistID,
                pc.export_id,
                pc.CheckedBy,
                pc.CheckedAt,
                pc.Status,
                pc.Notes,
                er.request_code,
                er.expected_export_date,
                er.destination,
                er.request_date,
                c.company_name AS CustomerName,
                c.address AS CustomerAddress,
                u.full_name AS CheckedByName
            FROM PackingChecklists pc
            INNER JOIN ExportRequests er ON pc.export_id = er.export_id
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            LEFT JOIN Users u ON pc.CheckedBy = u.user_id
            WHERE pc.PackingChecklistID = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, checklistId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PackingChecklist pc = new PackingChecklist();
                    pc.setPackingChecklistId(rs.getInt("PackingChecklistID"));
                    pc.setExportId(rs.getInt("export_id"));
                    pc.setCheckedBy(rs.getInt("CheckedBy"));
                    pc.setCheckedAt(rs.getTimestamp("CheckedAt"));
                    pc.setStatus(rs.getString("Status"));
                    pc.setNotes(rs.getString("Notes"));
                    pc.setRequestCode(rs.getString("request_code"));
                    pc.setExpectedExportDate(rs.getDate("expected_export_date"));
                    pc.setDestination(rs.getString("destination"));
                    pc.setCheckedByName(rs.getString("CheckedByName"));
                    pc.setCustomerName(rs.getString("CustomerName"));
                    pc.setCustomerAddress(rs.getString("CustomerAddress"));
                    pc.setRequestDate(rs.getDate("request_date"));
                    return pc;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public PackingChecklist getPackingChecklistByExportId(int exportId) {
        String sql = """
            SELECT 
                pc.PackingChecklistID,
                pc.export_id,
                pc.CheckedBy,
                pc.CheckedAt,
                pc.Status,
                pc.Notes,
                er.request_code,
                er.expected_export_date,
                er.destination,
                er.request_date,
                c.company_name AS CustomerName,
                c.address AS CustomerAddress,
                u.full_name AS CheckedByName
            FROM PackingChecklists pc
            INNER JOIN ExportRequests er ON pc.export_id = er.export_id
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            LEFT JOIN Users u ON pc.CheckedBy = u.user_id
            WHERE pc.export_id = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exportId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PackingChecklist pc = new PackingChecklist();
                    pc.setPackingChecklistId(rs.getInt("PackingChecklistID"));
                    pc.setExportId(rs.getInt("export_id"));
                    pc.setCheckedBy(rs.getInt("CheckedBy"));
                    pc.setCheckedAt(rs.getTimestamp("CheckedAt"));
                    pc.setStatus(rs.getString("Status"));
                    pc.setNotes(rs.getString("Notes"));
                    pc.setRequestCode(rs.getString("request_code"));
                    pc.setExpectedExportDate(rs.getDate("expected_export_date"));
                    pc.setDestination(rs.getString("destination"));
                    pc.setCheckedByName(rs.getString("CheckedByName"));
                    pc.setCustomerName(rs.getString("CustomerName"));
                    pc.setCustomerAddress(rs.getString("CustomerAddress"));
                    pc.setRequestDate(rs.getDate("request_date"));
                    return pc;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<PackingChecklistDetail> getChecklistDetails(int checklistId) {
        List<PackingChecklistDetail> list = new ArrayList<>();
        String sql = """
            SELECT 
                pcd.DetailID,
                pcd.PackingChecklistID,
                pcd.export_item_id,
                pcd.ActualPackedQuantity,
                pcd.IsChecked,
                pcd.Remarks,
                m.material_code,
                m.material_name,
                N'Cái' AS unit,
                eri.quantity AS RequestedQuantity
            FROM PackingChecklistDetails pcd
            INNER JOIN ExportRequestItems eri ON pcd.export_item_id = eri.export_item_id
            INNER JOIN Materials m ON eri.material_id = m.material_id
            WHERE pcd.PackingChecklistID = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, checklistId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PackingChecklistDetail d = new PackingChecklistDetail();
                    d.setDetailId(rs.getInt("DetailID"));
                    d.setPackingChecklistId(rs.getInt("PackingChecklistID"));
                    d.setExportItemId(rs.getInt("export_item_id"));
                    d.setActualPackedQuantity(rs.getInt("ActualPackedQuantity"));
                    d.setChecked(rs.getBoolean("IsChecked"));
                    d.setRemarks(rs.getString("Remarks"));
                    d.setMaterialCode(rs.getString("material_code"));
                    d.setMaterialName(rs.getString("material_name"));
                    d.setUnit(rs.getString("unit"));
                    d.setRequestedQuantity(rs.getInt("RequestedQuantity"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int insertChecklist(PackingChecklist pc) {
        String sql = "INSERT INTO PackingChecklists (export_id, CheckedBy, CheckedAt, Status, Notes) VALUES (?, ?, GETDATE(), ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pc.getExportId());
            ps.setInt(2, pc.getCheckedBy());
            ps.setString(3, pc.getStatus());
            ps.setString(4, pc.getNotes());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void insertChecklistDetail(PackingChecklistDetail detail) {
        String sql = "INSERT INTO PackingChecklistDetails (PackingChecklistID, export_item_id, ActualPackedQuantity, IsChecked, Remarks) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getPackingChecklistId());
            ps.setInt(2, detail.getExportItemId());
            ps.setInt(3, detail.getActualPackedQuantity());
            ps.setBoolean(4, detail.isChecked());
            ps.setString(5, detail.getRemarks());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateChecklistStatus(int checklistId, String status, String notes) {
        String sql = "UPDATE PackingChecklists SET Status = ?, Notes = ?, CheckedAt = GETDATE() WHERE PackingChecklistID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, notes);
            ps.setInt(3, checklistId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateChecklistDetail(PackingChecklistDetail detail) {
        String sql = "UPDATE PackingChecklistDetails SET ActualPackedQuantity = ?, IsChecked = ?, Remarks = ? WHERE DetailID = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getActualPackedQuantity());
            ps.setBoolean(2, detail.isChecked());
            ps.setString(3, detail.getRemarks());
            ps.setInt(4, detail.getDetailId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateExportRequestStatus(int exportId, String status) {
        String sql = "UPDATE ExportRequests SET status = ?, updated_at = GETDATE() WHERE export_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, exportId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<model.ExportRequestItem> getExportRequestItems(int exportId) {
        List<model.ExportRequestItem> list = new ArrayList<>();
        String sql = """
            SELECT 
                eri.export_item_id,
                eri.export_id,
                eri.material_id,
                eri.quantity,
                m.material_name,
                m.unit
            FROM ExportRequestItems eri
            INNER JOIN Materials m ON eri.material_id = m.material_id
            WHERE eri.export_id = ?
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.ExportRequestItem item = new model.ExportRequestItem();
                    item.setExportItemId(rs.getInt("export_item_id"));
                    item.setExportId(rs.getInt("export_id"));
                    item.setMaterialId(rs.getInt("material_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setMaterialName(rs.getString("material_name"));
                    item.setUnit(rs.getString("unit"));
                    list.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
