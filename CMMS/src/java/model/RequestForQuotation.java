package model;

import java.sql.Date;
import java.sql.Timestamp;

public class RequestForQuotation {

    private int rfqId;
    private String rfqCode;
    private ImportRequest importRequest;
    private Supplier supplier;
    private User createdBy;
    private Date quotationDeadline;
    private String pricingType;
    private String supplierMessage;
    private String status;
    private Timestamp sentAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private int itemCount;

    public RequestForQuotation() {
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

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

    public ImportRequest getImportRequest() {
        return importRequest;
    }

    public void setImportRequest(ImportRequest importRequest) {
        this.importRequest = importRequest;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public Date getQuotationDeadline() {
        return quotationDeadline;
    }

    public void setQuotationDeadline(Date quotationDeadline) {
        this.quotationDeadline = quotationDeadline;
    }

    public String getPricingType() {
        return pricingType;
    }

    public void setPricingType(String pricingType) {
        this.pricingType = pricingType;
    }

    public String getSupplierMessage() {
        return supplierMessage;
    }

    public void setSupplierMessage(String supplierMessage) {
        this.supplierMessage = supplierMessage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getSentAt() {
        return sentAt;
    }

    public void setSentAt(Timestamp sentAt) {
        this.sentAt = sentAt;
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
}
