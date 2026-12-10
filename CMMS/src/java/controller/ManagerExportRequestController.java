package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.ExportRequest;
import model.ExportRequestItem;
import model.User;
import service.ExportRequestService;

import java.io.IOException;
import java.util.List;

@WebServlet(
        name = "ManagerExportRequestController",
        urlPatterns = {"/manager-export"}
)
public class ManagerExportRequestController extends HttpServlet {

    private static final int PAGE_SIZE = 10;

    private ExportRequestService exportRequestService;

    @Override
    public void init() throws ServletException {
        exportRequestService = new ExportRequestService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.trim().isEmpty()) {
            action = "list";
        }

        switch (action) {
            case "detail":
                showExportRequestDetail(request, response);
                break;

            case "list":
            default:
                showExportRequestList(request, response);
                break;
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.trim().isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Missing action"
            );
            return;
        }

        switch (action) {
            case "approve":
                approveExportRequest(request, response);
                break;

            case "reject":
                rejectExportRequest(request, response);
                break;

            default:
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid action"
                );
                break;
        }
    }

    private void showExportRequestList(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");

        int currentPage = parsePositiveInteger(
                request.getParameter("page"),
                1
        );

        int pageSize = parsePositiveInteger(
                request.getParameter("pageSize"),
                PAGE_SIZE
        );
        if (pageSize > 100) {
            pageSize = 100;
        }

        int totalRecords
                = exportRequestService.countExportRequests(
                        keyword,
                        status
                );

        int totalPages = totalRecords == 0
                ? 0
                : (int) Math.ceil(
                        (double) totalRecords / pageSize
                );

        /*
         * Nếu người dùng nhập page vượt quá số trang,
         * chuyển về trang cuối cùng.
         */
        if (totalPages > 0 && currentPage > totalPages) {
            currentPage = totalPages;
        }

        List<ExportRequest> exportRequests
                = exportRequestService.getExportRequestList(
                        keyword,
                        status,
                        currentPage,
                        pageSize
                );

        int startPage = Math.max(1, currentPage - 2);
        int endPage = Math.min(totalPages, startPage + 4);
        if (endPage - startPage < 4) {
            startPage = Math.max(1, endPage - 4);
        }

        int totalRequests = exportRequestService.countExportRequests("", "ALL");
        int pendingRequests = exportRequestService.countExportRequests("", "PENDING");
        int approvedRequests = exportRequestService.countExportRequests("", "APPROVED");

        request.setAttribute(
                "totalRequests",
                totalRequests
        );

        request.setAttribute(
                "pendingRequests",
                pendingRequests
        );

        request.setAttribute(
                "approvedRequests",
                approvedRequests
        );

        request.setAttribute(
                "exportRequests",
                exportRequests
        );

        request.setAttribute(
                "keyword",
                normalizeKeywordForView(keyword)
        );

        request.setAttribute(
                "status",
                normalizeStatusForView(status)
        );

        request.setAttribute(
                "currentPage",
                currentPage
        );

        request.setAttribute(
                "pageSize",
                pageSize
        );

        request.setAttribute(
                "totalRecords",
                totalRecords
        );

        request.setAttribute(
                "totalPages",
                totalPages
        );

        request.setAttribute(
                "startPage",
                startPage
        );

        request.setAttribute(
                "endPage",
                endPage
        );

        request.getRequestDispatcher(
                "/view/manager-export-requests.jsp"
        ).forward(request, response);
    }

    private void showExportRequestDetail(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        int exportId = parsePositiveInteger(
                request.getParameter("id"),
                -1
        );

        if (exportId <= 0) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid export request id"
            );
            return;
        }

        ExportRequest exportRequest
                = exportRequestService.getExportRequestById(exportId);

        if (exportRequest == null) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Export request not found"
            );
            return;
        }

        List<ExportRequestItem> items
                = exportRequestService.getExportRequestItemsByExportId(exportId);

        request.setAttribute(
                "exportRequest",
                exportRequest
        );

        request.setAttribute(
                "items",
                items
        );

        request.getRequestDispatcher(
                "/view/manager-export-request-detail.jsp"
        ).forward(request, response);
    }

    private void approveExportRequest(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        int exportId = parsePositiveInteger(
                request.getParameter("id"),
                -1
        );

        if (exportId <= 0) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid export request id"
            );
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;
        Integer reviewerId = currentUser != null ? currentUser.getUserId() : null;

        String note = request.getParameter("reviewNote");
        if (note == null || note.trim().isEmpty()) {
            note = "Đã phê duyệt";
        }

        boolean success = exportRequestService.updateRequestStatus(exportId, "APPROVED", reviewerId, note.trim());
        String redirectUrl = request.getContextPath() + "/manager-export";

        if (success) {
            response.sendRedirect(redirectUrl + "?action=list&message=approved");
        } else {
            response.sendRedirect(redirectUrl + "?action=list&error=approveFailed");
        }
    }

    private void rejectExportRequest(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        int exportId = parsePositiveInteger(
                request.getParameter("id"),
                -1
        );

        if (exportId <= 0) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid export request id"
            );
            return;
        }

        String reviewNote = request.getParameter("reviewNote");
        if (reviewNote == null || reviewNote.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/manager-export?action=detail&id=" + exportId + "&error=emptyReason");
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;
        Integer reviewerId = currentUser != null ? currentUser.getUserId() : null;

        boolean success = exportRequestService.updateRequestStatus(exportId, "REJECTED", reviewerId, reviewNote.trim());
        String redirectUrl = request.getContextPath() + "/manager-export";

        if (success) {
            response.sendRedirect(redirectUrl + "?action=list&message=rejected");
        } else {
            response.sendRedirect(redirectUrl + "?action=list&error=rejectFailed");
        }
    }

    private int parsePositiveInteger(
            String value,
            int defaultValue
    ) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        try {
            int number = Integer.parseInt(value.trim());

            return number > 0
                    ? number
                    : defaultValue;

        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String normalizeKeywordForView(String keyword) {
        if (keyword == null) {
            return "";
        }

        return keyword.trim();
    }

    private String normalizeStatusForView(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "PENDING";
        }

        String normalizedStatus
                = status.trim().toUpperCase();

        switch (normalizedStatus) {
            case "PENDING":
            case "APPROVED":
            case "REJECTED":
            case "ALL":
                return normalizedStatus;

            default:
                return "PENDING";
        }
    }
}
