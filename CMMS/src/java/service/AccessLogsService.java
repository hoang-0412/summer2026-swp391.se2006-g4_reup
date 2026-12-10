package service;

import dao.AccessLogDAO;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import model.AccessLog;

public class AccessLogsService {

    private final AccessLogDAO accessLogDAO;

    public AccessLogsService() {
        this.accessLogDAO = new AccessLogDAO();
    }

    public AccessLogPageData getAccessLogPageData(
            String keywordParam,
            String actionParam,
            String timeRangeParam,
            String fromDateParam,
            String toDateParam,
            String quickFilterParam,
            String pageParam,
            int pageSize
    ) {
        String keyword = normalizeKeyword(keywordParam);
        String action = normalizeAction(actionParam);
        String timeRange = normalizeTimeRange(timeRangeParam);
        String quickFilter = normalizeQuickFilter(quickFilterParam);
        int page = parsePage(pageParam);

        /*
 * Nếu người dùng nhập fromDate hoặc toDate,
 * hệ thống tự hiểu là đang lọc theo khoảng ngày tùy chọn.
 *
 * Nhờ vậy dù dropdown "Khoảng thời gian" đang là "Tất cả",
 * nhưng nếu có nhập ngày thì filter ngày vẫn hoạt động.
         */
        if (hasAnyDateInput(fromDateParam, toDateParam)) {
            timeRange = "CUSTOM";
        }
        if ("ACTIVE_USERS".equals(quickFilter)) {
            action = "LOGIN";
        }

        if ("LOGIN".equals(quickFilter)
                || "LOGOUT".equals(quickFilter)
                || "LOGIN_BLOCKED".equals(quickFilter)) {
            action = quickFilter;
        }

        DateRange dateRange = resolveDateRange(timeRange, fromDateParam, toDateParam);

        int totalRecords;
        List<AccessLog> accessLogs;

        if ("ACTIVE_USERS".equals(quickFilter)) {
            totalRecords = accessLogDAO.countUniqueLoginUsers(
                    keyword,
                    dateRange.getFromDate(),
                    dateRange.getToDate()
            );

            int totalPage = calculateTotalPage(totalRecords, pageSize);

            if (page > totalPage) {
                page = totalPage;
            }

            accessLogs = accessLogDAO.getLatestLoginLogsByUsers(
                    keyword,
                    dateRange.getFromDate(),
                    dateRange.getToDate(),
                    page,
                    pageSize
            );
        } else {
            totalRecords = accessLogDAO.countAccessLogs(
                    keyword,
                    action,
                    dateRange.getFromDate(),
                    dateRange.getToDate()
            );

            int totalPage = calculateTotalPage(totalRecords, pageSize);

            if (page > totalPage) {
                page = totalPage;
            }

            accessLogs = accessLogDAO.getAccessLogs(
                    keyword,
                    action,
                    dateRange.getFromDate(),
                    dateRange.getToDate(),
                    page,
                    pageSize
            );
        }

        int totalPage = calculateTotalPage(totalRecords, pageSize);

        /*
         * Các card thống kê chỉ chịu ảnh hưởng bởi:
         * - keyword
         * - khoảng thời gian
         *
         * Không chịu ảnh hưởng bởi action hoặc quickFilter hiện tại.
         * Lý do: card cần thể hiện bức tranh tổng quan của khoảng thời gian đang lọc.
         */
        int totalLogin = accessLogDAO.countTotalLogin(
                keyword,
                dateRange.getFromDate(),
                dateRange.getToDate()
        );

        int uniqueLoginUsers = accessLogDAO.countUniqueLoginUsers(
                keyword,
                dateRange.getFromDate(),
                dateRange.getToDate()
        );

        int totalLogout = accessLogDAO.countTotalLogout(
                keyword,
                dateRange.getFromDate(),
                dateRange.getToDate()
        );

        int totalLoginBlocked = accessLogDAO.countLoginBlocked(
                keyword,
                dateRange.getFromDate(),
                dateRange.getToDate()
        );

        AccessLogPageData data = new AccessLogPageData();

        data.setAccessLogs(accessLogs);

        data.setKeyword(keyword);
        data.setSelectedAction(action);
        data.setTimeRange(timeRange);
        data.setQuickFilter(quickFilter);
        data.setFromDate(dateRange.getFromDate() == null ? "" : dateRange.getFromDate());
        data.setToDate(dateRange.getToDate() == null ? "" : dateRange.getToDate());
        data.setDateError(dateRange.getErrorMessage());

        data.setCurrentPage(page);
        data.setTotalPage(totalPage);
        data.setTotalRecords(totalRecords);

        data.setTotalLogin(totalLogin);
        data.setUniqueLoginUsers(uniqueLoginUsers);
        data.setTotalLogout(totalLogout);
        data.setTotalLoginBlocked(totalLoginBlocked);

        return data;
    }

    private boolean hasAnyDateInput(String fromDateParam, String toDateParam) {
        return (fromDateParam != null && !fromDateParam.isBlank())
                || (toDateParam != null && !toDateParam.isBlank());
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return "";
        }

        return keyword.trim();
    }

    private String normalizeAction(String action) {
        if (action == null || action.isBlank()) {
            return "ALL";
        }

        action = action.trim().toUpperCase();

        return switch (action) {
            case "LOGIN", "LOGOUT", "LOGIN_BLOCKED" ->
                action;
            default ->
                "ALL";
        };
    }

    private String normalizeQuickFilter(String quickFilter) {
        if (quickFilter == null || quickFilter.isBlank()) {
            return "";
        }

        quickFilter = quickFilter.trim().toUpperCase();

        return switch (quickFilter) {
            case "LOGIN", "LOGOUT", "LOGIN_BLOCKED", "ACTIVE_USERS" ->
                quickFilter;
            default ->
                "";
        };
    }

    private String normalizeTimeRange(String timeRange) {
        if (timeRange == null || timeRange.isBlank()) {
            return "ALL";
        }

        timeRange = timeRange.trim().toUpperCase();

        return switch (timeRange) {
            case "TODAY", "LAST_7_DAYS", "LAST_30_DAYS", "THIS_MONTH", "CUSTOM" ->
                timeRange;
            default ->
                "ALL";
        };
    }

    private int parsePage(String pageParam) {
        try {
            if (pageParam != null && !pageParam.isBlank()) {
                int page = Integer.parseInt(pageParam.trim());
                return Math.max(page, 1);
            }
        } catch (NumberFormatException ignored) {
        }

        return 1;
    }

    private int calculateTotalPage(int totalRecords, int pageSize) {
        if (pageSize <= 0) {
            pageSize = 10;
        }

        return totalRecords == 0 ? 1 : (int) Math.ceil((double) totalRecords / pageSize);
    }

    private DateRange resolveDateRange(String timeRange, String fromDateParam, String toDateParam) {
        LocalDate today = LocalDate.now();

        return switch (timeRange) {
            case "TODAY" ->
                new DateRange(today.toString(), today.toString(), null);

            case "LAST_7_DAYS" ->
                new DateRange(
                today.minusDays(6).toString(),
                today.toString(),
                null
                );

            case "LAST_30_DAYS" ->
                new DateRange(
                today.minusDays(29).toString(),
                today.toString(),
                null
                );

            case "THIS_MONTH" ->
                new DateRange(
                today.withDayOfMonth(1).toString(),
                today.toString(),
                null
                );

            case "CUSTOM" ->
                resolveCustomDateRange(fromDateParam, toDateParam);

            default ->
                new DateRange(null, null, null);
        };
    }

    private DateRange resolveCustomDateRange(String fromDateParam, String toDateParam) {
        String fromDate = normalizeDateInput(fromDateParam);
        String toDate = normalizeDateInput(toDateParam);

        if ((fromDateParam != null && !fromDateParam.isBlank() && fromDate == null)
                || (toDateParam != null && !toDateParam.isBlank() && toDate == null)) {
            return new DateRange(
                    null,
                    null,
                    "Ngày lọc không hợp lệ. Vui lòng nhập đúng định dạng yyyy-MM-dd."
            );
        }

        if (fromDate != null && toDate != null) {
            LocalDate from = LocalDate.parse(fromDate);
            LocalDate to = LocalDate.parse(toDate);

            if (from.isAfter(to)) {
                return new DateRange(
                        null,
                        null,
                        "Từ ngày không được lớn hơn đến ngày."
                );
            }
        }

        return new DateRange(fromDate, toDate, null);
    }

    private String normalizeDateInput(String dateParam) {
        if (dateParam == null || dateParam.isBlank()) {
            return null;
        }

        try {
            LocalDate date = LocalDate.parse(dateParam.trim());
            return date.toString();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static class DateRange {

        private final String fromDate;
        private final String toDate;
        private final String errorMessage;

        private DateRange(String fromDate, String toDate, String errorMessage) {
            this.fromDate = fromDate;
            this.toDate = toDate;
            this.errorMessage = errorMessage;
        }

        public String getFromDate() {
            return fromDate;
        }

        public String getToDate() {
            return toDate;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public static class AccessLogPageData {

        private List<AccessLog> accessLogs;

        private String keyword;
        private String selectedAction;
        private String timeRange;
        private String quickFilter;
        private String fromDate;
        private String toDate;
        private String dateError;

        private int currentPage;
        private int totalPage;
        private int totalRecords;

        private int totalLogin;
        private int uniqueLoginUsers;
        private int totalLogout;
        private int totalLoginBlocked;

        public List<AccessLog> getAccessLogs() {
            return accessLogs;
        }

        public void setAccessLogs(List<AccessLog> accessLogs) {
            this.accessLogs = accessLogs;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getSelectedAction() {
            return selectedAction;
        }

        public void setSelectedAction(String selectedAction) {
            this.selectedAction = selectedAction;
        }

        public String getTimeRange() {
            return timeRange;
        }

        public void setTimeRange(String timeRange) {
            this.timeRange = timeRange;
        }

        public String getQuickFilter() {
            return quickFilter;
        }

        public void setQuickFilter(String quickFilter) {
            this.quickFilter = quickFilter;
        }

        public String getFromDate() {
            return fromDate;
        }

        public void setFromDate(String fromDate) {
            this.fromDate = fromDate;
        }

        public String getToDate() {
            return toDate;
        }

        public void setToDate(String toDate) {
            this.toDate = toDate;
        }

        public String getDateError() {
            return dateError;
        }

        public void setDateError(String dateError) {
            this.dateError = dateError;
        }

        public int getCurrentPage() {
            return currentPage;
        }

        public void setCurrentPage(int currentPage) {
            this.currentPage = currentPage;
        }

        public int getTotalPage() {
            return totalPage;
        }

        public void setTotalPage(int totalPage) {
            this.totalPage = totalPage;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public void setTotalRecords(int totalRecords) {
            this.totalRecords = totalRecords;
        }

        public int getTotalLogin() {
            return totalLogin;
        }

        public void setTotalLogin(int totalLogin) {
            this.totalLogin = totalLogin;
        }

        public int getUniqueLoginUsers() {
            return uniqueLoginUsers;
        }

        public void setUniqueLoginUsers(int uniqueLoginUsers) {
            this.uniqueLoginUsers = uniqueLoginUsers;
        }

        public int getTotalLogout() {
            return totalLogout;
        }

        public void setTotalLogout(int totalLogout) {
            this.totalLogout = totalLogout;
        }

        public int getTotalLoginBlocked() {
            return totalLoginBlocked;
        }

        public void setTotalLoginBlocked(int totalLoginBlocked) {
            this.totalLoginBlocked = totalLoginBlocked;
        }
    }
}
