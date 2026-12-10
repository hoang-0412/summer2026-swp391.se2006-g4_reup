package service;

import dao.StaffDashboardDAO;
import java.util.HashMap;
import java.util.Map;
import model.StaffKPI;

public class StaffDashboardService {

    private final StaffDashboardDAO staffDashboardDAO;

    public StaffDashboardService() {
        this.staffDashboardDAO = new StaffDashboardDAO();
    }

    public Map<String, Object> getViewData() {
        Map<String, Object> data = new HashMap<>();

        // KPI cards
        StaffKPI kpi = staffDashboardDAO.getKPIs();
        data.put("pendingImport",    kpi.getPendingImport());
        data.put("pendingExport",    kpi.getPendingExport());
        data.put("shortageAlerts",   kpi.getShortageAlerts());
        data.put("monthlyImportQty", kpi.getMonthlyImportQty());
        data.put("monthlyExportQty", kpi.getMonthlyExportQty());
        data.put("totalMaterials",   kpi.getTotalMaterials());
        data.put("totalCategories",  kpi.getTotalCategories());
        data.put("packingQueue",     0);

        // Bar chart JSON
        String[] monthlyJson = staffDashboardDAO.getMonthlyChartJson();
        data.put("importDataJson", monthlyJson[0]);
        data.put("exportDataJson", monthlyJson[1]);

        // Pie chart JSON
        String[] categoryJson = staffDashboardDAO.getCategoryChartJson();
        data.put("categoryLabelsJson", categoryJson[0]);
        data.put("categoryValuesJson", categoryJson[1]);

        return data;
    }
}
