package service;

import dao.ImportReceiptDAO;
import dao.InventoryAuditReportDAO;
import java.util.List;
import model.ImportReceipts;

public class AuditReportService {

    private final ImportReceiptDAO dao;
    private final InventoryAuditReportService detailService;

    public AuditReportService() {
        dao = new ImportReceiptDAO();
        detailService = new InventoryAuditReportService();
    }

    public List<ImportReceipts> getAuditReports(String reportTab, int page, int pageSize, int userId) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 10;
        }

        String status = resolveStatus(reportTab);
        List<ImportReceipts> receipts = dao.findByReportStatus(status, userId, page, pageSize);
        for (ImportReceipts receipt : receipts) {
            receipt.setStatusLabel(detailService.getStatusLabel(receipt.getStatus()));
        }
        return receipts;
    }

    public int countAuditReports(String reportTab, int userId) {
        return dao.countByReportStatus(resolveStatus(reportTab), userId);
    }

    private String resolveStatus(String reportTab) {
        if ("reported".equals(reportTab)) {
            return InventoryAuditReportDAO.STATUS_APPROVED;
        }
        return InventoryAuditReportDAO.STATUS_PENDING;
    }
}
