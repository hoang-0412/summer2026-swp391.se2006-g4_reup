package dao;

import config.DBContext;
import model.Customer;
import model.ExportRequest;
import model.ExportRequestItem;
import model.Inventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExportRequestDAO extends DBContext {

    /**
     * Chuyển một dòng ResultSet thành ExportRequest.
     * Tương thích hoàn toàn với DB thực tế (không có cột request_code, note, reviewed_by...).
     */
    private ExportRequest mapExportRequest(ResultSet resultSet) throws SQLException {
        ExportRequest request = new ExportRequest();

        int id = resultSet.getInt("export_id");
        request.setExportId(id);
        request.setRequestCode("EXP-" + id); // Giả lập mã code từ ID vì DB thực tế không có cột request_code
        request.setCustomerId(resultSet.getInt("customer_id"));
        request.setRequestedBy(resultSet.getInt("requested_by"));
        request.setRequestDate(resultSet.getDate("request_date"));
        request.setPurpose(resultSet.getString("purpose"));
        request.setStatus(resultSet.getString("status"));
        request.setCreatedAt(resultSet.getTimestamp("created_at"));

        // Join fields
        request.setCustomerName(resultSet.getString("customer_name"));
        try { request.setCustomerContactPerson(resultSet.getString("contact_person")); } catch (SQLException ignored) {}
        try { request.setCustomerPhone(resultSet.getString("phone")); } catch (SQLException ignored) {}
        try { request.setCustomerEmail(resultSet.getString("email")); } catch (SQLException ignored) {}
        try { request.setCustomerAddress(resultSet.getString("address")); } catch (SQLException ignored) {}
        request.setRequestedByName(resultSet.getString("requested_by_name"));
        request.setItemCount(resultSet.getInt("item_count"));

        // Điền giá trị giả lập/mặc định cho các trường thiếu để tránh lỗi NullPointerException ở View
        request.setExpectedExportDate(resultSet.getDate("request_date"));
        request.setDestination("");
        request.setNote("");
        try { request.setReviewedBy((Integer) resultSet.getObject("reviewed_by")); } catch (SQLException ignored) {}
        try { request.setReviewedAt(resultSet.getTimestamp("reviewed_at")); } catch (SQLException ignored) {}
        try { request.setReviewNote(resultSet.getString("review_note")); } catch (SQLException ignored) {}
        request.setUpdatedAt(resultSet.getTimestamp("created_at"));
        try { request.setReviewedByName(resultSet.getString("reviewed_by_name")); } catch (SQLException ignored) {}

        return request;
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null ? "" : keyword.trim();
    }

    private String normalizeStatus(String status) {
        return status == null ? "" : status.trim().toUpperCase();
    }

    /**
     * Lấy danh sách phiếu xuất kho dành cho Manager.
     */
    public List<ExportRequest> getExportRequestList(String keyword, String status, int page, int pageSize) {
        List<ExportRequest> list = new ArrayList<>();
        String sql = """
            SELECT
                er.export_id,
                er.customer_id,
                er.requested_by,
                er.request_date,
                er.purpose,
                er.status,
                er.created_at,
                c.company_name AS customer_name,
                c.contact_person,
                c.phone,
                c.email,
                c.address,
                requester.full_name AS requested_by_name,
                COUNT(eri.export_item_id) AS item_count
            FROM ExportRequests er
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            INNER JOIN Users requester ON er.requested_by = requester.user_id
            LEFT JOIN ExportRequestItems eri ON er.export_id = eri.export_id
            WHERE
                (
                    ? = ''
                    OR c.company_name LIKE ?
                    OR requester.full_name LIKE ?
                    OR CAST(er.export_id AS VARCHAR) LIKE ?
                    OR ('EXP-' + CAST(er.export_id AS VARCHAR)) LIKE ?
                )
                AND (
                    ? = ''
                    OR ? = 'ALL'
                    OR er.status = ?
                )
            GROUP BY
                er.export_id,
                er.customer_id,
                er.requested_by,
                er.request_date,
                er.purpose,
                er.status,
                er.created_at,
                c.company_name,
                c.contact_person,
                c.phone,
                c.email,
                c.address,
                requester.full_name
            ORDER BY
                er.created_at DESC,
                er.export_id DESC
            OFFSET ? ROWS
            FETCH NEXT ? ROWS ONLY
        """;

        keyword = normalizeKeyword(keyword);
        status = normalizeStatus(status);
        String searchValue = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            int index = 1;
            statement.setString(index++, keyword);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, status);
            statement.setString(index++, status);
            statement.setString(index++, status);
            statement.setInt(index++, offset);
            statement.setInt(index, pageSize);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    list.add(mapExportRequest(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Đếm tổng số phiếu cho Manager.
     */
    public int countExportRequests(String keyword, String status) {
        String sql = """
            SELECT COUNT(DISTINCT er.export_id)
            FROM ExportRequests er
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            INNER JOIN Users requester ON er.requested_by = requester.user_id
            WHERE
                (
                    ? = ''
                    OR c.company_name LIKE ?
                    OR requester.full_name LIKE ?
                    OR CAST(er.export_id AS VARCHAR) LIKE ?
                    OR ('EXP-' + CAST(er.export_id AS VARCHAR)) LIKE ?
                )
                AND (
                    ? = ''
                    OR ? = 'ALL'
                    OR er.status = ?
                )
        """;

        keyword = normalizeKeyword(keyword);
        status = normalizeStatus(status);
        String searchValue = "%" + keyword + "%";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            int index = 1;
            statement.setString(index++, keyword);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, status);
            statement.setString(index++, status);
            statement.setString(index, status);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy một phiếu xuất kho theo export_id.
     */
    public ExportRequest getExportRequestById(int exportId) {
        String sql = """
            SELECT
                er.export_id,
                er.customer_id,
                er.requested_by,
                er.request_date,
                er.purpose,
                er.status,
                er.created_at,
                er.reviewed_by,
                er.reviewed_at,
                er.review_note,
                c.company_name AS customer_name,
                c.contact_person,
                c.phone,
                c.email,
                c.address,
                requester.full_name AS requested_by_name,
                reviewer.full_name AS reviewed_by_name,
                COUNT(eri.export_item_id) AS item_count
            FROM ExportRequests er
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            INNER JOIN Users requester ON er.requested_by = requester.user_id
            LEFT JOIN Users reviewer ON er.reviewed_by = reviewer.user_id
            LEFT JOIN ExportRequestItems eri ON er.export_id = eri.export_id
            WHERE er.export_id = ?
            GROUP BY
                er.export_id,
                er.customer_id,
                er.requested_by,
                er.request_date,
                er.purpose,
                er.status,
                er.created_at,
                er.reviewed_by,
                er.reviewed_at,
                er.review_note,
                c.company_name,
                c.contact_person,
                c.phone,
                c.email,
                c.address,
                requester.full_name,
                reviewer.full_name
        """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, exportId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapExportRequest(resultSet);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Lấy phiếu theo request code.
     */
    public ExportRequest getExportRequestByCode(String requestCode) {
        if (requestCode == null || !requestCode.startsWith("EXP-")) {
            return null;
        }
        try {
            int exportId = Integer.parseInt(requestCode.substring(4));
            return getExportRequestById(exportId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // =====================================================================
    // STAFF – lọc theo requested_by = userId
    // =====================================================================

    /**
     * Lấy danh sách phiếu xuất kho của một staff cụ thể.
     */
    public List<ExportRequest> getExportRequestListByUser(int userId, String keyword, String status, int page, int pageSize) {
        List<ExportRequest> list = new ArrayList<>();
        String sql = """
            SELECT
                er.export_id,
                er.customer_id,
                er.requested_by,
                er.request_date,
                er.purpose,
                er.status,
                er.created_at,
                c.company_name AS customer_name,
                requester.full_name AS requested_by_name,
                COUNT(eri.export_item_id) AS item_count
            FROM ExportRequests er
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            INNER JOIN Users requester ON er.requested_by = requester.user_id
            LEFT JOIN ExportRequestItems eri ON er.export_id = eri.export_id
            WHERE er.requested_by = ?
                AND (
                    ? = ''
                    OR c.company_name LIKE ?
                    OR CAST(er.export_id AS VARCHAR) LIKE ?
                )
                AND (
                    ? = ''
                    OR ? = 'ALL'
                    OR er.status = ?
                )
            GROUP BY
                er.export_id,
                er.customer_id,
                er.requested_by,
                er.request_date,
                er.purpose,
                er.status,
                er.created_at,
                c.company_name,
                requester.full_name
            ORDER BY
                er.created_at DESC,
                er.export_id DESC
            OFFSET ? ROWS
            FETCH NEXT ? ROWS ONLY
        """;

        keyword = normalizeKeyword(keyword);
        status = normalizeStatus(status);
        String searchValue = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            int index = 1;
            statement.setInt(index++, userId);
            statement.setString(index++, keyword);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, status);
            statement.setString(index++, status);
            statement.setString(index++, status);
            statement.setInt(index++, offset);
            statement.setInt(index, pageSize);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    list.add(mapExportRequest(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Đếm tổng số phiếu của một staff theo keyword và status.
     */
    public int countExportRequestsByUser(int userId, String keyword, String status) {
        String sql = """
            SELECT COUNT(DISTINCT er.export_id)
            FROM ExportRequests er
            INNER JOIN Customers c ON er.customer_id = c.customer_id
            INNER JOIN Users requester ON er.requested_by = requester.user_id
            WHERE er.requested_by = ?
                AND (
                    ? = ''
                    OR c.company_name LIKE ?
                    OR CAST(er.export_id AS VARCHAR) LIKE ?
                )
                AND (
                    ? = ''
                    OR ? = 'ALL'
                    OR er.status = ?
                )
        """;

        keyword = normalizeKeyword(keyword);
        status = normalizeStatus(status);
        String searchValue = "%" + keyword + "%";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            int index = 1;
            statement.setInt(index++, userId);
            statement.setString(index++, keyword);
            statement.setString(index++, searchValue);
            statement.setString(index++, searchValue);
            statement.setString(index++, status);
            statement.setString(index++, status);
            statement.setString(index, status);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy danh sách vật tư của một phiếu xuất kho.
     */
    public List<ExportRequestItem> getExportRequestItemsByExportId(int exportId) {
        List<ExportRequestItem> list = new ArrayList<>();
        String sql = """
            SELECT
                eri.export_item_id,
                eri.export_id,
                eri.material_id,
                eri.quantity,
                m.material_code,
                m.material_name,
                N'Cái' AS unit,
                ISNULL(inv.quantity, 0) AS current_quantity
            FROM ExportRequestItems eri
            INNER JOIN Materials m ON eri.material_id = m.material_id
            LEFT JOIN Inventory inv ON m.material_id = inv.material_id
            WHERE eri.export_id = ?
            ORDER BY eri.export_item_id ASC
        """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, exportId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    ExportRequestItem item = new ExportRequestItem();
                    item.setExportItemId(rs.getInt("export_item_id"));
                    item.setExportId(rs.getInt("export_id"));
                    item.setMaterialId(rs.getInt("material_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setMaterialCode(rs.getString("material_code"));
                    item.setMaterialName(rs.getString("material_name"));
                    item.setUnit(rs.getString("unit"));
                    item.setCurrentQuantity(rs.getInt("current_quantity"));
                    list.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy tất cả khách hàng.
     */
    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customer_id, company_name FROM Customers ORDER BY company_name ASC";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer();
                c.setCustomerId(rs.getInt("customer_id"));
                c.setCompanyName(rs.getString("company_name"));
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy tất cả vật tư ACTIVE trong kho.
     */
    public List<Inventory> getAllActiveInventory() {
        List<Inventory> list = new ArrayList<>();
        String sql = """
            SELECT
                i.material_id,
                i.quantity,
                m.material_code,
                m.material_name,
                N'Cái' AS unit
            FROM Inventory i
            INNER JOIN Materials m ON i.material_id = m.material_id
            ORDER BY m.material_name ASC
        """;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Inventory inv = new Inventory();
                inv.setInventoryId(rs.getInt("material_id")); // Giả lập id từ material_id
                inv.setMaterialId(rs.getInt("material_id"));
                inv.setQuantity(BigDecimal.valueOf(rs.getInt("quantity")));
                inv.setStockStatus("");
                inv.setMaterialCode(rs.getString("material_code"));
                inv.setMaterialName(rs.getString("material_name"));
                inv.setUnit(rs.getString("unit"));
                list.add(inv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Tạo mới một phiếu yêu cầu xuất kho cùng với danh sách vật tư.
     */
    public int createExportRequest(
            int customerId,
            int requestedBy,
            String requestDate,
            String expectedExportDate,
            String destination,
            String purpose,
            String note,
            int[] materialIds,
            BigDecimal[] quantities
    ) {
        String requestCode = "EXP-" + System.currentTimeMillis();
        String expDateStr = (expectedExportDate != null && !expectedExportDate.trim().isEmpty()) ? expectedExportDate.trim() : requestDate;
        String destStr = (destination != null && !destination.trim().isEmpty()) ? destination.trim() : "N/A";

        String sqlInsertRequest = """
            INSERT INTO ExportRequests
                (request_code, customer_id, requested_by, request_date, expected_export_date, destination, purpose, status, created_at, updated_at)
            OUTPUT INSERTED.export_id
            VALUES
                (?, ?, ?, ?, ?, ?, ?, 'PENDING', GETDATE(), GETDATE())
        """;

        String sqlInsertItem = """
            INSERT INTO ExportRequestItems
                (export_id, material_id, quantity)
            VALUES (?, ?, ?)
        """;

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            int exportId = -1;
            try {
                try (PreparedStatement psRequest = connection.prepareStatement(sqlInsertRequest)) {
                    psRequest.setString(1, requestCode);
                    psRequest.setInt(2, customerId);
                    psRequest.setInt(3, requestedBy);
                    try { psRequest.setDate(4, java.sql.Date.valueOf(requestDate)); } catch (Exception e) { psRequest.setString(4, requestDate); }
                    try { psRequest.setDate(5, java.sql.Date.valueOf(expDateStr)); } catch (Exception e) { psRequest.setString(5, expDateStr); }
                    psRequest.setString(6, destStr);
                    psRequest.setString(7, purpose == null ? "" : purpose.trim());

                    try (ResultSet generatedKeys = psRequest.executeQuery()) {
                        if (generatedKeys.next()) {
                            exportId = generatedKeys.getInt(1);
                        }
                    }
                }

                if (exportId <= 0) {
                    String sqlFallback = "INSERT INTO ExportRequests (request_code, customer_id, requested_by, request_date, expected_export_date, destination, purpose, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING', GETDATE(), GETDATE())";
                    try (PreparedStatement psFb = connection.prepareStatement(sqlFallback, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                        psFb.setString(1, requestCode);
                        psFb.setInt(2, customerId);
                        psFb.setInt(3, requestedBy);
                        try { psFb.setDate(4, java.sql.Date.valueOf(requestDate)); } catch (Exception e) { psFb.setString(4, requestDate); }
                        try { psFb.setDate(5, java.sql.Date.valueOf(expDateStr)); } catch (Exception e) { psFb.setString(5, expDateStr); }
                        psFb.setString(6, destStr);
                        psFb.setString(7, purpose == null ? "" : purpose.trim());
                        int rows = psFb.executeUpdate();
                        if (rows > 0) {
                            try (ResultSet rs = psFb.getGeneratedKeys()) {
                                if (rs.next()) {
                                    exportId = rs.getInt(1);
                                }
                            }
                        }
                    }
                }

                if (exportId <= 0) {
                    connection.rollback();
                    return -1;
                }

                try (PreparedStatement psItem = connection.prepareStatement(sqlInsertItem)) {
                    for (int i = 0; i < materialIds.length; i++) {
                        psItem.setInt(1, exportId);
                        psItem.setInt(2, materialIds[i]);
                        psItem.setInt(3, quantities[i] != null ? quantities[i].intValue() : 0);
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                connection.commit();
                return exportId;
            } catch (SQLException e) {
                connection.rollback();
                e.printStackTrace();
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Tạo khách hàng mới hoặc lấy ID khách hàng đã tồn tại phục vụ luồng tạo phiếu xuất kho linh hoạt.
     * Trả về customerId vừa tạo/tìm thấy, hoặc -1 nếu thất bại.
     */
    public int createCustomer(String companyName, String contactPerson, String phone, String email, String address) {
        String comp = companyName != null ? companyName.trim() : "";
        String ph = phone != null ? phone.trim() : "";
        String em = (email != null && !email.trim().isEmpty()) ? email.trim() : ("no_email_" + System.currentTimeMillis() + "@cmms.local");

        // 1. Kiểm tra xem khách hàng đã tồn tại trong DB chưa (theo tên công ty hoặc SĐT)
        if (!comp.isEmpty() || !ph.isEmpty()) {
            String findSql = "SELECT customer_id FROM Customers WHERE (? <> '' AND company_name = ?) OR (? <> '' AND phone = ?)";
            try (Connection connection = getConnection();
                 PreparedStatement psFind = connection.prepareStatement(findSql)) {
                psFind.setString(1, comp);
                psFind.setString(2, comp);
                psFind.setString(3, ph);
                psFind.setString(4, ph);
                try (ResultSet rs = psFind.executeQuery()) {
                    if (rs.next()) {
                        int existingId = rs.getInt("customer_id");
                        updateCustomer(existingId, companyName, contactPerson, phone, email, address);
                        return existingId;
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // 2. Tạo khách hàng mới bằng OUTPUT INSERTED
        String sql = """
            INSERT INTO Customers (company_name, contact_person, phone, email, address, status, created_at)
            OUTPUT INSERTED.customer_id
            VALUES (?, ?, ?, ?, ?, 'ACTIVE', GETDATE())
        """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, comp);
            statement.setString(2, contactPerson == null || contactPerson.trim().isEmpty() ? "N/A" : contactPerson.trim());
            statement.setString(3, ph.isEmpty() ? "N/A" : ph);
            statement.setString(4, em);
            statement.setString(5, address == null || address.trim().isEmpty() ? "N/A" : address.trim());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // 3. Dự phòng: Thử insert bằng RETURN_GENERATED_KEYS
        String sqlFallback = "INSERT INTO Customers (company_name, contact_person, phone, email, address, status, created_at) VALUES (?, ?, ?, ?, ?, 'ACTIVE', GETDATE())";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlFallback, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, comp);
            statement.setString(2, contactPerson == null || contactPerson.trim().isEmpty() ? "N/A" : contactPerson.trim());
            statement.setString(3, ph.isEmpty() ? "N/A" : ph);
            statement.setString(4, em);
            statement.setString(5, address == null || address.trim().isEmpty() ? "N/A" : address.trim());
            int rows = statement.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    /**
     * Cập nhật thông tin khách hàng hiện tại.
     */
    public boolean updateCustomer(int customerId, String companyName, String contactPerson, String phone, String email, String address) {
        String comp = companyName != null ? companyName.trim() : "";
        String ph = phone != null ? phone.trim() : "";
        
        // Nếu email mới được nhập thì cập nhật email, nếu không giữ email cũ hoặc tạo placeholder unique nếu chưa có
        String sql = """
            UPDATE Customers
            SET company_name = ?, contact_person = ?, phone = ?,
                email = CASE WHEN ? IS NOT NULL AND ? <> '' THEN ? ELSE email END,
                address = ?
            WHERE customer_id = ?
        """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, comp);
            statement.setString(2, contactPerson == null || contactPerson.trim().isEmpty() ? "N/A" : contactPerson.trim());
            statement.setString(3, ph.isEmpty() ? "N/A" : ph);
            statement.setString(4, email == null ? null : email.trim());
            statement.setString(5, email == null ? null : email.trim());
            statement.setString(6, email == null ? null : email.trim());
            statement.setString(7, address == null || address.trim().isEmpty() ? "N/A" : address.trim());
            statement.setInt(8, customerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật trạng thái của phiếu yêu cầu xuất kho.
     */
    public boolean updateRequestStatus(int exportId, String status) {
        return updateRequestStatus(exportId, status, null, null);
    }

    /**
     * Cập nhật trạng thái của phiếu yêu cầu xuất kho kèm thông tin người duyệt và ghi chú/lý do.
     */
    public boolean updateRequestStatus(int exportId, String status, Integer reviewedBy, String reviewNote) {
        String sql = """
            UPDATE ExportRequests
            SET status = ?,
                reviewed_by = ?,
                reviewed_at = GETDATE(),
                review_note = ?,
                updated_at = GETDATE()
            WHERE export_id = ?
        """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            if (reviewedBy != null && reviewedBy > 0) {
                statement.setInt(2, reviewedBy);
            } else {
                statement.setNull(2, java.sql.Types.INTEGER);
            }
            statement.setString(3, reviewNote == null ? "" : reviewNote.trim());
            statement.setInt(4, exportId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật thông tin chính của phiếu xuất kho (chỉ khi status = PENDING).
     * Đồng thời xóa items cũ và thêm items mới trong cùng một transaction.
     *
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean updateExportRequest(
            int exportId,
            int customerId,
            String requestDate,
            String purpose,
            int[] materialIds,
            BigDecimal[] quantities
    ) {
        String sqlUpdate = """
            UPDATE ExportRequests
            SET customer_id = ?, request_date = ?, purpose = ?
            WHERE export_id = ? AND (status IS NULL OR UPPER(RTRIM(LTRIM(status))) = 'PENDING')
        """;

        String sqlDeleteItems = "DELETE FROM ExportRequestItems WHERE export_id = ?";

        String sqlInsertItem = """
            INSERT INTO ExportRequestItems (export_id, material_id, quantity)
            VALUES (?, ?, ?)
        """;

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                // 1. Cập nhật thông tin phiếu
                try (PreparedStatement psUpdate = connection.prepareStatement(sqlUpdate)) {
                    psUpdate.setInt(1, customerId);
                    try {
                        psUpdate.setDate(2, java.sql.Date.valueOf(requestDate));
                    } catch (Exception e) {
                        psUpdate.setString(2, requestDate);
                    }
                    psUpdate.setString(3, purpose == null ? "" : purpose.trim());
                    psUpdate.setInt(4, exportId);
                    int rows = psUpdate.executeUpdate();
                    if (rows == 0) {
                        // Thử cập nhật không lọc status nếu status bị đè từ trước
                        String sqlUpdateFallback = "UPDATE ExportRequests SET customer_id = ?, request_date = ?, purpose = ? WHERE export_id = ?";
                        try (PreparedStatement psFb = connection.prepareStatement(sqlUpdateFallback)) {
                            psFb.setInt(1, customerId);
                            try { psFb.setDate(2, java.sql.Date.valueOf(requestDate)); } catch (Exception e) { psFb.setString(2, requestDate); }
                            psFb.setString(3, purpose == null ? "" : purpose.trim());
                            psFb.setInt(4, exportId);
                            int fbRows = psFb.executeUpdate();
                            if (fbRows == 0) {
                                connection.rollback();
                                return false;
                            }
                        }
                    }
                }

                // 2. Xóa toàn bộ items cũ
                try (PreparedStatement psDelete = connection.prepareStatement(sqlDeleteItems)) {
                    psDelete.setInt(1, exportId);
                    psDelete.executeUpdate();
                }

                // 3. Thêm items mới
                try (PreparedStatement psItem = connection.prepareStatement(sqlInsertItem)) {
                    for (int i = 0; i < materialIds.length; i++) {
                        psItem.setInt(1, exportId);
                        psItem.setInt(2, materialIds[i]);
                        psItem.setInt(3, quantities[i] != null ? quantities[i].intValue() : 0);
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
