package model;

public class ExportRequestItem {
    private int exportItemId;
    private int exportId;
    private int materialId;
    private int quantity;
    private String materialCode; // Từ HEAD
    private String materialName;
    private String unit;
    private int currentQuantity; // Từ HEAD

    public ExportRequestItem() {}

    // Constructor từ phiên bản dưới
    public ExportRequestItem(int exportItemId, int exportId, int materialId, int quantity) {
        this.exportItemId = exportItemId;
        this.exportId = exportId;
        this.materialId = materialId;
        this.quantity = quantity;
    }

    public ExportRequestItem(String materialName, int quantity, String unit) {
        this.materialName = materialName;
        this.quantity = quantity;
        this.unit = unit;
    }

    // Getters và Setters
    public int getExportItemId() { return exportItemId; }
    public void setExportItemId(int exportItemId) { this.exportItemId = exportItemId; }

    public int getExportId() { return exportId; }
    public void setExportId(int exportId) { this.exportId = exportId; }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getMaterialCode() { return materialCode; }
    public void setMaterialCode(String materialCode) { this.materialCode = materialCode; }

    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public int getCurrentQuantity() { return currentQuantity; }
    public void setCurrentQuantity(int currentQuantity) { this.currentQuantity = currentQuantity; }
}