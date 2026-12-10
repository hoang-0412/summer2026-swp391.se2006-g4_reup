package service;

import dao.UserDAO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import model.User;

public class ProfileService {

    // Email bắt buộc là Gmail
    private static final String GMAIL_REGEX = "^[A-Za-z0-9._%+-]+@gmail\\.com$";

    // Số điện thoại Việt Nam: bắt đầu bằng +84, 84 hoặc 0 và các đầu số 3, 5, 7, 8, 9
    private static final String VIETNAM_PHONE_REGEX = "(((\\+|)84)|0)(3|5|7|8|9)+([0-9]{8})\\b";

    // Mật khẩu >= 8 ký tự, có ít nhất 1 chữ và 1 số
    private static final String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$";

    public User getProfile(int userId) {
        return new UserDAO().getUserById(userId);
    }

    private boolean isValidEmailFormat(String email) {
        return email != null
                && email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isInternalRole(int roleId) {
        return roleId == 1 || roleId == 2 || roleId == 3;
    }

    private boolean isValidEmailByRole(String email, int roleId) {
        if (!isValidEmailFormat(email)) {
            return false;
        }

        if (isInternalRole(roleId)) {
            return email.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$");
        }

        if (roleId == 4) {
            return true;
        }

        return false;
    }

    public void handleUpdateProfile(HttpServletRequest request, User currentUser) {
        HttpSession session = request.getSession();
        UserDAO userDAO = new UserDAO();

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        fullName = fullName != null ? fullName.trim() : "";
        email = email != null ? email.trim() : "";
        phone = phone != null ? phone.trim() : "";
        address = address != null ? address.trim() : "";

        // 1. Validate dữ liệu bắt buộc
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            session.setAttribute("errorMessage", "Vui lòng điền đầy đủ các thông tin bắt buộc (*).");
            return;
        }

        // 2. Validate họ tên
        if (fullName.length() > 100) {
            session.setAttribute("errorMessage", "Họ tên không được vượt quá 100 ký tự.");
            return;
        }

        if (!fullName.matches("^[\\p{L} .'-]+$")) {
            session.setAttribute("errorMessage", "Họ tên chứa ký tự không hợp lệ.");
            return;
        }

        // 3. Validate email phải là @gmail.com
        if (!isValidEmailByRole(email, currentUser.getRoleId())) {
            if (isInternalRole(currentUser.getRoleId())) {
                session.setAttribute("errorMessage", "Email của Admin, Manager và Staff phải có đuôi @gmail.com.");
            } else {
                session.setAttribute("errorMessage", "Email không đúng định dạng.");
            }
            return;
        }

        // 4. Validate số điện thoại Việt Nam
        if (!phone.matches(VIETNAM_PHONE_REGEX)) {
            session.setAttribute(
                    "errorMessage",
                    "Số điện thoại Việt Nam không hợp lệ. Vui lòng nhập đúng định dạng (VD: 09xxxxxxxx hoặc +849xxxxxxxx)."
            );
            return;
        }

        // 5. Validate địa chỉ nếu có
        if (address.length() > 200) {
            session.setAttribute("errorMessage", "Địa chỉ không được vượt quá 200 ký tự.");
            return;
        }

        // 6. Lấy thông tin user hiện tại từ Database
        User user = userDAO.getUserById(currentUser.getUserId());

        if (user == null) {
            session.setAttribute("errorMessage", "Không tìm thấy người dùng để cập nhật.");
            return;
        }

        // 7. Gán dữ liệu mới
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);

        // 8. Cập nhật xuống Database
        boolean updated = userDAO.updateProfile(user);

        if (updated) {
            User updatedUser = userDAO.getUserById(currentUser.getUserId());

            if (updatedUser != null) {
                session.setAttribute("currentUser", updatedUser);
            }

            session.setAttribute("successMessage", "Cập nhật thành công.");
        } else {
            session.setAttribute("errorMessage", "Cập nhật thất bại.");
        }
    }

    public void handleChangePassword(HttpServletRequest request, User currentUser) {
        HttpSession session = request.getSession();
        UserDAO userDAO = new UserDAO();

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        currentPassword = currentPassword != null ? currentPassword : "";
        newPassword = newPassword != null ? newPassword : "";
        confirmPassword = confirmPassword != null ? confirmPassword : "";

        // 1. Validate không để trống
        if (currentPassword.trim().isEmpty()
                || newPassword.trim().isEmpty()
                || confirmPassword.trim().isEmpty()) {
            session.setAttribute("passwordError", "Vui lòng không để trống các trường mật khẩu.");
            return;
        }

        // 2. Validate mật khẩu mới >= 8 ký tự
        if (newPassword.length() < 8) {
            session.setAttribute("passwordError", "Mật khẩu mới phải có ít nhất 8 ký tự.");
            return;
        }

        // 3. Validate mật khẩu mới có ít nhất 1 chữ và 1 số
        if (!newPassword.matches(PASSWORD_REGEX)) {
            session.setAttribute("passwordError", "Mật khẩu mới phải bao gồm ít nhất 1 chữ và 1 số.");
            return;
        }

        // 4. Validate confirm password
        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute("passwordError", "Mật khẩu xác nhận không khớp.");
            return;
        }

        // 5. Kiểm tra mật khẩu hiện tại
        boolean correct = userDAO.checkPassword(currentUser.getUsername(), currentPassword);

        if (!correct) {
            session.setAttribute("passwordError", "Mật khẩu hiện tại không đúng.");
            return;
        }

        // 6. Đổi mật khẩu
        boolean changed = userDAO.changePassword(currentUser.getUsername(), newPassword);

        if (changed) {
            session.setAttribute("passwordSuccess", "Đổi mật khẩu thành công.");
        } else {
            session.setAttribute("passwordError", "Đổi mật khẩu thất bại.");
        }
    }
}
