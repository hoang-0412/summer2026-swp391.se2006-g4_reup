package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import model.ImportRequest;
import model.ImportRequestItem;
import service.ImportRequestService;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "ManagerImportRequestController", urlPatterns = {"/manager-import/irs"})
public class ManagerIRController extends HttpServlet {

    private ImportRequestService importRequestService;

    @Override
    public void init() {
        importRequestService = new ImportRequestService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Controller nhận request từ User
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        // 2. Controller xác định action cần xử lý
        String action = request.getParameter("action");

        if (action == null || action.trim().isEmpty()) {
            action = "list";
        }

        // 3. Controller điều hướng đến hàm xử lý tương ứng
        switch (action) {
            case "detail":
                showDetail(request, response);
                break;

            case "list":
            default:
                showList(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Controller nhận request từ User
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        // 2. Controller xác định action cần xử lý
        String action = request.getParameter("action");

        // 3. Controller điều hướng đến hàm xử lý tương ứng
        if ("reject".equals(action)) {
            rejectRequest(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/manager-import/irs");
        }
    }

//    private void showList(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        // 1. Controller lấy dữ liệu filter/search từ request
//        String keyword = request.getParameter("keyword");
//        String status = request.getParameter("status");
//
//        // 2. Controller gọi Service để xử lý nghiệp vụ lấy danh sách yêu cầu nhập
//        List<ImportRequest> requests = importRequestService.getAllRequestsForManager(keyword, status);
//
//        // 3. Service trả dữ liệu về Controller
//        // 4. Controller đưa dữ liệu vào request scope để gửi sang View
//        request.setAttribute("requests", requests);
//        request.setAttribute("keyword", keyword);
//        request.setAttribute("status", status);
//
//        // 5. Controller forward sang View để hiển thị danh sách
//        request.getRequestDispatcher("/view/manager-import-request-list.jsp")
//                .forward(request, response);
//    }
    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Controller nhận tham số tìm kiếm từ request
        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");

        // 2. Controller nhận tham số page từ request
        String pageRaw = request.getParameter("page");

        int currentPage = 1;
        int pageSize = 5;

        // 3. Controller kiểm tra page có hợp lệ không
        try {
            if (pageRaw != null && !pageRaw.trim().isEmpty()) {
                currentPage = Integer.parseInt(pageRaw);
            }
        } catch (NumberFormatException e) {
            currentPage = 1;
        }

        if (currentPage < 1) {
            currentPage = 1;
        }

        // 4. Controller gọi Service để đếm tổng số phiếu
        int totalItems = importRequestService.countImportRequestsForManager(keyword, status);

        // 5. Controller tính tổng số trang
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        if (totalPages == 0) {
            totalPages = 1;
        }

        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        // 6. Controller gọi Service để lấy danh sách phiếu theo trang
        List<ImportRequest> requests
                = importRequestService.getImportRequestsForManager(keyword, status, currentPage, pageSize);

        // 7. Service trả dữ liệu về Controller
        // 8. Controller đưa dữ liệu sang View
        request.setAttribute("requests", requests);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);

        request.setAttribute("currentPage", currentPage);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("totalPages", totalPages);

        // 9. Controller forward sang JSP
        request.getRequestDispatcher("/view/manager-irs.jsp")
                .forward(request, response);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Controller lấy id yêu cầu nhập từ request
        String idRaw = request.getParameter("id");

        try {
            int requestId = Integer.parseInt(idRaw);

            // 2. Controller gọi Service để lấy thông tin chi tiết yêu cầu nhập
            ImportRequest importRequest = importRequestService.getImportRequestById(requestId);

            // 3. Controller kiểm tra dữ liệu Service trả về
            if (importRequest == null) {
                response.sendRedirect(request.getContextPath() + "/manager-import/irs");
                return;
            }

            // 4. Controller gọi Service để lấy danh sách vật tư trong yêu cầu nhập
            List<ImportRequestItem> items = importRequestService.getItemsByImportRequestId(requestId);

            // 5. Service trả dữ liệu về Controller
            // 6. Controller đưa dữ liệu vào request scope để gửi sang View
            request.setAttribute("importRequest", importRequest);
            request.setAttribute("items", items);

            // 7. Controller forward sang View để hiển thị chi tiết
            request.getRequestDispatcher("/view/manager-ir-detail.jsp")
                    .forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/manager-import/irs");
        }
    }

    private void rejectRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        // 1. Controller lấy dữ liệu từ form reject
        String idRaw = request.getParameter("id");
        String rejectReason = request.getParameter("rejectReason");

        try {
            int requestId = Integer.parseInt(idRaw);

            // 2. Controller validate dữ liệu đầu vào cơ bản
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath()
                        + "/manager-import/irs?action=detail&id=" + requestId + "&error=emptyReason");
                return;
            }

            // 3. Controller gọi Service để xử lý nghiệp vụ từ chối yêu cầu nhập
            importRequestService.rejectImportRequest(requestId, rejectReason.trim());

            // 4. Service xử lý xong và trả kết quả về Controller
            // 5. Controller redirect lại trang chi tiết
            response.sendRedirect(request.getContextPath()
                    + "/manager-import/irs?action=detail&id=" + requestId);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/manager-import/irs");
        }
    }
}
