<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%
    User currentUser = (User) session.getAttribute("currentUser");
%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>CMMS - Thêm hồ sơ nhà cung cấp</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-supplier-create.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="main-content supplier-create-page">
                <!-- HEADER -->
                <div class="page-header">
                    <div>
                        <h1>Hồ sơ nhà cung cấp</h1>

                        <div class="breadcrumb-text">
                            Nhà cung cấp <i class="fa-solid fa-chevron-right"></i>
                            <span>Thêm mới</span>
                        </div>

                        <p class="page-description">
                            Thêm hồ sơ Nhà Cung Cấp mới vào danh sách, tài khoản sẽ được admin tạo để hoạt động trong hệ thống.
                        </p>
                    </div>
                </div>
                

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger">
                        ${errorMessage}
                    </div>
                </c:if>

                <section class="create-card">

                    <div class="card-title">
                        <i class="fa-solid fa-building-circle-plus"></i>
                        <h3>Thông tin doanh nghiệp</h3>
                    </div>

                    <form method="post"
                          action="${pageContext.request.contextPath}/manager-supplier?action=create"
                          class="supplier-form">

                        <div class="form-grid">

                            <div class="form-group full-width">
                                <label>
                                    Tên công ty <span>*</span>
                                </label>

                                <input type="text"
                                       name="companyName"
                                       value="${companyName}"
                                       class="form-control"
                                       required
                                       maxlength="100"
                                       placeholder="Nhập tên công ty">
                            </div>

                            <div class="form-group">
                                <label>
                                    Người liên hệ <span>*</span>
                                </label>

                                <input type="text"
                                       name="contactPerson"
                                       value="${contactPerson}"
                                       class="form-control"
                                       required
                                       maxlength="100"
                                       placeholder="Nhập tên người liên hệ">
                            </div>

                            <div class="form-group">
                                <label>
                                    Email <span>*</span>
                                </label>

                                <input type="email"
                                       name="email"
                                       value="${email}"
                                       class="form-control"
                                       required
                                       maxlength="100"
                                       pattern="^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"
                                       title="Email không đúng định dạng."
                                       placeholder="Nhập email liên hệ">
                            </div>

                            <div class="form-group full-width">
                                <label>
                                    Số điện thoại <span>*</span>
                                </label>

                                <input type="text"
                                       name="phone"
                                       value="${phone}"
                                       class="form-control"
                                       required
                                       maxlength="20"
                                       pattern="^(?:(?:\+84|84|0)(3|5|7|8|9|2[0-9])[0-9]{8}|(1800|1900)[0-9]{4})$"
                                       title="Số điện thoại không đúng định dạng. Ví dụ: 02462848666, 02873017018, +84901234567, 18001234."
                                       placeholder="Nhập số điện thoại">
                            </div>

                            <div class="form-group full-width">
                                <label>
                                    Địa chỉ <span>*</span>
                                </label>

                                <textarea name="address"
                                          class="form-control"
                                          rows="4"
                                          required
                                          placeholder="Nhập địa chỉ doanh nghiệp">${address}</textarea>
                            </div>

                        </div>

                        <div class="form-note">
                            <div>
                                <i class="fa-solid fa-circle-info"></i>
                                Mã NCC sẽ được hệ thống tự sinh.
                            </div>

                            <div>
                                <i class="fa-solid fa-circle-info"></i>
                                Trạng thái ban đầu là <strong>INACTIVE</strong>.
                            </div>

                            <div>
                                <i class="fa-solid fa-circle-info"></i>
                                Hồ sơ sau khi tạo sẽ được chuyển sang danh sách cần cấp tài khoản supplier cho Admin xử lý.
                            </div>
                        </div>

                        <div class="form-actions">
                            <a class="btn-cancel"
                               href="${pageContext.request.contextPath}/manager-supplier">
                                Hủy
                            </a>

                            <button type="submit" class="btn-save">
                                <i class="fa-solid fa-floppy-disk"></i>
                                Lưu hồ sơ
                            </button>
                        </div>

                    </form>

                </section>

            </main>
        </div>

        <jsp:include page="/components/footer.jsp"/>
    </body>
</html>