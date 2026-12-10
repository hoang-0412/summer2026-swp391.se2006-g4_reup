package service;

import dao.UserDAO;
import dao.RoleDAO;
import java.util.List;
import model.Role;
import model.User;
import utils.PasswordHasher;

public class AuthService {

    private UserDAO userDAO = new UserDAO();
    private RoleDAO roleDAO = new RoleDAO();

    public enum LoginStatus {
        SUCCESS,
        USER_NOT_FOUND,
        ACCOUNT_INACTIVE,
        WRONG_PASSWORD
    }

    public static class LoginResult {
        private final LoginStatus status;
        private final User user;

        public LoginResult(LoginStatus status, User user) {
            this.status = status;
            this.user = user;
        }

        public LoginStatus getStatus() {
            return status;
        }

        public User getUser() {
            return user;
        }

        public boolean isSuccess() {
            return status == LoginStatus.SUCCESS;
        }
    }

    public User login(String username, String password) {
        LoginResult result = loginWithResult(username, password);
        return result.isSuccess() ? result.getUser() : null;
    }

    public LoginResult loginWithResult(String username, String password) {
        if (username == null || password == null) {
            return new LoginResult(LoginStatus.USER_NOT_FOUND, null);
        }

        User user = userDAO.findByUsername(username.trim());

        if (user == null) {
            return new LoginResult(LoginStatus.USER_NOT_FOUND, null);
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return new LoginResult(LoginStatus.ACCOUNT_INACTIVE, user);
        }

        if (!PasswordHasher.checkPassword(password, user.getPasswordHash())) {
            return new LoginResult(LoginStatus.WRONG_PASSWORD, user);
        }

        return new LoginResult(LoginStatus.SUCCESS, user);
    }

    public List<User> getUsersByRole(int roleId) {
        return userDAO.getUsersByRole(roleId);
    }

    public List<Role> getAllRoles() {
        return roleDAO.getAllRoles();
    }
}