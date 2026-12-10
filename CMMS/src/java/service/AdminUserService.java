package service;

import dao.UserDAO;
import java.util.List;
import model.User;
import utils.PasswordHasher;
import dao.SupplierDAO;
import model.Supplier;

/**
 * Service layer cho chức năng Admin User Management.
 *
 * Nhiệm vụ chính: - Lấy danh sách user cho màn /admin-users - Tạo tài khoản mới
 * - Cập nhật role của user - Khóa / mở khóa tài khoản
 *
 * Các chức năng user tự sửa profile và tự đổi mật khẩu KHÔNG nằm ở đây, vì đã
 * được xử lý trong ProfileService.
 */
public class AdminUserService {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final UserDAO userDAO = new UserDAO();
    private final PermissionService permissionService = new PermissionService();

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_INACTIVE = "INACTIVE";
    private static final int ROLE_ADMIN = 1;
    private static final int ROLE_MANAGER = 2;
    private static final int ROLE_STAFF = 3;
    private static final int ROLE_SUPPLIER = 4;
    private static final String NEED_SUPPLIER_ACCOUNT_REASON = "Cần cấp tài khoản supplier";
    private static final String SUPPLIER_ACCOUNT_CREATED_REASON = "Đã cấp tài khoản supplier";

    private boolean isValidEmailFormat(String email) {
        return email != null
                && email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isInternalRole(int roleId) {
        return roleId == ROLE_ADMIN
                || roleId == ROLE_MANAGER
                || roleId == ROLE_STAFF;
    }

    private boolean isValidEmailByRole(String email, int roleId) {
        if (!isValidEmailFormat(email)) {
            return false;
        }

        if (isInternalRole(roleId)) {
            return email.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$");
        }

        // Supplier được dùng email công ty / domain riêng
        if (roleId == ROLE_SUPPLIER) {
            return true;
        }

        return false;
    }

    private boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 8
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*\\d.*");
    }

    private boolean isValidVietnamPhone(String phone) {
        return phone != null && phone.matches("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$");
    }

    /**
     * Lấy danh sách user để hiển thị trên màn Admin User Management. Nếu
     * keyword/roleId/status rỗng thì DAO sẽ tự hiểu là không lọc theo điều kiện
     * đó.
     */
    public List<User> getUsers(String keyword, Integer roleId, String status) {
        return userDAO.getAllUsers(keyword, roleId, normalizeStatus(status));
    }

    /**
     * Tạo tài khoản mới cho user.
     *
     * Flow: 1. Validate dữ liệu đầu vào 2. Kiểm tra username/email trùng 3.
     * Hash password 4. Insert user vào bảng Users 5. Init quyền mặc định theo
     * role cho user vừa tạo
     */
    public ServiceResult createUser(String username,
            String password,
            String fullName,
            String email,
            String phone,
            String address,
            int roleId,
            String status) {

        username = trim(username);
        password = trim(password);
        fullName = trim(fullName);
        email = trim(email);
        phone = trim(phone);
        address = trim(address);
        status = normalizeStatus(status);

        if (isBlank(username)) {
            return ServiceResult.fail("Tên đăng nhập không được để trống.");
        }
        if (isBlank(password)) {
            return ServiceResult.fail("Mật khẩu ban đầu không được để trống.");
        }
        if (isBlank(fullName)) {
            return ServiceResult.fail("Họ tên không được để trống.");
        }
        if (isBlank(email)) {
            return ServiceResult.fail("Email không được để trống.");
        }
        if (!isValidEmailByRole(email, roleId)) {
            if (isInternalRole(roleId)) {
                return ServiceResult.fail("Email của Admin, Manager và Staff phải là Gmail, ví dụ: example@gmail.com.");
            }

            if (roleId == ROLE_SUPPLIER) {
                return ServiceResult.fail("Email của Supplier phải đúng định dạng email hợp lệ.");
            }

            return ServiceResult.fail("Email không hợp lệ.");
        }
        if (!isValidPassword(password)) {
            return ServiceResult.fail("Mật khẩu phải gồm cả chữ và số, tối thiểu 8 ký tự.");
        }
        if (!isBlank(phone) && !isValidVietnamPhone(phone)) {
            return ServiceResult.fail("Số điện thoại không đúng định dạng Việt Nam.");
        }
        if (!isManualCreatableRole(roleId)) {
            return ServiceResult.fail("Chỉ được tạo tài khoản Manager hoặc Staff tại màn hình này.");
        }
        if (!isValidStatus(status)) {
            return ServiceResult.fail("Trạng thái tài khoản không hợp lệ.");
        }
        if (userDAO.isUsernameExists(username)) {
            return ServiceResult.fail("Tên đăng nhập đã tồn tại.");
        }
        if (userDAO.isEmailExists(email)) {
            return ServiceResult.fail("Email đã tồn tại.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hashPassword(password));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);
        user.setRoleId(roleId);
        user.setStatus(status);

        int newUserId = userDAO.createUserAndReturnId(user);
        if (newUserId <= 0) {
            return ServiceResult.fail("Không thể tạo tài khoản mới.");
        }

        permissionService.initDefaultPermissions(newUserId, roleId);
        return ServiceResult.ok("Tạo tài khoản thành công.");
    }

    /**
     * Cập nhật role của user.
     *
     * Lưu ý: Sau khi đổi role, service gọi initDefaultPermissions để bổ sung
     * quyền mặc định theo role mới. Nếu sau này muốn reset hoàn toàn quyền cũ,
     * có thể bổ sung hàm clearUserPermissions trong PermissionsDAO rồi gọi
     * trước bước init.
     */
    public ServiceResult updateUserRole(int userId, int roleId) {
        if (userId <= 0) {
            return ServiceResult.fail("Người dùng không hợp lệ.");
        }

        if (!isEditableUserRole(roleId)) {
            return ServiceResult.fail("Chỉ được đổi vai trò trong phạm vi Manager và Staff.");
        }

        User user = userDAO.getUserById(userId);
        if (user == null) {
            return ServiceResult.fail("Không tìm thấy người dùng.");
        }

        if (!isEditableUserRole(user.getRoleId())) {
            return ServiceResult.fail("Chỉ được đổi vai trò cho tài khoản Manager hoặc Staff. Không được đổi Admin hoặc Supplier.");
        }

        if (user.getRoleId() == roleId) {
            return ServiceResult.fail("Vai trò mới đang trùng với vai trò hiện tại.");
        }

        boolean updated = userDAO.updateUserRole(userId, roleId);
        if (!updated) {
            return ServiceResult.fail("Không thể cập nhật vai trò.");
        }

        permissionService.initDefaultPermissions(userId, roleId);
        return ServiceResult.ok("Cập nhật vai trò thành công.");
    }

    public Supplier getSupplierAccountRequestById(int supplierId) {
        if (supplierId <= 0) {
            return null;
        }

        Supplier supplier = supplierDAO.getSupplierById(supplierId);

        if (supplier == null) {
            return null;
        }

        if (!STATUS_INACTIVE.equalsIgnoreCase(supplier.getStatus())
                || !NEED_SUPPLIER_ACCOUNT_REASON.equals(supplier.getStatusReason())) {
            return null;
        }

        return supplier;
    }

    /**
     * Khóa hoặc mở khóa tài khoản bằng cách cập nhật Users.status. ACTIVE: tài
     * khoản đăng nhập được. INACTIVE: tài khoản bị vô hiệu hóa, không đăng nhập
     * được.
     */
    public ServiceResult changeUserStatus(int userId, String status) {
        status = normalizeStatus(status);

        if (userId <= 0) {
            return ServiceResult.fail("Người dùng không hợp lệ.");
        }
        if (!isValidStatus(status)) {
            return ServiceResult.fail("Trạng thái tài khoản không hợp lệ.");
        }

        User user = userDAO.getUserById(userId);
        if (user == null) {
            return ServiceResult.fail("Không tìm thấy người dùng.");
        }

        if (user.getRoleId() == ROLE_ADMIN && STATUS_INACTIVE.equals(status)) {
            return ServiceResult.fail("Không nên khóa tài khoản Admin.");
        }

        boolean updated = userDAO.updateUserStatus(userId, status);
        if (!updated) {
            return ServiceResult.fail("Không thể cập nhật trạng thái tài khoản.");
        }

        return ServiceResult.ok("Cập nhật trạng thái tài khoản thành công.");
    }

    private boolean isEditableUserRole(int roleId) {
        return roleId == ROLE_MANAGER || roleId == ROLE_STAFF;
    }

    private boolean isValidRole(int roleId) {
        return roleId > 0;
    }

    private boolean isValidStatus(String status) {
        return STATUS_ACTIVE.equals(status) || STATUS_INACTIVE.equals(status);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        return status.trim().toUpperCase();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    /**
     * Object kết quả đơn giản để Controller biết service xử lý thành công hay
     * thất bại.
     */
    public static class ServiceResult {

        private final boolean success;
        private final String message;

        private ServiceResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static ServiceResult ok(String message) {
            return new ServiceResult(true, message);
        }

        public static ServiceResult fail(String message) {
            return new ServiceResult(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    public List<User> getUsers(String keyword, Integer roleId, String status, int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }

        if (pageSize < 1) {
            pageSize = 10;
        }

        return userDAO.getAllUsers(keyword, roleId, normalizeStatus(status), page, pageSize);
    }

    public int countUsers(String keyword, Integer roleId, String status) {
        return userDAO.countAllUsers(keyword, roleId, normalizeStatus(status));
    }

    private boolean isManualCreatableRole(int roleId) {
        return roleId == ROLE_MANAGER || roleId == ROLE_STAFF;
    }

    public Supplier getSupplierById(int supplierId) {
        if (supplierId <= 0) {
            return null;
        }

        return supplierDAO.getSupplierById(supplierId);
    }

    public List<Supplier> getSupplierAccountRequests(int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }

        if (pageSize < 1) {
            pageSize = 10;
        }

        return supplierDAO.getSuppliersNeedAccount(
                NEED_SUPPLIER_ACCOUNT_REASON,
                page,
                pageSize
        );
    }

    public int countSupplierAccountRequests() {
        return supplierDAO.countSuppliersNeedAccount(NEED_SUPPLIER_ACCOUNT_REASON);
    }

    public ServiceResult createSupplierAccount(int supplierId, String username, String password, String status) {
        username = trim(username);
        password = trim(password);
        status = normalizeStatus(status);

        if (supplierId <= 0) {
            return ServiceResult.fail("Nhà cung cấp không hợp lệ.");
        }
        if (!isValidStatus(status)) {
            return ServiceResult.fail("Trạng thái tài khoản không hợp lệ.");
        }
        if (isBlank(username)) {
            return ServiceResult.fail("Tên đăng nhập không được để trống.");
        }

        if (isBlank(password)) {
            return ServiceResult.fail("Mật khẩu ban đầu không được để trống.");
        }

        if (!isValidPassword(password)) {
            return ServiceResult.fail("Mật khẩu phải gồm cả chữ và số, tối thiểu 8 ký tự.");
        }

        Supplier supplier = supplierDAO.getSupplierById(supplierId);

        if (supplier == null) {
            return ServiceResult.fail("Không tìm thấy nhà cung cấp.");
        }

        /*
     * Chỉ cho tạo tài khoản từ các supplier đang chờ cấp tài khoản.
     * Tránh tạo nhầm cho supplier bị khóa vì lý do khác.
         */
        if (!STATUS_INACTIVE.equalsIgnoreCase(supplier.getStatus())
                || !NEED_SUPPLIER_ACCOUNT_REASON.equals(supplier.getStatusReason())) {
            return ServiceResult.fail("Nhà cung cấp này không nằm trong danh sách cần cấp tài khoản.");
        }

        if (userDAO.isUsernameExists(username)) {
            return ServiceResult.fail("Tên đăng nhập đã tồn tại.");
        }

        /*
     * Email supplier sẽ dùng làm email tài khoản.
     * Nếu email đã tồn tại trong Users thì coi như supplier đã có tài khoản hoặc bị trùng dữ liệu.
         */
        if (userDAO.isEmailExists(supplier.getEmail())) {
            return ServiceResult.fail("Email của nhà cung cấp đã tồn tại trong danh sách tài khoản.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hashPassword(password));

        /*
     * Theo yêu cầu: tên công ty sẽ là họ và tên của tài khoản supplier.
         */
        user.setFullName(supplier.getCompanyName());
        user.setEmail(supplier.getEmail());
        user.setPhone(supplier.getPhone());
        user.setAddress(supplier.getAddress());
        user.setRoleId(ROLE_SUPPLIER);
        user.setStatus(status);

        int newUserId = userDAO.createUserAndReturnId(user);

        if (newUserId <= 0) {
            return ServiceResult.fail("Không thể tạo tài khoản supplier.");
        }

        permissionService.initDefaultPermissions(newUserId, ROLE_SUPPLIER);

        boolean supplierUpdated = supplierDAO.markSupplierAccountCreated(
                supplierId,
                NEED_SUPPLIER_ACCOUNT_REASON,
                SUPPLIER_ACCOUNT_CREATED_REASON
        );

        if (!supplierUpdated) {
            /*
         * Trường hợp này hiếm, nhưng cần báo rõ vì user đã tạo xong mà supplier chưa được active.
             */
            return ServiceResult.fail("Tài khoản đã được tạo nhưng chưa cập nhật được trạng thái nhà cung cấp.");
        }

        return ServiceResult.ok("Tạo tài khoản supplier thành công.");
    }
}
