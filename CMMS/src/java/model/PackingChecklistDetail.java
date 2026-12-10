package model;

public class PackingChecklistDetail {
    private int detailId;
    private int packingChecklistId;
    private int exportItemId;
    private int actualPackedQuantity;
    private boolean isChecked;
    private String remarks;

    // Joined fields
    private String materialName;
    private String unit;
    private int requestedQuantity;
    private String materialCode;

    public PackingChecklistDetail() {
    }

    public PackingChecklistDetail(int detailId, int packingChecklistId, int exportItemId, int actualPackedQuantity, boolean isChecked, String remarks) {
        this.detailId = detailId;
        this.packingChecklistId = packingChecklistId;
        this.exportItemId = exportItemId;
        this.actualPackedQuantity = actualPackedQuantity;
        this.isChecked = isChecked;
        this.remarks = remarks;
    }

    public int getDetailId() {
        return detailId;
    }

    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }

    public int getPackingChecklistId() {
        return packingChecklistId;
    }

    public void setPackingChecklistId(int packingChecklistId) {
        this.packingChecklistId = packingChecklistId;
    }

    public int getExportItemId() {
        return exportItemId;
    }

    public void setExportItemId(int exportItemId) {
        this.exportItemId = exportItemId;
    }

    public int getActualPackedQuantity() {
        return actualPackedQuantity;
    }

    public void setActualPackedQuantity(int actualPackedQuantity) {
        this.actualPackedQuantity = actualPackedQuantity;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(int requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }
}
