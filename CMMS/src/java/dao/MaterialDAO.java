package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MaterialDAO {

    private int getCount(String sql) {
        try (Connection conn = new DBContext().getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getCountSuppliers() {
        return getCount("SELECT COUNT(*) FROM Suppliers");
    }

    public int getCountCustomers() {
        return getCount("SELECT COUNT(*) FROM Customers");
    }

    public int getCountMaterials() {
        return getCount("SELECT COUNT(*) FROM Materials");
    }

    public int getCountCategories() {
        return getCount("SELECT COUNT(*) FROM Categories");
    }

    public int getLowStockCount() {
        return getCount("SELECT COUNT(*) FROM Materials m LEFT JOIN Inventory i ON m.material_id = i.material_id WHERE ISNULL(i.quantity, 0) < 10");
    }

    public int getPendingImportCount() {
        return getCount("SELECT COUNT(*) FROM ImportRequests WHERE status = 'Pending'");
    }

    public int getPendingExportCount() {
        return getCount("SELECT COUNT(*) FROM ExportRequests WHERE status = 'Pending'");
    }

    public int getPackingQueueCount() {
        return getCount("SELECT COUNT(*) FROM ExportRequests WHERE status = 'Confirmed'");
    }
}
