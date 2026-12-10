package service;

import dao.SupplierMaterialDAO;
import dao.SupplierRFQDAO;
import java.math.BigDecimal;
import java.util.List;
import model.ImageData;
import model.Material;
import model.SupplierMaterial;
import model.UploadedFile;

public class SupplierMaterialService {

    private final SupplierMaterialDAO supplierMaterialDAO = new SupplierMaterialDAO();
    private final SupplierRFQDAO rfqDAO = new SupplierRFQDAO();

    public int getSupplierIdByUserId(int userId) {
        return rfqDAO.getSupplierIdByUserId(userId);
    }

    public List<SupplierMaterial> getSupplierCatalog(int supplierId, String keyword) {
        return getSupplierCatalog(supplierId, keyword, "");
    }

    public List<SupplierMaterial> getSupplierCatalog(int supplierId, String keyword, String sort) {
        if (supplierId <= 0) {
            return new java.util.ArrayList<>();
        }
        return supplierMaterialDAO.getSupplierCatalog(supplierId, keyword, sort);
    }

    public List<Material> getAvailableMaterialsPool(int supplierId, String keyword) {
        if (supplierId <= 0) {
            return new java.util.ArrayList<>();
        }
        return supplierMaterialDAO.getAvailableMaterialsPool(supplierId, keyword);
    }

    public boolean addMaterialToCatalog(int supplierId, int materialId, BigDecimal price, int leadTimeDays, List<UploadedFile> imageFiles) {
        if (supplierId <= 0 || materialId <= 0 || price == null || price.compareTo(BigDecimal.ZERO) <= 0 || leadTimeDays < 0) {
            return false;
        }
        return supplierMaterialDAO.addMaterialToCatalog(supplierId, materialId, price, leadTimeDays, imageFiles);
    }

    public boolean updateCatalogItem(int supplierId, int materialId, BigDecimal price, int leadTimeDays, List<Integer> keepImageIds, List<UploadedFile> newImageFiles) {
        if (supplierId <= 0 || materialId <= 0 || price == null || price.compareTo(BigDecimal.ZERO) <= 0 || leadTimeDays < 0) {
            return false;
        }
        return supplierMaterialDAO.updateCatalogItem(supplierId, materialId, price, leadTimeDays, keepImageIds, newImageFiles);
    }

    public boolean removeMaterialFromCatalog(int supplierId, int materialId) {
        if (supplierId <= 0 || materialId <= 0) {
            return false;
        }
        return supplierMaterialDAO.removeMaterialFromCatalog(supplierId, materialId);
    }

    public List<String> getAllUnits() {
        return supplierMaterialDAO.getAllUnits();
    }

    public boolean addNewMaterialToCatalog(int supplierId, String materialCode, String materialName, String unit, BigDecimal weight, String description, BigDecimal price, int leadTimeDays, List<UploadedFile> imageFiles) {
        if (supplierId <= 0 || materialCode == null || materialCode.trim().isEmpty() || materialName == null || materialName.trim().isEmpty() || unit == null || unit.trim().isEmpty() || price == null || price.compareTo(BigDecimal.ZERO) <= 0 || leadTimeDays < 0) {
            return false;
        }
        return supplierMaterialDAO.addNewMaterialToCatalog(supplierId, materialCode.trim(), materialName.trim(), unit.trim(), weight, description != null ? description.trim() : "", price, leadTimeDays, imageFiles);
    }

    public SupplierMaterial getSupplierMaterialDetail(int supplierId, int materialId) {
        if (supplierId <= 0 || materialId <= 0) {
            return null;
        }
        return supplierMaterialDAO.getSupplierMaterialDetail(supplierId, materialId);
    }

    public boolean updateCatalogItemFull(int supplierId, int materialId, String materialCode, String materialName, String unit, BigDecimal weight, String description, BigDecimal price, int leadTimeDays, List<Integer> keepImageIds, List<UploadedFile> newImageFiles) {
        if (supplierId <= 0 || materialId <= 0 || materialCode == null || materialCode.trim().isEmpty() || materialName == null || materialName.trim().isEmpty() || unit == null || unit.trim().isEmpty() || price == null || price.compareTo(BigDecimal.ZERO) <= 0 || leadTimeDays < 0) {
            return false;
        }
        return supplierMaterialDAO.updateCatalogItemFull(supplierId, materialId, materialCode.trim(), materialName.trim(), unit.trim(), weight, description != null ? description.trim() : "", price, leadTimeDays, keepImageIds, newImageFiles);
    }
}
