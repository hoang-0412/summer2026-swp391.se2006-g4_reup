package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ImportReceipts {

    private int receipt_id;
    private int po_id;
    private int received_by;
    private Timestamp receipt_date;
    private String image_url;
    private String note;
    private String status;
    private String reject_reason;
    private int approved_by;
    private Timestamp approved_at;
    private String po_code;
    private String account_owner_name;
    private String supplier_name;
    private String currency_unit;
    private int totalItems;
    private String statusLabel;
    private String poStatus;

    private List<ImportReceiptItems> items = new ArrayList<>();

    public ImportReceipts() {
    }

    public int getReceipt_id() {
        return receipt_id;
    }

    public int getPo_id() {
        return po_id;
    }

    public int getReceived_by() {
        return received_by;
    }

    public Timestamp getReceipt_date() {
        return receipt_date;
    }

    public String getImage_url() {
        return image_url;
    }

    public String getNote() {
        return note;
    }

    public String getStatus() {
        return status;
    }

    public String getReject_reason() {
        return reject_reason;
    }

    public int getApproved_by() {
        return approved_by;
    }

    public Timestamp getApproved_at() {
        return approved_at;
    }

    public String getPo_code() {
        return po_code;
    }

    public String getAccount_owner_name() {
        return account_owner_name;
    }

    public String getSupplier_name() {
        return supplier_name;
    }

    public String getCurrency_unit() {
        return currency_unit;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public List<ImportReceiptItems> getItems() {
        return items;
    }

    public void setReceipt_id(int receipt_id) {
        this.receipt_id = receipt_id;
    }

    public void setPo_id(int po_id) {
        this.po_id = po_id;
    }

    public void setReceived_by(int received_by) {
        this.received_by = received_by;
    }

    public void setReceipt_date(Timestamp receipt_date) {
        this.receipt_date = receipt_date;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setReject_reason(String reject_reason) {
        this.reject_reason = reject_reason;
    }

    public void setApproved_by(int approved_by) {
        this.approved_by = approved_by;
    }

    public void setApproved_at(Timestamp approved_at) {
        this.approved_at = approved_at;
    }

    public void setPo_code(String po_code) {
        this.po_code = po_code;
    }

    public void setAccount_owner_name(String account_owner_name) {
        this.account_owner_name = account_owner_name;
    }

    public void setSupplier_name(String supplier_name) {
        this.supplier_name = supplier_name;
    }

    public void setCurrency_unit(String currency_unit) {
        this.currency_unit = currency_unit;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public void setItems(List<ImportReceiptItems> items) {
        this.items = items;
    }

    public String getPoStatus() {
        return poStatus;
    }

    public void setPoStatus(String poStatus) {
        this.poStatus = poStatus;
    }
}
