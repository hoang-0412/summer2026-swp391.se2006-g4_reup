package service;

import dao.ImportRequestDAO;
import dao.ImportRequestItemDAO;
import model.ImportRequest;
import model.ImportRequestItem;

import java.util.List;

public class ImportRequestService {

    private final ImportRequestDAO importRequestDAO;
    private final ImportRequestItemDAO importRequestItemDAO;

    public ImportRequestService() {
        importRequestDAO = new ImportRequestDAO();
        importRequestItemDAO = new ImportRequestItemDAO();
    }

    public List<ImportRequest> getAllRequestsForManager(String keyword, String status) {
        // 1. Service nhận yêu cầu từ Controller

        // 2. Service xử lý business logic nếu có
        // 3. Service gọi DAO để lấy dữ liệu từ Database
        return importRequestDAO.getAllRequestsForManager(keyword, status);
    }

    public ImportRequest getImportRequestById(int requestId) {
        // 1. Service nhận yêu cầu từ Controller

        // 2. Service gọi DAO để lấy thông tin phiếu yêu cầu nhập
        return importRequestDAO.getRequestById(requestId);
    }

    public List<ImportRequestItem> getItemsByImportRequestId(int requestId) {
        // 1. Service nhận yêu cầu từ Controller

        // 2. Service gọi DAO để lấy danh sách vật tư
        return importRequestItemDAO.getItemsByImportRequestId(requestId);
    }

    public void rejectImportRequest(int requestId, String rejectReason) {
        // 1. Service nhận yêu cầu từ Controller

        // 2. Service kiểm tra business rule
        if (rejectReason == null || rejectReason.trim().isEmpty()) {
            throw new IllegalArgumentException("Reject reason must not be empty");
        }

        // 3. Service gọi DAO để cập nhật trạng thái trong Database
        importRequestDAO.rejectImportRequest(requestId, rejectReason.trim());
    }

    public int countImportRequestsForManager(String keyword, String status) {
        // 1. Service nhận yêu cầu từ Controller

        // 2. Service gọi DAO để đếm tổng số phiếu
        return importRequestDAO.countImportRequestsForManager(keyword, status);
    }

    public List<ImportRequest> getImportRequestsForManager(String keyword, String status, int currentPage, int pageSize) {
        // 1. Service nhận yêu cầu từ Controller

        // 2. Service kiểm tra dữ liệu nếu cần
        if (currentPage < 1) {
            currentPage = 1;
        }

        if (pageSize <= 0) {
            pageSize = 5;
        }

        // 3. Service gọi DAO để lấy dữ liệu
        return importRequestDAO.getImportRequestsForManager(keyword, status, currentPage, pageSize);
    }
}
