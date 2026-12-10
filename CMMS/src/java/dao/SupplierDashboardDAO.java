package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class SupplierDashboardDAO extends DBContext {

    public Map<String, Object> getSupplierDashboardData(String email) {
        Map<String, Object> data = new HashMap<>();
        
        // Default values
        data.put("newImportRequestsCount", 0);
        data.put("pendingConfirmationCount", 0);
        data.put("confirmedOrdersCount", 0);
        data.put("totalQuantity", 0);
        data.put("totalValue", 0.0);
        data.put("proposalCount", 0);
        
        List<Map<String, Object>> latestRFQs = new ArrayList<>();
        List<Map<String, Object>> latestPurchaseOrders = new ArrayList<>();
        data.put("latestRFQs", latestRFQs);
        data.put("latestPurchaseOrders", latestPurchaseOrders);
        data.put("latestImportRequests", new ArrayList<>());
        data.put("latestConfirmedOrders", new ArrayList<>());
        
        List<String> chartMonths = new ArrayList<>();
        List<Integer> chartQuantities = new ArrayList<>();
        List<Double> chartValues = new ArrayList<>();
        data.put("chartMonths", chartMonths);
        data.put("chartQuantities", chartQuantities);
        data.put("chartValues", chartValues);
        
        List<String> pieLabels = new ArrayList<>();
        List<Integer> pieData = new ArrayList<>();
        List<String> pieUnits = new ArrayList<>();
        data.put("pieLabels", pieLabels);
        data.put("pieData", pieData);
        data.put("pieUnits", pieUnits);

        String supplierQuery = "SELECT supplier_id FROM Suppliers WHERE email = ?";
        int supplierId = -1;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(supplierQuery)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    supplierId = rs.getInt("supplier_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (supplierId == -1) {
            return data;
        }

        // 1. Get Metrics
        // 1a. newImportRequestsCount (status = 'PENDING' and created in last 7 days)
        String newCountQuery = "SELECT COUNT(*) FROM PurchaseOrders WHERE supplier_id = ? AND status = 'PENDING' AND order_date >= DATEADD(day, -7, GETDATE())";
        // 1b. pendingConfirmationCount (all PENDING)
        String pendingCountQuery = "SELECT COUNT(*) FROM PurchaseOrders WHERE supplier_id = ? AND status = 'PENDING'";
        // 1c. confirmedOrdersCount (APPROVED or COMPLETED in current month)
        String confirmedCountQuery = "SELECT COUNT(*) FROM PurchaseOrders WHERE supplier_id = ? AND status IN ('APPROVED', 'COMPLETED') AND MONTH(order_date) = MONTH(GETDATE()) AND YEAR(order_date) = YEAR(GETDATE())";
        // 1d-1. totalQtyWeek (delivered in last 7 days)
        String totalQtyWeekQuery = "SELECT ISNULL(SUM(poi.quantity), 0) FROM PurchaseOrders po INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id WHERE po.supplier_id = ? AND po.status = 'COMPLETED' AND po.order_date >= DATEADD(day, -7, GETDATE())";
        // 1d-2. totalQtyMonth (delivered in current month)
        String totalQtyMonthQuery = "SELECT ISNULL(SUM(poi.quantity), 0) FROM PurchaseOrders po INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id WHERE po.supplier_id = ? AND po.status = 'COMPLETED' AND MONTH(po.order_date) = MONTH(GETDATE()) AND YEAR(po.order_date) = YEAR(GETDATE())";
        // 1d-3. totalQtyYear (delivered in current year)
        String totalQtyYearQuery = "SELECT ISNULL(SUM(poi.quantity), 0) FROM PurchaseOrders po INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id WHERE po.supplier_id = ? AND po.status = 'COMPLETED' AND YEAR(po.order_date) = YEAR(GETDATE())";
        // 1e-1. totalValWeek (delivered in last 7 days)
        String totalValWeekQuery = "SELECT ISNULL(SUM(po.total_amount), 0) FROM PurchaseOrders po WHERE po.supplier_id = ? AND po.status = 'COMPLETED' AND po.order_date >= DATEADD(day, -7, GETDATE())";
        // 1e-2. totalValMonth (delivered in current month)
        String totalValMonthQuery = "SELECT ISNULL(SUM(po.total_amount), 0) FROM PurchaseOrders po WHERE po.supplier_id = ? AND po.status = 'COMPLETED' AND MONTH(po.order_date) = MONTH(GETDATE()) AND YEAR(po.order_date) = YEAR(GETDATE())";
        // 1e-3. totalValYear (delivered in current year)
        String totalValYearQuery = "SELECT ISNULL(SUM(po.total_amount), 0) FROM PurchaseOrders po WHERE po.supplier_id = ? AND po.status = 'COMPLETED' AND YEAR(po.order_date) = YEAR(GETDATE())";

        try (Connection conn = getConnection()) {
            // newImportRequestsCount
            try (PreparedStatement ps = conn.prepareStatement(newCountQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("newImportRequestsCount", rs.getInt(1));
                }
            }
            // pendingConfirmationCount
            try (PreparedStatement ps = conn.prepareStatement(pendingCountQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("pendingConfirmationCount", rs.getInt(1));
                }
            }
            // confirmedOrdersCount
            try (PreparedStatement ps = conn.prepareStatement(confirmedCountQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("confirmedOrdersCount", rs.getInt(1));
                }
            }
            // totalQtyWeek
            try (PreparedStatement ps = conn.prepareStatement(totalQtyWeekQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("totalQtyWeek", rs.getInt(1));
                }
            }
            // totalQtyMonth
            try (PreparedStatement ps = conn.prepareStatement(totalQtyMonthQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        data.put("totalQtyMonth", rs.getInt(1));
                        data.put("totalQuantity", rs.getInt(1));
                    }
                }
            }
            // totalQtyYear
            try (PreparedStatement ps = conn.prepareStatement(totalQtyYearQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("totalQtyYear", rs.getInt(1));
                }
            }
            // totalValWeek
            try (PreparedStatement ps = conn.prepareStatement(totalValWeekQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("totalValWeek", rs.getDouble(1));
                }
            }
            // totalValMonth
            try (PreparedStatement ps = conn.prepareStatement(totalValMonthQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        data.put("totalValMonth", rs.getDouble(1));
                        data.put("totalValue", rs.getDouble(1));
                    }
                }
            }
            // totalValYear
            try (PreparedStatement ps = conn.prepareStatement(totalValYearQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) data.put("totalValYear", rs.getDouble(1));
                }
            }
            // proposalCount
            data.put("proposalCount", 2);

            // 2. Latest RFQs
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            String latestRFQsQuery = "SELECT TOP 5 r.rfq_id, r.rfq_code, r.quotation_deadline, r.status, u.full_name AS manager_name, "
                    + "       DATEDIFF(day, GETDATE(), r.quotation_deadline) AS days_left, "
                    + "       (SELECT COUNT(*) FROM RequestForQuotationItems ri WHERE ri.rfq_id = r.rfq_id) AS total_items "
                    + "FROM RequestForQuotations r "
                    + "LEFT JOIN Users u ON r.created_by = u.user_id "
                    + "WHERE r.supplier_id = ? AND r.status = 'PENDING' AND r.quotation_deadline >= CAST(GETDATE() AS date) "
                    + "ORDER BY r.quotation_deadline ASC, r.rfq_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(latestRFQsQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> rfqMap = new HashMap<>();
                        rfqMap.put("rfqId", rs.getInt("rfq_id"));
                        rfqMap.put("rfqCode", rs.getString("rfq_code"));
                        rfqMap.put("managerName", rs.getString("manager_name") != null ? rs.getString("manager_name") : "Manager");
                        rfqMap.put("totalItems", rs.getInt("total_items"));
                        rfqMap.put("deadline", rs.getDate("quotation_deadline") != null ? sdf.format(rs.getDate("quotation_deadline")) : "—");
                        rfqMap.put("status", rs.getString("status"));
                        rfqMap.put("daysLeft", rs.getObject("days_left") != null ? rs.getInt("days_left") : -999);
                        latestRFQs.add(rfqMap);
                    }
                }
            }

            // 3. Latest Purchase Orders
            String latestPOQuery = "SELECT TOP 5 po_id, total_amount, status, expected_date, "
                    + "       DATEDIFF(day, GETDATE(), expected_date) AS days_left "
                    + "FROM PurchaseOrders "
                    + "WHERE supplier_id = ? AND status = 'PENDING' AND (expected_date >= CAST(GETDATE() AS date) OR expected_date IS NULL) "
                    + "ORDER BY CASE WHEN expected_date IS NULL THEN 1 ELSE 0 END, expected_date ASC, po_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(latestPOQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> poMap = new HashMap<>();
                        poMap.put("poId", "PO-" + String.format("%06d", rs.getInt("po_id")));
                        poMap.put("totalAmount", rs.getDouble("total_amount"));
                        poMap.put("status", rs.getString("status"));
                        poMap.put("expectedDate", rs.getDate("expected_date") != null ? sdf.format(rs.getDate("expected_date")) : "—");
                        poMap.put("daysLeft", rs.getObject("days_left") != null ? rs.getInt("days_left") : -999);
                        latestPurchaseOrders.add(poMap);
                    }
                }
            }

            // 4. supply performance for the last 6 months
            java.util.Calendar cal = java.util.Calendar.getInstance();
            int currentYear = cal.get(java.util.Calendar.YEAR);
            int currentMonth = cal.get(java.util.Calendar.MONTH) + 1; // 1-indexed

            for (int i = 5; i >= 0; i--) {
                int targetMonth = currentMonth - i;
                int targetYear = currentYear;
                if (targetMonth <= 0) {
                    targetMonth += 12;
                    targetYear -= 1;
                }
                chartMonths.add("Tháng " + targetMonth);
                
                String monthlyQuery = "SELECT SUM(poi.quantity) as total_qty, SUM(po.total_amount) as total_val "
                        + "FROM PurchaseOrders po "
                        + "INNER JOIN PurchaseOrderItems poi ON po.po_id = poi.po_id "
                        + "WHERE po.supplier_id = ? AND po.status = 'COMPLETED' "
                        + "AND MONTH(po.order_date) = ? AND YEAR(po.order_date) = ?";
                try (PreparedStatement ps = conn.prepareStatement(monthlyQuery)) {
                    ps.setInt(1, supplierId);
                    ps.setInt(2, targetMonth);
                    ps.setInt(3, targetYear);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int qty = rs.getInt("total_qty");
                            double val = rs.getDouble("total_val");
                            chartQuantities.add(qty);
                            chartValues.add(val);
                        } else {
                            chartQuantities.add(0);
                            chartValues.add(0.0);
                        }
                    }
                }
            }

            // 5. Pie chart (Tỉ trọng vật tư tính theo "Cung cấp khả dụng" - SupplierMaterials.quantity)
            String availableMaterialQuery = "SELECT m.material_name, COALESCE(sm.unit, N'đơn vị') AS unit, ISNULL(sm.quantity, 0) AS total_qty "
                    + "FROM SupplierMaterials sm "
                    + "INNER JOIN Materials m ON sm.material_id = m.material_id "
                    + "WHERE sm.supplier_id = ?";
            boolean hasPositiveQty = false;
            try (PreparedStatement ps = conn.prepareStatement(availableMaterialQuery)) {
                ps.setInt(1, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int qty = rs.getInt("total_qty");
                        if (qty > 0) {
                            hasPositiveQty = true;
                        }
                        pieLabels.add(rs.getString("material_name"));
                        pieUnits.add(rs.getString("unit") != null ? rs.getString("unit") : "đơn vị");
                        pieData.add(qty);
                    }
                }
            }

            // Nếu tất cả quantity trong CSDL đang bằng 0, gán bằng 1 cho mỗi vật tư để hiển thị biểu đồ tròn
            if (!hasPositiveQty && !pieData.isEmpty()) {
                for (int i = 0; i < pieData.size(); i++) {
                    pieData.set(i, 1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }
}
