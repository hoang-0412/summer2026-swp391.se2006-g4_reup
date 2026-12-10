<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Phân quyền chức năng</title>

        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.4.2/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/admin-dashboard.css?v=<%= System.currentTimeMillis() %>">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/admin-roles-permissions.css?v=<%= System.currentTimeMillis() %>">
    </head>
    <body>
        <jsp:include page="../components/header.jsp" />
        <div class="row flex-grow-1">
            <div class="col-md-3 col-lg-2 p-0 d-flex flex-column align-items-stretch sidebar-wrapper">
                <jsp:include page="../components/dashboard-sidebar.jsp"/>
            </div>
            <main class="main">
                <div class="header">
                    <h1>Phân quyền chức năng</h1>
                    <a href="${pageContext.request.contextPath}/dashboard" class="perm-back-link">
                        <i class="fa-solid fa-arrow-left"></i> Về Dashboard
                    </a>
                </div>

                <c:if test="${param.saved == '1'}">
                    <div class="perm-alert perm-alert-success">
                        <i class="fa-solid fa-circle-check"></i>
                        Đã lưu phân quyền thành công!
                    </div>
                </c:if>

                <%-- Cảnh báo khi cố phân quyền cho Admin/Supplier (controller bắn roleNotice) --%>
                <c:if test="${not empty roleNotice}">
                    <div class="perm-alert perm-alert-warning">
                        <i class="fa-solid fa-triangle-exclamation"></i>
                        ${roleNotice}
                    </div>
                </c:if>

                <%-- ============ BỘ CHỌN ROLE / USER ============ --%>
                <div class="perm-toolbar">
                    <form method="get" action="${pageContext.request.contextPath}/admin-roles-permissions" class="perm-field">
                        <label><i class="fa-solid fa-user-shield"></i> Vai trò (Role)</label>
                        <select name="roleId" onchange="this.form.submit()">
                            <option value="">-- Chọn vai trò --</option>
                            <c:forEach var="r" items="${roles}">
                                <option value="${r.roleId}" ${r.roleId == roleId ? 'selected' : ''}>${r.roleName}</option>
                            </c:forEach>
                        </select>
                    </form>

                    <c:if test="${not empty roleId}">
                        <form method="get" action="${pageContext.request.contextPath}/admin-roles-permissions" class="perm-field">
                            <input type="hidden" name="roleId" value="${roleId}">
                            <label><i class="fa-solid fa-user"></i> Người dùng (User)</label>
                            <select name="userId" onchange="this.form.submit()">
                                <option value="">-- Chọn người dùng --</option>
                                <c:forEach var="u" items="${users}">
                                    <option value="${u.userId}" ${u.userId == userId ? 'selected' : ''}>${u.fullName} (${u.username})</option>
                                </c:forEach>
                            </select>
                        </form>
                    </c:if>
                </div>

                <c:if test="${empty roleId and empty roleNotice}">
                    <div class="perm-empty">
                        <i class="fa-solid fa-hand-pointer"></i>
                        <p>Hãy chọn một <strong>vai trò</strong> để bắt đầu phân quyền.</p>
                    </div>
                </c:if>

                <%-- ============ TẦNG 1: QUYỀN MẶC ĐỊNH THEO ROLE ============ --%>
                <c:if test="${not empty roleId and empty userId}">
                    <div class="chart-card perm-card">
                        <form method="post" action="${pageContext.request.contextPath}/admin-roles-permissions" id="roleForm">
                            <input type="hidden" name="action" value="saveRole">
                            <input type="hidden" name="roleId" value="${roleId}">

                            <div class="perm-card-head">
                                <div>
                                    <h3><span class="perm-tier-badge tier-1">Tầng 1</span> Quyền mặc định theo vai trò</h3>
                                    <p class="perm-sub">Bật/tắt các chức năng mà vai trò này được phép sử dụng (áp dụng cho cả user mới).</p>
                                </div>
                                <div class="perm-head-actions">
                                    <button type="button" class="perm-mini-btn" data-expand-all="true" data-target-form="roleForm">
                                        Mở tất cả
                                    </button>

                                    <button type="button" class="perm-mini-btn" data-expand-all="false" data-target-form="roleForm">
                                        Thu gọn
                                    </button>

                                    <button type="button" class="perm-mini-btn" data-toggle-all="true" data-target-form="roleForm">
                                        Chọn tất cả
                                    </button>

                                    <button type="button" class="perm-mini-btn" data-toggle-all="false" data-target-form="roleForm">
                                        Bỏ chọn
                                    </button>
                                </div>
                                <div class="perm-search-box">
                                    <i class="fa-solid fa-magnifying-glass"></i>
                                    <input type="text"
                                           class="perm-search-input"
                                           data-target-form="roleForm"
                                           placeholder="Tìm theo tên chức năng, mã quyền hoặc module...">
                                </div>
                            </div>

                            <c:choose>
                                <c:when test="${empty rolePerms}">
                                    <div class="perm-empty small"><p>Chưa có chức năng nào trong hệ thống.</p></div>
                                </c:when>
                                <c:otherwise>
                                    <c:set var="curModule" value="**INIT**" />

                                    <c:forEach var="rp" items="${rolePerms}" varStatus="st">

                                        <%-- Khi gặp module mới thì đóng module cũ --%>
                                        <c:if test="${rp.permission.module != curModule}">
                                            <c:if test="${curModule != '**INIT**'}">
                                        </div>
                                        </details>
                                    </c:if>

                                    <c:set var="curModule" value="${rp.permission.module}" />

                                    <details class="perm-module" open data-module="${rp.permission.module}">
                                        <summary class="perm-module-summary">
                                            <span class="perm-module-name">
                                                <i class="fa-solid fa-folder-open"></i>
                                                ${rp.permission.module}
                                            </span>

                                            <span class="perm-module-count">
                                                <span class="checked-count">0</span>/<span class="total-count">0</span> đã chọn
                                            </span>
                                        </summary>

                                        <div class="perm-grid">
                                        </c:if>

                                        <label class="perm-item"
                                               data-label="${rp.permission.label}"
                                               data-code="${rp.permission.code}"
                                               data-module="${rp.permission.module}">
                                            <input type="checkbox"
                                                   name="grantedPermissionIds"
                                                   value="${rp.permissionId}"
                                                   ${rp.granted ? 'checked' : ''}>

                                            <input type="hidden" name="allPermissionIds" value="${rp.permissionId}">

                                            <span class="perm-item-text">
                                                <span class="perm-label">${rp.permission.label}</span>
                                                <span class="perm-code">${rp.permission.code}</span>
                                            </span>
                                        </label>

                                    </c:forEach>

                                    <c:if test="${curModule != '**INIT**'}">
                                    </div>
                                </details>
                            </c:if>
                        </c:otherwise>
                    </c:choose>

                    <div class="perm-card-footer">
                        <button type="submit" class="perm-save-btn">
                            <i class="fa-solid fa-floppy-disk"></i> Lưu quyền vai trò
                        </button>
                    </div>
                    </form>
            </div>
        </c:if>

        <%-- ============ TẦNG 2: QUYỀN RIÊNG THEO USER ============ --%>
        <c:if test="${not empty userId}">
            <div class="chart-card perm-card">
                <form method="post" action="${pageContext.request.contextPath}/admin-roles-permissions" id="userForm">
                    <input type="hidden" name="action" value="saveUser">
                    <input type="hidden" name="roleId" value="${roleId}">
                    <input type="hidden" name="userId" value="${userId}">

                    <div class="perm-card-head">
                        <div>
                            <h3><span class="perm-tier-badge tier-2">Tầng 2</span> Quyền riêng của người dùng</h3>
                            <p class="perm-sub">Điều chỉnh chi tiết cho từng user trong phạm vi quyền của vai trò.</p>
                        </div>
                        <div class="perm-head-actions">
                            <button type="button" class="perm-mini-btn" data-expand-all="true" data-target-form="userForm">
                                Mở tất cả
                            </button>

                            <button type="button" class="perm-mini-btn" data-expand-all="false" data-target-form="userForm">
                                Thu gọn
                            </button>

                            <button type="button" class="perm-mini-btn" data-toggle-all="true" data-target-form="userForm">
                                Chọn tất cả
                            </button>

                            <button type="button" class="perm-mini-btn" data-toggle-all="false" data-target-form="userForm">
                                Bỏ chọn
                            </button>
                        </div> 
                        <div class="perm-search-box">
                            <i class="fa-solid fa-magnifying-glass"></i>
                            <input type="text"
                                   class="perm-search-input"
                                   data-target-form="userForm"
                                   placeholder="Tìm theo tên chức năng, mã quyền hoặc module...">
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${empty userPerms}">
                            <div class="perm-empty small"><p>Vai trò này chưa được cấp chức năng nào ở Tầng 1.</p></div>
                        </c:when>
                        <c:otherwise>
                            <c:set var="curModuleU" value="**INIT**" />

                            <c:forEach var="up" items="${userPerms}" varStatus="st">

                                <%-- Khi gặp module mới thì đóng module cũ --%>
                                <c:if test="${up.permission.module != curModuleU}">
                                    <c:if test="${curModuleU != '**INIT**'}">
                                </div>
                            </details>
                        </c:if>

                        <c:set var="curModuleU" value="${up.permission.module}" />

                        <details class="perm-module" open data-module="${up.permission.module}">
                            <summary class="perm-module-summary">
                                <span class="perm-module-name">
                                    <i class="fa-solid fa-folder-open"></i>
                                    ${up.permission.module}
                                </span>

                                <span class="perm-module-count">
                                    <span class="checked-count">0</span>/<span class="total-count">0</span> đã chọn
                                </span>
                            </summary>

                            <div class="perm-grid">
                            </c:if>

                            <label class="perm-item"
                                   data-label="${up.permission.label}"
                                   data-code="${up.permission.code}"
                                   data-module="${up.permission.module}">
                                <input type="checkbox"
                                       name="grantedPermissionIds"
                                       value="${up.permissionId}"
                                       ${up.granted ? 'checked' : ''}>

                                <input type="hidden" name="allPermissionIds" value="${up.permissionId}">

                                <span class="perm-item-text">
                                    <span class="perm-label">${up.permission.label}</span>
                                    <span class="perm-code">${up.permission.code}</span>
                                </span>
                            </label>

                        </c:forEach>

                        <c:if test="${curModuleU != '**INIT**'}">
                        </div>
                    </details>
                </c:if>
            </c:otherwise>
        </c:choose>

        <div class="perm-card-footer">
            <button type="submit" class="perm-save-btn">
                <i class="fa-solid fa-floppy-disk"></i> Lưu quyền người dùng
            </button>
        </div>
    </form>
</div>
</c:if>
</main>
</div>
<jsp:include page="../components/footer.jsp" />

<script src="${pageContext.request.contextPath}/js/admin-roles-permissions.js?v=<%= System.currentTimeMillis() %>"></script>
</body>
</html>