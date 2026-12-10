package controller;

import dao.AccessLogDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import model.AccessLog;
import model.User;

@WebServlet(name = "LogoutController", urlPatterns = {"/logout"})
public class LogoutController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            User currentUser = (User) session.getAttribute("currentUser");

            if (currentUser != null) {
                recordAccessLog(
                        request,
                        currentUser,
                        "LOGOUT",
                        "User logged out"
                );
            }

            session.invalidate();
        }

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                cookie.setMaxAge(0);
                cookie.setPath("/");
                response.addCookie(cookie);
            }
        }

        response.sendRedirect(request.getContextPath() + "/homepage");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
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