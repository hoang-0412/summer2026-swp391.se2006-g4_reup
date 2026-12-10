package controller;

import dao.ExportRequestDAO;
import model.User;
import model.Customer;
import model.ExportRequest;
import model.ExportRequestItem;
import model.Inventory;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet(name = "StaffExportRequestController", urlPatterns = {"/staff-export", "/staff-export-create"})
public class StaffExportRequestController extends HttpServlet {

    public static final int PAGE_SIZE = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();
        ExportRequestDAO dao = new ExportRequestDAO();

        // 1. Xử lý trang tạo mới
        if (path.equals("/staff-export-create")) {
            request.setAttribute("listCustomers", dao.getAllCustomers());
            request.setAttribute("listMaterials", dao.getAllActiveInventory());
            request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        // 2. Xử lý danh sách
        if (action.equals("list")) {
            String status = request.getParameter("status");
            if (status == null || status.trim().isEmpty()) {
                status = "All";
            }

            String sort = request.getParameter("sort");
            if (sort == null || sort.trim().isEmpty()) {
                sort = "newest";
            }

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

            int totalRecords = dao.countExportRequestsByUser(user.getUserId(), "", status);
            int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
            if (totalPages < 1) {
                totalPages = 1;
            }

            List<ExportRequest> listRequests = dao.getExportRequestListByUser(
                    user.getUserId(), "", status, currentPage, PAGE_SIZE
            );

            // Sắp xếp lại danh sách theo sort
            if (sort.equalsIgnoreCase("oldest")) {
                listRequests.sort(Comparator.comparing(ExportRequest::getCreatedAt));
            } else {
                listRequests.sort(Comparator.comparing(ExportRequest::getCreatedAt).reversed());
            }

            int totalRequests = dao.countExportRequestsByUser(user.getUserId(), "", "All");
            int pendingRequests = dao.countExportRequestsByUser(user.getUserId(), "", "Pending");
            int approvedRequests = dao.countExportRequestsByUser(user.getUserId(), "", "Approved");

            request.setAttribute("listRequests", listRequests);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalRecords", totalRecords);
            request.setAttribute("status", status);
            request.setAttribute("sort", sort);
            request.setAttribute("pageSize", PAGE_SIZE);
            request.setAttribute("totalRequests", totalRequests);
            request.setAttribute("pendingRequests", pendingRequests);
            request.setAttribute("approvedRequests", approvedRequests);

            request.getRequestDispatcher("view/staff-export-list.jsp").forward(request, response);
        } 
        // 3. Xử lý trang chi tiết
        else if (action.equals("detail")) {
            String idRaw = request.getParameter("id");
            try {
                int id = Integer.parseInt(idRaw);
                ExportRequest detail = dao.getExportRequestById(id);
                
                // Kiểm tra quyền sở hữu phiếu
                if (detail != null && detail.getRequestedBy() != user.getUserId()) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                
                List<ExportRequestItem> items = dao.getExportRequestItemsByExportId(id);

                request.setAttribute("req", detail);
                request.setAttribute("listDetails", items);

                request.getRequestDispatcher("view/staff-export-detail.jsp").forward(request, response);
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("staff-export?action=list");
            }
        }
        // 4. Xử lý hủy phiếu yêu cầu
        else if (action.equals("cancel")) {
            String idRaw = request.getParameter("id");
            try {
                int exportId = Integer.parseInt(idRaw);
                ExportRequest req = dao.getExportRequestById(exportId);
                // Chỉ cho phép hủy nếu là phiếu PENDING của chính nhân viên đó
                if (req != null && req.getRequestedBy() == user.getUserId() && "PENDING".equalsIgnoreCase(req.getStatus())) {
                    dao.updateRequestStatus(exportId, "CANCELLED");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            response.sendRedirect("staff-export?action=list");
            return;
        }
        // 5. Xử lý trang sửa phiếu
        else if (action.equals("edit")) {
            String idRaw = request.getParameter("id");
            try {
                int exportId = Integer.parseInt(idRaw);
                ExportRequest req = dao.getExportRequestById(exportId);

                // Kiểm tra quyền sở hữu và trạng thái PENDING
                if (req == null || req.getRequestedBy() != user.getUserId()) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
                    response.sendRedirect("staff-export?action=detail&id=" + exportId);
                    return;
                }

                List<ExportRequestItem> currentItems = dao.getExportRequestItemsByExportId(exportId);

                request.setAttribute("req", req);
                request.setAttribute("currentItems", currentItems);
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("staff-export?action=list");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("update".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("currentUser");
            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            ExportRequestDAO dao = new ExportRequestDAO();
            String idRaw = request.getParameter("exportId");
            int exportId;
            try {
                exportId = Integer.parseInt(idRaw);
            } catch (Exception e) {
                response.sendRedirect("staff-export?action=list");
                return;
            }

            // Kiểm tra quyền sở hữu và trạng thái
            ExportRequest existing = dao.getExportRequestById(exportId);
            if (existing == null || existing.getRequestedBy() != user.getUserId()
                    || !"PENDING".equalsIgnoreCase(existing.getStatus())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            String date = request.getParameter("requestDate");
            String companyName = request.getParameter("companyName");
            String contactPerson = request.getParameter("contactPerson");
            String phone = request.getParameter("phone");
            String email = request.getParameter("email");
            String address = request.getParameter("address");
            String purpose = request.getParameter("purpose");
            String[] mIds = request.getParameterValues("materialIds[]");
            String[] qtys = request.getParameterValues("quantities[]");

            if (mIds != null) {
                java.util.Set<String> seen = new java.util.HashSet<>();
                for (String mid : mIds) {
                    if (mid != null && !mid.trim().isEmpty()) {
                        if (!seen.add(mid.trim())) {
                            request.setAttribute("error", "Lỗi: Không được chọn lặp vật tư trong cùng một yêu cầu!");
                            request.setAttribute("req", existing);
                            request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                            request.setAttribute("listMaterials", dao.getAllActiveInventory());
                            request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                            return;
                        }
                    }
                }
            }

            // Validate ngày
            try {
                java.time.LocalDate selectedDate = java.time.LocalDate.parse(date);
                java.time.LocalDate today = java.time.LocalDate.now();
                java.time.LocalDate originalDate = existing.getRequestDate() != null ? existing.getRequestDate().toLocalDate() : today;
                if (selectedDate.isBefore(today) && !selectedDate.equals(originalDate)) {
                    request.setAttribute("error", "Lỗi: Ngày yêu cầu không được chọn ngày trong quá khứ!");
                    request.setAttribute("req", existing);
                    request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                    request.setAttribute("listMaterials", dao.getAllActiveInventory());
                    request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                    return;
                }
            } catch (Exception ex) {
                request.setAttribute("error", "Lỗi: Ngày yêu cầu không đúng định dạng!");
                request.setAttribute("req", existing);
                request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                return;
            }

            // Validate thông tin khách hàng
            if (companyName == null || companyName.trim().isEmpty()
                    || contactPerson == null || contactPerson.trim().isEmpty()
                    || phone == null || phone.trim().isEmpty()
                    || address == null || address.trim().isEmpty()) {
                request.setAttribute("error", "Lỗi: Vui lòng điền đầy đủ các thông tin Khách hàng bắt buộc!");
                request.setAttribute("req", existing);
                request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                return;
            }

            // Validate định dạng số điện thoại
            if (!phone.trim().matches("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$")) {
                request.setAttribute("error", "Lỗi: Số điện thoại không hợp lệ (phải gồm 10 chữ số bắt đầu bằng 03, 05, 07, 08, 09 hoặc dạng +84)!");
                request.setAttribute("req", existing);
                request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                return;
            }

            // Validate vật tư
            if (mIds == null || mIds.length == 0 || qtys == null || qtys.length == 0) {
                request.setAttribute("error", "Lỗi: Vui lòng thêm ít nhất một vật tư hợp lệ!");
                request.setAttribute("req", existing);
                request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                return;
            }

            try {
                List<Inventory> allMaterials = dao.getAllActiveInventory();
                Map<Integer, Integer> stockMap = new HashMap<>();
                Map<Integer, String> nameMap = new HashMap<>();
                for (Inventory inv : allMaterials) {
                    stockMap.put(inv.getMaterialId(), inv.getQuantity() != null ? inv.getQuantity().intValue() : 0);
                    nameMap.put(inv.getMaterialId(), inv.getMaterialName());
                }

                int[] materialIds = new int[mIds.length];
                BigDecimal[] quantities = new BigDecimal[qtys.length];
                for (int i = 0; i < mIds.length; i++) {
                    materialIds[i] = Integer.parseInt(mIds[i]);
                    int qty = Integer.parseInt(qtys[i]);
                    quantities[i] = new BigDecimal(qty);
                    int stock = stockMap.getOrDefault(materialIds[i], 0);

                    if (qty <= 0) {
                        request.setAttribute("error", "Lỗi: Số lượng xuất phải lớn hơn 0!");
                        request.setAttribute("req", existing);
                        request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                        request.setAttribute("listMaterials", allMaterials);
                        request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                        return;
                    }

                    if (qty > stock) {
                        String mName = nameMap.getOrDefault(materialIds[i], "vật tư");
                        request.setAttribute("error", "Lỗi: Số lượng xuất cho " + mName + " (" + qty + ") vượt quá tồn kho (Còn: " + stock + ")!");
                        request.setAttribute("req", existing);
                        request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                        request.setAttribute("listMaterials", allMaterials);
                        request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                        return;
                    }
                }

                // Kiểm tra xem có thông tin nào được thay đổi hay không
                boolean isSameDate = Objects.equals(date, existing.getRequestDate() != null ? existing.getRequestDate().toString() : "");
                boolean isSameCompany = Objects.equals(companyName.trim(), existing.getCustomerName() != null ? existing.getCustomerName().trim() : "");
                boolean isSameContact = Objects.equals(contactPerson.trim(), existing.getCustomerContactPerson() != null ? existing.getCustomerContactPerson().trim() : "");
                boolean isSamePhone = Objects.equals(phone.trim(), existing.getCustomerPhone() != null ? existing.getCustomerPhone().trim() : "");
                boolean isSameEmail = Objects.equals(email != null ? email.trim() : "", existing.getCustomerEmail() != null ? existing.getCustomerEmail().trim() : "");
                boolean isSameAddress = Objects.equals(address.trim(), existing.getCustomerAddress() != null ? existing.getCustomerAddress().trim() : "");
                boolean isSamePurpose = Objects.equals(purpose != null ? purpose.trim() : "", existing.getPurpose() != null ? existing.getPurpose().trim() : "");

                List<ExportRequestItem> currentItems = dao.getExportRequestItemsByExportId(exportId);
                boolean isSameItems = false;
                if (currentItems.size() == materialIds.length) {
                    boolean allMatch = true;
                    for (int i = 0; i < materialIds.length; i++) {
                        if (currentItems.get(i).getMaterialId() != materialIds[i] || currentItems.get(i).getQuantity() != quantities[i].intValue()) {
                            allMatch = false;
                            break;
                        }
                    }
                    isSameItems = allMatch;
                }

                if (isSameDate && isSameCompany && isSameContact && isSamePhone && isSameEmail && isSameAddress && isSamePurpose && isSameItems) {
                    request.setAttribute("warning", "Thông báo: Không có thông tin nào được thay đổi.");
                    request.setAttribute("req", existing);
                    request.setAttribute("currentItems", currentItems);
                    request.setAttribute("listMaterials", allMaterials);
                    request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
                    return;
                }

                // Cập nhật thông tin khách hàng hiện tại hoặc tạo mới nếu chưa có
                int customerId = existing.getCustomerId();
                if (customerId > 0) {
                    dao.updateCustomer(customerId, companyName, contactPerson, phone, email, address);
                } else {
                    customerId = dao.createCustomer(companyName, contactPerson, phone, email, address);
                }

                if (customerId <= 0) throw new Exception("Không thể cập nhật thông tin khách hàng.");

                boolean success = dao.updateExportRequest(exportId, customerId, date, purpose, materialIds, quantities);
                if (success) {
                    response.sendRedirect("staff-export?action=detail&id=" + exportId);
                } else {
                    throw new Exception("Cập nhật phiếu thất bại.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("error", "Lỗi: Cập nhật yêu cầu thất bại! Chi tiết: " + e.getMessage());
                request.setAttribute("req", existing);
                request.setAttribute("currentItems", dao.getExportRequestItemsByExportId(exportId));
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-edit.jsp").forward(request, response);
            }
            return;
        }

        if ("save".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("currentUser");

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            String date = request.getParameter("requestDate");
            String companyName = request.getParameter("companyName");
            String contactPerson = request.getParameter("contactPerson");
            String phone = request.getParameter("phone");
            String email = request.getParameter("email");
            String address = request.getParameter("address");
            String purpose = request.getParameter("purpose");
            String[] mIds = request.getParameterValues("materialIds[]");
            String[] qtys = request.getParameterValues("quantities[]");

            ExportRequestDAO dao = new ExportRequestDAO();

            // Validate ngày yêu cầu ở Server-side (không cho phép ngày quá khứ)
            try {
                java.time.LocalDate selectedDate = java.time.LocalDate.parse(date);
                java.time.LocalDate today = java.time.LocalDate.now();
                if (selectedDate.isBefore(today)) {
                    request.setAttribute("error", "Lỗi: Ngày yêu cầu không được chọn ngày trong quá khứ!");
                    request.setAttribute("listMaterials", dao.getAllActiveInventory());
                    request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                    return;
                }
            } catch (Exception ex) {
                request.setAttribute("error", "Lỗi: Ngày yêu cầu không đúng định dạng!");
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                return;
            }

            // Validate thông tin khách hàng bắt buộc ở Server-side
            if (companyName == null || companyName.trim().isEmpty()
                || contactPerson == null || contactPerson.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || address == null || address.trim().isEmpty()) {
                
                request.setAttribute("error", "Lỗi: Vui lòng điền đầy đủ các thông tin Khách hàng bắt buộc!");
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                return;
            }

            // Validate định dạng số điện thoại
            if (!phone.trim().matches("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$")) {
                request.setAttribute("error", "Lỗi: Số điện thoại không hợp lệ (phải gồm 10 chữ số bắt đầu bằng 03, 05, 07, 08, 09 hoặc dạng +84)!");
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                return;
            }

            // Validate vật tư
            if (mIds == null || mIds.length == 0 || qtys == null || qtys.length == 0) {
                request.setAttribute("error", "Lỗi: Vui lòng chọn ít nhất một vật tư!");
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                return;
            }

            java.util.Set<String> seenCreateIds = new java.util.HashSet<>();
            for (String mId : mIds) {
                if (mId != null && !mId.trim().isEmpty()) {
                    if (!seenCreateIds.add(mId.trim())) {
                        request.setAttribute("error", "Lỗi: Không được chọn lặp vật tư trong cùng một yêu cầu!");
                        request.setAttribute("listMaterials", dao.getAllActiveInventory());
                        request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                        return;
                    }
                }
            }

            try {
                List<Inventory> allMaterials = dao.getAllActiveInventory();
                Map<Integer, Integer> stockMap = new HashMap<>();
                Map<Integer, String> nameMap = new HashMap<>();
                for (Inventory inv : allMaterials) {
                    stockMap.put(inv.getMaterialId(), inv.getQuantity() != null ? inv.getQuantity().intValue() : 0);
                    nameMap.put(inv.getMaterialId(), inv.getMaterialName());
                }

                int[] materialIds = new int[mIds.length];
                BigDecimal[] quantities = new BigDecimal[qtys.length];

                for (int i = 0; i < mIds.length; i++) {
                    if (mIds[i] == null || mIds[i].trim().isEmpty()) {
                        request.setAttribute("error", "Lỗi: Vui lòng chọn vật tư cho tất cả các dòng!");
                        request.setAttribute("listMaterials", allMaterials);
                        request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                        return;
                    }
                    if (qtys[i] == null || qtys[i].trim().isEmpty()) {
                        request.setAttribute("error", "Lỗi: Vui lòng nhập số lượng cho tất cả các dòng!");
                        request.setAttribute("listMaterials", allMaterials);
                        request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                        return;
                    }

                    materialIds[i] = Integer.parseInt(mIds[i]);
                    int qty = Integer.parseInt(qtys[i]);
                    quantities[i] = new BigDecimal(qty);
                    int stock = stockMap.getOrDefault(materialIds[i], 0);

                    if (qty <= 0) {
                        request.setAttribute("error", "Lỗi: Số lượng xuất phải lớn hơn 0!");
                        request.setAttribute("listMaterials", allMaterials);
                        request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                        return;
                    }

                    if (qty > stock) {
                        String mName = nameMap.getOrDefault(materialIds[i], "vật tư");
                        request.setAttribute("error", "Lỗi: Số lượng xuất cho " + mName + " (" + qty + ") vượt quá tồn kho (Còn: " + stock + ")!");
                        request.setAttribute("listMaterials", allMaterials);
                        request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
                        return;
                    }
                }

                // 1. Tự động tạo khách hàng và lấy customerId
                int customerId = dao.createCustomer(companyName, contactPerson, phone, email, address);
                if (customerId <= 0) {
                    throw new Exception("Không thể tạo khách hàng mới.");
                }

                int exportId = dao.createExportRequest(
                        customerId,
                        user.getUserId(),
                        date,
                        date,
                        "",
                        purpose,
                        "",
                        materialIds,
                        quantities
                );

                if (exportId > 0) {
                    response.sendRedirect("staff-export?action=list");
                } else {
                    throw new Exception("Tạo yêu cầu xuất kho thất bại trong database");
                }

            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("error", "Lỗi: Tạo yêu cầu xuất kho thất bại! Chi tiết: " + e.getMessage());
                request.setAttribute("listCustomers", dao.getAllCustomers());
                request.setAttribute("listMaterials", dao.getAllActiveInventory());
                request.getRequestDispatcher("view/staff-export-create.jsp").forward(request, response);
            }
        }
    }
}
