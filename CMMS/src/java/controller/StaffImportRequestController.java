package controller;

import dao.ImportRequestDAO;
import model.User;
import model.ImportRequest;
import model.ImportRequestItem;
import java.io.IOException;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "ImportRequestController", urlPatterns = {"/staff-import", "/staff-import-create-ir"})
public class StaffImportRequestController extends HttpServlet {

    public static final int PAGE_SIZE = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Kiểm tra đăng nhập
        User user = (User) request.getSession().getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();
        ImportRequestDAO dao = new ImportRequestDAO();

        // 1. Xử lý trang tạo mới
        if (path.equals("/staff-import-create-ir")) {
            request.setAttribute("listMaterials", dao.getAllMaterials());
            request.getRequestDispatcher("view/staff-import-create-ir.jsp").forward(request, response);
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        // 2. Xử lý danh sách
        if (action.equals("list")) {
            // Lấy bộ lọc trạng thái (status)
            String status = request.getParameter("status");
            if (status == null || status.trim().isEmpty()) {
                status = "All";
            }

            // Lấy sắp xếp (sort)
            String sort = request.getParameter("sort");
            if (sort == null || sort.trim().isEmpty()) {
                sort = "newest";
            }

            // Lấy trang hiện tại (page)
            int currentPage = 1;
            try {
                String pageParam = request.getParameter("page");
                if (pageParam != null && !pageParam.trim().isEmpty()) {
                    currentPage = Integer.parseInt(pageParam.trim());
                    if (currentPage < 1) {
                        currentPage = 1;
                    }
                }
            } catch (NumberFormatException e) {
                currentPage = 1;
            }
            int offset = (currentPage - 1) * PAGE_SIZE;

            // Xây dựng câu lệnh SQL đếm tổng số bản ghi
            String sqlCount = "SELECT COUNT(*) FROM dbo.ImportRequests ir WHERE 1=1";
            if (!status.equalsIgnoreCase("All")) {
                sqlCount += " AND ir.Status = ?";
            }

            // Xây dựng câu lệnh SQL phân trang
            String orderBy = " ORDER BY ir.CreatedAt " + (sort.equalsIgnoreCase("oldest") ? "ASC" : "DESC");
            String sqlList = "SELECT ir.ID, ir.RequestCode, u.full_name as StaffName, ir.Status, ir.ExpectedDate, ir.CreatedAt, ir.UpdatedAt, ir.Reason "
                    + "FROM dbo.ImportRequests ir LEFT JOIN dbo.Users u ON ir.CreatedBy = u.user_id "
                    + "WHERE 1=1";
            if (!status.equalsIgnoreCase("All")) {
                sqlList += " AND ir.Status = ?";
            }
            sqlList += orderBy + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

            int totalRecords = 0;
            List<ImportRequest> listRequests = new ArrayList<>();

            try (Connection conn = new DBContext().getConnection()) {
                // Đếm tổng bản ghi
                try (PreparedStatement psCount = conn.prepareStatement(sqlCount)) {
                    int paramIdx = 1;
                    if (!status.equalsIgnoreCase("All")) {
                        psCount.setString(paramIdx++, status);
                    }
                    try (ResultSet rsCount = psCount.executeQuery()) {
                        if (rsCount.next()) {
                            totalRecords = rsCount.getInt(1);
                        }
                    }
                }

                // Lấy danh sách trang hiện tại
                try (PreparedStatement ps = conn.prepareStatement(sqlList)) {
                    int paramIdx = 1;
                    if (!status.equalsIgnoreCase("All")) {
                        ps.setString(paramIdx++, status);
                    }
                    ps.setInt(paramIdx++, offset);
                    ps.setInt(paramIdx++, PAGE_SIZE);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            ImportRequest reqObj = new ImportRequest();
                            reqObj.setId(rs.getInt("ID"));
                            reqObj.setRequestCode(rs.getString("RequestCode"));
                            reqObj.setCreatedByName(rs.getString("StaffName") != null ? rs.getString("StaffName") : "N/A");
                            reqObj.setStatus(rs.getString("Status"));
                            reqObj.setExpectedDate(rs.getDate("ExpectedDate"));
                            reqObj.setCreatedAt(rs.getTimestamp("CreatedAt"));
                            reqObj.setUpdatedAt(rs.getTimestamp("UpdatedAt"));
                            reqObj.setReason(rs.getString("Reason"));
                            listRequests.add(reqObj);
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
            if (totalPages < 1) {
                totalPages = 1;
            }
            request.setAttribute("listRequests", listRequests);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalRecords", totalRecords);
            request.setAttribute("status", status);
            request.setAttribute("sort", sort);
            request.setAttribute("pageSize", PAGE_SIZE);

            request.getRequestDispatcher("view/staff-import-ir-list.jsp").forward(request, response);
        } // 3. Xử lý trang chi tiết
        else if (action.equals("detail")) {
            String idRaw = request.getParameter("id");
            try {
                int id = Integer.parseInt(idRaw);
                ImportRequest detail = dao.getRequestById(id);
                List<ImportRequestItem> items = dao.getRequestDetails(id);

                request.setAttribute("req", detail);
                request.setAttribute("listDetails", items);

                request.getRequestDispatcher("view/staff-import-ir-detail.jsp").forward(request, response);
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("staff-import?action=list");
            }
        } // 4. Xử lý trang chỉnh sửa
        else if (action.equals("edit")) {
            String idRaw = request.getParameter("id");
            try {
                int id = Integer.parseInt(idRaw);
                ImportRequest req = dao.getRequestById(id);
                if (req == null || (!"Pending".equalsIgnoreCase(req.getStatus()) && !"PENDING".equalsIgnoreCase(req.getStatus()))) {
                    response.sendRedirect("staff-import?action=detail&id=" + id);
                    return;
                }
                List<ImportRequestItem> currentItems = dao.getRequestDetails(id);
                request.setAttribute("req", req);
                request.setAttribute("currentItems", currentItems);
                request.setAttribute("listMaterials", dao.getAllMaterials());
                request.getRequestDispatcher("view/staff-import-edit-ir.jsp").forward(request, response);
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("staff-import?action=list");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("save".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("currentUser");

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            String date = request.getParameter("expectedDate");
            String reason = request.getParameter("reason");
            String[] mIds = request.getParameterValues("materialIds[]");
            String[] qtys = request.getParameterValues("quantities[]");

            ImportRequestDAO dao = new ImportRequestDAO();

            if (mIds != null) {
                java.util.Set<String> seenIds = new java.util.HashSet<>();
                for (String mId : mIds) {
                    if (mId != null && !mId.trim().isEmpty()) {
                        if (!seenIds.add(mId.trim())) {
                            request.setAttribute("error", "Lỗi: Không được chọn lặp vật tư trong cùng một yêu cầu!");
                            request.setAttribute("listMaterials", dao.getAllMaterials());
                            request.getRequestDispatcher("view/staff-import-create-ir.jsp").forward(request, response);
                            return;
                        }
                    }
                }
            }

            boolean success = dao.createImportRequest(date, reason, user.getUserId(), mIds, qtys, user.getUserId());

            if (success) {
                response.sendRedirect("staff-import?action=list");
            } else {
                request.setAttribute("error", "Lỗi: Tạo yêu cầu nhập kho thất bại hoặc dữ liệu không hợp lệ!");
                request.setAttribute("listMaterials", dao.getAllMaterials());
                request.getRequestDispatcher("view/staff-import-create-ir.jsp").forward(request, response);
            }
        } else if ("update".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("currentUser");
            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            ImportRequestDAO dao = new ImportRequestDAO();
            String idRaw = request.getParameter("id");
            int id = Integer.parseInt(idRaw);
            ImportRequest existing = dao.getRequestById(id);
            if (existing == null || (!"Pending".equalsIgnoreCase(existing.getStatus()) && !"PENDING".equalsIgnoreCase(existing.getStatus()))) {
                response.sendRedirect("staff-import?action=list");
                return;
            }

            String date = request.getParameter("expectedDate");
            String reason = request.getParameter("reason");
            String[] mIds = request.getParameterValues("materialIds[]");
            String[] qtys = request.getParameterValues("quantities[]");

            if (mIds != null) {
                java.util.Set<String> seenIds = new java.util.HashSet<>();
                for (String mId : mIds) {
                    if (mId != null && !mId.trim().isEmpty()) {
                        if (!seenIds.add(mId.trim())) {
                            request.setAttribute("error", "Lỗi: Không được chọn lặp vật tư trong cùng một yêu cầu!");
                            request.setAttribute("req", existing);
                            request.setAttribute("currentItems", dao.getRequestDetails(id));
                            request.setAttribute("listMaterials", dao.getAllMaterials());
                            request.getRequestDispatcher("view/staff-import-edit-ir.jsp").forward(request, response);
                            return;
                        }
                    }
                }
            }

            boolean success = dao.updateImportRequest(id, date, reason, mIds, qtys);

            if (success) {
                response.sendRedirect("staff-import?action=detail&id=" + id);
            } else {
                request.setAttribute("error", "Lỗi: Cập nhật yêu cầu nhập kho thất bại!");
                request.setAttribute("req", existing);
                request.setAttribute("currentItems", dao.getRequestDetails(id));
                request.setAttribute("listMaterials", dao.getAllMaterials());
                request.getRequestDispatcher("view/staff-import-edit-ir.jsp").forward(request, response);
            }
        }
    }
}
