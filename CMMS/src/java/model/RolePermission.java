package model;

import java.time.LocalDateTime;

public class RolePermission {

    private int id;
    private int roleId;
    private int permissionId;
    private boolean granted;
    private LocalDateTime createdAt;

    // Quan hệ (dùng khi JOIN để tránh query thêm)
    private Permission permission;

    public RolePermission() {
    }

    public RolePermission(int id, int roleId, int permissionId, boolean granted, LocalDateTime createdAt) {
        this.id = id;
        this.roleId = roleId;
        this.permissionId = permissionId;
        this.granted = granted;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRoleId() {
        return roleId;
    }

    public void setRoleId(int roleId) {
        this.roleId = roleId;
    }

    public int getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(int permissionId) {
        this.permissionId = permissionId;
    }

    public boolean isGranted() {
        return granted;
    }

    public void setGranted(boolean granted) {
        this.granted = granted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }

    @Override
    public String toString() {
        return "RolePermission{id=" + id + ", roleId=" + roleId + ", permissionId=" + permissionId + ", granted=" + granted + "}";
    }
}
