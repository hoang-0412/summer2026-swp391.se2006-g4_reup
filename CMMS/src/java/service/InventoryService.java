package service;

import dao.CategoryDAO;
import dao.InventoryDAO;
import java.util.List;
import model.Category;
import model.Inventory;
import model.ImportReceiptHistory;
import model.ExportHistory;

public class InventoryService {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Inventory> getInventoryList(String keyword, String categoryId,
            String stockStatus, String status, int page, int pageSize) {
        return inventoryDAO.getInventoryList(keyword, categoryId, stockStatus, status, page, pageSize);
    }

    public int getTotalInventory(String keyword, String categoryId,
            String stockStatus, String status) {
        return inventoryDAO.getTotalInventory(keyword, categoryId, stockStatus, status);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    public int countActiveInventory() {
        return inventoryDAO.countActiveInventory();
    }

    public int countLowStock() {
        return inventoryDAO.countByStockStatus("LOW_STOCK");
    }

    public int countOutOfStock() {
        return inventoryDAO.countByStockStatus("OUT_OF_STOCK");
    }

    public double getTotalQuantity() {
        return inventoryDAO.getTotalQuantity();
    }

    public double getTotalInventoryValue() {
        return inventoryDAO.getTotalInventoryValue();
    }

    public Inventory getInventoryDetailById(int inventoryId) {
        return inventoryDAO.getInventoryDetailById(inventoryId);
    }

    public List<ImportReceiptHistory> getReceiptHistoryByMaterialId(int materialId) {
        return inventoryDAO.getReceiptHistoryByMaterialId(materialId);
    }

    public List<ExportHistory> getExportHistoryByMaterialId(int materialId) {
        return inventoryDAO.getExportHistoryByMaterialId(materialId);
    }
}
