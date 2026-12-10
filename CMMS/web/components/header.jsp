<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@page import="model.User" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    String currentURI = request.getRequestURI();
    boolean isHome = currentURI.contains("/homepage") || currentURI.endsWith("/") || currentURI.endsWith("/CMMS");
    boolean isAbout = currentURI.contains("/about");
    boolean isDashboard = currentURI.contains("/dashboard");
%>

<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/header-footer.css">
    <script src="${pageContext.request.contextPath}/js/header-footer.js" defer></script>

    <nav class="navbar navbar-expand-xl navbar-custom py-3">
        <div class="container-fluid px-4 px-lg-5">
            <!-- Logo Brand -->
            <a class="navbar-brand d-flex align-items-center" href="${pageContext.request.contextPath}/homepage">
                <div class="logo-box me-2">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64" class="logo-svg"
                         style="width: 42px; height: 42px; fill: #ffc107;">
                        <!-- Tower Crane -->
                        <path
                            d="M18 6h-6v4h4v36h-4v4h12v-4h-4V14h36v-4H18V6zm10 8h4v4h-4v-4zm8 0h4v4h-4v-4zm8 0h4v4h-4v-4zm8 0h4v4h-4v-4z" />
                        <path d="M50 18v8h-2v2h6v-2h-2v-8h-2z" />
                        <!-- Buildings -->
                        <path d="M4 36h8v18H4V36zm10-10h10v28H14V26zm12 12h8v16h-8V38z" opacity="0.85" />
                        <!-- Details on buildings -->
                        <path
                            d="M6 40h4v2H6v-2zm0 6h4v2H6v-2zm10-10h2v2h-2v-2zm0 6h2v2h-2v-2zm0 6h2v2h-2v-2zm6-12h2v2h-2v-2zm0 6h2v2h-2v-2zm0 6h2v2h-2v-2z"
                            fill="#001529" />
                    </svg>
                </div>
                <div class="brand-text-container d-flex align-items-center">
                    <span class="brand-title font-weight-bold text-white fs-3 me-3"
                          style="font-family: 'Plus Jakarta Sans', 'Segoe UI', sans-serif;">CMMS</span>
                    <div class="brand-divider"
                         style="width: 1px; height: 28px; background-color: rgba(255,255,255,0.15);"></div>
                    <div class="brand-subtitle text-white-50 ms-3 d-flex flex-column justify-content-center">
                        <span class="subtitle-line1 text-uppercase fw-semibold"
                              style="font-size: 10px; letter-spacing: 0.5px; line-height: 1.2; font-family: 'Plus Jakarta Sans', sans-serif;">Construction
                            Material</span>
                        <span class="subtitle-line2 text-uppercase fw-semibold"
                              style="font-size: 10px; letter-spacing: 0.5px; line-height: 1.2; font-family: 'Plus Jakarta Sans', sans-serif;">Management
                            System</span>
                    </div>
                </div>
            </a>

            <!-- Responsive Hamburger Toggler -->
            <button class="navbar-toggler border-0 text-white" type="button" data-bs-toggle="collapse"
                    data-bs-target="#navbarMenu" aria-controls="navbarMenu" aria-expanded="false"
                    aria-label="Toggle navigation">
                <span class="navbar-toggler-icon" style="filter: invert(1);"></span>
            </button>

            <!-- Navbar Menu Options -->
            <div class="collapse navbar-collapse" id="navbarMenu">
                <ul class="navbar-nav mx-auto align-items-center">
                    <li class="nav-item">
                        <a class="nav-link <%= isHome ? "active" : "" %>" href="${pageContext.request.contextPath}/homepage">
                            <i class="fa-solid fa-house nav-icon"></i>
                            <span>Home</span>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link <%= isDashboard ? "active" : "" %>" href="${pageContext.request.contextPath}/dashboard">
                            <i class="fa-solid fa-chart-column nav-icon"></i>
                            <span>Dashboard</span>
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link <%= isAbout ? "active" : "" %>" href="${pageContext.request.contextPath}/about">
                            <i class="fa-solid fa-address-card nav-icon"></i>
                            <span>About us</span>
                        </a>
                    </li>
                    <!--                    <li class="nav-item">
                                            <a class="nav-link" href="${pageContext.request.contextPath}/contact">
                                                <i class="fa-solid fa-envelope nav-icon"></i>
                                                <span>Contact</span>
                                            </a>
                                        </li>-->
                </ul>

                <!-- Auth Buttons -->
                <div class="d-flex align-items-center gap-2 nav-auth-buttons">
                    <%
                        User _currentUser = (User) session.getAttribute("currentUser");
                        if (_currentUser != null) {
                            String _fullName = _currentUser.getFullName();
                            String _roleName  = _currentUser.getRoleName() != null ? _currentUser.getRoleName() : "";
                            String _initials  = "?";
                            if (_fullName != null && !_fullName.trim().isEmpty()) {
                                String[] _parts = _fullName.trim().split("\\s+");
                                if (_parts.length == 1) {
                                    _initials = String.valueOf(_parts[0].charAt(0)).toUpperCase();
                                } else {
                                    _initials = (String.valueOf(_parts[0].charAt(0)) + String.valueOf(_parts[_parts.length - 1].charAt(0))).toUpperCase();
                                }
                            }
                    %>
                    <!-- ── User avatar dropdown ── -->
                    <div class="user-dropdown" id="userDropdown">
                        <button class="user-avatar-btn" id="userAvatarBtn" aria-expanded="false" aria-haspopup="true">
                            <a href="${pageContext.request.contextPath}/profile" class="avatar-link">
                                <span class="avatar-circle"><%= _initials %></span>
                            </a>
                            <div class="user-info-inline">
                                <span class="user-fullname"><%= _fullName %></span>
                                <span class="user-role"><%= _roleName %></span>
                            </div>
                            <svg class="chevron-icon" viewBox="0 0 20 20" fill="currentColor" aria-hidden="true">
                                <path fill-rule="evenodd" d="M5.23 7.21a.75.75 0 011.06.02L10 11.168l3.71-3.938a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z" clip-rule="evenodd"/>
                            </svg>
                        </button>
                        <div class="dropdown-menu-custom" id="userMenu" role="menu">
                            <a href="${pageContext.request.contextPath}/profile" class="dropdown-item-custom" role="menuitem">
                                <i class="fa-solid fa-gear"></i>
                                Account Settings
                            </a>
                            <div class="dropdown-divider-custom"></div>
                            <a href="${pageContext.request.contextPath}/logout" class="dropdown-item-custom signout" role="menuitem">
                                <i class="fa-solid fa-right-from-bracket"></i>
                                Sign Out
                            </a>
                        </div>
                    </div>
                    <% } else { %>
                    <a href="<c:url value='view/login.jsp'/>"
                       class="btn btn-login-custom px-4 py-2 d-flex align-items-center gap-2">
                        <i class="fa-solid fa-user"></i>
                        <span>Login</span>
                    </a>
                    <% } %>
                </div>

            </div>
        </div>
    </nav>


