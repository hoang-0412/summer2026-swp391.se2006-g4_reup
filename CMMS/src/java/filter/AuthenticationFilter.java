package filter;

import model.User;
import dao.MenuDAO;
import service.PermissionService;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {"/*"})
public class AuthenticationFilter implements Filter {

    private final MenuDAO menuDAO = new MenuDAO();
    private final PermissionService permissionService = new PermissionService();

    // Cache map URL -> code (cấu trúc tĩnh, nạp 1 lần cho nhanh)
    private volatile Map<String, String> urlPermissionMap;

    private Map<String, String> getUrlPermissionMap() {
        if (urlPermissionMap == null) {
            synchronized (this) {
                if (urlPermissionMap == null) {
                    urlPermissionMap = menuDAO.getUrlPermissionMap();
                }
            }
        }
        return urlPermissionMap;
    }

    private String resolveRequiredCode(String path) {
        Map<String, String> permissionMap = getUrlPermissionMap();

        String bestCode = null;
        int bestLength = -1;

        for (Map.Entry<String, String> entry : permissionMap.entrySet()) {
            String baseUrl = entry.getKey();
            String code = entry.getValue();

            if (baseUrl == null || baseUrl.isEmpty() || code == null || code.isEmpty()) {
                continue;
            }

            if (isSameFeature(path, baseUrl)) {
                if (baseUrl.length() > bestLength) {
                    bestLength = baseUrl.length();
                    bestCode = code;
                }
            }
        }

        return bestCode;
    }

    private boolean isSameFeature(String path, String baseUrl) {
        if (path.equals(baseUrl)) {
            return true;
        }

        return path.startsWith(baseUrl + "-")
                || path.startsWith(baseUrl + "/");
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String contextPath = httpRequest.getContextPath();
        String requestURI = httpRequest.getRequestURI();

        // 1) Trang PUBLIC + tài nguyên tĩnh -> cho qua
        boolean isPublicPage = requestURI.equals(contextPath + "/login")
                || requestURI.equals(contextPath + "/homepage")
                || requestURI.equals(contextPath + "/logout")
                || requestURI.equals(contextPath + "/about")
                || requestURI.startsWith(contextPath + "/view/about")
                || requestURI.startsWith(contextPath + "/view/homepage")
                || requestURI.startsWith(contextPath + "/CSS/")
                || requestURI.startsWith(contextPath + "/js/")
                || requestURI.startsWith(contextPath + "/assests/")
                || requestURI.startsWith(contextPath + "/uploads/")
                || requestURI.startsWith(contextPath + "/image-serve")
                || requestURI.startsWith(contextPath + "/supplier-material-image")
                || requestURI.startsWith(contextPath + "/components/");

        if (isPublicPage) {
            chain.doFilter(request, response);
            return;
        }

        // 2) Chặn User chưa đăng nhập
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null) {
            httpResponse.sendRedirect(contextPath + "/login");
            return;
        }

        int roleId = currentUser.getRoleId();
        String role = currentUser.getRoleName().toUpperCase();
        String path = requestURI.substring(contextPath.length());   // bỏ context path

        // Tự động cập nhật menu trên sidebar từ Database để tránh lỗi cache session
        session.setAttribute("sidebarMenus", menuDAO.getMenusByRole(roleId));

        // 4) Trang chung cho mọi role đã đăng nhập
        if (path.equals("/dashboard") || path.equals("/profile")) {
            chain.doFilter(request, response);
            return;
        }
        //chặn gọi thẳng jsp
        if (path.startsWith("/view/")) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        // 5) Chặn CHÉO khu vực role (vd: Staff không được vào trang /manager-...)
        // So sánh case-insensitive để tránh lỗi do tên role lưu khác case trong DB
        boolean wrongArea
                = (path.contains("/admin-") && !role.equalsIgnoreCase("ADMIN"))
                || (path.contains("/manager-") && !role.equalsIgnoreCase("WAREHOUSE_MANAGER"))
                || (path.contains("/staff-") && !role.equalsIgnoreCase("WAREHOUSE_STAFF"))
                || (path.contains("/supplier-") && !role.equalsIgnoreCase("SUPPLIER"));
        if (wrongArea) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 6) Chặn theo QUYỀN chức năng (permission)
        // Lấy permission code yêu cầu từ DB (null = URL tự do, không cần quyền riêng)
        List<String> enabledModules = (List<String>) session.getAttribute("enabledModules");
        String requiredCode = resolveRequiredCode(path);

        if (requiredCode != null && !requiredCode.isEmpty()) {
            if (!permissionService.hasModule(roleId, enabledModules, requiredCode)) {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
