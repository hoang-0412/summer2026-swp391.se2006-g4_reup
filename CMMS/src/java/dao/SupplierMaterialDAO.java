package dao;

import config.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ImageData;
import model.Material;
import model.Supplier;
import model.SupplierMaterial;
import model.UploadedFile;

public class SupplierMaterialDAO extends DBContext {

    public List<SupplierMaterial> getByMaterialId(int materialId) {
        List<SupplierMaterial> list = new ArrayList<>();

        String sql = """
            SELECT
                sm.supplier_id,
                sm.material_id,
                sm.supplier_price,
                sm.lead_time_days,
                s.company_name,
                s.contact_person,
                s.email,
                s.phone,
                s.address,
                s.status,
                m.material_name
            FROM SupplierMaterials sm
            JOIN Suppliers s ON sm.supplier_id = s.supplier_id
            JOIN Materials m ON sm.material_id = m.material_id
            WHERE sm.material_id = ?
              AND s.status = 'ACTIVE'
            ORDER BY sm.supplier_price ASC
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, materialId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Supplier supplier = new Supplier();
                    supplier.setSupplierId(rs.getInt("supplier_id"));
                    supplier.setCompanyName(rs.getString("company_name"));
                    supplier.setContactPerson(rs.getString("contact_person"));
                    supplier.setEmail(rs.getString("email"));
                    supplier.setPhone(rs.getString("phone"));
                    supplier.setAddress(rs.getString("address"));
                    supplier.setStatus(rs.getString("status"));

                    Material material = new Material(rs.getInt("material_id"), rs.getString("material_name"));

                    SupplierMaterial sm = new SupplierMaterial();
                    sm.setSupplier(supplier);
                    sm.setMaterial(material);
                    sm.setSupplierPrice(rs.getBigDecimal("supplier_price"));
                    sm.setLeadTimeDays(rs.getInt("lead_time_days"));

                    list.add(sm);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    
    private List<Integer> getItemImageIds(int supplierId, int materialId, Connection conn) {
    List<Integer> list = new ArrayList<>();
    String sql = "SELECT image_id FROM SupplierMaterialImages WHERE supplier_id = ? AND material_id = ? ORDER BY image_id ASC";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, supplierId);
        ps.setInt(2, materialId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getInt("image_id"));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

    public List<SupplierMaterial> getSupplierCatalog(int supplierId, String keyword) {
        return getSupplierCatalog(supplierId, keyword, "");
    }

    public List<SupplierMaterial> getSupplierCatalog(int supplierId, String keyword, String sort) {
        List<SupplierMaterial> list = new ArrayList<>();
        String cleanKeyword = keyword == null ? "" : keyword.trim().replace("#", "");
        boolean isNumeric = cleanKeyword.matches("\\d+");

        String orderBy = "ORDER BY m.material_name ASC";
        if ("price_asc".equalsIgnoreCase(sort)) {
            orderBy = "ORDER BY sm.supplier_price ASC, m.material_name ASC";
        } else if ("price_desc".equalsIgnoreCase(sort)) {
            orderBy = "ORDER BY sm.supplier_price DESC, m.material_name ASC";
        }

        String sql;
        if (cleanKeyword.isEmpty()) {
            sql = "SELECT sm.supplier_id, sm.material_id, sm.supplier_price, sm.lead_time_days, sm.weight, "
                + "       m.material_name, ISNULL(sm.unit, N'Cái') AS unit "
                + "FROM SupplierMaterials sm JOIN Materials m ON sm.material_id = m.material_id "
                + "WHERE sm.supplier_id = ? " + orderBy;
        } else if (isNumeric) {
            sql = "SELECT sm.supplier_id, sm.material_id, sm.supplier_price, sm.lead_time_days, sm.weight, "
                + "       m.material_name, ISNULL(sm.unit, N'Cái') AS unit "
                + "FROM SupplierMaterials sm JOIN Materials m ON sm.material_id = m.material_id "
                + "WHERE sm.supplier_id = ? AND m.material_id = ? " + orderBy;
        } else {
            sql = "SELECT sm.supplier_id, sm.material_id, sm.supplier_price, sm.lead_time_days, sm.weight, "
                + "       m.material_name, ISNULL(sm.unit, N'Cái') AS unit "
                + "FROM SupplierMaterials sm JOIN Materials m ON sm.material_id = m.material_id "
                + "WHERE sm.supplier_id = ? AND (m.material_name LIKE ? OR m.material_code LIKE ?) " + orderBy;
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            if (!cleanKeyword.isEmpty()) {
                if (isNumeric) {
                    ps.setInt(2, Integer.parseInt(cleanKeyword));
                } else {
                    ps.setString(2, "%" + cleanKeyword + "%");
                    ps.setString(3, "%" + cleanKeyword + "%");
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SupplierMaterial sm = new SupplierMaterial();
                    Supplier s = new Supplier();
                    s.setSupplierId(supplierId);
                    sm.setSupplier(s);

                    Material m = new Material(rs.getInt("material_id"), rs.getString("material_name"), rs.getString("unit"));
                    sm.setMaterial(m);
                    sm.setUnit(rs.getString("unit"));
                    sm.setWeight(rs.getBigDecimal("weight"));
                    sm.setSupplierPrice(rs.getBigDecimal("supplier_price"));
                    sm.setLeadTimeDays(rs.getInt("lead_time_days"));

                    // Fetch image IDs and build servlet URLs
                    sm.setImageIds(getItemImageIds(supplierId, m.getId(), conn));

                    list.add(sm);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<String> getItemImages(int supplierId, int materialId, Connection conn) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT image_id FROM SupplierMaterialImages WHERE supplier_id = ? AND material_id = ? ORDER BY image_id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            ps.setInt(2, materialId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add("/CMMS/image-serve?id=" + rs.getInt("image_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Material> getAvailableMaterialsPool(int supplierId, String keyword) {
        List<Material> list = new ArrayList<>();
        String cleanKeyword = keyword == null ? "" : keyword.trim().replace("#", "");
        boolean isNumeric = cleanKeyword.matches("\\d+");

        String sql;
        if (cleanKeyword.isEmpty()) {
            sql = """
                SELECT m.material_id, m.material_name, N'Cái' AS unit
                FROM Materials m
                WHERE m.status = 'ACTIVE'
                  AND m.material_id NOT IN (
                      SELECT sm.material_id FROM SupplierMaterials sm WHERE sm.supplier_id = ?
                  )
                ORDER BY m.material_name ASC
            """;
        } else if (isNumeric) {
            sql = """
                SELECT m.material_id, m.material_name, N'Cái' AS unit
                FROM Materials m
                WHERE m.status = 'ACTIVE'
                  AND m.material_id NOT IN (
                      SELECT sm.material_id FROM SupplierMaterials sm WHERE sm.supplier_id = ?
                  )
                  AND m.material_id = ?
                ORDER BY m.material_name ASC
            """;
        } else {
            sql = """
                SELECT m.material_id, m.material_name, N'Cái' AS unit
                FROM Materials m
                WHERE m.status = 'ACTIVE'
                  AND m.material_id NOT IN (
                      SELECT sm.material_id FROM SupplierMaterials sm WHERE sm.supplier_id = ?
                  )
                  AND (m.material_name LIKE ? OR m.material_code LIKE ?)
                ORDER BY m.material_name ASC
            """;
        }

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            if (!cleanKeyword.isEmpty()) {
                if (isNumeric) {
                    ps.setInt(2, Integer.parseInt(cleanKeyword));
                } else {
                    ps.setString(2, "%" + cleanKeyword + "%");
                    ps.setString(3, "%" + cleanKeyword + "%");
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Material(rs.getInt("material_id"), rs.getString("material_name"), rs.getString("unit")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addMaterialToCatalog(int supplierId, int materialId, java.math.BigDecimal price, int leadTimeDays, List<UploadedFile> imageFiles) {
        String insertMaterial = "INSERT INTO SupplierMaterials (supplier_id, material_id, supplier_price, lead_time_days) VALUES (?, ?, ?, ?)";
        String insertImage = "INSERT INTO SupplierMaterialImages (supplier_id, material_id, image_data, content_type) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psMat = conn.prepareStatement(insertMaterial)) {
                psMat.setInt(1, supplierId);
                psMat.setInt(2, materialId);
                psMat.setBigDecimal(3, price);
                psMat.setInt(4, leadTimeDays);
                psMat.executeUpdate();
            }

            if (imageFiles != null && !imageFiles.isEmpty()) {
                try (PreparedStatement psImg = conn.prepareStatement(insertImage)) {
                    for (UploadedFile file : imageFiles) {
                        if (file != null && file.getData() != null && file.getData().length > 0) {
                            psImg.setInt(1, supplierId);
                            psImg.setInt(2, materialId);
                            psImg.setBytes(3, file.getData());
                            psImg.setString(4, file.getContentType());
                            psImg.addBatch();
                        }
                    }
                    psImg.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public boolean updateCatalogItem(int supplierId, int materialId, java.math.BigDecimal price, int leadTimeDays, List<Integer> keepImageIds, List<UploadedFile> newImageFiles) {
        String updateMaterial = "UPDATE SupplierMaterials SET supplier_price = ?, lead_time_days = ? WHERE supplier_id = ? AND material_id = ?";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // 1. Update price and lead time
            try (PreparedStatement psMat = conn.prepareStatement(updateMaterial)) {
                psMat.setBigDecimal(1, price);
                psMat.setInt(2, leadTimeDays);
                psMat.setInt(3, supplierId);
                psMat.setInt(4, materialId);
                psMat.executeUpdate();
            }
            // Xóa các ảnh cũ không được giữ lại (nếu keepImageIds != null)
            if (keepImageIds != null) {
                StringBuilder deleteSql = new StringBuilder("DELETE FROM SupplierMaterialImages WHERE supplier_id = ? AND material_id = ?");
                if (!keepImageIds.isEmpty()) {
                    deleteSql.append(" AND image_id NOT IN (");
                    for (int i = 0; i < keepImageIds.size(); i++) {
                        deleteSql.append(i == 0 ? "?" : ", ?");
                    }
                    deleteSql.append(")");
                }
                try (PreparedStatement psDel = conn.prepareStatement(deleteSql.toString())) {
                    psDel.setInt(1, supplierId);
                    psDel.setInt(2, materialId);
                    if (!keepImageIds.isEmpty()) {
                        for (int i = 0; i < keepImageIds.size(); i++) {
                            psDel.setInt(3 + i, keepImageIds.get(i));
                        }
                    }
                    psDel.executeUpdate();
                }
            }

            // Insert các ảnh mới upload
            if (newImageFiles != null && !newImageFiles.isEmpty()) {
                String insertImage = "INSERT INTO SupplierMaterialImages (supplier_id, material_id, image_data, content_type) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psImg = conn.prepareStatement(insertImage)) {
                    for (UploadedFile file : newImageFiles) {
                        if (file != null && file.getData() != null && file.getData().length > 0) {
                            psImg.setInt(1, supplierId);
                            psImg.setInt(2, materialId);
                            psImg.setBytes(3, file.getData());
                            psImg.setString(4, file.getContentType());
                            psImg.addBatch();
                        }
                    }
                    psImg.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public boolean removeMaterialFromCatalog(int supplierId, int materialId) {

        // Kiểm tra các bảng nghiệp vụ có tham chiếu (ngoài Inventory – xử lý riêng)
        String checkBusinessRefs = "SELECT ("
                + "(SELECT COUNT(*) FROM PurchaseOrderItems  WHERE material_id = ?) + "
                + "(SELECT COUNT(*) FROM ExportRequestItems  WHERE material_id = ?) + "
                + "(SELECT COUNT(*) FROM ImportReceiptItems  WHERE material_id = ?) + "
                + "(SELECT COUNT(*) FROM ImportRequestItems  WHERE material_id = ?) + "
                + "(SELECT COUNT(*) FROM SupplierMaterials   WHERE material_id = ? AND supplier_id <> ?)"
                + ") AS ref_count";

        // Kiểm tra Inventory riêng: quantity > 0 thì đang có hàng thực sự, không được xóa
        String checkInventoryStock = "SELECT ISNULL(SUM(quantity), -1) AS total_qty "
                + "FROM Inventory WHERE material_id = ?";

        String deleteSupplierMaterial = "DELETE FROM SupplierMaterials WHERE supplier_id = ? AND material_id = ?";
        String deleteInventory = "DELETE FROM Inventory WHERE material_id = ? AND quantity = 0";
        String deleteMaterial = "DELETE FROM Materials WHERE material_id = ?";

        Connection conn = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // Bước 1a: Kiểm tra các bảng nghiệp vụ (PO, Export, Import, Supplier khác)
            boolean hasBusinessRefs;
            try (PreparedStatement ps = conn.prepareStatement(checkBusinessRefs)) {
                ps.setInt(1, materialId);
                ps.setInt(2, materialId);
                ps.setInt(3, materialId);
                ps.setInt(4, materialId);
                ps.setInt(5, materialId);
                ps.setInt(6, supplierId);
                try (ResultSet rs = ps.executeQuery()) {
                    hasBusinessRefs = rs.next() && rs.getInt("ref_count") > 0;
                }
            }

            // Bước 1b: Kiểm tra Inventory – phân biệt 3 trường hợp:
            //   total_qty == -1  : không có record Inventory  → được xóa Materials
            //   total_qty == 0   : có record nhưng tồn kho rỗng  → xóa Inventory rồi xóa Materials
            //   total_qty > 0    : đang có hàng thực sự         → giữ lại Materials
            double totalQty;
            try (PreparedStatement ps = conn.prepareStatement(checkInventoryStock)) {
                ps.setInt(1, materialId);
                try (ResultSet rs = ps.executeQuery()) {
                    totalQty = rs.next() ? rs.getDouble("total_qty") : -1;
                }
            }

            boolean canDeleteMaterial = !hasBusinessRefs && totalQty <= 0;
            boolean hasEmptyInventory = totalQty == 0;

            // Bước 2: Xóa khỏi SupplierMaterials
            // (ON DELETE CASCADE tự xóa SupplierMaterialImages liên quan)
            int rowsDeleted;
            try (PreparedStatement psDel = conn.prepareStatement(deleteSupplierMaterial)) {
                psDel.setInt(1, supplierId);
                psDel.setInt(2, materialId);
                rowsDeleted = psDel.executeUpdate();
            }

            if (rowsDeleted == 0) {
                conn.rollback();
                return false;
            }

            // Bước 3: Nếu được phép xóa Materials
            if (canDeleteMaterial) {
                // 3a. Xóa Inventory rỗng trước (nếu có) – vì có FK Inventory → Materials
                if (hasEmptyInventory) {
                    try (PreparedStatement psInv = conn.prepareStatement(deleteInventory)) {
                        psInv.setInt(1, materialId);
                        psInv.executeUpdate();
                    }
                }
                // 3b. Xóa Materials
                try (PreparedStatement psMat = conn.prepareStatement(deleteMaterial)) {
                    psMat.setInt(1, materialId);
                    psMat.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {

            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<String> getAllUnits() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT unit_name FROM Units WHERE unit_name IS NOT NULL AND unit_name <> '' ORDER BY unit_name ASC";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("unit_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addNewMaterialToCatalog(int supplierId, String materialCode, String materialName, String unit, java.math.BigDecimal weight, String description, java.math.BigDecimal price, int leadTimeDays, List<UploadedFile> imageFiles) {
        String insertMaterial = "INSERT INTO Materials (category_id, material_code, material_name, description, price, min_stock, max_stock, status, created_at, updated_at) VALUES (1, ?, ?, ?, ?, 10, 1000, 'ACTIVE', GETDATE(), GETDATE())";
        String insertSupplierMaterial = "INSERT INTO SupplierMaterials (supplier_id, material_id, supplier_price, lead_time_days, unit, weight) VALUES (?, ?, ?, ?, ?, ?)";
        String insertImage = "INSERT INTO SupplierMaterialImages (supplier_id, material_id, image_data, content_type) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement psMat = null;
        PreparedStatement psSup = null;
        ResultSet rsGen = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // Check if material_code already exists
            int materialId = -1;
            String checkSql = "SELECT material_id FROM Materials WHERE material_code = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setString(1, materialCode);
                try (ResultSet rsCheck = psCheck.executeQuery()) {
                    if (rsCheck.next()) {
                        materialId = rsCheck.getInt("material_id");
                    }
                }
            }

            if (materialId == -1) {
                // Insert new material
                psMat = conn.prepareStatement(insertMaterial, Statement.RETURN_GENERATED_KEYS);
                psMat.setString(1, materialCode);
                psMat.setString(2, materialName);
                psMat.setString(3, description);
                psMat.setBigDecimal(4, price);
                int affectedRows = psMat.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating material failed, no rows affected.");
                }

                rsGen = psMat.getGeneratedKeys();
                if (rsGen.next()) {
                    materialId = rsGen.getInt(1);
                } else {
                    throw new SQLException("Creating material failed, no ID obtained.");
                }
            }

            // Now insert into SupplierMaterials
            psSup = conn.prepareStatement(insertSupplierMaterial);
            psSup.setInt(1, supplierId);
            psSup.setInt(2, materialId);
            psSup.setBigDecimal(3, price);
            psSup.setInt(4, leadTimeDays);
            psSup.setString(5, unit);
            psSup.setBigDecimal(6, weight);
            psSup.executeUpdate();

            // Insert images
            if (imageFiles != null && !imageFiles.isEmpty()) {
                try (PreparedStatement psImg = conn.prepareStatement(insertImage)) {
                    for (UploadedFile file : imageFiles) {
                        if (file != null && file.getData() != null && file.getData().length > 0) {
                            psImg.setInt(1, supplierId);
                            psImg.setInt(2, materialId);
                            psImg.setBytes(3, file.getData());
                            psImg.setString(4, file.getContentType());
                            psImg.addBatch();
                        }
                    }
                    psImg.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (rsGen != null) {
                    rsGen.close();
                }
                if (psMat != null) {
                    psMat.close();
                }
                if (psSup != null) {
                    psSup.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public SupplierMaterial getSupplierMaterialDetail(int supplierId, int materialId) {
        String sql = "SELECT sm.supplier_id, sm.material_id, sm.supplier_price, sm.lead_time_days, sm.weight, ISNULL(sm.unit, N'Cái') AS unit, "
                + "m.material_name, m.material_code, m.description, c.category_name "
                + "FROM SupplierMaterials sm "
                + "JOIN Materials m ON sm.material_id = m.material_id "
                + "LEFT JOIN Categories c ON m.category_id = c.category_id "
                + "WHERE sm.supplier_id = ? AND sm.material_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            ps.setInt(2, materialId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SupplierMaterial sm = new SupplierMaterial();
                    Supplier s = new Supplier();
                    s.setSupplierId(supplierId);
                    sm.setSupplier(s);

                    Material m = new Material(rs.getInt("material_id"), rs.getString("material_name"), rs.getString("unit"));
                    m.setMaterialCode(rs.getString("material_code"));
                    m.setDescription(rs.getString("description"));
                    m.setCategoryName(rs.getString("category_name"));

                    sm.setMaterial(m);
                    sm.setUnit(rs.getString("unit"));
                    sm.setWeight(rs.getBigDecimal("weight"));
                    sm.setSupplierPrice(rs.getBigDecimal("supplier_price"));
                    sm.setLeadTimeDays(rs.getInt("lead_time_days"));

                    // Fetch image IDs
                    sm.setImageIds(getItemImageIds(supplierId, materialId, conn));

                    return sm;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateCatalogItemFull(int supplierId, int materialId, String materialCode, String materialName, String unit, java.math.BigDecimal weight, String description, java.math.BigDecimal price, int leadTimeDays, List<Integer> keepImageIds, List<UploadedFile> newImageFiles) {
        String updateMat = "UPDATE Materials SET material_code = ?, material_name = ?, description = ? WHERE material_id = ?";
        String updateSup = "UPDATE SupplierMaterials SET supplier_price = ?, lead_time_days = ?, unit = ?, weight = ? WHERE supplier_id = ? AND material_id = ?";
        Connection conn = null;
        PreparedStatement psMat = null;
        PreparedStatement psSup = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // 1. Update Materials
            psMat = conn.prepareStatement(updateMat);
            psMat.setString(1, materialCode);
            psMat.setString(2, materialName);
            psMat.setString(3, description);
            psMat.setInt(4, materialId);
            psMat.executeUpdate();

            // 2. Update SupplierMaterials
            psSup = conn.prepareStatement(updateSup);
            psSup.setBigDecimal(1, price);
            psSup.setInt(2, leadTimeDays);
            psSup.setString(3, unit);
            psSup.setBigDecimal(4, weight);
            psSup.setInt(5, supplierId);
            psSup.setInt(6, materialId);
            psSup.executeUpdate();

            // Xóa các ảnh cũ không được giữ lại
            if (keepImageIds != null) {
                StringBuilder deleteSql = new StringBuilder("DELETE FROM SupplierMaterialImages WHERE supplier_id = ? AND material_id = ?");
                if (!keepImageIds.isEmpty()) {
                    deleteSql.append(" AND image_id NOT IN (");
                    for (int i = 0; i < keepImageIds.size(); i++) {
                        deleteSql.append(i == 0 ? "?" : ", ?");
                    }
                    deleteSql.append(")");
                }
                try (PreparedStatement psDel = conn.prepareStatement(deleteSql.toString())) {
                    psDel.setInt(1, supplierId);
                    psDel.setInt(2, materialId);
                    if (!keepImageIds.isEmpty()) {
                        for (int i = 0; i < keepImageIds.size(); i++) {
                            psDel.setInt(3 + i, keepImageIds.get(i));
                        }
                    }
                    psDel.executeUpdate();
                }
            }

            // 4. Insert các ảnh mới upload
            if (newImageFiles != null && !newImageFiles.isEmpty()) {
                String insertImg = "INSERT INTO SupplierMaterialImages (supplier_id, material_id, image_data, content_type) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psIns = conn.prepareStatement(insertImg)) {
                    for (UploadedFile file : newImageFiles) {
                        if (file != null && file.getData() != null && file.getData().length > 0) {
                            psIns.setInt(1, supplierId);
                            psIns.setInt(2, materialId);
                            psIns.setBytes(3, file.getData());
                            psIns.setString(4, file.getContentType());
                            psIns.addBatch();
                        }
                    }
                    psIns.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (psMat != null) {
                    psMat.close();
                }
                if (psSup != null) {
                    psSup.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Retrieves a single image's binary data by image_id. Used by ImageServlet
     * to serve images.
     */
    public ImageData getImageById(int imageId) {
        String sql = "SELECT image_data, content_type FROM SupplierMaterialImages WHERE image_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, imageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ImageData(rs.getBytes("image_data"), rs.getString("content_type"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===================== PRIVATE HELPERS =====================
    /**
     * Inserts image binary data into SupplierMaterialImages.
     */
    private void insertImages(Connection conn, int supplierId, int materialId, List<ImageData> images) throws SQLException {
        if (images == null || images.isEmpty()) {
            return;
        }
        String insertImage = "INSERT INTO SupplierMaterialImages (supplier_id, material_id, created_at, image_data, content_type) VALUES (?, ?, GETDATE(), ?, ?)";
        try (PreparedStatement psImg = conn.prepareStatement(insertImage)) {
            for (ImageData img : images) {
                if (img != null && img.getData() != null && img.getData().length > 0) {
                    psImg.setInt(1, supplierId);
                    psImg.setInt(2, materialId);
                    psImg.setBytes(3, img.getData());
                    psImg.setString(4, img.getContentType());
                    psImg.addBatch();
                }
            }
            psImg.executeBatch();
        }
    }

    /**
     * Deletes images that are NOT in the keepImageIds list for a given
     * supplier-material pair. If keepImageIds is null or empty, deletes ALL
     * images.
     */
    private void deleteRemovedImages(Connection conn, int supplierId, int materialId, List<Integer> keepImageIds) throws SQLException {
        if (keepImageIds == null || keepImageIds.isEmpty()) {
            // Delete all images for this supplier-material
            String deleteAll = "DELETE FROM SupplierMaterialImages WHERE supplier_id = ? AND material_id = ?";
            try (PreparedStatement psDel = conn.prepareStatement(deleteAll)) {
                psDel.setInt(1, supplierId);
                psDel.setInt(2, materialId);
                psDel.executeUpdate();
            }
        } else {
            // Delete only images whose IDs are NOT in the keep list
            StringBuilder sb = new StringBuilder();
            sb.append("DELETE FROM SupplierMaterialImages WHERE supplier_id = ? AND material_id = ? AND image_id NOT IN (");
            for (int i = 0; i < keepImageIds.size(); i++) {
                sb.append("?");
                if (i < keepImageIds.size() - 1) {
                    sb.append(",");
                }
            }
            sb.append(")");
            try (PreparedStatement psDel = conn.prepareStatement(sb.toString())) {
                psDel.setInt(1, supplierId);
                psDel.setInt(2, materialId);
                for (int i = 0; i < keepImageIds.size(); i++) {
                    psDel.setInt(3 + i, keepImageIds.get(i));
                }
                psDel.executeUpdate();
            }
        }
    }
}
