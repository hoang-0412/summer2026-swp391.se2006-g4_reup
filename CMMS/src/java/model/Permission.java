package model;

import java.time.LocalDateTime;

public class Permission {

    private int id;
    private String code;   // vd: "invoice.create"
    private String label;  // vd: "Nhập hoá đơn"
    private String module; // vd: "Kế toán"
    private LocalDateTime createdAt;

    public Permission() {
    }

    public Permission(int id, String code, String label, String module, LocalDateTime createdAt) {
        this.id = id;
        this.code = code;
        this.label = label;
        this.module = module;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Permission{id=" + id + ", code='" + code + "', label='" + label + "', module='" + module + "'}";
    }
}
