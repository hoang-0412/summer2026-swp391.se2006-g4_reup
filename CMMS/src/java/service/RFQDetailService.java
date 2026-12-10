package service;

import dao.RFQDAO;
import dao.RFQItemDAO;
import java.util.List;
import model.RequestForQuotation;
import model.RequestForQuotationItem;

public class RFQDetailService {

    private final RFQDAO rfqDAO = new RFQDAO();
    private final RFQItemDAO rfqItemDAO = new RFQItemDAO();

    public RequestForQuotation getRFQById(int rfqId) {
        return rfqDAO.getRFQById(rfqId);
    }

    public List<RequestForQuotationItem> getItemsByRFQId(int rfqId) {
        return rfqItemDAO.getItemsByRFQId(rfqId);
    }
}
