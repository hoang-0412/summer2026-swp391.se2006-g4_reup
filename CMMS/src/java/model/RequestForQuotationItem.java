package model;

public class RequestForQuotationItem {

    private int rfqItemId;
    private RequestForQuotation requestForQuotation;
    private ImportRequestItem importRequestItem;
    private String note;

    public RequestForQuotationItem() {
    }

    public int getRfqItemId() {
        return rfqItemId;
    }

    public void setRfqItemId(int rfqItemId) {
        this.rfqItemId = rfqItemId;
    }

    public RequestForQuotation getRequestForQuotation() {
        return requestForQuotation;
    }

    public void setRequestForQuotation(RequestForQuotation requestForQuotation) {
        this.requestForQuotation = requestForQuotation;
    }

    public ImportRequestItem getImportRequestItem() {
        return importRequestItem;
    }

    public void setImportRequestItem(ImportRequestItem importRequestItem) {
        this.importRequestItem = importRequestItem;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
