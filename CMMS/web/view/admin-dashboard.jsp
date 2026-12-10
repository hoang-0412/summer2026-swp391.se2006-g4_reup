<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Admin Dashboard</title>

        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4.2/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/admin-dashboard.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>
        <jsp:include page="../components/header.jsp" />

        <div class="row flex-grow-1 dashboard-page-wrapper admin-dashboard-v2">
            <div class="col-md-3 col-lg-2 p-0 d-flex flex-column align-items-stretch sidebar-wrapper">
                <jsp:include page="../components/dashboard-sidebar.jsp"/>
            </div>

            <main class="main">

                <!-- Header -->
                <div class="dashboard-header">
                    <div>
                        <h1>Admin Dashboard</h1>
                    </div>
                </div>

                <!-- Overview Cards -->
                <section class="overview-grid">

                    <div class="overview-card primary-card">
                        <div class="card-icon">
                            <i class="fa-solid fa-users"></i>
                        </div>
                        <div>
                            <p>Tổng Tài Khoản</p>
                            <h2>${totalUsers}</h2>
                        </div>
                    </div>

                    <div class="overview-card success-card">
                        <div class="card-icon">
                            <i class="fa-solid fa-user-check"></i>
                        </div>
                        <div>
                            <p>Tài Khoản Hoạt Động</p>
                            <h2>${activeUsers}</h2>
                        </div>
                    </div>

                    <div class="overview-card danger-card">
                        <div class="card-icon">
                            <i class="fa-solid fa-user-lock"></i>
                        </div>
                        <div>
                            <p>Tài Khoản Bị Khóa</p>
                            <h2>${inactiveUsers}</h2>
                        </div>
                    </div>

                    <div class="overview-card blue-card">
                        <div class="card-icon">
                            <i class="fa-solid fa-user-tie"></i>
                        </div>
                        <div>
                            <p>Quản Lý</p>
                            <h2>${totalManagers}</h2>
                        </div>
                    </div>

                    <div class="overview-card purple-card">
                        <div class="card-icon">
                            <i class="fa-solid fa-helmet-safety"></i>
                        </div>
                        <div>
                            <p>Nhân Viên</p>
                            <h2>${totalStaff}</h2>
                        </div>
                    </div>

                    <div class="overview-card warning-card">
                        <div class="card-icon">
                            <i class="fa-solid fa-truck-field"></i>
                        </div>
                        <div>
                            <p>Nhà Cung Cấp</p>
                            <h2>${totalSuppliers}</h2>
                        </div>
                    </div>

                </section>

                <!-- Admin Action Center -->
                <section class="dashboard-section">
                    <div class="section-header">
                        <div>
                            <h3>Tổng Quan chức Năng Admin</h3>
                            <p>Truy cập nhanh đến các chức năng của Admin.</p>
                        </div>
                    </div>

                    <div class="action-grid">

                        <a class="action-card" href="${pageContext.request.contextPath}/admin-users-management?action=createForm">
                            <i class="fa-solid fa-user-plus"></i>
                            <div>
                                <h4>Thêm Tài Khoản</h4>
                                <p>Tạo nhanh tài khoản cho Quản Lý hoặc Nhân Viên mới.</p>
                            </div>
                        </a>

                        <a class="action-card" href="${pageContext.request.contextPath}/admin-users-management">
                            <i class="fa-solid fa-users-gear"></i>
                            <div>
                                <h4>Tài Khoản Người Dùng</h4>
                                <p>Tìm kiếm, Bộ lọc, Xem trạng thái người dùng.</p>
                            </div>
                        </a>

                        <a class="action-card" href="${pageContext.request.contextPath}/admin-roles-permissions">
                            <i class="fa-solid fa-shield-halved"></i>
                            <div>
                                <h4>Vai Trò Và Quyền Hạn</h4>
                                <p>Kiểm soát phân quyền chức năng theo vai trò và người dùng cụ thể.</p>
                            </div>
                        </a>

                        <a class="action-card" href="${pageContext.request.contextPath}/admin-access-logs">
                            <i class="fa-solid fa-clock-rotate-left"></i>
                            <div>
                                <h4>Nhật Ký Truy Cập</h4>
                                <p>Giám sát các hoạt động đăng nhập, đăng xuất</p>
                            </div>
                        </a>

                    </div>
                </section>

                <div class="two-column-grid">

                    <!-- User Account Summary -->
                    <section class="dashboard-section">
                        <div class="section-header">
                            <div>
                                <h3>Tổng Quan Tài Khoản Người Dùng</h3>
                                <p>Phân chia tài khoản theo vai trò và trạng thái.</p>
                            </div>

                            <a class="section-link" href="${pageContext.request.contextPath}/admin-users-management">
                                View all
                            </a>
                        </div>

                        <div class="table-responsive">
                            <table class="summary-table">
                                <thead>
                                    <tr>
                                        <th>Role</th>
                                        <th>Total</th>
                                        <th>Active</th>
                                        <th>Inactive</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    <tr>
                                        <td><strong>Warehouse Manager</strong></td>
                                        <td>${managerTotal}</td>
                                        <td>
                                            <span class="status-badge active">${managerActive}</span>
                                        </td>
                                        <td>
                                            <span class="status-badge inactive">${managerInactive}</span>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td><strong>Warehouse Staff</strong></td>
                                        <td>${staffTotal}</td>
                                        <td>
                                            <span class="status-badge active">${staffActive}</span>
                                        </td>
                                        <td>
                                            <span class="status-badge inactive">${staffInactive}</span>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td><strong>Supplier</strong></td>
                                        <td>${supplierTotal}</td>
                                        <td>
                                            <span class="status-badge active">${supplierActive}</span>
                                        </td>
                                        <td>
                                            <span class="status-badge inactive">${supplierInactive}</span>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </section>

                    <!-- Access & Security Summary -->
                    <section class="dashboard-section">
                        <div class="section-header">
                            <div>
                                <h3>Tổng Quan Truy Cập</h3>
                                <p>Tổng quan lượng truy cập ngày hôm nay.</p>
                            </div>

                            <a class="section-link" href="${pageContext.request.contextPath}/admin-access-logs">
                                View logs
                            </a>
                        </div>

                        <div class="security-grid">

                            <a class="security-card" href="${pageContext.request.contextPath}/admin-access-logs?quickFilter=LOGIN">
                                <span>Login Today</span>
                                <strong>${loginToday}</strong>
                            </a>

                            <a class="security-card" href="${pageContext.request.contextPath}/admin-access-logs?quickFilter=ACTIVE_USERS">
                                <span>Active Users Today</span>
                                <strong>${activeUsersToday}</strong>
                            </a>

                            <a class="security-card" href="${pageContext.request.contextPath}/admin-access-logs?quickFilter=LOGOUT">
                                <span>Logout Today</span>
                                <strong>${logoutToday}</strong>
                            </a>

                            <a class="security-card danger" href="${pageContext.request.contextPath}/admin-access-logs?quickFilter=LOGIN_BLOCKED">
                                <span>Blocked Logins</span>
                                <strong>${blockedLoginToday}</strong>
                            </a>

                        </div>
                    </section>

                </div>

                <div class="two-column-grid">

                    <!-- Account Creation Trend -->
                    <section class="dashboard-section trend-section">
                        <div class="section-header">
                            <div>
                                <h3>Xu Hướng Tạo Tài Khoản</h3>
                                <p>Các tài khoản mới được tạo trong 6 tháng qua.</p>
                            </div>
                        </div>

                        <div class="vertical-trend-content">

                            <div class="vertical-chart">

                                <div class="vertical-chart-item">
                                    <div class="bar-value">${month1Total}</div>
                                    <div class="bar-wrapper">
                                        <div class="bar-fill" style="height: ${month1Percent}%;"></div>
                                    </div>
                                    <div class="bar-label">${month1Label}</div>
                                </div>

                                <div class="vertical-chart-item">
                                    <div class="bar-value">${month2Total}</div>
                                    <div class="bar-wrapper">
                                        <div class="bar-fill" style="height: ${month2Percent}%;"></div>
                                    </div>
                                    <div class="bar-label">${month2Label}</div>
                                </div>

                                <div class="vertical-chart-item">
                                    <div class="bar-value">${month3Total}</div>
                                    <div class="bar-wrapper">
                                        <div class="bar-fill" style="height: ${month3Percent}%;"></div>
                                    </div>
                                    <div class="bar-label">${month3Label}</div>
                                </div>

                                <div class="vertical-chart-item">
                                    <div class="bar-value">${month4Total}</div>
                                    <div class="bar-wrapper">
                                        <div class="bar-fill" style="height: ${month4Percent}%;"></div>
                                    </div>
                                    <div class="bar-label">${month4Label}</div>
                                </div>

                                <div class="vertical-chart-item">
                                    <div class="bar-value">${month5Total}</div>
                                    <div class="bar-wrapper">
                                        <div class="bar-fill" style="height: ${month5Percent}%;"></div>
                                    </div>
                                    <div class="bar-label">${month5Label}</div>
                                </div>

                                <div class="vertical-chart-item">
                                    <div class="bar-value">${month6Total}</div>
                                    <div class="bar-wrapper">
                                        <div class="bar-fill" style="height: ${month6Percent}%;"></div>
                                    </div>
                                    <div class="bar-label">${month6Label}</div>
                                </div>
                            </div>
                        </div>
                    </section>

                    <!-- Recent Access Logs -->
                    <section class="dashboard-section">
                        <div class="section-header">
                            <div>
                                <h3>Các Truy Cập Gần đây</h3>
                                <p>Các hoạt động truy cập gần đây nhất.</p>
                            </div>

                            <a class="section-link" href="${pageContext.request.contextPath}/admin-access-logs">
                                View all
                            </a>
                        </div>

                        <div class="recent-log-list">

                            <c:forEach var="log" items="${recentActivities}">
                                <div class="recent-log-item">
                                    <div>
                                        <strong>${log.username}</strong>
                                        <p>${log.description}</p>
                                        <small>
                                            <fmt:formatDate value="${log.createdAt}" pattern="HH:mm dd/MM/yyyy"/>
                                        </small>
                                    </div>

                                    <c:choose>
                                        <c:when test="${log.action == 'LOGIN_BLOCKED'}">
                                            <span class="action-badge danger">${log.action}</span>
                                        </c:when>

                                        <c:when test="${log.action == 'LOGIN'}">
                                            <span class="action-badge success">${log.action}</span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="action-badge neutral">${log.action}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:forEach>

                            <c:if test="${empty recentActivities}">
                                <div class="empty-row">
                                    No recent activities available.
                                </div>
                            </c:if>

                        </div>
                    </section>

                </div>

            </main>
        </div>

        <jsp:include page="../components/footer.jsp" />

        <script src="${pageContext.request.contextPath}/js/admin-dashboard.js"></script>
    </body>
</html>