package service;

import dao.ExportRequestDAO;
import model.ExportRequest;
import model.ExportRequestItem;

import java.util.List;
import java.util.Set;

public class ExportRequestService {

    private static final String DEFAULT_STATUS = "PENDING";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING",
            "APPROVED",
            "REJECTED",
            "ALL"
    );

    private final ExportRequestDAO exportRequestDAO;

    public ExportRequestService() {
        this.exportRequestDAO = new ExportRequestDAO();
    }

    /**
     * Lấy danh sách yêu cầu xuất kho.
     *
     * Mặc định: - keyword = "" - status = PENDING - page = 1 - pageSize = 10
     */
    public List<ExportRequest> getExportRequestList(
            String keyword,
            String status,
            int page,
            int pageSize
    ) {
        String normalizedKeyword = normalizeKeyword(keyword);
        String normalizedStatus = normalizeStatus(status);
        int normalizedPage = normalizePage(page);
        int normalizedPageSize = normalizePageSize(pageSize);

        return exportRequestDAO.getExportRequestList(
                normalizedKeyword,
                normalizedStatus,
                normalizedPage,
                normalizedPageSize
        );
    }

    /**
     * Đếm tổng số request theo keyword và status.
     */
    public int countExportRequests(
            String keyword,
            String status
    ) {
        String normalizedKeyword = normalizeKeyword(keyword);
        String normalizedStatus = normalizeStatus(status);

        return exportRequestDAO.countExportRequests(
                normalizedKeyword,
                normalizedStatus
        );
    }

    /**
     * Tính tổng số trang.
     */
    public int getTotalPages(
            String keyword,
            String status,
            int pageSize
    ) {
        int normalizedPageSize = normalizePageSize(pageSize);

        int totalRecords = countExportRequests(
                keyword,
                status
        );

        if (totalRecords == 0) {
            return 0;
        }

        return (int) Math.ceil(
                (double) totalRecords / normalizedPageSize
        );
    }

    /**
     * Lấy một export request theo export_id.
     */
    public ExportRequest getExportRequestById(int exportId) {
        if (exportId <= 0) {
            return null;
        }

        return exportRequestDAO.getExportRequestById(exportId);
    }

    /**
     * Lấy danh sách vật tư của phiếu xuất kho theo export_id.
     */
    public List<ExportRequestItem> getExportRequestItemsByExportId(int exportId) {
        if (exportId <= 0) {
            return List.of();
        }
        return exportRequestDAO.getExportRequestItemsByExportId(exportId);
    }

    /**
     * Cập nhật trạng thái phiếu xuất kho.
     */
    public boolean updateRequestStatus(int exportId, String status) {
        return updateRequestStatus(exportId, status, null, null);
    }

    /**
     * Cập nhật trạng thái phiếu xuất kho kèm người duyệt và lý do.
     */
    public boolean updateRequestStatus(int exportId, String status, Integer reviewedBy, String reviewNote) {
        if (exportId <= 0 || status == null || status.trim().isEmpty()) {
            return false;
        }
        return exportRequestDAO.updateRequestStatus(exportId, status.trim().toUpperCase(), reviewedBy, reviewNote);
    }

    /**
     * Lấy một export request theo request_code.
     */
    public ExportRequest getExportRequestByCode(
            String requestCode
    ) {
        String normalizedRequestCode
                = normalizeRequestCode(requestCode);

        if (normalizedRequestCode.isEmpty()) {
            return null;
        }

        return exportRequestDAO.getExportRequestByCode(
                normalizedRequestCode
        );
    }

    /**
     * Chuẩn hóa keyword tìm kiếm.
     */
    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return "";
        }

        return keyword.trim();
    }

    /**
     * Chuẩn hóa request code.
     */
    private String normalizeRequestCode(String requestCode) {
        if (requestCode == null) {
            return "";
        }

        return requestCode.trim();
    }

    /**
     * Khi không truyền status hoặc status không hợp lệ, mặc định dùng PENDING.
     */
    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return DEFAULT_STATUS;
        }

        String normalizedStatus
                = status.trim().toUpperCase();

        if (!VALID_STATUSES.contains(normalizedStatus)) {
            return DEFAULT_STATUS;
        }

        return normalizedStatus;
    }

    /**
     * Page nhỏ hơn 1 được đưa về trang 1.
     */
    private int normalizePage(int page) {
        if (page < 1) {
            return DEFAULT_PAGE;
        }

        return page;
    }

    /**
     * Page size không hợp lệ được đưa về 10. Đồng thời giới hạn tối đa 100 bản
     * ghi/trang.
     */
    private int normalizePageSize(int pageSize) {
        if (pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }

        if (pageSize > MAX_PAGE_SIZE) {
            return MAX_PAGE_SIZE;
        }

        return pageSize;
    }

    public static void main(String[] args) {
        ExportRequestService service
                = new ExportRequestService();

        List<ExportRequest> list
                = service.getExportRequestList(
                        "",
                        null,
                        1,
                        10
                );

        System.out.println(
                "Total records: "
                + service.countExportRequests("", null)
        );

        System.out.println(
                "Total pages: "
                + service.getTotalPages("", null, 10)
        );

        for (ExportRequest request : list) {
            System.out.println(
                    request.getRequestCode()
                    + " | "
                    + request.getCustomerName()
                    + " | "
                    + request.getStatus()
            );
        }
    }
}
