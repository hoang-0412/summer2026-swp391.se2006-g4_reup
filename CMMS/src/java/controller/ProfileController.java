package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import model.User;
import service.ProfileService;

@WebServlet("/profile")
public class ProfileController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        ProfileService profileService = new ProfileService();

        User profile = profileService.getProfile(currentUser.getUserId());

        if (profile == null) {
            System.out.println("Không tìm thấy Profile trong DB cho UserID: " + currentUser.getUserId());
            request.setAttribute("errorMessage", "Không tìm thấy thông tin người dùng.");
            // Tạo đối tượng rỗng để tránh lỗi sập trang (NullPointerException) ngoài JSP
            profile = new User(); 
        }

        // Đẩy toàn bộ thông báo từ Session sang Request (nếu có) để JSP hiển thị
        consumeSessionMessages(request, session);

        String initials = "";
        if (profile.getFullName() != null) {
            for (String word : profile.getFullName().trim().split("\\s+")) {
                if (!word.isEmpty()) {
                    initials += word.substring(0, 1).toUpperCase();
                }
            }
        }
        
        request.setAttribute("profile", profile);
        request.setAttribute("initials", initials);

        request.getRequestDispatcher("/view/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        ProfileService profileService = new ProfileService();

        switch (action) {
            case "updateProfile":
                profileService.handleUpdateProfile(request, currentUser);
                break;
            case "changePassword":
                profileService.handleChangePassword(request, currentUser);
                break;
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    /**
     * Di chuyển thông điệp tạm thời từ Session sang Request scope và xóa dấu vết ngay
     */
    private void consumeSessionMessages(HttpServletRequest request, HttpSession session) {
        String[] keys = {"errorMessage", "successMessage", "passwordError", "passwordSuccess"};
        for (String key : keys) {
            if (session.getAttribute(key) != null) {
                request.setAttribute(key, session.getAttribute(key));
                session.removeAttribute(key); 
            }
        }
    }
}