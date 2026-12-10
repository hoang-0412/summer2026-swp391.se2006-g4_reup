package model;

public class StaffKPI {
    private int pendingImport;
    private int pendingExport;
    private int shortageAlerts;
    private int monthlyImportQty;
    private int monthlyExportQty;
    private int totalMaterials;
    private int totalCategories;

    public StaffKPI() {}

    public int getPendingImport()    { return pendingImport; }
    public int getPendingExport()    { return pendingExport; }
    public int getShortageAlerts()   { return shortageAlerts; }
    public int getMonthlyImportQty() { return monthlyImportQty; }
    public int getMonthlyExportQty() { return monthlyExportQty; }
    public int getTotalMaterials()   { return totalMaterials; }
    public int getTotalCategories()  { return totalCategories; }

    public void setPendingImport(int v)    { this.pendingImport = v; }
    public void setPendingExport(int v)    { this.pendingExport = v; }
    public void setShortageAlerts(int v)   { this.shortageAlerts = v; }
    public void setMonthlyImportQty(int v) { this.monthlyImportQty = v; }
    public void setMonthlyExportQty(int v) { this.monthlyExportQty = v; }
    public void setTotalMaterials(int v)   { this.totalMaterials = v; }
    public void setTotalCategories(int v)  { this.totalCategories = v; }
}
