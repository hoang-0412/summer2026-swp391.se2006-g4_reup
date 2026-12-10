package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SupplierMaterial {

    private Supplier supplier;
    private Material material;
    private BigDecimal supplierPrice;
    private int leadTimeDays;
    private Integer unitId;
    private String unit;
    private BigDecimal weight;
    private List<Integer> imageIds = new ArrayList<>();

    public SupplierMaterial() {
    }

    public List<Integer> getImageIds() {
        return imageIds;
    }

    public void setImageIds(List<Integer> imageIds) {
        this.imageIds = imageIds;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public BigDecimal getSupplierPrice() {
        return supplierPrice;
    }

    public void setSupplierPrice(BigDecimal supplierPrice) {
        this.supplierPrice = supplierPrice;
    }

    public int getLeadTimeDays() {
        return leadTimeDays;
    }

    public void setLeadTimeDays(int leadTimeDays) {
        this.leadTimeDays = leadTimeDays;
    }

    public Integer getUnitId() {
        return unitId;
    }

    public void setUnitId(Integer unitId) {
        this.unitId = unitId;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getConversionFormula() {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            return "";
        }
        double w = weight.doubleValue();
        String u = (unit != null && !unit.isBlank()) ? unit.trim() : "đơn vị";

        double tan = w / 1000.0;
        double ta = w / 100.0;
        double yen = w / 10.0;

        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.###");
        return "1 " + u + " (" + df.format(w) + " kg) = " + df.format(tan) + " Tấn = " + df.format(ta) + " Tạ = " + df.format(yen) + " Yến = " + df.format(w) + " Kg";
    }
}
