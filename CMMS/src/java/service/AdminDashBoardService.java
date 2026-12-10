package service;

import dao.AccessLogDAO;
import dao.PermissionsDAO;
import dao.UserDAO;
import java.time.LocalDate;
import java.util.List;
import model.AccessLog;
import model.User;

public class AdminDashBoardService {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_SUPPLIER = "SUPPLIER";
    private static final String ROLE_STAFF = "WAREHOUSE_STAFF";
    private static final String ROLE_MANAGER = "WAREHOUSE_MANAGER";

    private final UserDAO userDAO;
    private final AccessLogDAO accessLogDAO;
    private final PermissionsDAO permissionsDAO;

    public AdminDashBoardService() {
        this.userDAO = new UserDAO();
        this.accessLogDAO = new AccessLogDAO();
        this.permissionsDAO = new PermissionsDAO();
    }

    public enum AccessResult {
        ALLOWED,
        LOGIN_REQUIRED,
        FORBIDDEN
    }

    public AccessResult validateAccess(User currentUser) {
        if (currentUser == null) {
            return AccessResult.LOGIN_REQUIRED;
        }

        String role = currentUser.getRoleName();

        if (role == null || !ROLE_ADMIN.equalsIgnoreCase(role)) {
            return AccessResult.FORBIDDEN;
        }

        return AccessResult.ALLOWED;
    }

    /*
     * Overview cards
     */

    public int getTotalUsers() {
        return userDAO.countAllUsers();
    }

    public int getActiveUsers() {
        return userDAO.countUsersByStatus("ACTIVE");
    }

    public int getInactiveUsers() {
        return userDAO.countUsersByStatus("INACTIVE");
    }

    public int getTotalManagers() {
        return userDAO.countUsersByRoleName(ROLE_MANAGER);
    }

    public int getTotalStaff() {
        return userDAO.countUsersByRoleName(ROLE_STAFF);
    }

    public int getTotalSuppliers() {
        return userDAO.countUsersByRoleName(ROLE_SUPPLIER);
    }

    /*
     * User account summary - Manager
     */

    public int getManagerTotal() {
        return userDAO.countUsersByRoleName(ROLE_MANAGER);
    }

    public int getManagerActive() {
        return userDAO.countUsersByRoleNameAndStatus(ROLE_MANAGER, "ACTIVE");
    }

    public int getManagerInactive() {
        return userDAO.countUsersByRoleNameAndStatus(ROLE_MANAGER, "INACTIVE");
    }

    /*
     * User account summary - Staff
     */

    public int getStaffTotal() {
        return userDAO.countUsersByRoleName(ROLE_STAFF);
    }

    public int getStaffActive() {
        return userDAO.countUsersByRoleNameAndStatus(ROLE_STAFF, "ACTIVE");
    }

    public int getStaffInactive() {
        return userDAO.countUsersByRoleNameAndStatus(ROLE_STAFF, "INACTIVE");
    }

    /*
     * User account summary - Supplier
     */

    public int getSupplierTotal() {
        return userDAO.countUsersByRoleName(ROLE_SUPPLIER);
    }

    public int getSupplierActive() {
        return userDAO.countUsersByRoleNameAndStatus(ROLE_SUPPLIER, "ACTIVE");
    }

    public int getSupplierInactive() {
        return userDAO.countUsersByRoleNameAndStatus(ROLE_SUPPLIER, "INACTIVE");
    }

    /*
     * Access log summary
     */

    public int getLoginToday() {
        String today = LocalDate.now().toString();
        return accessLogDAO.countTotalLogin("", today, today);
    }

    public int getActiveUsersToday() {
        String today = LocalDate.now().toString();
        return accessLogDAO.countUniqueLoginUsers("", today, today);
    }

    public int getLogoutToday() {
        String today = LocalDate.now().toString();
        return accessLogDAO.countTotalLogout("", today, today);
    }

    public int getBlockedLoginToday() {
        String today = LocalDate.now().toString();
        return accessLogDAO.countLoginBlocked("", today, today);
    }

    public List<AccessLog> getRecentActivities() {
        return accessLogDAO.getAccessLogs("", "ALL", null, null, 1, 6);
    }

    /*
     * Permission overview
     */

    public int getTotalPermissions() {
        return permissionsDAO.countAllPermissions();
    }

    public int getManagerEnabledPermissions() {
        return permissionsDAO.countGrantedPermissionsByRoleName(ROLE_MANAGER);
    }

    public int getStaffEnabledPermissions() {
        return permissionsDAO.countGrantedPermissionsByRoleName(ROLE_STAFF);
    }

    /*
     * Account creation trend - không dùng JSON
     */

    public String getMonthLabel(int monthsAgo) {
        LocalDate targetDate = LocalDate.now().minusMonths(monthsAgo);

        return String.format(
                "%02d/%d",
                targetDate.getMonthValue(),
                targetDate.getYear()
        );
    }

    public int getNewAccountsByMonth(int monthsAgo) {
        LocalDate targetDate = LocalDate.now().minusMonths(monthsAgo);

        return userDAO.countUsersCreatedInMonth(
                targetDate.getYear(),
                targetDate.getMonthValue()
        );
    }

    public int getMaxAccountCreationInLast6Months() {
        int max = 0;

        for (int i = 5; i >= 0; i--) {
            int total = getNewAccountsByMonth(i);

            if (total > max) {
                max = total;
            }
        }

        return max;
    }

    public int calculatePercent(int value, int maxValue) {
        if (maxValue <= 0) {
            return 0;
        }

        int percent = value * 100 / maxValue;

        /*
         * Nếu tháng có dữ liệu nhưng số nhỏ quá,
         * vẫn cho thanh hiện tối thiểu 5% để người dùng nhìn thấy.
         */
        if (percent < 5 && value > 0) {
            return 5;
        }

        return percent;
    }
}