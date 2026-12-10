package model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model lưu lịch sử xuất kho của một vật tư cụ thể.
 * Lấy từ ExportRequests JOIN ExportRequestItems.
 */
public class ExportHistory {

    private int exportId;
    private String exportCode;
    private String customerName;
    private Date requestDate;
    private int quantity;
    private String requestedByName;
    private String status;
    private Timestamp createdAt;

    public int getExportId() { return exportId; }
    public void setExportId(int exportId) { this.exportId = exportId; }

    public String getExportCode() { return exportCode; }
    public void setExportCode(String exportCode) { this.exportCode = exportCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Date getRequestDate() { return requestDate; }
    public void setRequestDate(Date requestDate) { this.requestDate = requestDate; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getRequestedByName() { return requestedByName; }
    public void setRequestedByName(String requestedByName) { this.requestedByName = requestedByName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
