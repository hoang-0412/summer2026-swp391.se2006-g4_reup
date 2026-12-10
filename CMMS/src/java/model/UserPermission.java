package model;

import java.time.LocalDateTime;

public class UserPermission {

    private int id;
    private int userId;
    private int permissionId;
    private boolean granted;
    private LocalDateTime updatedAt;

    // Quan hệ (dùng khi JOIN để tránh query thêm)
    private Permission permission;

    public UserPermission() {
    }

    public UserPermission(int id, int userId, int permissionId, boolean granted, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.permissionId = permissionId;
        this.granted = granted;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }

    @Override
    public String toString() {
        return "UserPermission{id=" + id + ", userId=" + userId + ", permissionId=" + permissionId + ", granted=" + granted + "}";
    }
}
