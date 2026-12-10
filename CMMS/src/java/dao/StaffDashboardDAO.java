package dao;

import config.DBContext;
import java.sql.*;
import java.util.*;
import model.StaffKPI;
import model.StaffMonthlyChart;
import model.StaffCategoryChart;

public class StaffDashboardDAO extends DBContext {

    /** Lấy tất cả KPI trong 1 query, trả về đối tượng StaffKPI rõ ràng */
    public StaffKPI getKPIs() {
        StaffKPI kpi = new StaffKPI();
        String sql = """
            SELECT
              (SELECT COUNT(*) FROM ImportRequests WHERE Status='Pending')                                  AS pendingImport,
              (SELECT COUNT(*) FROM ExportRequests  WHERE status='Pending')                                 AS pendingExport,
              (SELECT COUNT(*) FROM Inventory       WHERE quantity < min_stock AND min_stock IS NOT NULL)   AS shortage,
              (SELECT ISNULL(SUM(iri.Quantity),0)
               FROM ImportRequestItems iri JOIN ImportRequests ir ON iri.ImportRequestID=ir.ID
               WHERE ir.Status='Approved' AND MONTH(ir.UpdatedAt)=MONTH(GETDATE()) AND YEAR(ir.UpdatedAt)=YEAR(GETDATE())) AS monthImport,
              (SELECT ISNULL(SUM(eri.quantity),0)
               FROM ExportRequestItems eri JOIN ExportRequests er ON eri.export_id=er.export_id
               WHERE er.status='Approved' AND MONTH(er.created_at)=MONTH(GETDATE()) AND YEAR(er.created_at)=YEAR(GETDATE())) AS monthExport,
              (SELECT COUNT(*) FROM Materials   WHERE status='Active') AS totalMaterials,
              (SELECT COUNT(*) FROM Categories)                        AS totalCategories
            """;
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                kpi.setPendingImport(rs.getInt("pendingImport"));
                kpi.setPendingExport(rs.getInt("pendingExport"));
                kpi.setShortageAlerts(rs.getInt("shortage"));
                kpi.setMonthlyImportQty(rs.getInt("monthImport"));
                kpi.setMonthlyExportQty(rs.getInt("monthExport"));
                kpi.setTotalMaterials(rs.getInt("totalMaterials"));
                kpi.setTotalCategories(rs.getInt("totalCategories"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return kpi;
    }

    /** Số đơn nhập/xuất được duyệt theo 12 tháng của năm hiện tại */
    public StaffMonthlyChart getMonthlyChartData() {
        List<Integer> imp = new ArrayList<>(Collections.nCopies(12, 0));
        List<Integer> exp = new ArrayList<>(Collections.nCopies(12, 0));
        String sql = """
            SELECT 'import' AS type, MONTH(UpdatedAt) AS m, COUNT(*) AS total
            FROM ImportRequests WHERE Status='Approved' AND YEAR(UpdatedAt)=YEAR(GETDATE())
            GROUP BY MONTH(UpdatedAt)
            UNION ALL
            SELECT 'export', MONTH(created_at), COUNT(*)
            FROM ExportRequests WHERE status='Approved' AND YEAR(created_at)=YEAR(GETDATE())
            GROUP BY MONTH(created_at)
            """;
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idx = rs.getInt("m") - 1;
                if (idx >= 0 && idx < 12) {
                    if ("import".equals(rs.getString("type"))) imp.set(idx, rs.getInt("total"));
                    else                                        exp.set(idx, rs.getInt("total"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new StaffMonthlyChart(imp, exp);
    }

    /**
     * Trả về chuỗi JSON 2 mảng [importData, exportData] cho bar chart.
     * Ví dụ: {"imports":[0,2,5,...], "exports":[1,3,4,...]}
     */
    public String[] getMonthlyChartJson() {
        StaffMonthlyChart monthly = getMonthlyChartData();
        List<Integer> impList = monthly.getImportCounts();
        List<Integer> expList = monthly.getExportCounts();
        StringBuilder impJson = new StringBuilder("[");
        StringBuilder expJson = new StringBuilder("[");
        for (int i = 0; i < 12; i++) {
            if (i > 0) { impJson.append(","); expJson.append(","); }
            impJson.append(impList.get(i));
            expJson.append(expList.get(i));
        }
        impJson.append("]"); expJson.append("]");
        return new String[]{ impJson.toString(), expJson.toString() };
    }

    /** Số vật tư active theo từng danh mục (cho pie chart) */
    public List<StaffCategoryChart> getMaterialByCategory() {
        List<StaffCategoryChart> list = new ArrayList<>();
        String sql = """
            SELECT c.category_name, COUNT(m.material_id) AS cnt
            FROM Categories c LEFT JOIN Materials m ON c.category_id=m.category_id AND m.status='Active'
            GROUP BY c.category_name ORDER BY cnt DESC
            """;
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new StaffCategoryChart(rs.getString("category_name"), rs.getInt("cnt")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Trả về chuỗi JSON nhãn và giá trị cho pie chart theo danh mục.
     * Index 0 = labelsJson, index 1 = valuesJson
     */
    public String[] getCategoryChartJson() {
        List<StaffCategoryChart> cats = getMaterialByCategory();
        StringBuilder catLabels = new StringBuilder("[");
        StringBuilder catValues = new StringBuilder("[");
        for (int i = 0; i < cats.size(); i++) {
            if (i > 0) { catLabels.append(","); catValues.append(","); }
            catLabels.append("\"").append(cats.get(i).getLabel().replace("\"", "\\\"")).append("\"");
            catValues.append(cats.get(i).getValue());
        }
        catLabels.append("]"); catValues.append("]");
        return new String[]{ catLabels.toString(), catValues.toString() };
    }
}
