package service;

import dao.RFQDAO;
import java.util.List;
import model.RequestForQuotation;

public class RFQListService {

    private final RFQDAO rfqDAO = new RFQDAO();

    public List<RequestForQuotation> getAllRFQs() {
        return rfqDAO.getAllRFQs();
    }
}
