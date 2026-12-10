<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Tài khoản người dùng</title>

        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4.2/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/admin-dashboard.css?v=<%= System.currentTimeMillis() %>">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/admin-user-management.css?v=<%= System.currentTimeMillis() %>">
    </head>
    <body>
        <jsp:include page="../components/header.jsp" />
        <div class="row flex-grow-1">
            <div class="col-md-3 col-lg-2 p-0 d-flex flex-column align-items-stretch sidebar-wrapper">
                <jsp:include page="../components/dashboard-sidebar.jsp"/>
            </div>

            <main class="main col-md-9 col-lg-10 p-4">
                <div class="header user-mgmt-header">
                    <div>
                        <h1>Tài Khoản Người Dùng</h1>
                        <p class="user-mgmt-subtitle">Tạo tài khoản, hành động với vai trò và trạng thái hoạt động của người dùng.</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/dashboard" class="user-back-link">
                        <i class="fa-solid fa-arrow-left"></i> Về Dashboard
                    </a>
                </div>

                <c:if test="${not empty param.successMessage}">
                    <div class="user-alert user-alert-success">
                        <i class="fa-solid fa-circle-check"></i>
                        ${param.successMessage}
                    </div>
                </c:if>

                <c:if test="${not empty param.errorMessage}">
                    <div class="user-alert user-alert-error">
                        <i class="fa-solid fa-triangle-exclamation"></i>
                        ${param.errorMessage}
                    </div>
                </c:if>
                <c:if test="${currentView != 'supplierRequests'}">
                    <div class="chart-card user-filter-card">
                        <div class="user-card-head">
                            <div>
                                <h3><i class="fa-solid fa-filter"></i> Bộ lọc & tìm kiếm</h3>
                            </div>
                        </div>

                        <form method="get" action="${pageContext.request.contextPath}/admin-users-management" class="user-filter-form">
                            <input type="hidden" name="page" value="1">
                            <div class="user-form-group">
                                <label>Từ khóa</label>
                                <input type="text" name="keyword" value="${keyword}" placeholder="username / họ tên / email">
                            </div>

                            <div class="user-form-group">
                                <label>Vai trò</label>
                                <select name="roleId">
                                    <option value="">-- Tất cả vai trò --</option>
                                    <c:forEach var="r" items="${roles}">
                                        <option value="${r.roleId}" ${r.roleId == selectedRoleId ? 'selected' : ''}>${r.roleName}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="user-form-group">
                                <label>Trạng thái</label>
                                <select name="status">
                                    <option value="">-- Tất cả trạng thái --</option>
                                    <option value="ACTIVE" ${selectedStatus == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                    <option value="INACTIVE" ${selectedStatus == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                </select>
                            </div>

                            <div class="user-filter-actions">
                                <button type="submit" class="user-primary-btn">
                                    <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
                                </button>
                                <a href="${pageContext.request.contextPath}/admin-users-management" class="user-secondary-btn">
                                    <i class="fa-solid fa-rotate-right"></i> Làm mới
                                </a>
                            </div>
                        </form>
                    </div>
                </c:if>

                <div class="user-stat-grid">

                    <a class="user-stat-card ${selectedStatus == 'ACTIVE' && currentView != 'supplierRequests' ? 'selected' : ''}"
                       href="${pageContext.request.contextPath}/admin-users-management?status=ACTIVE">
                        <div>
                            <p>Người dùng hoạt động</p>
                            <h3>${activeUserCount}</h3>
                            <span>Tài khoản đang ACTIVE</span>
                        </div>
                        <div class="user-stat-icon green">
                            <i class="fa-solid fa-user-check"></i>
                        </div>
                    </a>

                    <a class="user-stat-card ${selectedStatus == 'INACTIVE' && currentView != 'supplierRequests' ? 'selected' : ''}"
                       href="${pageContext.request.contextPath}/admin-users-management?status=INACTIVE">
                        <div>
                            <p>Người dùng không hoạt động</p>
                            <h3>${inactiveUserCount}</h3>
                            <span>Tài khoản đang INACTIVE</span>
                        </div>
                        <div class="user-stat-icon gray">
                            <i class="fa-solid fa-user-lock"></i>
                        </div>
                    </a>

                    <a class="user-stat-card ${currentView == 'supplierRequests' ? 'selected' : ''}"
                       href="${pageContext.request.contextPath}/admin-users-management?view=supplierRequests">
                        <div>
                            <p>Yêu cầu tạo tài khoản NCC</p>
                            <h3>${supplierRequestCount}</h3>
                            <span>Supplier chờ cấp tài khoản</span>
                        </div>
                        <div class="user-stat-icon blue">
                            <i class="fa-solid fa-building-user"></i>
                        </div>
                    </a>


                </div>

                <div class="chart-card user-table-card">
                    <c:if test="${currentView != 'supplierRequests'}">
                        <div class="user-card-head">
                            <div>
                                <h3><i class="fa-solid fa-users"></i> Danh sách tài khoản</h3>
                            </div>
                            <c:if test="${currentView != 'supplierRequests'}">
                                <div class="user-top-actions">
                                    <a href="${pageContext.request.contextPath}/admin-users-management?action=createForm"
                                       class="user-primary-btn">
                                        <i class="fa-solid fa-user-plus"></i> Thêm tài khoản
                                    </a>
                                </div>
                            </c:if>
                        </div>

                    </c:if>

                    <div class="user-table-wrapper">
                        <c:choose>
                            <c:when test="${currentView == 'supplierRequests'}">
                                <div class="chart-card user-table-card">
                                    <div class="user-card-head">
                                        <div>
                                            <h3><i class="fa-solid fa-building-user"></i> Danh sách nhà cung cấp cần cấp tài khoản</h3>
                                            <p>Chỉ hiển thị các supplier INACTIVE với trạng thái cần cấp tài khoản supplier.</p>
                                        </div>
                                    </div>

                                    <div class="user-table-wrapper">
                                        <table class="user-table supplier-request-table">
                                            <thead>
                                                <tr>
                                                    <th>Mã NCC</th>
                                                    <th>Tên công ty</th>
                                                    <th>Người liên hệ</th>
                                                    <th>Email</th>
                                                    <th>Điện thoại</th>
                                                    <th>Ngày tạo hồ sơ</th>
                                                    <th>Hành động</th>
                                                </tr>
                                            </thead>

                                            <tbody>
                                                <c:if test="${empty supplierRequests}">
                                                    <tr>
                                                        <td colspan="7" class="user-empty-row">
                                                            <i class="fa-solid fa-circle-check"></i>
                                                            Không có yêu cầu tạo tài khoản supplier nào cần xử lý.
                                                        </td>
                                                    </tr>
                                                </c:if>

                                                <c:forEach var="s" items="${supplierRequests}">
                                                    <tr>
                                                        <td><strong class="supplier-code-text">${s.supplierCode}</strong></td>
                                                        <td>${s.companyName}</td>
                                                        <td>${s.contactPerson}</td>
                                                        <td>${s.email}</td>
                                                        <td>${s.phone}</td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${not empty s.createdAt}">
                                                                    <fmt:formatDate value="${s.createdAt}" pattern="dd/MM/yyyy"/>
                                                                </c:when>
                                                                <c:otherwise>-</c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                        <td>
                                                            <a href="${pageContext.request.contextPath}/admin-users-management?action=createForm&supplierId=${s.supplierId}"
                                                               class="user-mini-btn success">
                                                                <i class="fa-solid fa-user-plus"></i>
                                                                Tạo tài khoản
                                                            </a>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>

                                    <!-- Có thể dùng lại pagination hiện tại của user table nếu đã có -->
                                </div>
                            </c:when>
                            <c:otherwise>
                                <table class="user-table">
                                    <thead>
                                        <tr>
                                            <th>Username</th>
                                            <th>Họ tên</th>
                                            <th>Email</th>
                                            <th>Điện thoại</th>
                                            <th>Vai trò</th>
                                            <th>Trạng thái</th>
                                            <th>Ngày tạo</th>
                                            <th>Hành động</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:if test="${empty users}">
                                            <tr>
                                                <td colspan="8" class="user-empty-row">
                                                    <i class="fa-solid fa-user-slash"></i>
                                                    Không tìm thấy tài khoản nào.
                                                </td>
                                            </tr>
                                        </c:if>

                                        <c:forEach var="u" items="${users}">
                                            <tr>
                                                <td><strong>${u.username}</strong></td>
                                                <td>${u.fullName}</td>
                                                <td>${u.email}</td>
                                                <td>${u.phone}</td>
                                                <td><span class="user-role-badge">${u.roleName}</span></td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${u.status == 'ACTIVE'}">
                                                            <span class="user-status-badge status-active">ACTIVE</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="user-status-badge status-inactive">INACTIVE</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty u.createdAt}">
                                                            <fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy"/>
                                                        </c:when>
                                                        <c:otherwise>-</c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <div class="user-action-dropdown">
                                                        <button type="button" class="user-options-btn" data-action-toggle>
                                                            <i class="fa-solid fa-ellipsis-vertical"></i>
                                                            Tùy chọn
                                                        </button>

                                                        <div class="user-action-menu">
                                                            <c:choose>
                                                                <c:when test="${u.roleId == 1}">
                                                                    <button type="button" class="user-action-item disabled" disabled>
                                                                        <i class="fa-solid fa-user-shield"></i>
                                                                        Đổi role
                                                                    </button>

                                                                    <button type="button" class="user-action-item disabled" disabled>
                                                                        <i class="fa-solid fa-lock"></i>
                                                                        Không thể khóa Admin
                                                                    </button>

                                                                    <button type="button" class="user-action-item disabled" disabled>
                                                                        <i class="fa-solid fa-trash-can"></i>
                                                                        Không thể xóa Admin
                                                                    </button>
                                                                </c:when>

                                                                <c:otherwise>
                                                                    <c:choose>
                                                                        <c:when test="${u.roleId == 2 || u.roleId == 3}">
                                                                            <button type="button"
                                                                                    class="user-action-item"
                                                                                    data-open-role-modal="true"
                                                                                    data-user-id="${u.userId}"
                                                                                    data-username="${u.username}"
                                                                                    data-role-id="${u.roleId}">
                                                                                <i class="fa-solid fa-user-shield"></i>
                                                                                Đổi role
                                                                            </button>
                                                                        </c:when>

                                                                        <c:otherwise>
                                                                            <button type="button" class="user-action-item disabled" disabled>
                                                                                <i class="fa-solid fa-user-shield"></i>
                                                                                Không thể đổi role
                                                                            </button>
                                                                        </c:otherwise>
                                                                    </c:choose>

                                                                    <c:choose>
                                                                        <c:when test="${u.status == 'ACTIVE'}">
                                                                            <form method="post"
                                                                                  action="${pageContext.request.contextPath}/admin-users-management"
                                                                                  class="user-action-form">
                                                                                <input type="hidden" name="action" value="changeStatus">
                                                                                <input type="hidden" name="userId" value="${u.userId}">
                                                                                <input type="hidden" name="status" value="INACTIVE">

                                                                                <button type="submit"
                                                                                        class="user-action-item danger"
                                                                                        data-confirm="Bạn có chắc muốn khóa tài khoản ${u.username} không?">
                                                                                    <i class="fa-solid fa-user-lock"></i>
                                                                                    Khóa tài khoản
                                                                                </button>
                                                                            </form>
                                                                        </c:when>

                                                                        <c:otherwise>
                                                                            <form method="post"
                                                                                  action="${pageContext.request.contextPath}/admin-users-management"
                                                                                  class="user-action-form">
                                                                                <input type="hidden" name="action" value="changeStatus">
                                                                                <input type="hidden" name="userId" value="${u.userId}">
                                                                                <input type="hidden" name="status" value="ACTIVE">

                                                                                <button type="submit"
                                                                                        class="user-action-item success"
                                                                                        data-confirm="Bạn có chắc muốn mở khóa tài khoản ${u.username} không?">
                                                                                    <i class="fa-solid fa-user-check"></i>
                                                                                    Mở khóa tài khoản
                                                                                </button>
                                                                            </form>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:otherwise>
                        </c:choose>

                    </div>
                    <c:if test="${totalRecords > 0}">
                        <div class="user-pagination-wrapper">
                            <div class="user-pagination">
                                <c:if test="${currentPage > 1}">
                                    <c:url var="prevPageUrl" value="/admin-users-management">
                                        <c:param name="page" value="${currentPage - 1}" />
                                        <c:param name="keyword" value="${keyword}" />
                                        <c:param name="roleId" value="${selectedRoleId}" />
                                        <c:param name="status" value="${selectedStatus}" />
                                    </c:url>

                                    <a href="${prevPageUrl}" class="user-page-btn">
                                        <i class="fa-solid fa-chevron-left"></i>
                                        Trước
                                    </a>
                                </c:if>

                                <c:forEach var="p" begin="1" end="${totalPages}">
                                    <c:url var="pageUrl" value="/admin-users-management">
                                        <c:param name="page" value="${p}" />
                                        <c:param name="keyword" value="${keyword}" />
                                        <c:param name="roleId" value="${selectedRoleId}" />
                                        <c:param name="status" value="${selectedStatus}" />
                                    </c:url>

                                    <a href="${pageUrl}"
                                       class="user-page-btn ${p == currentPage ? 'active' : ''}">
                                        ${p}
                                    </a>
                                </c:forEach>

                                <c:if test="${currentPage < totalPages}">
                                    <c:url var="nextPageUrl" value="/admin-users-management">
                                        <c:param name="page" value="${currentPage + 1}" />
                                        <c:param name="keyword" value="${keyword}" />
                                        <c:param name="roleId" value="${selectedRoleId}" />
                                        <c:param name="status" value="${selectedStatus}" />
                                    </c:url>

                                    <a href="${nextPageUrl}" class="user-page-btn">
                                        Sau
                                        <i class="fa-solid fa-chevron-right"></i>
                                    </a>
                                </c:if>
                            </div>
                        </div>
                    </c:if>
                </div>
            </main>
        </div>
                            
        <div class="user-modal-backdrop" id="updateRoleModal">
            <div class="user-modal small">
                <div class="user-modal-head">
                    <h3><i class="fa-solid fa-user-shield"></i> Đổi vai trò</h3>
                    <button type="button" class="user-modal-close" data-close-modal="updateRoleModal">
                        <i class="fa-solid fa-xmark"></i>
                    </button>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/admin-users-management" class="user-modal-form">
                    <input type="hidden" name="action" value="updateRole">
                    <input type="hidden" name="userId" id="roleModalUserId">

                    <p class="role-modal-user">Người dùng: <strong id="roleModalUsername"></strong></p>

                    <div class="user-form-group">
                        <label>Vai trò mới</label>
                        <select name="roleId" id="roleModalRoleId" required>
                            <c:forEach var="r" items="${roles}">
                                <c:if test="${r.roleId == 2 || r.roleId == 3}">
                                    <option value="${r.roleId}">${r.roleName}</option>
                                </c:if>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="user-modal-actions">
                        <button type="button" class="user-secondary-btn" data-close-modal="updateRoleModal">Hủy</button>
                        <button type="submit" class="user-primary-btn">
                            <i class="fa-solid fa-floppy-disk"></i> Cập nhật
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <jsp:include page="../components/footer.jsp" />
        <script src="${pageContext.request.contextPath}/js/admin-user-management.js?v=<%= System.currentTimeMillis() %>"></script>    </body>
</html>
