package dao;

import config.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ImportRequest;
import model.RequestForQuotation;
import model.Supplier;
import model.User;

public class RFQDAO extends DBContext {

    public String generateNextRFQCode() {
        int currentYear = java.time.LocalDate.now().getYear();
        String prefix = "RFQ-" + currentYear + "-";
        String sql = "SELECT rfq_code FROM RequestForQuotations WHERE rfq_code LIKE ?";

        int maxNum = 0;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("rfq_code");
                    if (code != null && code.startsWith(prefix)) {
                        try {
                            int num = Integer.parseInt(code.substring(prefix.length()).trim());
                            if (num > maxNum) {
                                maxNum = num;
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return prefix + String.format("%04d", maxNum + 1);
    }

    public int createRFQ(RequestForQuotation rfq) {
        String sql = """
            INSERT INTO RequestForQuotations
            (
                rfq_code,
                import_request_id,
                supplier_id,
                created_by,
                quotation_deadline,
                pricing_type,
                supplier_message,
                status,
                sent_at,
                created_at,
                updated_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), GETDATE(), GETDATE())
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, rfq.getRfqCode());
            ps.setInt(2, rfq.getImportRequest().getId());
            ps.setInt(3, rfq.getSupplier().getSupplierId());
            ps.setInt(4, rfq.getCreatedBy().getUserId());
            ps.setDate(5, rfq.getQuotationDeadline());
            ps.setString(6, rfq.getPricingType());
            ps.setString(7, rfq.getSupplierMessage());
            ps.setString(8, rfq.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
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

    public List<RequestForQuotation> getAllRFQs() {
        List<RequestForQuotation> list = new ArrayList<>();

        String sql = """
        SELECT
            rfq.rfq_id,
            rfq.rfq_code,
            rfq.status,
            rfq.quotation_deadline,
            rfq.created_at,

            ir.ID AS import_request_id,
            ir.RequestCode,

            s.supplier_id,
            s.company_name,

            COUNT(rqi.rfq_item_id) AS item_count

        FROM RequestForQuotations rfq
        JOIN ImportRequests ir
            ON rfq.import_request_id = ir.ID
        JOIN Suppliers s
            ON rfq.supplier_id = s.supplier_id
        LEFT JOIN RequestForQuotationItems rqi
            ON rfq.rfq_id = rqi.rfq_id

        GROUP BY
            rfq.rfq_id,
            rfq.rfq_code,
            rfq.status,
            rfq.quotation_deadline,
            rfq.created_at,
            ir.ID,
            ir.RequestCode,
            s.supplier_id,
            s.company_name

        ORDER BY rfq.created_at DESC
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRFQList(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    private RequestForQuotation mapRFQList(ResultSet rs) throws SQLException {
        RequestForQuotation rfq = new RequestForQuotation();

        rfq.setRfqId(rs.getInt("rfq_id"));
        rfq.setRfqCode(rs.getString("rfq_code"));
        rfq.setStatus(rs.getString("status"));
        rfq.setQuotationDeadline(rs.getDate("quotation_deadline"));
        rfq.setCreatedAt(rs.getTimestamp("created_at"));

        ImportRequest ir = new ImportRequest();
        ir.setId(rs.getInt("import_request_id"));
        ir.setRequestCode(rs.getString("RequestCode"));
        rfq.setImportRequest(ir);

        Supplier supplier = new Supplier();
        supplier.setSupplierId(rs.getInt("supplier_id"));
        supplier.setCompanyName(rs.getString("company_name"));
        rfq.setSupplier(supplier);

        rfq.setItemCount(rs.getInt("item_count"));

        return rfq;
    }

    public RequestForQuotation getRFQById(int rfqId) {
        String sql = """
        SELECT
            rfq.rfq_id,
            rfq.rfq_code,
            rfq.status,
            rfq.quotation_deadline,
            rfq.pricing_type,
            rfq.supplier_message,
            rfq.sent_at,
            rfq.created_at,
            rfq.updated_at,

            ir.ID AS import_request_id,
            ir.RequestCode,

            s.supplier_id,
            s.company_name,
            s.contact_person,
            s.email,
            s.phone,
            s.address,

            u.user_id,
            u.full_name,

            COUNT(rqi.rfq_item_id) AS item_count

        FROM RequestForQuotations rfq
        JOIN ImportRequests ir
            ON rfq.import_request_id = ir.ID
        JOIN Suppliers s
            ON rfq.supplier_id = s.supplier_id
        LEFT JOIN Users u
            ON rfq.created_by = u.user_id
        LEFT JOIN RequestForQuotationItems rqi
            ON rfq.rfq_id = rqi.rfq_id

        WHERE rfq.rfq_id = ?

        GROUP BY
            rfq.rfq_id,
            rfq.rfq_code,
            rfq.status,
            rfq.quotation_deadline,
            rfq.pricing_type,
            rfq.supplier_message,
            rfq.sent_at,
            rfq.created_at,
            rfq.updated_at,
            ir.ID,
            ir.RequestCode,
            s.supplier_id,
            s.company_name,
            s.contact_person,
            s.email,
            s.phone,
            s.address,
            u.user_id,
            u.full_name
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, rfqId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RequestForQuotation rfq = new RequestForQuotation();

                    rfq.setRfqId(rs.getInt("rfq_id"));
                    rfq.setRfqCode(rs.getString("rfq_code"));
                    rfq.setStatus(rs.getString("status"));
                    rfq.setQuotationDeadline(rs.getDate("quotation_deadline"));
                    rfq.setPricingType(rs.getString("pricing_type"));
                    rfq.setSupplierMessage(rs.getString("supplier_message"));
                    rfq.setSentAt(rs.getTimestamp("sent_at"));
                    rfq.setCreatedAt(rs.getTimestamp("created_at"));
                    rfq.setUpdatedAt(rs.getTimestamp("updated_at"));
                    rfq.setItemCount(rs.getInt("item_count"));

                    ImportRequest ir = new ImportRequest();
                    ir.setId(rs.getInt("import_request_id"));
                    ir.setRequestCode(rs.getString("RequestCode"));
                    rfq.setImportRequest(ir);

                    Supplier supplier = new Supplier();
                    supplier.setSupplierId(rs.getInt("supplier_id"));
                    supplier.setCompanyName(rs.getString("company_name"));
                    supplier.setContactPerson(rs.getString("contact_person"));
                    supplier.setEmail(rs.getString("email"));
                    supplier.setPhone(rs.getString("phone"));
                    supplier.setAddress(rs.getString("address"));
                    rfq.setSupplier(supplier);

                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    rfq.setCreatedBy(user);

                    return rfq;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<RequestForQuotation> getRFQsByPage(
            String rfqCode,
            String irCode,
            String status,
            String deadlineSort,
            int page,
            int pageSize) {

        // Bước 1: Tạo list để chứa kết quả trả về
        List<RequestForQuotation> list = new ArrayList<>();

        // Bước 2: Tính offset cho phân trang
        int offset = (page - 1) * pageSize;

        // Bước 3: Viết câu SQL có điều kiện tìm kiếm/lọc
        String sql = """
        SELECT
            rfq.rfq_id,
            rfq.rfq_code,
            rfq.status,
            rfq.quotation_deadline,
            rfq.created_at,

            ir.ID AS import_request_id,
            ir.RequestCode,

            s.supplier_id,
            s.company_name,

            COUNT(rqi.rfq_item_id) AS item_count

        FROM RequestForQuotations rfq
        JOIN ImportRequests ir
            ON rfq.import_request_id = ir.ID
        JOIN Suppliers s
            ON rfq.supplier_id = s.supplier_id
        LEFT JOIN RequestForQuotationItems rqi
            ON rfq.rfq_id = rqi.rfq_id

        WHERE
            (? IS NULL OR ? = '' OR rfq.rfq_code LIKE ?)
            AND (? IS NULL OR ? = '' OR ir.RequestCode LIKE ?)
            AND (? IS NULL OR ? = '' OR rfq.status = ?)

        GROUP BY
            rfq.rfq_id,
            rfq.rfq_code,
            rfq.status,
            rfq.quotation_deadline,
            rfq.created_at,
            ir.ID,
            ir.RequestCode,
            s.supplier_id,
            s.company_name
    """;

        // Bước 4: Xử lý sắp xếp hạn báo giá
        if ("asc".equalsIgnoreCase(deadlineSort)) {
            sql += " ORDER BY rfq.quotation_deadline ASC ";
        } else if ("desc".equalsIgnoreCase(deadlineSort)) {
            sql += " ORDER BY rfq.quotation_deadline DESC ";
        } else {
            sql += " ORDER BY rfq.created_at DESC ";
        }

        // Bước 5: Thêm phân trang SQL Server
        sql += " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            // Bước 6: Chuẩn bị keyword tìm kiếm
            String rfqKeyword = "%" + (rfqCode == null ? "" : rfqCode.trim()) + "%";
            String irKeyword = "%" + (irCode == null ? "" : irCode.trim()) + "%";

            // Bước 7: Set parameter tìm kiếm mã RFQ
            ps.setString(1, rfqCode);
            ps.setString(2, rfqCode);
            ps.setString(3, rfqKeyword);

            // Bước 8: Set parameter tìm kiếm mã IR
            ps.setString(4, irCode);
            ps.setString(5, irCode);
            ps.setString(6, irKeyword);

            // Bước 9: Set parameter filter trạng thái
            ps.setString(7, status);
            ps.setString(8, status);
            ps.setString(9, status);

            // Bước 10: Set parameter phân trang
            ps.setInt(10, offset);
            ps.setInt(11, pageSize);

            // Bước 11: Thực thi query
            try (ResultSet rs = ps.executeQuery()) {

                // Bước 12: Convert từng dòng trong ResultSet thành object
                while (rs.next()) {
                    list.add(mapRFQList(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Bước 13: Trả danh sách RFQ về Service
        return list;
    }

    public int countRFQs(String rfqCode, String irCode, String status) {

        // Bước 1: Viết SQL đếm tổng số RFQ phù hợp điều kiện lọc
        String sql = """
        SELECT COUNT(*) AS total
        FROM RequestForQuotations rfq
        JOIN ImportRequests ir
            ON rfq.import_request_id = ir.ID
        WHERE
            (? IS NULL OR ? = '' OR rfq.rfq_code LIKE ?)
            AND (? IS NULL OR ? = '' OR ir.RequestCode LIKE ?)
            AND (? IS NULL OR ? = '' OR rfq.status = ?)
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            // Bước 2: Chuẩn bị keyword tìm kiếm
            String rfqKeyword = "%" + (rfqCode == null ? "" : rfqCode.trim()) + "%";
            String irKeyword = "%" + (irCode == null ? "" : irCode.trim()) + "%";

            // Bước 3: Set parameter tìm kiếm mã RFQ
            ps.setString(1, rfqCode);
            ps.setString(2, rfqCode);
            ps.setString(3, rfqKeyword);

            // Bước 4: Set parameter tìm kiếm mã IR
            ps.setString(4, irCode);
            ps.setString(5, irCode);
            ps.setString(6, irKeyword);

            // Bước 5: Set parameter filter trạng thái
            ps.setString(7, status);
            ps.setString(8, status);
            ps.setString(9, status);

            // Bước 6: Thực thi query
            try (ResultSet rs = ps.executeQuery()) {

                // Bước 7: Trả về tổng số bản ghi
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Bước 8: Nếu lỗi hoặc không có dữ liệu thì trả về 0
        return 0;
    }

}
