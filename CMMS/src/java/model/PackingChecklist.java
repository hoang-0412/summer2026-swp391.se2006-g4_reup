package model;

import java.sql.Timestamp;

public class PackingChecklist {
    private int packingChecklistId;
    private int exportId;
    private int checkedBy;
    private Timestamp checkedAt;
    private String status; // 'IN_PROGRESS', 'COMPLETED'
    private String notes;

    // Joined fields
    private String requestCode;
    private String checkedByName;
    private String destination;
    private java.sql.Date expectedExportDate;
    private int itemCount;
    private String customerName;
    private String customerAddress;
    private java.sql.Date requestDate;

    public PackingChecklist() {
    }

    public PackingChecklist(int packingChecklistId, int exportId, int checkedBy, Timestamp checkedAt, String status, String notes) {
        this.packingChecklistId = packingChecklistId;
        this.exportId = exportId;
        this.checkedBy = checkedBy;
        this.checkedAt = checkedAt;
        this.status = status;
        this.notes = notes;
    }

    public int getPackingChecklistId() {
        return packingChecklistId;
    }

    public void setPackingChecklistId(int packingChecklistId) {
        this.packingChecklistId = packingChecklistId;
    }

    public int getExportId() {
        return exportId;
    }

    public void setExportId(int exportId) {
        this.exportId = exportId;
    }

    public int getCheckedBy() {
        return checkedBy;
    }

    public void setCheckedBy(int checkedBy) {
        this.checkedBy = checkedBy;
    }

    public Timestamp getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(Timestamp checkedAt) {
        this.checkedAt = checkedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public String getCheckedByName() {
        return checkedByName;
    }

    public void setCheckedByName(String checkedByName) {
        this.checkedByName = checkedByName;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public java.sql.Date getExpectedExportDate() {
        return expectedExportDate;
    }

    public void setExpectedExportDate(java.sql.Date expectedExportDate) {
        this.expectedExportDate = expectedExportDate;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public java.sql.Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(java.sql.Date requestDate) {
        this.requestDate = requestDate;
    }
}
