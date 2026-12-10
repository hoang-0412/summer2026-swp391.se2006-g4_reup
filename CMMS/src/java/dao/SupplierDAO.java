package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Supplier;

public class SupplierDAO extends DBContext {

    public List<Supplier> getAllSuppliers() {

        List<Supplier> list = new ArrayList<>();

        String sql = """
                     SELECT *
                     FROM Suppliers
                     ORDER BY company_name
                     """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Supplier s = new Supplier();

                s.setSupplierId(rs.getInt("supplier_id"));
                s.setCompanyName(rs.getString("company_name"));
                s.setContactPerson(rs.getString("contact_person"));
                s.setPhone(rs.getString("phone"));
                s.setEmail(rs.getString("email"));
                s.setAddress(rs.getString("address"));
                s.setStatus(rs.getString("status"));

                list.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Supplier> searchSuppliers(String keyword, String status, int page, int pageSize) {
        List<Supplier> list = new ArrayList<>();

        String sql = """
                 SELECT
                     supplier_id,
                     supplier_code,
                     company_name,
                     contact_person,
                     email,
                     phone,
                     address,
                     status,
                     created_at,
                     updated_at
                 FROM Suppliers
                 WHERE
                     (? = '' OR supplier_code LIKE ? OR company_name COLLATE Vietnamese_CI_AI LIKE ? OR phone LIKE ?)
                     AND (? = '' OR status = ?)
                 ORDER BY
                     CASE WHEN status = 'ACTIVE' THEN 0 ELSE 1 END,
                     updated_at DESC,
                     created_at DESC,
                     supplier_id DESC
                 OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            int offset = (page - 1) * pageSize;
            String search = "%" + keyword + "%";

            ps.setString(1, keyword);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            ps.setString(5, status);
            ps.setString(6, status);

            ps.setInt(7, offset);
            ps.setInt(8, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSupplier(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int countSuppliers(String keyword, String status) {
        String sql = """
                 SELECT COUNT(*)
                 FROM Suppliers
                 WHERE
                     (? = '' OR supplier_code LIKE ? OR company_name LIKE ? OR phone LIKE ?)
                     AND (? = '' OR status = ?)
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, keyword);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            ps.setString(5, status);
            ps.setString(6, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM Suppliers WHERE status = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int countAllSuppliers() {
        String sql = "SELECT COUNT(*) FROM Suppliers";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public Supplier getSupplierById(int supplierId) {
        String sql = """
                 SELECT
                     supplier_id,
                     supplier_code,
                     company_name,
                     contact_person,
                     email,
                     phone,
                     address,
                     status,
                     created_at,
                     updated_at,
                     status_reason
                 FROM Suppliers
                 WHERE supplier_id = ?
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Supplier s = new Supplier();

                    s.setSupplierId(rs.getInt("supplier_id"));
                    s.setSupplierCode(rs.getString("supplier_code"));
                    s.setCompanyName(rs.getString("company_name"));
                    s.setContactPerson(rs.getString("contact_person"));
                    s.setEmail(rs.getString("email"));
                    s.setPhone(rs.getString("phone"));
                    s.setAddress(rs.getString("address"));
                    s.setStatus(rs.getString("status"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    s.setUpdatedAt(rs.getTimestamp("updated_at"));

                    /*
                 * inactive_reason có thể null.
                 * Nếu INACTIVE nhưng inactive_reason null:
                 * NCC chưa hoạt động/chưa có tài khoản.
                 *
                 * Nếu INACTIVE và inactive_reason có dữ liệu:
                 * NCC đã bị Manager ngừng hoạt động.
                     */
                    s.setStatusReason(rs.getString("status_reason"));

                    return s;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean inactivateSupplier(int supplierId, String reason) {
        String sql = """
                 UPDATE Suppliers
                 SET
                     status = 'INACTIVE',
                     status_reason = ?,
                     updated_at = GETDATE()
                 WHERE supplier_id = ?
                   AND status = 'ACTIVE'
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, reason);
            ps.setInt(2, supplierId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean activateSupplier(int supplierId, String reason) {
        String sql = """
                 UPDATE Suppliers
                 SET
                     status = 'ACTIVE',
                     status_reason = ?,
                     updated_at = GETDATE()
                 WHERE supplier_id = ?
                   AND status = 'INACTIVE'
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, reason);
            ps.setInt(2, supplierId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean hasOpenRFQ(int supplierId) {
        String sql = """
                 SELECT COUNT(*)
                 FROM RequestForQuotations
                 WHERE supplier_id = ?
                   AND status IN ('PENDING','QUOTED')
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean hasOpenPurchaseOrder(int supplierId) {
        String sql = """
                 SELECT COUNT(*)
                 FROM PurchaseOrders
                 WHERE supplier_id = ?
                   AND status IN ('PENDING', 'ARRIVED', 'DELIVERIED')
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean existsByCompanyName(String companyName) {
        String sql = "SELECT COUNT(*) FROM Suppliers WHERE company_name = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, companyName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM Suppliers WHERE email = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM Suppliers WHERE phone = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public int createSupplier(Supplier supplier) {
        String sql = """
                 INSERT INTO Suppliers
                 (
                     company_name,
                     contact_person,
                     email,
                     phone,
                     address,
                     status,
                     status_reason,
                     created_at,
                     updated_at
                 )
                 OUTPUT INSERTED.supplier_id
                 VALUES
                 (
                     ?, ?, ?, ?, ?, ?, ?, GETDATE(), NULL
                 )
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, supplier.getCompanyName());
            ps.setString(2, supplier.getContactPerson());
            ps.setString(3, supplier.getEmail());
            ps.setString(4, supplier.getPhone());
            ps.setString(5, supplier.getAddress());
            ps.setString(6, supplier.getStatus());
            ps.setString(7, supplier.getStatusReason());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public List<Supplier> getSuppliersNeedAccount(String reason, int page, int pageSize) {
        List<Supplier> list = new ArrayList<>();

        String sql = """
                 SELECT
                     supplier_id,
                     supplier_code,
                     company_name,
                     contact_person,
                     email,
                     phone,
                     address,
                     status,
                     status_reason,
                     created_at,
                     updated_at
                 FROM Suppliers
                 WHERE status = 'INACTIVE'
                   AND status_reason = ?
                 ORDER BY created_at DESC
                 OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            int offset = (page - 1) * pageSize;

            ps.setString(1, reason);
            ps.setInt(2, offset);
            ps.setInt(3, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Supplier s = new Supplier();

                    s.setSupplierId(rs.getInt("supplier_id"));
                    s.setSupplierCode(rs.getString("supplier_code"));
                    s.setCompanyName(rs.getString("company_name"));
                    s.setContactPerson(rs.getString("contact_person"));
                    s.setEmail(rs.getString("email"));
                    s.setPhone(rs.getString("phone"));
                    s.setAddress(rs.getString("address"));
                    s.setStatus(rs.getString("status"));
                    s.setStatusReason(rs.getString("status_reason"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    s.setUpdatedAt(rs.getTimestamp("updated_at"));

                    list.add(s);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int countSuppliersNeedAccount(String reason) {
        String sql = """
                 SELECT COUNT(*)
                 FROM Suppliers
                 WHERE status = 'INACTIVE'
                   AND status_reason = ?
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, reason);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public boolean markSupplierAccountCreated(int supplierId, String oldReason, String newReason) {
        String sql = """
                 UPDATE Suppliers
                 SET
                     status = 'ACTIVE',
                     status_reason = ?,
                     updated_at = GETDATE()
                 WHERE supplier_id = ?
                   AND status = 'INACTIVE'
                   AND status_reason = ?
                 """;

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newReason);
            ps.setInt(2, supplierId);
            ps.setString(3, oldReason);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private Supplier mapSupplier(ResultSet rs) throws Exception {
        Supplier s = new Supplier();

        s.setSupplierId(rs.getInt("supplier_id"));
        s.setSupplierCode(rs.getString("supplier_code"));
        s.setCompanyName(rs.getString("company_name"));
        s.setContactPerson(rs.getString("contact_person"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setAddress(rs.getString("address"));
        s.setStatus(rs.getString("status"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));

        return s;
    }

    public boolean hasBlockingTransactions(int supplierId) {
        return hasOpenRFQ(supplierId) || hasOpenPurchaseOrder(supplierId);
    }

}
