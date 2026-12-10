package model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class SupplierQuotation {

    private int quotationId;
    private int rfqId;
    private int supplierId;
    private String quotationCode;
    private Timestamp quotationDate;
    private Date validUntil;
    private String paymentTerms;
    private String deliveryTerms;
    private String note;
    private BigDecimal totalAmount;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public SupplierQuotation() {
    }

    public SupplierQuotation(int quotationId, int rfqId, int supplierId, String quotationCode, Timestamp quotationDate, Date validUntil, String paymentTerms, String deliveryTerms, String note, BigDecimal totalAmount, String status, Timestamp createdAt, Timestamp updatedAt) {
        this.quotationId = quotationId;
        this.rfqId = rfqId;
        this.supplierId = supplierId;
        this.quotationCode = quotationCode;
        this.quotationDate = quotationDate;
        this.validUntil = validUntil;
        this.paymentTerms = paymentTerms;
        this.deliveryTerms = deliveryTerms;
        this.note = note;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getQuotationId() {
        return quotationId;
    }

    public int getRfqId() {
        return rfqId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getQuotationCode() {
        return quotationCode;
    }

    public Timestamp getQuotationDate() {
        return quotationDate;
    }

    public Date getValidUntil() {
        return validUntil;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public String getDeliveryTerms() {
        return deliveryTerms;
    }

    public String getNote() {
        return note;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setQuotationId(int quotationId) {
        this.quotationId = quotationId;
    }

    public void setRfqId(int rfqId) {
        this.rfqId = rfqId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public void setQuotationCode(String quotationCode) {
        this.quotationCode = quotationCode;
    }

    public void setQuotationDate(Timestamp quotationDate) {
        this.quotationDate = quotationDate;
    }

    public void setValidUntil(Date validUntil) {
        this.validUntil = validUntil;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    private String rejectReason;

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

}
