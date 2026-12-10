<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS &mdash; Sign In</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/login.css?v=<%= System.currentTimeMillis() %>">
    </head>
    <body>

        <%-- Floating toast — không nằm trong card, không đẩy layout --%>
        <div class="toast-error" id="toastError"></div>

        <%-- Background decorative shapes --%>
        <div class="bg-shapes" aria-hidden="true">
            <div class="s1"></div>
            <div class="s2"></div>
            <div class="s3"></div>
            <div class="s4"></div>
            <div class="s5"></div>
            <div class="s6"></div>
        </div>

        <%-- max-w-md wrapper --%>
        <div class="login-wrapper">
            <div class="login-card">

                <%-- ── Header ─────────────────────────────────── --%>
                <div class="login-header">
                    <div class="app-icon">
                        <svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                        <path d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/>
                        </svg>
                    </div>
                    <h1 class="app-title">CMMS</h1>
                    <p class="app-subtitle">Construction Material Management System</p>
                    <p class="app-tagline">Secure access to the system</p>
                </div>

                <%-- ── Form section ───────────────────────────── --%>
                <div class="login-body">
                    <form id="loginForm"
                          class="login-form"
                          action="<c:url value='/login'/>"
                          method="post"
                          novalidate>

                        <%-- Username --%>
                        <div class="field-wrapper">
                            <input type="text"
                                   id="username"
                                   name="username"
                                   class="field-input"
                                   placeholder="Enter username"
                                   autocomplete="username"
                                   value="<c:out value='${param.username}'/>"
                                   required />
                        </div>

                        <%-- Password --%>
                        <div class="field-wrapper">
                            <input type="password"
                                   id="password"
                                   name="password"
                                   class="field-input has-eye"
                                   placeholder="Enter password"
                                   autocomplete="current-password"
                                   required />
                            <button type="button"
                                    class="toggle-password"
                                    id="togglePassword"
                                    aria-label="Show or hide password">
                                <svg id="eyeIcon" viewBox="0 0 24 24">
                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                                <circle cx="12" cy="12" r="3"/>
                                </svg>
                            </button>
                        </div>

                        <%-- Sign In button --%>
                        <button type="submit" class="btn-signin" id="btnSignIn">
                            Sign In
                        </button>
                        <div class="back-home-wrapper">
                            <a href="${pageContext.request.contextPath}/homepage" class="back-home-link">
                                &larr; Back to Home
                            </a>
                        </div>
                    </form>
                </div>

                <%-- ── Footer ─────────────────────────────────── --%>
                <div class="login-footer">
                    <p>&copy; 2026 CMMS. All rights reserved.</p>
                </div>

            </div><%-- /login-card --%>
        </div><%-- /login-wrapper --%>

        <%-- Nhúng file JS riêng biệt (Hãy kiểm tra lại đường dẫn thư mục cho đúng với dự án của bạn) --%>
        <script src="${pageContext.request.contextPath}/js/login.js"></script>

        <script>
            /* ── Nhận diện lỗi từ Server truyền xuống và gọi hàm showToast từ file bên ngoài ── */
            <c:if test="${not empty errorMessage}">
            window.addEventListener('DOMContentLoaded', function () {
                if (typeof showToast === "function") {
                    showToast("${errorMessage}");
                }
            });
            </c:if>
        </script>

    </body>
</html>