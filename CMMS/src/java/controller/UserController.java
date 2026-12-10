package controller;

import dao.AccessLogDAO;
import model.AccessLog;
import model.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.AuthService;
import service.AuthService.LoginResult;
import service.AuthService.LoginStatus;
import service.PermissionService;

@WebServlet(name = "UserController", urlPatterns = {"/login"})
public class UserController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("currentUser") != null) {
            request.getRequestDispatcher("homepage").forward(request, response);
            return;
        }

        request.getRequestDispatcher("view/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userParam = request.getParameter("username");
        String passParam = request.getParameter("password");

        if (userParam == null || userParam.trim().isEmpty() || passParam == null || passParam.isEmpty()) {
            request.setAttribute("errorMessage", "Tài khoản hoặc mật khẩu không được để trống!");
            request.getRequestDispatcher("view/login.jsp").forward(request, response);
            return;
        }

        AuthService authService = new AuthService();
        LoginResult loginResult = authService.loginWithResult(userParam.trim(), passParam);

        if (loginResult.getStatus() == LoginStatus.SUCCESS) {
            User user = loginResult.getUser();

            recordAccessLog(
                    request,
                    user,
                    "LOGIN",
                    "User logged in successfully"
            );

            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", user);

            PermissionService permissionService = new PermissionService();
            permissionService.initDefaultPermissions(user.getUserId(), user.getRoleId());
            session.setAttribute(
                    "enabledModules",
                    permissionService.getEnabledModuleCodes(user.getUserId())
            );

            response.sendRedirect(request.getContextPath() + "/homepage");
            return;
        }

        if (loginResult.getStatus() == LoginStatus.ACCOUNT_INACTIVE) {
            User user = loginResult.getUser();

            recordAccessLog(
                    request,
                    user,
                    "LOGIN_BLOCKED",
                    "Login blocked because account is inactive"
            );

            request.setAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu không chính xác hoặc tài khoản bị khóa.");
            request.getRequestDispatcher("view/login.jsp").forward(request, response);
            return;
        }

        /*
         * Không ghi AccessLogs cho:
         * - USER_NOT_FOUND
         * - WRONG_PASSWORD
         */
        request.setAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu không chính xác hoặc tài khoản bị khóa.");
        request.getRequestDispatcher("view/login.jsp").forward(request, response);
    }

    private void recordAccessLog(HttpServletRequest request, User user, String action, String description) {
        if (user == null) {
            return;
        }

        try {
            AccessLog log = new AccessLog();
            log.setUserId(user.getUserId());
            log.setAction(action);
            log.setDescription(description);
            log.setIpAddress(getClientIp(request));

            new AccessLogDAO().insertAccessLog(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");

        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }
}