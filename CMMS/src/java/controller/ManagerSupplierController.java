package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.Supplier;
import service.SupplierService;
import service.SupplierService.SupplierCreateResult;

@WebServlet(name = "ManagerSupplierController", urlPatterns = {"/manager-supplier"})
public class ManagerSupplierController extends HttpServlet {

    private SupplierService supplierService;

    @Override
    public void init() {
        supplierService = new SupplierService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = getParam(request, "action");

        /*
     * Nếu Manager bấm vào supplier_code,
     * URL sẽ là /manager-partner?action=detail&id=...
     * Khi đó controller chuyển sang màn detail.
         */
        if ("detail".equalsIgnoreCase(action)) {
            int supplierId = parseInt(request.getParameter("id"), -1);

            /*
     * Nếu id không hợp lệ thì quay về danh sách.
             */
            if (supplierId <= 0) {
                response.sendRedirect(request.getContextPath() + "/manager-supplier");
                return;
            }

            Supplier supplier = supplierService.getSupplierDetail(supplierId);

            /*
     * Nếu không tìm thấy supplier thì quay về danh sách.
             */
            if (supplier == null) {
                response.sendRedirect(request.getContextPath() + "/manager-supplier");
                return;
            }

            request.setAttribute("supplier", supplier);

            request.getRequestDispatcher("/view/manager-supplier-detail.jsp")
                    .forward(request, response);
            return;
        }
        if ("create".equalsIgnoreCase(action)) {
            request.getRequestDispatcher("/view/manager-supplier-create.jsp")
                    .forward(request, response);
            return;
        }
        String keyword = getParam(request, "keyword");
        String status = getParam(request, "status");

        // Mặc định màn danh sách chỉ hiển thị supplier đang ACTIVE.
        // Supplier INACTIVE chỉ hiển thị khi Manager chọn filter INACTIVE.
        if (status.isEmpty()) {
            status = "ACTIVE";
        }

        int page = parseInt(request.getParameter("page"), 1);
        int pageSize = 10;

        int totalItems = supplierService.countSuppliers(keyword, status);
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        if (totalPages == 0) {
            totalPages = 1;
        }

        if (page < 1) {
            page = 1;
        }

        if (page > totalPages) {
            page = totalPages;
        }

        List<Supplier> supplierList = supplierService.getSupplierList(
                keyword,
                status,
                page,
                pageSize
        );

        request.setAttribute("supplierList", supplierList);

        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);

        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pageSize", pageSize);

        request.setAttribute("totalSuppliers", supplierService.countAllSuppliers());
        request.setAttribute("activeSuppliers", supplierService.countActiveSuppliers());
        request.setAttribute("inactiveSuppliers", supplierService.countInactiveSuppliers());

        request.getRequestDispatcher("/view/manager-supplier-list.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        /*
     * Lý do ngừng hoạt động do Manager nhập tay bằng tiếng Việt,
     * nên cần UTF-8 để tránh lỗi font.
         */
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = getParam(request, "action");
        if ("create".equalsIgnoreCase(action)) {
            String companyName = getParam(request, "companyName");
            String contactPerson = getParam(request, "contactPerson");
            String email = getParam(request, "email");
            String phone = getParam(request, "phone");
            String address = getParam(request, "address");

            SupplierCreateResult result = supplierService.createSupplier(
                    companyName,
                    contactPerson,
                    email,
                    phone,
                    address
            );

            if (result.isSuccess()) {
                /*
         * Tạo thành công thì chuyển sang detail của NCC vừa tạo.
         * supplier_code sẽ được DB tự sinh và hiển thị ở màn detail.
                 */
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + result.getSupplierId()
                        + "&success=create"
                );
                return;
            }

            /*
     * Nếu lỗi thì giữ lại dữ liệu đã nhập để Manager không phải nhập lại.
             */
            request.setAttribute("errorMessage", result.getMessage());
            request.setAttribute("companyName", companyName);
            request.setAttribute("contactPerson", contactPerson);
            request.setAttribute("email", email);
            request.setAttribute("phone", phone);
            request.setAttribute("address", address);

            request.getRequestDispatcher("/view/manager-supplier-create.jsp")
                    .forward(request, response);
            return;
        }
        if ("inactive".equalsIgnoreCase(action)) {
            int supplierId = parseInt(request.getParameter("supplierId"), -1);
            String inactiveReason = getParam(request, "statusReason");

            if (supplierId <= 0) {
                response.sendRedirect(request.getContextPath() + "/manager-supplier");
                return;
            }

            /*
     * Bắt buộc nhập lý do để phân biệt:
     * - INACTIVE do chưa kích hoạt
     * - INACTIVE do Manager ngừng hoạt động
             */
            if (inactiveReason.isEmpty()) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&error=missingReason"
                );
                return;
            }
            /*
 * Nếu NCC đang có RFQ/PO/luồng nhập đang xử lý,
 * không cho ngừng hoạt động và trả về lỗi riêng để JSP hiển thị đúng nguyên nhân.
             */
            if (supplierService.hasBlockingTransactions(supplierId)) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&error=hasBlockingTransactions"
                );
                return;
            }
            boolean success = supplierService.inactivateSupplier(supplierId, inactiveReason);

            if (success) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&success=inactive"
                );
            } else {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&error=inactiveFailed"
                );
            }
            return;
        }
        if ("active".equalsIgnoreCase(action)) {
            int supplierId = parseInt(request.getParameter("supplierId"), -1);
            String reason = getParam(request, "statusReason");

            if (supplierId <= 0) {
                response.sendRedirect(request.getContextPath() + "/manager-supplier");
                return;
            }

            if (reason.isEmpty()) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&error=missingReason"
                );
                return;
            }

            boolean success = supplierService.activateSupplier(supplierId, reason);

            if (success) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&success=active"
                );
            } else {
                response.sendRedirect(
                        request.getContextPath()
                        + "/manager-supplier?action=detail&id="
                        + supplierId
                        + "&error=activeFailed"
                );
            }
            return;
        }
        response.sendRedirect(request.getContextPath() + "/manager-supplier");
    }

    private String getParam(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private int parseInt(String raw, int defaultValue) {
        try {
            return Integer.parseInt(raw);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
