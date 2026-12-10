<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%
    User currentUser = (User) session.getAttribute("currentUser");
%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>CMMS - Chi tiết hồ sơ nhà cung cấp</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-supplier-detail.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="main-content">

                <!-- HEADER -->
                <div class="page-header">
                    <div>
                        <h1>Chi tiết hồ sơ nhà cung cấp</h1>

                        <div class="breadcrumb-text">
                            Nhà cung cấp <i class="fa-solid fa-chevron-right"></i>
                            <span>Chi tiết</span>
                        </div>

                        <p class="page-description">
                            Xem thông tin doanh nghiệp, trạng thái và thông tin liên hệ của nhà cung cấp.
                        </p>
                    </div>
                </div>

                <!-- MESSAGE -->
                <c:if test="${param.success == 'inactive'}">
                    <div class="alert alert-success">
                        Nhà cung cấp đã được ngừng hoạt động thành công.
                    </div>
                </c:if>

                <c:if test="${param.success == 'active'}">
                    <div class="alert alert-success">
                        Nhà cung cấp đã được mở khóa và kích hoạt lại thành công.
                    </div>
                </c:if>
                
                <c:if test="${param.success == 'create'}">
                    <div class="alert alert-success">
                        Tạo hồ sơ nhà cung cấp thành công. Hồ sơ đang chờ Admin cấp tài khoản supplier.
                    </div>
                </c:if>
                
                <c:if test="${param.error == 'missingReason'}">
                    <div class="alert alert-danger">
                        Vui lòng nhập lý do thay đổi trạng thái.
                    </div>
                </c:if>

                <c:if test="${param.error == 'inactiveFailed'}">
                    <div class="alert alert-danger">
                        Không thể ngừng hoạt động nhà cung cấp. Nhà cung cấp có thể đã ngừng hoạt động hoặc không hợp lệ.
                    </div>
                </c:if>

                <c:if test="${param.error == 'activeFailed'}">
                    <div class="alert alert-danger">
                        Không thể mở khóa nhà cung cấp. Nhà cung cấp có thể đã hoạt động hoặc không hợp lệ.
                    </div>
                </c:if>

                <c:if test="${param.error == 'hasBlockingTransactions'}">
                    <div class="alert alert-danger">
                        Không thể ngừng hoạt động nhà cung cấp vì nhà cung cấp đang có RFQ, đơn mua hàng hoặc luồng nhập hàng đang xử lý.
                        Vui lòng hoàn tất, đóng hoặc hủy các giao dịch liên quan trước khi ngừng hoạt động nhà cung cấp.
                    </div>
                </c:if>

                <!-- SUMMARY CARD -->
                <section class="supplier-summary-card">

                    <div class="summary-left">
                        <div class="supplier-avatar">
                            <i class="fa-solid fa-building"></i>
                        </div>

                        <div>
                            <div class="supplier-code">
                                ${supplier.supplierCode}
                            </div>

                            <h2>
                                ${supplier.companyName}
                            </h2>

                            <span class="badge-active ${supplier.status}">
                                ${supplier.status}
                            </span>

                            <!--
                                Nếu supplier INACTIVE nhưng chưa có statusReason:
                                hiểu là NCC chưa hoạt động/chưa được kích hoạt,
                                không phải bị ngừng hoạt động bởi Manager.
                            -->
                            <c:if test="${supplier.status == 'INACTIVE' && empty supplier.statusReason}">
                                <p class="status-helper">
                                    Nhà cung cấp hiện chưa hoạt động trong hệ thống.
                                </p>
                            </c:if>

                            <!--
                                Nếu có statusReason:
                                hiển thị lý do thay đổi trạng thái gần nhất.
                                Với ACTIVE: có thể là lý do mở khóa/kích hoạt lại.
                                Với INACTIVE: có thể là lý do ngừng hoạt động.
                            -->
                            <c:if test="${not empty supplier.statusReason}">
                                <p class="status-helper">
                                    Lý do cập nhật trạng thái gần nhất: ${supplier.statusReason}
                                </p>
                            </c:if>
                        </div>
                    </div>

                    <div class="summary-actions">

                        <a class="btn-back"
                           href="${pageContext.request.contextPath}/manager-supplier">
                            <i class="fa-solid fa-arrow-left"></i>
                            Quay lại danh sách
                        </a>

                        <!--
                            Supplier ACTIVE thì cho ngừng hoạt động.
                        -->
                        <c:if test="${supplier.status == 'ACTIVE'}">
                            <button type="button"
                                    class="btn-deactivate"
                                    data-bs-toggle="modal"
                                    data-bs-target="#inactiveSupplierModal">
                                <i class="fa-solid fa-ban"></i>
                                Ngừng hoạt động
                            </button>
                        </c:if>

                        <!--
                            Supplier INACTIVE thì cho mở khóa/kích hoạt lại.
                        -->
                        <c:if test="${supplier.status == 'INACTIVE'}">
                            <button type="button"
                                    class="btn-activate"
                                    data-bs-toggle="modal"
                                    data-bs-target="#activeSupplierModal">
                                <i class="fa-solid fa-unlock"></i>
                                Mở khóa lại
                            </button>
                        </c:if>

                    </div>

                </section>

                <!-- DETAIL GRID -->
                <div class="detail-grid">

                    <!-- THÔNG TIN ĐỊNH DANH -->
                    <section class="detail-card">
                        <div class="card-title">
                            <i class="fa-solid fa-id-card"></i>
                            <h3>Thông tin định danh</h3>
                        </div>

                        <div class="info-list">

                            <div class="info-row">
                                <span>Mã NCC</span>
                                <strong>${supplier.supplierCode}</strong>
                            </div>

                            <div class="info-row">
                                <span>Tên công ty</span>
                                <strong>${supplier.companyName}</strong>
                            </div>

                            <div class="info-row">
                                <span>Trạng thái</span>
                                <strong>
                                    <span class="badge-active ${supplier.status}">
                                        ${supplier.status}
                                    </span>
                                </strong>
                            </div>

                        </div>
                    </section>

                    <!-- THÔNG TIN LIÊN HỆ -->
                    <section class="detail-card">
                        <div class="card-title">
                            <i class="fa-solid fa-address-book"></i>
                            <h3>Thông tin liên hệ</h3>
                        </div>

                        <div class="info-list">

                            <div class="info-row">
                                <span>Người liên hệ</span>
                                <strong>${supplier.contactPerson}</strong>
                            </div>

                            <div class="info-row">
                                <span>Email</span>
                                <strong>${supplier.email}</strong>
                            </div>

                            <div class="info-row">
                                <span>Số điện thoại</span>
                                <strong>${supplier.phone}</strong>
                            </div>

                            <div class="info-row address-row">
                                <span>Địa chỉ</span>
                                <strong>${supplier.address}</strong>
                            </div>

                        </div>
                    </section>

                    <!-- THÔNG TIN HỆ THỐNG -->
                    <section class="detail-card">
                        <div class="card-title">
                            <i class="fa-solid fa-clock-rotate-left"></i>
                            <h3>Thông tin hệ thống</h3>
                        </div>

                        <div class="info-list">

                            <div class="info-row">
                                <span>Ngày tạo hồ sơ</span>
                                <strong>
                                    <fmt:formatDate value="${supplier.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                </strong>
                            </div>

                            <div class="info-row">
                                <span>Ngày cập nhật gần nhất</span>
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty supplier.updatedAt}">
                                            <fmt:formatDate value="${supplier.updatedAt}" pattern="dd/MM/yyyy HH:mm" />
                                        </c:when>
                                        <c:otherwise>
                                            Chưa cập nhật
                                        </c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>

                        </div>
                    </section>

                    <!-- THÔNG TIN THAY ĐỔI TRẠNG THÁI -->
                    <c:if test="${not empty supplier.statusReason}">
                        <section class="detail-card warning-card">
                            <div class="card-title warning-title">
                                <i class="fa-solid fa-circle-exclamation"></i>
                                <h3>Thông tin thay đổi trạng thái</h3>
                            </div>

                            <div class="info-list">

                                <div class="info-row">
                                    <span>Trạng thái hiện tại</span>
                                    <strong>
                                        <span class="badge-active ${supplier.status}">
                                            ${supplier.status}
                                        </span>
                                    </strong>
                                </div>

                                <div class="info-row address-row">
                                    <span>Lý do thay đổi</span>
                                    <strong>${supplier.statusReason}</strong>
                                </div>

                                <div class="info-row">
                                    <span>Thời điểm cập nhật</span>
                                    <strong>
                                        <c:choose>
                                            <c:when test="${not empty supplier.updatedAt}">
                                                <fmt:formatDate value="${supplier.updatedAt}" pattern="dd/MM/yyyy HH:mm" />
                                            </c:when>
                                            <c:otherwise>
                                                Chưa cập nhật
                                            </c:otherwise>
                                        </c:choose>
                                    </strong>
                                </div>

                            </div>
                        </section>
                    </c:if>

                </div>

            </main>
        </div>

        <!-- MODAL NGỪNG HOẠT ĐỘNG -->
        <div class="modal fade"
             id="inactiveSupplierModal"
             tabindex="-1"
             aria-labelledby="inactiveSupplierModalLabel"
             aria-hidden="true">

            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content deactivate-modal">

                    <div class="modal-header">
                        <h5 class="modal-title" id="inactiveSupplierModalLabel">
                            Ngừng hoạt động nhà cung cấp
                        </h5>

                        <button type="button"
                                class="btn-close"
                                data-bs-dismiss="modal"
                                aria-label="Close">
                        </button>
                    </div>

                    <div class="modal-body">

                        <div class="modal-warning-icon">
                            <i class="fa-solid fa-triangle-exclamation"></i>
                        </div>

                        <p class="modal-warning-text">
                            Nhà cung cấp sau khi ngừng hoạt động sẽ không được sử dụng cho các giao dịch mới.
                            Nếu nhà cung cấp đang có RFQ, đơn mua hàng hoặc luồng nhập hàng đang xử lý,
                            hệ thống sẽ không cho ngừng hoạt động.
                        </p>

                        <div class="modal-supplier-box">
                            <strong>${supplier.companyName}</strong>
                            <span>${supplier.supplierCode}</span>
                        </div>

                        <form method="post"
                              action="${pageContext.request.contextPath}/manager-supplier?action=inactive">

                            <input type="hidden"
                                   name="supplierId"
                                   value="${supplier.supplierId}">

                            <div class="form-group">
                                <label>Lý do ngừng hoạt động</label>

                                <!--
                                    Manager nhập tay lý do.
                                    Dùng chung field statusReason cho cả inactive và active.
                                -->
                                <textarea name="statusReason"
                                          class="form-control"
                                          rows="4"
                                          required
                                          placeholder="Nhập lý do ngừng hoạt động nhà cung cấp..."></textarea>
                            </div>

                            <div class="modal-actions">
                                <button type="button"
                                        class="btn-modal-cancel"
                                        data-bs-dismiss="modal">
                                    Hủy
                                </button>

                                <button type="submit"
                                        class="btn-modal-confirm">
                                    Xác nhận ngừng hoạt động
                                </button>
                            </div>

                        </form>

                    </div>
                </div>
            </div>
        </div>

        <!-- MODAL MỞ KHÓA LẠI -->
        <div class="modal fade"
             id="activeSupplierModal"
             tabindex="-1"
             aria-labelledby="activeSupplierModalLabel"
             aria-hidden="true">

            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content activate-modal">

                    <div class="modal-header">
                        <h5 class="modal-title" id="activeSupplierModalLabel">
                            Mở khóa lại nhà cung cấp
                        </h5>

                        <button type="button"
                                class="btn-close"
                                data-bs-dismiss="modal"
                                aria-label="Close">
                        </button>
                    </div>

                    <div class="modal-body">

                        <div class="modal-success-icon">
                            <i class="fa-solid fa-unlock"></i>
                        </div>

                        <p class="modal-warning-text">
                            Nhà cung cấp sau khi được mở khóa sẽ chuyển sang trạng thái ACTIVE
                            và có thể tiếp tục được sử dụng trong các luồng nghiệp vụ phù hợp.
                        </p>

                        <div class="modal-supplier-box">
                            <strong>${supplier.companyName}</strong>
                            <span>${supplier.supplierCode}</span>
                        </div>

                        <form method="post"
                              action="${pageContext.request.contextPath}/manager-supplier?action=active">

                            <input type="hidden"
                                   name="supplierId"
                                   value="${supplier.supplierId}">

                            <div class="form-group">
                                <label>Lý do mở khóa lại</label>

                                <!--
                                    Manager nhập tay lý do mở khóa.
                                    Lưu vào status_reason.
                                -->
                                <textarea name="statusReason"
                                          class="form-control"
                                          rows="4"
                                          required
                                          placeholder="Nhập lý do mở khóa lại nhà cung cấp..."></textarea>
                            </div>

                            <div class="modal-actions">
                                <button type="button"
                                        class="btn-modal-cancel"
                                        data-bs-dismiss="modal">
                                    Hủy
                                </button>

                                <button type="submit"
                                        class="btn-modal-activate">
                                    Xác nhận mở khóa
                                </button>
                            </div>

                        </form>

                    </div>
                </div>
            </div>
        </div>

        <jsp:include page="/components/footer.jsp"/>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>