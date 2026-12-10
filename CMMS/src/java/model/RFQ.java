package model;

import java.sql.Timestamp;
import java.sql.Date;

/**
 * Model đại diện cho một Yêu Cầu Báo Giá (RFQ - Request For Quotation) do
 * Manager gửi tới Nhà Cung Cấp.
 */
public class RFQ {

    private int rfqId;
    private String rfqCode;
    private String title;
    private String description;
    private Date deadlineDate;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp sentAt;
    private String status;          // PENDING, QUOTED, CLOSED, CANCELLED
    private int createdBy;
    private String managerName;     // Tên manager tạo RFQ
    private int supplierId;
    private String supplierName;
    private int totalItems;

    public RFQ() {
    }

    public RFQ(int rfqId, String rfqCode, String title, String description,
            Date deadlineDate, Timestamp createdAt, Timestamp updatedAt, Timestamp sentAt,
            String status, int createdBy, String managerName,
            int supplierId, String supplierName, int totalItems) {
        this.rfqId = rfqId;
        this.rfqCode = rfqCode;
        this.title = title;
        this.description = description;
        this.deadlineDate = deadlineDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.sentAt = sentAt;
        this.status = status;
        this.createdBy = createdBy;
        this.managerName = managerName;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.totalItems = totalItems;
    }

    // --- Getters & Setters ---
    public int getRfqId() {
        return rfqId;
    }

    public void setRfqId(int rfqId) {
        this.rfqId = rfqId;
    }

    public String getRfqCode() {
        return rfqCode;
    }

    public void setRfqCode(String rfqCode) {
        this.rfqCode = rfqCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDeadlineDate() {
        return deadlineDate;
    }

    public void setDeadlineDate(Date deadlineDate) {
        this.deadlineDate = deadlineDate;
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

    public Timestamp getSentAt() {
        return sentAt;
    }

    public void setSentAt(Timestamp sentAt) {
        this.sentAt = sentAt;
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

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    private String rejectReason;
    private String pricingType;

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public String getPricingType() {
        return pricingType;
    }

    public void setPricingType(String pricingType) {
        this.pricingType = pricingType;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }
}
