package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.Category;
import model.Inventory;
import service.InventoryService;

@WebServlet(name = "ManagerInventoryController", urlPatterns = {"/manager-inventory"})
public class ManagerInventoryController extends HttpServlet {

    private InventoryService inventoryService;

    @Override
    public void init() {
        // Bước 1: Khởi tạo service để controller gọi xử lý nghiệp vụ Inventory
        inventoryService = new InventoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Bước 2: Khi Manager truy cập bằng GET, hiển thị màn hình Inventory List
        showInventoryList(request, response);
    }

    private void showInventoryList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 3: Lấy các tham số tìm kiếm và lọc từ request
        String keyword = getParam(request, "keyword");
        String categoryId = getParam(request, "categoryId");
        String stockStatus = getParam(request, "stockStatus");
        String status = getParam(request, "status");

        // Bước 4: Nếu Manager không chọn trạng thái ACTIVE/INACTIVE,
        // mặc định chỉ hiển thị inventory đang ACTIVE
        if (status.isEmpty()) {
            status = "ACTIVE";
        }

        // Bước 5: Lấy số trang hiện tại từ request
        // Nếu không có hoặc sai định dạng thì mặc định là trang 1
        int page = parseInt(request.getParameter("page"), 1);

        // Bước 6: Quy định số bản ghi hiển thị trên mỗi trang
        int pageSize = 10;

        // Bước 7: Đếm tổng số bản ghi inventory phù hợp với điều kiện search/filter
        int totalItems = inventoryService.getTotalInventory(
                keyword,
                categoryId,
                stockStatus,
                status
        );

        // Bước 8: Tính tổng số trang
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        // Bước 9: Nếu không có dữ liệu thì vẫn giữ totalPages = 1
        // để JSP không bị lỗi khi render pagination
        if (totalPages == 0) {
            totalPages = 1;
        }

        // Bước 10: Đảm bảo page không nhỏ hơn 1
        if (page < 1) {
            page = 1;
        }

        // Bước 11: Đảm bảo page không vượt quá tổng số trang
        if (page > totalPages) {
            page = totalPages;
        }

        // Bước 12: Lấy danh sách inventory theo search/filter/pagination
        List<Inventory> inventoryList = inventoryService.getInventoryList(
                keyword,
                categoryId,
                stockStatus,
                status,
                page,
                pageSize
        );

        // Bước 13: Lấy danh sách category để hiển thị trong dropdown filter
        List<Category> categories = inventoryService.getAllCategories();

        // Bước 14: Gửi danh sách inventory sang JSP
        request.setAttribute("inventoryList", inventoryList);

        // Bước 15: Gửi danh sách category sang JSP
        request.setAttribute("categories", categories);

        // Bước 16: Gửi lại các giá trị search/filter để giữ trạng thái form sau khi submit
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("stockStatus", stockStatus);
        request.setAttribute("status", status);

        // Bước 17: Gửi thông tin phân trang sang JSP
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pageSize", pageSize);

        // Bước 18: Gửi dữ liệu KPI cards sang JSP
        request.setAttribute("totalMaterials", inventoryService.countActiveInventory());
        request.setAttribute("totalQuantity", inventoryService.getTotalQuantity());
        request.setAttribute("lowStockCount", inventoryService.countLowStock());
        request.setAttribute("outOfStockCount", inventoryService.countOutOfStock());
        request.setAttribute("totalInventoryValue", inventoryService.getTotalInventoryValue());

        // Bước 19: Forward request sang trang JSP Inventory List để hiển thị giao diện
        request.getRequestDispatcher("/view/manager-inventory-list.jsp")
                .forward(request, response);
    }

    private String getParam(HttpServletRequest request, String name) {
        // Bước phụ: Lấy parameter từ request
        // Nếu parameter null thì trả về chuỗi rỗng để tránh lỗi NullPointerException
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private int parseInt(String raw, int defaultValue) {
        // Bước phụ: Chuyển String sang int
        // Nếu null hoặc sai định dạng thì trả về giá trị mặc định
        try {
            return Integer.parseInt(raw);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
