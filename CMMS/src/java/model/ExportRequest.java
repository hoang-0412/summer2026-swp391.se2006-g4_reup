package model;

import java.sql.Date;
import java.sql.Timestamp;

public class ExportRequest {

    // Các cột thật trong bảng ExportRequests
    private int exportId;
    private String requestCode;
    private int customerId;
    private int requestedBy;
    private Date requestDate;
    private Date expectedExportDate;
    private String destination;
    private String purpose;
    private String note;
    private String status;
    private Integer reviewedBy;
    private Timestamp reviewedAt;
    private String reviewNote;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Các trường bổ sung từ JOIN, không phải cột của ExportRequests
    private String customerName;
    private String customerContactPerson;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;
    private String requestedByName;
    private String reviewedByName;
    private int itemCount;

    public ExportRequest() {
    }

    public ExportRequest(
            int exportId,
            String requestCode,
            int customerId,
            int requestedBy,
            Date requestDate,
            Date expectedExportDate,
            String destination,
            String purpose,
            String note,
            String status,
            Integer reviewedBy,
            Timestamp reviewedAt,
            String reviewNote,
            Timestamp createdAt,
            Timestamp updatedAt
    ) {
        this.exportId = exportId;
        this.requestCode = requestCode;
        this.customerId = customerId;
        this.requestedBy = requestedBy;
        this.requestDate = requestDate;
        this.expectedExportDate = expectedExportDate;
        this.destination = destination;
        this.purpose = purpose;
        this.note = note;
        this.status = status;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = reviewedAt;
        this.reviewNote = reviewNote;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getExportId() {
        return exportId;
    }

    public void setExportId(int exportId) {
        this.exportId = exportId;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(int requestedBy) {
        this.requestedBy = requestedBy;
    }

    public Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public Date getExpectedExportDate() {
        return expectedExportDate;
    }

    public void setExpectedExportDate(Date expectedExportDate) {
        this.expectedExportDate = expectedExportDate;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Integer reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Timestamp getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Timestamp reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public void setReviewNote(String reviewNote) {
        this.reviewNote = reviewNote;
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerContactPerson() {
        return customerContactPerson;
    }

    public void setCustomerContactPerson(String customerContactPerson) {
        this.customerContactPerson = customerContactPerson;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getRequestedByName() {
        return requestedByName;
    }

    public void setRequestedByName(String requestedByName) {
        this.requestedByName = requestedByName;
    }

    public String getReviewedByName() {
        return reviewedByName;
    }

    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }
}