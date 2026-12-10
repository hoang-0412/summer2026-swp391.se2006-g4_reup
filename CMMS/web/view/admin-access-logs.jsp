<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Access Logs</title>

        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4.2/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/admin-dashboard.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>
        <jsp:include page="../components/header.jsp" />

        <div class="row flex-grow-1">
            <div class="col-md-3 col-lg-2 p-0 d-flex flex-column align-items-stretch sidebar-wrapper">
                <jsp:include page="../components/dashboard-sidebar.jsp"/>
            </div>

            <main class="main">
                <div class="header">
                    <h1>Nhật ký truy cập</h1>
                    <div class="update-time">
                        Access Logs
                    </div>
                </div>

                <c:if test="${not empty dateError}">
                    <div class="alert alert-warning">
                        ${dateError}
                    </div>
                </c:if>

                <div class="chart-card mb-4">
                    <div class="user-card-head">
                        <h3>
                            <i class="fa-solid fa-filter"></i>
                            Bộ lọc & tìm kiếm
                        </h3>
                    </div>
                    <form method="get" action="${pageContext.request.contextPath}/admin-access-logs" class="row g-3 align-items-end">
                        <div class="col-md-2">
                            <label class="form-label">Tìm kiếm</label>
                            <input type="text"
                                   name="keyword"
                                   class="form-control"
                                   value="${keyword}"
                                   placeholder="Username/Name/Role">
                        </div>

                        <div class="col-md-2">
                            <label class="form-label">Hành động</label>
                            <select name="action" class="form-select">
                                <option value="ALL" ${selectedAction == 'ALL' ? 'selected' : ''}>Tất cả</option>
                                <option value="LOGIN" ${selectedAction == 'LOGIN' ? 'selected' : ''}>LOGIN</option>
                                <option value="LOGOUT" ${selectedAction == 'LOGOUT' ? 'selected' : ''}>LOGOUT</option>
                                <option value="LOGIN_BLOCKED" ${selectedAction == 'LOGIN_BLOCKED' ? 'selected' : ''}>LOGIN_BLOCKED</option>
                            </select>
                        </div>

                        <div class="col-md-2">
                            <label class="form-label">Khoảng thời gian</label>
                            <select name="timeRange" class="form-select">
                                <option value="ALL" ${timeRange == 'ALL' ? 'selected' : ''}>Tất cả</option>
                                <option value="TODAY" ${timeRange == 'TODAY' ? 'selected' : ''}>Hôm nay</option>
                                <option value="LAST_7_DAYS" ${timeRange == 'LAST_7_DAYS' ? 'selected' : ''}>7 ngày gần nhất</option>
                                <option value="LAST_30_DAYS" ${timeRange == 'LAST_30_DAYS' ? 'selected' : ''}>30 ngày gần nhất</option>
                                <option value="THIS_MONTH" ${timeRange == 'THIS_MONTH' ? 'selected' : ''}>Tháng này</option>
                                <option value="CUSTOM" ${timeRange == 'CUSTOM' ? 'selected' : ''}>Tùy chọn</option>
                            </select>
                        </div>

                        <div class="col-md-2">
                            <label class="form-label">Từ ngày</label>
                            <input type="date"
                                   name="fromDate"
                                   class="form-control"
                                   value="${fromDate}">
                        </div>

                        <div class="col-md-2">
                            <label class="form-label">Đến ngày</label>
                            <input type="date"
                                   name="toDate"
                                   class="form-control"
                                   value="${toDate}">
                        </div>

                        <div class="col-md-1">
                            <button type="submit"
                                    class="btn btn-primary w-100"
                                    title="Tìm kiếm"
                                    aria-label="Tìm kiếm">
                                <i class="fa-solid fa-magnifying-glass"></i>
                            </button>
                        </div>

                        <div class="col-md-1">
                            <a href="${pageContext.request.contextPath}/admin-access-logs"
                               class="btn btn-outline-secondary w-100"
                               title="Đặt lại bộ lọc"
                               aria-label="Đặt lại bộ lọc">
                                <i class="fa-solid fa-rotate-left"></i>
                            </a>
                        </div>
                    </form>
                </div>

                <c:url var="loginCardUrl" value="/admin-access-logs">
                    <c:param name="keyword" value="${keyword}" />
                    <c:param name="timeRange" value="${timeRange}" />
                    <c:param name="fromDate" value="${fromDate}" />
                    <c:param name="toDate" value="${toDate}" />
                    <c:param name="quickFilter" value="LOGIN" />
                </c:url>

                <c:url var="activeUsersCardUrl" value="/admin-access-logs">
                    <c:param name="keyword" value="${keyword}" />
                    <c:param name="timeRange" value="${timeRange}" />
                    <c:param name="fromDate" value="${fromDate}" />
                    <c:param name="toDate" value="${toDate}" />
                    <c:param name="quickFilter" value="ACTIVE_USERS" />
                </c:url>

                <c:url var="logoutCardUrl" value="/admin-access-logs">
                    <c:param name="keyword" value="${keyword}" />
                    <c:param name="timeRange" value="${timeRange}" />
                    <c:param name="fromDate" value="${fromDate}" />
                    <c:param name="toDate" value="${toDate}" />
                    <c:param name="quickFilter" value="LOGOUT" />
                </c:url>

                <c:url var="blockedCardUrl" value="/admin-access-logs">
                    <c:param name="keyword" value="${keyword}" />
                    <c:param name="timeRange" value="${timeRange}" />
                    <c:param name="fromDate" value="${fromDate}" />
                    <c:param name="toDate" value="${toDate}" />
                    <c:param name="quickFilter" value="LOGIN_BLOCKED" />
                </c:url>

                <div class="row g-3 mb-4">
                    <div class="col-md-3">
                        <a href="${loginCardUrl}" class="access-card-link ${quickFilter == 'LOGIN' ? 'active-card' : ''}">
                            <div class="chart-card h-100">
                                <div class="d-flex align-items-center justify-content-between">
                                    <div>
                                        <b><p class="text-muted mb-1">Số lượt đăng nhập</p></b>
                                        <h3 class="mb-0">${totalLogin}</h3>
                                    </div>
                                    <div class="fs-2 text-success">
                                        <i class="fa-solid fa-right-to-bracket"></i>
                                    </div>
                                </div>
                            </div>
                        </a>
                    </div>

                    <div class="col-md-3">
                        <a href="${activeUsersCardUrl}" class="access-card-link ${quickFilter == 'ACTIVE_USERS' ? 'active-card' : ''}">
                            <div class="chart-card h-100">
                                <div class="d-flex align-items-center justify-content-between">
                                    <div>
                                        <b><p class="text-muted mb-1">Số người dùng truy cập</p></b>
                                        <h3 class="mb-0">${uniqueLoginUsers}</h3>
                                    </div>
                                    <div class="fs-2 text-primary">
                                        <i class="fa-solid fa-users"></i>
                                    </div>
                                </div>
                            </div>
                        </a>
                    </div>

                    <div class="col-md-3">
                        <a href="${logoutCardUrl}" class="access-card-link ${quickFilter == 'LOGOUT' ? 'active-card' : ''}">
                            <div class="chart-card h-100">
                                <div class="d-flex align-items-center justify-content-between">
                                    <div>
                                        <b><p class="text-muted mb-1">Số lượt đăng xuất</p></b>
                                        <h3 class="mb-0">${totalLogout}</h3>
                                    </div>
                                    <div class="fs-2 text-info">
                                        <i class="fa-solid fa-right-from-bracket"></i>
                                    </div>
                                </div>
                            </div>
                        </a>
                    </div>

                    <div class="col-md-3">
                        <a href="${blockedCardUrl}" class="access-card-link ${quickFilter == 'LOGIN_BLOCKED' ? 'active-card' : ''}">
                            <div class="chart-card h-100">
                                <div class="d-flex align-items-center justify-content-between">
                                    <div>
                                        <b><p class="text-muted mb-1">Số đăng nhập bị chặn</p></b>
                                        <h3 class="mb-0">${totalLoginBlocked}</h3>
                                    </div>
                                    <div class="fs-2 text-danger">
                                        <i class="fa-solid fa-triangle-exclamation"></i>
                                    </div>
                                </div>
                            </div>
                        </a>
                    </div>
                </div>

                <div class="chart-card table-responsive-container">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <div class="user-card-head">
                            <h3>
                                <i class="fa-solid fa-users"></i>

                                <c:choose>
                                    <c:when test="${quickFilter == 'ACTIVE_USERS'}">
                                        Người dùng hoạt động gần nhất
                                    </c:when>
                                    <c:when test="${quickFilter == 'LOGIN'}">
                                        Các lượt truy cập hệ thống
                                    </c:when>
                                    <c:when test="${quickFilter == 'LOGOUT'}">
                                        Các lượt đăng xuất
                                    </c:when>
                                    <c:when test="${quickFilter == 'LOGIN_BLOCKED'}">
                                        Các lượt đăng nhập bị chặn
                                    </c:when>
                                    <c:otherwise>
                                        Danh sách truy cập
                                    </c:otherwise>
                                </c:choose>
                            </h3>
                        </div>
                        <c:choose>
                            <c:when test="${quickFilter == 'ACTIVE_USERS'}">
                                <span class="badge bg-secondary">${totalRecords} người dùng</span>
                            </c:when>
                            <c:when test="${quickFilter == 'LOGIN'}">
                                <span class="badge bg-secondary">${totalRecords} lượt đăng nhập</span>
                            </c:when>
                            <c:when test="${quickFilter == 'LOGOUT'}">
                                <span class="badge bg-secondary">${totalRecords} lượt đăng xuất</span>
                            </c:when>
                            <c:when test="${quickFilter == 'LOGIN_BLOCKED'}">
                                <span class="badge bg-secondary">${totalRecords} lượt bị chặn</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-secondary">${totalRecords} bản ghi</span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="table-responsive">
                        <table class="activity-table">
                            <thead>
                                <tr>
                                    <th>Time</th>
                                    <th>Username</th>
                                    <th>Full Name</th>
                                    <th>Role</th>
                                    <th>Action</th>
                                    <th>IP Address</th>
                                    <th>Description</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:if test="${empty accessLogs}">
                                    <tr>
                                        <td colspan="7" style="text-align: center;">
                                            Không có nhật ký truy cập nào.
                                        </td>
                                    </tr>
                                </c:if>

                                <c:forEach var="log" items="${accessLogs}">
                                    <tr>
                                        <td>
                                            <fmt:formatDate value="${log.createdAt}" pattern="HH:mm dd/MM/yyyy"/>
                                        </td>

                                        <td>
                                            <strong style="color: #2563eb;">${log.username}</strong>
                                        </td>

                                        <td>
                                            ${log.fullName}
                                        </td>

                                        <td>
                                            ${log.roleName}
                                        </td>

                                        <td>
                                            <c:choose>
                                                <c:when test="${log.action == 'LOGIN'}">
                                                    <span class="badge bg-success">LOGIN</span>
                                                </c:when>

                                                <c:when test="${log.action == 'LOGOUT'}">
                                                    <span class="badge bg-primary">LOGOUT</span>
                                                </c:when>

                                                <c:when test="${log.action == 'LOGIN_BLOCKED'}">
                                                    <span class="badge bg-danger">LOGIN_BLOCKED</span>
                                                </c:when>

                                                <c:otherwise>
                                                    <span class="badge bg-secondary">${log.action}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td>
                                            ${log.ipAddress}
                                        </td>

                                        <td>
                                            ${log.description}
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <c:if test="${totalPage > 1}">
                        <nav class="mt-4">
                            <ul class="pagination justify-content-center">

                                <c:choose>
                                    <c:when test="${currentPage > 1}">
                                        <c:url var="prevUrl" value="/admin-access-logs">
                                            <c:param name="page" value="${currentPage - 1}" />
                                            <c:param name="keyword" value="${keyword}" />
                                            <c:param name="action" value="${selectedAction}" />
                                            <c:param name="timeRange" value="${timeRange}" />
                                            <c:param name="fromDate" value="${fromDate}" />
                                            <c:param name="toDate" value="${toDate}" />
                                            <c:param name="quickFilter" value="${quickFilter}" />
                                        </c:url>

                                        <li class="page-item">
                                            <a class="page-link" href="${prevUrl}">Previous</a>
                                        </li>
                                    </c:when>

                                    <c:otherwise>
                                        <li class="page-item disabled">
                                            <span class="page-link">Previous</span>
                                        </li>
                                    </c:otherwise>
                                </c:choose>

                                <li class="page-item active">
                                    <span class="page-link">${currentPage} / ${totalPage}</span>
                                </li>

                                <c:choose>
                                    <c:when test="${currentPage < totalPage}">
                                        <c:url var="nextUrl" value="/admin-access-logs">
                                            <c:param name="page" value="${currentPage + 1}" />
                                            <c:param name="keyword" value="${keyword}" />
                                            <c:param name="action" value="${selectedAction}" />
                                            <c:param name="timeRange" value="${timeRange}" />
                                            <c:param name="fromDate" value="${fromDate}" />
                                            <c:param name="toDate" value="${toDate}" />
                                            <c:param name="quickFilter" value="${quickFilter}" />
                                        </c:url>

                                        <li class="page-item">
                                            <a class="page-link" href="${nextUrl}">Next</a>
                                        </li>
                                    </c:when>

                                    <c:otherwise>
                                        <li class="page-item disabled">
                                            <span class="page-link">Next</span>
                                        </li>
                                    </c:otherwise>
                                </c:choose>

                            </ul>
                        </nav>
                    </c:if>
                </div>
            </main>
        </div>

        <jsp:include page="../components/footer.jsp" />
    </body>
</html>