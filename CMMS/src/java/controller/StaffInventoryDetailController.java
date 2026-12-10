package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.Inventory;
import model.ImportReceiptHistory;
import model.ExportHistory;
import service.InventoryService;

@WebServlet(name = "StaffInventoryDetailController", urlPatterns = {"/staff-inventory-detail"})
public class StaffInventoryDetailController extends HttpServlet {

    private InventoryService inventoryService;

    @Override
    public void init() {
        inventoryService = new InventoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showInventoryDetail(request, response);
    }

    private void showInventoryDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idRaw = request.getParameter("id");

        if (idRaw == null || idRaw.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/staff-inventory");
            return;
        }

        int inventoryId;
        try {
            inventoryId = Integer.parseInt(idRaw);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/staff-inventory");
            return;
        }

        Inventory inventory = inventoryService.getInventoryDetailById(inventoryId);
        if (inventory == null) {
            response.sendRedirect(request.getContextPath() + "/staff-inventory");
            return;
        }

        List<ImportReceiptHistory> importReceiptHistories =
                inventoryService.getReceiptHistoryByMaterialId(inventory.getMaterialId());

        List<ExportHistory> exportHistories =
                inventoryService.getExportHistoryByMaterialId(inventory.getMaterialId());

        request.setAttribute("inventory", inventory);
        request.setAttribute("importReceiptHistories", importReceiptHistories);
        request.setAttribute("exportHistories", exportHistories);

        request.getRequestDispatcher("/view/staff-inventory-detail.jsp").forward(request, response);
    }
}
