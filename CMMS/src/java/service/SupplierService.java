package service;

import dao.SupplierDAO;
import java.util.List;
import model.Supplier;

public class SupplierService {

    private static final String EMAIL_REGEX
            = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    private static final String PHONE_REGEX
            = "^(?:(?:\\+84|84|0)(3|5|7|8|9|2[0-9])[0-9]{8}|(1800|1900)[0-9]{4})$";

    private static final String NEED_SUPPLIER_ACCOUNT_REASON
            = "Cần cấp tài khoản supplier";
    private final SupplierDAO supplierDAO = new SupplierDAO();

    public List<Supplier> getSupplierList(String keyword, String status, int page, int pageSize) {
        keyword = normalize(keyword);
        status = normalizeStatus(status);

        return supplierDAO.searchSuppliers(keyword, status, page, pageSize);
    }

    public int countSuppliers(String keyword, String status) {
        keyword = normalize(keyword);
        status = normalizeStatus(status);

        return supplierDAO.countSuppliers(keyword, status);
    }

    public int countAllSuppliers() {
        return supplierDAO.countAllSuppliers();
    }

    public int countActiveSuppliers() {
        return supplierDAO.countByStatus("ACTIVE");
    }

    public int countInactiveSuppliers() {
        return supplierDAO.countByStatus("INACTIVE");
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeStatus(String status) {
        status = normalize(status);

        if ("ACTIVE".equalsIgnoreCase(status)) {
            return "ACTIVE";
        }

        if ("INACTIVE".equalsIgnoreCase(status)) {
            return "INACTIVE";
        }

        return "";
    }

    public Supplier getSupplierDetail(int supplierId) {
        if (supplierId <= 0) {
            return null;
        }

        return supplierDAO.getSupplierById(supplierId);
    }

    public boolean inactivateSupplier(int supplierId, String reason) {
        if (supplierId <= 0) {
            return false;
        }

        reason = normalize(reason);

        if (reason.isEmpty()) {
            return false;
        }

        Supplier supplier = supplierDAO.getSupplierById(supplierId);

        if (supplier == null) {
            return false;
        }

        if (!"ACTIVE".equalsIgnoreCase(supplier.getStatus())) {
            return false;
        }

        /*
     * Không cho ngừng hoạt động nếu NCC đang có RFQ/PO đang xử lý.
     * Nếu inactive lúc này sẽ làm đứt luồng mua hàng/nhập hàng.
         */
        if (supplierDAO.hasBlockingTransactions(supplierId)) {
            return false;
        }

        return supplierDAO.inactivateSupplier(supplierId, reason);
    }

    public boolean activateSupplier(int supplierId, String reason) {
        if (supplierId <= 0) {
            return false;
        }

        reason = normalize(reason);

        if (reason.isEmpty()) {
            return false;
        }

        Supplier supplier = supplierDAO.getSupplierById(supplierId);

        if (supplier == null) {
            return false;
        }

        if (!"INACTIVE".equalsIgnoreCase(supplier.getStatus())) {
            return false;
        }

        return supplierDAO.activateSupplier(supplierId, reason);
    }

    public boolean hasBlockingTransactions(int supplierId) {
        if (supplierId <= 0) {
            return false;
        }

        return supplierDAO.hasBlockingTransactions(supplierId);
    }

    public static class SupplierCreateResult {

        private final boolean success;
        private final String message;
        private final int supplierId;

        public SupplierCreateResult(boolean success, String message, int supplierId) {
            this.success = success;
            this.message = message;
            this.supplierId = supplierId;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public int getSupplierId() {
            return supplierId;
        }
    }

    public SupplierCreateResult createSupplier(
            String companyName,
            String contactPerson,
            String email,
            String phone,
            String address
    ) {
        companyName = normalize(companyName);
        contactPerson = normalize(contactPerson);
        email = normalize(email);
        phone = normalize(phone);
        address = normalize(address);

        /*
     * Validate required fields.
         */
        if (companyName.isEmpty()) {
            return new SupplierCreateResult(false, "Tên công ty không được để trống.", -1);
        }

        if (contactPerson.isEmpty()) {
            return new SupplierCreateResult(false, "Người liên hệ không được để trống.", -1);
        }

        if (email.isEmpty()) {
            return new SupplierCreateResult(false, "Email không được để trống.", -1);
        }

        if (phone.isEmpty()) {
            return new SupplierCreateResult(false, "Số điện thoại không được để trống.", -1);
        }

        if (address.isEmpty()) {
            return new SupplierCreateResult(false, "Địa chỉ không được để trống.", -1);
        }

        /*
     * Validate format theo regex đã chốt.
         */
        if (!email.matches(EMAIL_REGEX)) {
            return new SupplierCreateResult(false, "Email không đúng định dạng.", -1);
        }

        if (!phone.matches(PHONE_REGEX)) {
            return new SupplierCreateResult(false, "Số điện thoại không đúng định dạng.", -1);
        }

        /*
     * Check duplicate.
     * company_name và email đã có UNIQUE trong DB.
     * phone chưa có UNIQUE nên check ở code.
         */
        if (supplierDAO.existsByCompanyName(companyName)) {
            return new SupplierCreateResult(false, "Tên công ty đã tồn tại trong hệ thống.", -1);
        }

        if (supplierDAO.existsByEmail(email)) {
            return new SupplierCreateResult(false, "Email đã được sử dụng bởi nhà cung cấp khác.", -1);
        }

        if (supplierDAO.existsByPhone(phone)) {
            return new SupplierCreateResult(false, "Số điện thoại đã được sử dụng bởi nhà cung cấp khác.", -1);
        }

        Supplier supplier = new Supplier();

        /*
     * Không set supplierCode vì supplier_code là computed column,
     * database tự sinh theo supplier_id.
         */
        supplier.setCompanyName(companyName);
        supplier.setContactPerson(contactPerson);
        supplier.setEmail(email);
        supplier.setPhone(phone);
        supplier.setAddress(address);

        /*
     * Theo nghiệp vụ đã chốt:
     * NCC mới tạo chưa có tài khoản supplier nên để INACTIVE.
     * status_reason cố định để Admin truy vấn danh sách cần cấp tài khoản.
         */
        supplier.setStatus("INACTIVE");
        supplier.setStatusReason(NEED_SUPPLIER_ACCOUNT_REASON);

        int supplierId = supplierDAO.createSupplier(supplier);

        if (supplierId <= 0) {
            return new SupplierCreateResult(false, "Không thể tạo hồ sơ nhà cung cấp.", -1);
        }

        return new SupplierCreateResult(true, "Tạo hồ sơ nhà cung cấp thành công.", supplierId);
    }
}
