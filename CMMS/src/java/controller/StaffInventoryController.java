package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import model.Category;
import model.Inventory;
import service.InventoryService;

@WebServlet(name = "StaffInventoryController", urlPatterns = {"/staff-inventory"})
public class StaffInventoryController extends HttpServlet {

    private InventoryService inventoryService;

    @Override
    public void init() {
        inventoryService = new InventoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showInventoryList(request, response);
    }

    private void showInventoryList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword     = getParam(request, "keyword");
        String categoryId  = getParam(request, "categoryId");
        String stockStatus = getParam(request, "stockStatus");
        String status      = getParam(request, "status");

        if (status.isEmpty()) status = "ACTIVE";

        int page     = parseInt(request.getParameter("page"), 1);
        int pageSize = 10;

        int totalItems = inventoryService.getTotalInventory(keyword, categoryId, stockStatus, status);
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        if (totalPages == 0) totalPages = 1;
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        List<Inventory>  inventoryList = inventoryService.getInventoryList(keyword, categoryId, stockStatus, status, page, pageSize);
        List<Category>   categories   = inventoryService.getAllCategories();

        request.setAttribute("inventoryList",  inventoryList);
        request.setAttribute("categories",     categories);
        request.setAttribute("keyword",        keyword);
        request.setAttribute("categoryId",     categoryId);
        request.setAttribute("stockStatus",    stockStatus);
        request.setAttribute("status",         status);
        request.setAttribute("currentPage",    page);
        request.setAttribute("totalPages",     totalPages);
        request.setAttribute("totalItems",     totalItems);
        request.setAttribute("pageSize",       pageSize);
        request.setAttribute("totalMaterials", inventoryService.countActiveInventory());
        request.setAttribute("totalQuantity",  inventoryService.getTotalQuantity());
        request.setAttribute("lowStockCount",  inventoryService.countLowStock());
        request.setAttribute("outOfStockCount",inventoryService.countOutOfStock());
        
        

        request.getRequestDispatcher("/view/staff-inventory-list.jsp").forward(request, response);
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
