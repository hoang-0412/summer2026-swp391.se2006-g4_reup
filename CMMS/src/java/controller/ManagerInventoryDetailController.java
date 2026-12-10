package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.Inventory;
import model.ImportReceiptHistory;
import service.InventoryService;

@WebServlet(name = "ManagerInventoryDetailController", urlPatterns = {"/manager-inventory-detail"})
public class ManagerInventoryDetailController extends HttpServlet {

    private InventoryService inventoryService;

    @Override
    public void init() {
        // Bước 1: Khởi tạo service để xử lý nghiệp vụ Inventory
        inventoryService = new InventoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Bước 2: Khi Manager truy cập bằng GET, hiển thị chi tiết tồn kho
        showInventoryDetail(request, response);
    }

    private void showInventoryDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 3: Lấy inventory id từ request
        String idRaw = request.getParameter("id");

        // Bước 4: Nếu không có id thì quay về danh sách Inventory
        if (idRaw == null || idRaw.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/manager-inventory");
            return;
        }

        int inventoryId;

        // Bước 5: Chuyển id từ String sang int
        // Nếu sai định dạng thì quay về danh sách Inventory
        try {
            inventoryId = Integer.parseInt(idRaw);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/manager-inventory");
            return;
        }

        // Bước 6: Lấy thông tin chi tiết tồn kho theo inventory id
        Inventory inventory = inventoryService.getInventoryDetailById(inventoryId);

        // Bước 7: Nếu không tìm thấy inventory thì quay về danh sách Inventory
        if (inventory == null) {
            response.sendRedirect(request.getContextPath() + "/manager-inventory");
            return;
        }

        // Bước 8: Lấy lịch sử nhập kho của vật liệu hiện tại
        List<ImportReceiptHistory> importReceiptHistories
                = inventoryService.getReceiptHistoryByMaterialId(inventory.getMaterialId());

        // Bước 9: Gửi dữ liệu sang JSP
        request.setAttribute("inventory", inventory);
        request.setAttribute(
                "importReceiptHistories",
                importReceiptHistories
        );

        // Bước 10: Forward sang trang chi tiết tồn kho
        request.getRequestDispatcher("/view/manager-inventory-detail.jsp")
                .forward(request, response);
    }
}
