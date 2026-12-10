package model;

import java.math.BigDecimal;

public class Material {
    private int id;
    private String name;
    private String unit;
    private String materialCode;
    private String description;
    private String categoryName;
    
    // Thuộc tính kế thừa từ TypeMaterial
    private Integer typeId;
    private String typeName;
    private String typeDisplayName;
    private BigDecimal taxVAT;

    public Material() {}

    public Material(int id, String name) { 
        this.id = id; 
        this.name = name; 
    }

    public Material(int id, String name, String unit) { 
        this.id = id; 
        this.name = name; 
        this.unit = unit;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getTypeId() {
        return typeId;
    }

    public void setTypeId(Integer typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeDisplayName() {
        return typeDisplayName;
    }

    public void setTypeDisplayName(String typeDisplayName) {
        this.typeDisplayName = typeDisplayName;
    }

    public BigDecimal getTaxVAT() {
        return taxVAT;
    }

    public void setTaxVAT(BigDecimal taxVAT) {
        this.taxVAT = taxVAT;
    }
}
