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
        <title>CMMS - Quản lý hồ sơ nhà cung cấp</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-supplier-list.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="main-content">

                <div class="page-header page-header-flex">
                    <div>
                        <h1>Hồ sơ nhà cung cấp</h1>

                        <div class="breadcrumb-text">
                            <span>Nhà cung cấp</span>
                        </div>

                        <p class="page-description">
                            Theo dõi thông tin doanh nghiệp của các nhà cung cấp trong hệ thống.
                        </p>
                    </div>
                    
                    <a class="btn-create-supplier"
                       href="${pageContext.request.contextPath}/manager-supplier?action=create">
                        <i class="fa-solid fa-plus"></i>
                        Thêm nhà cung cấp
                    </a>
                        
                </div>

                <div class="kpi-grid">

                    <div class="kpi-card">
                        <div>
                            <p>Tổng nhà cung cấp</p>
                            <h3>${totalSuppliers}</h3>
                            <span>Tất Cả NCC Trong Hệ Thống</span>
                        </div>

                        <div class="kpi-icon blue">
                            <i class="fa-solid fa-building"></i>
                        </div>
                    </div>

                    <a class="kpi-card kpi-link ${status == 'ACTIVE' ? 'selected' : ''}"
                       href="${pageContext.request.contextPath}/manager-supplier?status=ACTIVE">
                        <div>
                            <p>Đang hoạt động</p>
                            <h3 class="text-success">${activeSuppliers}</h3>
                            <span>Các Nhà Cung Cấp Đang Hoạt Động</span>
                        </div>

                        <div class="kpi-icon green">
                            <i class="fa-solid fa-circle-check"></i>
                        </div>
                    </a>

                    <a class="kpi-card kpi-link ${status == 'INACTIVE' ? 'selected' : ''}"
                       href="${pageContext.request.contextPath}/manager-supplier?status=INACTIVE">
                        <div>
                            <p>Không hoạt động</p>
                            <h3 class="text-secondary">${inactiveSuppliers}</h3>
                            <span>Chưa kích hoạt hoặc đã ngừng</span>
                        </div>

                        <div class="kpi-icon gray">
                            <i class="fa-solid fa-circle-pause"></i>
                        </div>
                    </a>

                </div>


                <section class="supplier-card">

                    <form class="filter-form" method="get"
                          action="${pageContext.request.contextPath}/manager-supplier">

                        <div class="search-box">
                            <i class="fa-solid fa-magnifying-glass"></i>

                            <input type="text"
                                   name="keyword"
                                   value="${keyword}"
                                   placeholder="Tìm theo tên công ty hoặc số điện thoại...">
                        </div>

                        <div class="filter-group">
                            <label>Trạng thái</label>

                            <select name="status">
                                <option value="ACTIVE" <c:if test="${status == 'ACTIVE'}">selected</c:if>>
                                        ACTIVE
                                    </option>

                                    <option value="INACTIVE" <c:if test="${status == 'INACTIVE'}">selected</c:if>>
                                        INACTIVE
                                    </option>
                                </select>
                            </div>

                            <button type="submit" class="btn-search">
                                <i class="fa-solid fa-magnifying-glass"></i>
                                Tìm kiếm
                            </button>

                            <a class="btn-reset" href="${pageContext.request.contextPath}/manager-supplier">
                            <i class="fa-solid fa-rotate-right"></i>
                            Làm mới
                        </a>

                    </form>

                    <div class="table-responsive">
                        <table class="supplier-table">
                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>Mã NCC</th>
                                    <th>Tên công ty</th>
                                    <th>Người liên hệ</th>
                                    <th>Số điện thoại</th>
                                    <th>Email</th>
                                    <th>Trạng thái</th>
                                    <th>Ngày tạo</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:choose>

                                    <c:when test="${empty supplierList}">
                                        <tr>
                                            <td colspan="8" class="empty-row">
                                                Không tìm thấy hồ sơ nhà cung cấp phù hợp.
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>
                                        <c:forEach var="supplier" items="${supplierList}" varStatus="loop">
                                            <tr>
                                                <td>
                                                    ${(currentPage - 1) * pageSize + loop.index + 1}
                                                </td>

                                                <td class="code-cell">
                                                    <a class="supplier-code-link"
                                                       href="${pageContext.request.contextPath}/manager-supplier?action=detail&id=${supplier.supplierId}">
                                                        ${supplier.supplierCode}
                                                    </a>
                                                </td>

                                                <td class="company-cell">
                                                    ${supplier.companyName}
                                                </td>

                                                <td>
                                                    ${supplier.contactPerson}
                                                </td>

                                                <td>
                                                    ${supplier.phone}
                                                </td>

                                                <td>
                                                    ${supplier.email}
                                                </td>

                                                <td>
                                                    <span class="badge-active ${supplier.status}">
                                                        ${supplier.status}
                                                    </span>
                                                </td>

                                                <td>
                                                    <fmt:formatDate value="${supplier.createdAt}" pattern="dd/MM/yyyy" />
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>

                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <div class="pagination-wrapper">

                        <div>
                            Trang ${currentPage} / ${totalPages}
                            - Tổng cộng ${totalItems} nhà cung cấp
                        </div>

                        <div class="pagination-buttons">

                            <c:if test="${currentPage > 1}">
                                <a href="${pageContext.request.contextPath}/manager-supplier?page=${currentPage - 1}&keyword=${keyword}&status=${status}">
                                    <i class="fa-solid fa-chevron-left"></i>
                                </a>
                            </c:if>

                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a class="${i == currentPage ? 'active' : ''}"
                                   href="${pageContext.request.contextPath}/manager-supplier?page=${i}&keyword=${keyword}&status=${status}">
                                    ${i}
                                </a>
                            </c:forEach>

                            <c:if test="${currentPage < totalPages}">
                                <a href="${pageContext.request.contextPath}/manager-supplier?page=${currentPage + 1}&keyword=${keyword}&status=${status}">
                                    <i class="fa-solid fa-chevron-right"></i>
                                </a>
                            </c:if>

                        </div>
                    </div>

                </section>

            </main>
        </div>

        <jsp:include page="/components/footer.jsp"/>
    </body>
</html>