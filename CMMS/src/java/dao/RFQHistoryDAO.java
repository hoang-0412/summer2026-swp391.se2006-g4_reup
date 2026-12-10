package dao;

import config.DBContext;

public class RFQHistoryDAO extends DBContext {

    public boolean createHistory(int rfqId, String status, String note, Integer createdBy) {
        // Table RequestForQuotationHistories is dropped, so we do nothing here.
        return true;
    }
}
