package model;

import java.util.List;

public class StaffMonthlyChart {
    private final List<Integer> importCounts;
    private final List<Integer> exportCounts;

    public StaffMonthlyChart(List<Integer> importCounts, List<Integer> exportCounts) {
        this.importCounts = importCounts;
        this.exportCounts = exportCounts;
    }

    public List<Integer> getImportCounts() { return importCounts; }
    public List<Integer> getExportCounts() { return exportCounts; }
}
