package model;

import java.sql.Timestamp;
import java.util.Date;

public class ImportRequest {

    private int id;
    private String requestCode;
    private Date expectedDate;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String status;
    private int createdBy;
    private String reason;
    private String notes;
    private String createdByName;

    public ImportRequest() {       
    }

    public ImportRequest(int id, String requestCode, Date expectedDate, Timestamp createdAt,
            Timestamp updatedAt, String status, int createdBy, String reason) {
        this.id = id;
        this.requestCode = requestCode;
        this.expectedDate = expectedDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.createdBy = createdBy;
        this.reason = reason;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public Date getExpectedDate() {
        return expectedDate;
    }

    public void setExpectedDate(Date expectedDate) {
        this.expectedDate = expectedDate;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public ImportRequest(int id, String requestCode, Date expectedDate, Timestamp createdAt, Timestamp updatedAt, String status, int createdBy, String reason, String notes, String createdByName) {
        this.id = id;
        this.requestCode = requestCode;
        this.expectedDate = expectedDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.createdBy = createdBy;
        this.reason = reason;
        this.notes = notes;
        this.createdByName = createdByName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

}
