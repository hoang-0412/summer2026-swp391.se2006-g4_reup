package model;

public class ImportRequestItem {
    private int id;
    private int importRequestId;
    private int materialId;
    private int quantity;
    private String materialName;
    private String unit;

    public ImportRequestItem() {}

    public ImportRequestItem(String materialName, int quantity, String unit) {
        this.materialName = materialName;
        this.quantity = quantity;
        this.unit = unit;
    }
    public ImportRequestItem(int id, int importRequestId, int materialId, int quantity) {
        this.id = id;
        this.importRequestId = importRequestId;
        this.materialId = materialId;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getImportRequestId() {
        return importRequestId;
    }

    public void setImportRequestId(int importRequestId) {
        this.importRequestId = importRequestId;
    }

    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
    
}