<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Thêm tài khoản mới</title>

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

                <c:set var="isSupplierCreate" value="${not empty createSupplier}" />

                <div class="header user-mgmt-header">
                    <div>
                        <h1>
                            <c:choose>
                                <c:when test="${isSupplierCreate}">
                                    Tạo tài khoản nhà cung cấp
                                </c:when>
                                <c:otherwise>
                                    Thêm tài khoản mới
                                </c:otherwise>
                            </c:choose>
                        </h1>

                        <p class="user-mgmt-subtitle">
                            <c:choose>
                                <c:when test="${isSupplierCreate}">
                                    Tạo tài khoản đăng nhập cho nhà cung cấp từ hồ sơ đã có.
                                </c:when>
                                <c:otherwise>
                                    Tạo tài khoản, thiết lập vai trò và trạng thái hoạt động cho người dùng.
                                </c:otherwise>
                            </c:choose>
                        </p>
                    </div>

                    <c:choose>
                        <c:when test="${isSupplierCreate}">
                            <a href="${pageContext.request.contextPath}/admin-users-management?view=supplierRequests"
                               class="user-back-link">
                                <i class="fa-solid fa-arrow-left"></i> Quay lại yêu cầu NCC
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/admin-users-management"
                               class="user-back-link">
                                <i class="fa-solid fa-arrow-left"></i> Quay lại danh sách
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
                <c:if test="${not empty errorMessage}">
                    <div class="user-alert user-alert-error">
                        <i class="fa-solid fa-triangle-exclamation"></i>
                        ${errorMessage}
                    </div>
                </c:if>

                <c:if test="${not empty param.errorMessage}">
                    <div class="user-alert user-alert-error">
                        <i class="fa-solid fa-triangle-exclamation"></i>
                        ${param.errorMessage}
                    </div>
                </c:if>
                <div class="chart-card user-table-card user-create-page-card">
                    <div class="user-card-head">
                        <div>
                            <h3>
                                <i class="fa-solid fa-user-plus"></i>
                                Thông tin tài khoản
                            </h3>
                            <p>
                                Các trường có dấu <strong>*</strong> là bắt buộc.
                            </p>
                        </div>
                    </div>

                    <form method="post"
                          action="${pageContext.request.contextPath}/admin-users-management"
                          class="user-modal-form user-create-page-form"
                          id="createUserForm">

                        <input type="hidden" name="action" value="create">

                        <c:choose>
                            <c:when test="${isSupplierCreate}">
                                <input type="hidden" name="supplierId" id="createUserSupplierId" value="${createSupplier.supplierId}">
                            </c:when>
                            <c:otherwise>
                                <input type="hidden" name="supplierId" id="createUserSupplierId" value="">
                            </c:otherwise>
                        </c:choose>

                        <c:if test="${isSupplierCreate}">
                            <div class="user-supplier-info-box">
                                <div>
                                    <span>Mã NCC</span>
                                    <strong>${createSupplier.supplierCode}</strong>
                                </div>

                                <div>
                                    <span>Tên công ty</span>
                                    <strong>${createSupplier.companyName}</strong>
                                </div>

                                <div>
                                    <span>Email</span>
                                    <strong>${createSupplier.email}</strong>
                                </div>

                                <div>
                                    <span>Số điện thoại</span>
                                    <strong>${createSupplier.phone}</strong>
                                </div>
                            </div>
                        </c:if>

                        <div class="user-modal-grid">
                            <div class="user-form-group">
                                <label>Username <span>*</span></label>
                                <input type="text"
                                       name="username"
                                       value="${param.username}"
                                       required>
                            </div>

                            <div class="user-form-group">
                                <label>Password ban đầu <span>*</span></label>
                                <input type="password"
                                       name="password"
                                       required
                                       pattern="(?=.*[A-Za-z])(?=.*[0-9]).{8,}"
                                       title="Mật khẩu phải gồm cả chữ và số, tối thiểu 8 ký tự."
                                       placeholder="Ít nhất 8 ký tự, gồm chữ và số">
                                <small class="user-input-hint">Ví dụ: abc12345</small>
                            </div>

                            <div class="user-form-group">
                                <label>Họ và tên <span>*</span></label>

                                <c:choose>
                                    <c:when test="${isSupplierCreate}">
                                        <input type="text"
                                               name="fullName"
                                               value="${createSupplier.companyName}"
                                               readonly
                                               class="prefilled"
                                               required>
                                    </c:when>

                                    <c:otherwise>
                                        <input type="text"
                                               name="fullName"
                                               value="${param.fullName}"
                                               required>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="user-form-group">
                                <label>Email <span>*</span></label>

                                <c:choose>
                                    <c:when test="${isSupplierCreate}">
                                        <input type="email"
                                               name="email"
                                               value="${createSupplier.email}"
                                               readonly
                                               class="prefilled"
                                               required>
                                        <small class="user-input-hint">
                                            Email được lấy từ hồ sơ nhà cung cấp.
                                        </small>
                                    </c:when>

                                    <c:otherwise>
                                        <input type="email"
                                               name="email"
                                               value="${param.email}"
                                               required
                                               title="Admin, Manager và Staff phải dùng Gmail. Supplier có thể dùng email công ty hợp lệ.">
                                        <small class="user-input-hint">
                                            Admin, Manager và Staff phải dùng Gmail. Supplier có thể dùng email công ty hợp lệ.
                                        </small>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="user-form-group">
                                <label>Số điện thoại</label>

                                <c:choose>
                                    <c:when test="${isSupplierCreate}">
                                        <input type="text"
                                               name="phone"
                                               value="${createSupplier.phone}"
                                               readonly
                                               class="prefilled">
                                    </c:when>

                                    <c:otherwise>
                                        <input type="text"
                                               name="phone"
                                               value="${param.phone}"
                                               pattern="^(0|[+]84)(3|5|7|8|9)[0-9]{8}$"
                                               title="Số điện thoại Việt Nam, ví dụ: 0912345678 hoặc +84912345678"
                                               placeholder="0912345678 hoặc +84912345678">
                                        <small class="user-input-hint">
                                            Định dạng VN: 0xxxxxxxxx hoặc +84xxxxxxxxx
                                        </small>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="user-form-group">
                                <label>Địa chỉ</label>

                                <c:choose>
                                    <c:when test="${isSupplierCreate}">
                                        <input type="text"
                                               name="address"
                                               value="${createSupplier.address}"
                                               readonly
                                               class="prefilled">
                                    </c:when>

                                    <c:otherwise>
                                        <input type="text"
                                               name="address"
                                               value="${param.address}">
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="user-form-group">
                                <label>Vai trò <span>*</span></label>

                                <c:choose>
                                    <c:when test="${isSupplierCreate}">
                                        <select name="roleId" required>
                                            <option value="4" selected>Supplier</option>
                                        </select>
                                    </c:when>

                                    <c:otherwise>
                                        <select name="roleId" required>
                                            <option value="">-- Chọn vai trò --</option>
                                            <c:forEach var="r" items="${roles}">
                                                <c:if test="${r.roleId == 2 || r.roleId == 3}">
                                                    <option value="${r.roleId}" ${param.roleId == r.roleId ? 'selected' : ''}>
                                                        ${r.roleName}
                                                    </option>
                                                </c:if>
                                            </c:forEach>
                                        </select>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="user-form-group">
                                <label>Trạng thái <span>*</span></label>
                                <select name="status" required>
                                    <option value="ACTIVE" ${empty param.status || param.status == 'ACTIVE' ? 'selected' : ''}>
                                        ACTIVE
                                    </option>
                                    <option value="INACTIVE" ${param.status == 'INACTIVE' ? 'selected' : ''}>
                                        INACTIVE
                                    </option>
                                </select>
                            </div>
                        </div>

                        <div class="user-modal-actions user-create-page-actions">
                            <c:choose>
                                <c:when test="${isSupplierCreate}">
                                    <a href="${pageContext.request.contextPath}/admin-users-management?view=supplierRequests"
                                       class="user-secondary-btn">
                                        Hủy
                                    </a>
                                </c:when>

                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/admin-users-management"
                                       class="user-secondary-btn">
                                        Hủy
                                    </a>
                                </c:otherwise>
                            </c:choose>

                            <button type="submit" class="user-primary-btn">
                                <i class="fa-solid fa-floppy-disk"></i> Tạo tài khoản
                            </button>
                        </div>
                    </form>
                </div>
            </main>
        </div>
    </body>
    <jsp:include page="../components/footer.jsp" />
</html>