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
        <title>CMMS - Inventory List</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-inventory-list.css">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="main-content">

                <div class="page-header">
                    <div>
                        <h1>Danh sách tồn kho</h1>
                        <div class="breadcrumb-text">
                            Home <i class="fa-solid fa-chevron-right"></i>
                            Inventory <i class="fa-solid fa-chevron-right"></i>
                            <span>Inventory List</span>
                        </div>
                    </div>
                </div>

                <div class="kpi-grid">
                    <div class="kpi-card">
                        <div>
                            <p>Tổng vật liệu</p>
                            <h3>${totalMaterials}</h3>
                            <span>Active materials</span>
                        </div>
                        <div class="kpi-icon blue">
                            <i class="fa-solid fa-box"></i>
                        </div>
                    </div>

                    <div class="kpi-card">
                        <div>
                            <p>Tổng số lượng tồn</p>
                            <h3>
                                <fmt:formatNumber value="${totalQuantity}" pattern="#,##0.##" />
                            </h3>
                            <span>All materials in stock</span>
                        </div>
                        <div class="kpi-icon cyan">
                            <i class="fa-solid fa-cubes"></i>
                        </div>
                    </div>

                    <div class="kpi-card">
                        <div>
                            <p>Sắp hết hàng</p>
                            <h3 class="text-warning">${lowStockCount}</h3>
                            <span>Items below min stock</span>
                        </div>
                        <div class="kpi-icon orange">
                            <i class="fa-solid fa-triangle-exclamation"></i>
                        </div>
                    </div>

                    <div class="kpi-card">
                        <div>
                            <p>Hết hàng</p>
                            <h3 class="text-danger">${outOfStockCount}</h3>
                            <span>No stock available</span>
                        </div>
                        <div class="kpi-icon red">
                            <i class="fa-solid fa-circle-xmark"></i>
                        </div>
                    </div>

                    <div class="kpi-card">
                        <div>
                            <p>Tổng giá trị tồn kho</p>
                            <h3 class="text-success">
                                <fmt:formatNumber value="${totalInventoryValue}" pattern="#,##0" />
                            </h3>
                            <span>VND</span>
                        </div>
                        <div class="kpi-icon green">
                            <i class="fa-solid fa-dollar-sign"></i>
                        </div>
                    </div>
                </div>

                <section class="inventory-card">

                    <form class="filter-form" method="get"
                          action="${pageContext.request.contextPath}/manager-inventory">

                        <div class="search-box">
                            <i class="fa-solid fa-magnifying-glass"></i>
                            <input type="text"
                                   name="keyword"
                                   value="${keyword}"
                                   placeholder="Search by material name or code...">
                        </div>

                        <div class="filter-group">
                            <label>Category</label>
                            <select name="categoryId">
                                <option value="">All Categories</option>

                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.categoryId}"
                                            <c:if test="${categoryId == cat.categoryId}">selected</c:if>>
                                        ${cat.categoryName}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="filter-group">
                            <label>Stock Status</label>
                            <select name="stockStatus">
                                <option value="">All Stock Statuses</option>

                                <option value="IN_STOCK"
                                        <c:if test="${stockStatus == 'IN_STOCK'}">selected</c:if>>
                                            IN_STOCK
                                        </option>

                                        <option value="LOW_STOCK"
                                        <c:if test="${stockStatus == 'LOW_STOCK'}">selected</c:if>>
                                            LOW_STOCK
                                        </option>

                                        <option value="OUT_OF_STOCK"
                                        <c:if test="${stockStatus == 'OUT_OF_STOCK'}">selected</c:if>>
                                            OUT_OF_STOCK
                                        </option>
                                </select>
                            </div>

                            <div class="filter-group">
                                <label>Status</label>
                                <select name="status">
                                    <option value="">All</option>

                                    <option value="ACTIVE"
                                    <c:if test="${status == 'ACTIVE'}">selected</c:if>>
                                        ACTIVE
                                    </option>

                                    <option value="INACTIVE"
                                    <c:if test="${status == 'INACTIVE'}">selected</c:if>>
                                        INACTIVE
                                    </option>
                                </select>
                            </div>

                            <button type="submit" class="btn-search">
                                <i class="fa-solid fa-magnifying-glass"></i>
                                Search
                            </button>

                            <a class="btn-reset" href="${pageContext.request.contextPath}/manager-inventory">
                            <i class="fa-solid fa-rotate-right"></i>
                            Reset
                        </a>
                    </form>

                    <div class="table-responsive">
                        <table class="inventory-table">
                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>Mã vật liệu</th>
                                    <th>Tên vật liệu</th>
                                    <th>Danh mục</th>
                                    <th>Đơn vị</th>
                                    <th>Số lượng tồn</th>
                                    <th>Giá vốn TB</th>
                                    <th>Tồn tối thiểu</th>
                                    <th>Trạng thái tồn kho</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>

                            <tbody>

                                <c:choose>

                                    <c:when test="${empty inventoryList}">
                                        <tr>
                                            <td colspan="10" class="empty-row">
                                                Không tìm thấy dữ liệu tồn kho.
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>

                                        <c:forEach var="item" items="${inventoryList}" varStatus="loop">

                                            <tr>

                                                <td>
                                                    ${(currentPage - 1) * pageSize + loop.index + 1}
                                                </td>

                                                <!-- Mã vật liệu -->
                                                <td>

                                                    <a class="material-code-link"
                                                       href="${pageContext.request.contextPath}/manager-inventory-detail?id=${item.inventoryId}">

                                                        ${item.materialCode}

                                                    </a>

                                                </td>

                                                <!-- Tên vật liệu -->
                                                <td>
                                                    ${item.materialName}
                                                </td>

                                                <!-- Danh mục -->
                                                <td>
                                                    ${item.categoryName}
                                                </td>

                                                <!-- Đơn vị -->
                                                <td>
                                                    ${item.unit}
                                                </td>

                                                <!-- Số lượng -->
                                                <td class="
                                                    qty-cell
                                                    ${item.stockStatus == 'OUT_OF_STOCK'
                                                      ? 'danger'
                                                      : item.stockStatus == 'LOW_STOCK'
                                                      ? 'warning'
                                                      : 'normal'}">

                                                    <fmt:formatNumber
                                                        value="${item.quantity}"
                                                        pattern="#,##0.##"/>

                                                </td>

                                                <!-- Giá vốn TB -->
                                                <td>

                                                    <fmt:formatNumber
                                                        value="${item.averageCostPrice}"
                                                        pattern="#,##0"/>

                                                </td>

                                                <!-- Tồn tối thiểu -->
                                                <td>

                                                    <fmt:formatNumber
                                                        value="${item.minStock}"
                                                        pattern="#,##0.##"/>

                                                </td>

                                                <!-- Trạng thái tồn kho -->
                                                <td>

                                                    <span class="badge-status ${item.stockStatus}">

                                                        ${item.stockStatus}

                                                    </span>

                                                </td>

                                                <!-- Trạng thái -->
                                                <td>

                                                    <span class="badge-active ${item.status}">

                                                        ${item.status}

                                                    </span>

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
                            - Tổng cộng ${totalItems} vật liệu
                        </div>

                        <div class="pagination-buttons">

                            <c:if test="${currentPage > 1}">
                                <a href="${pageContext.request.contextPath}/manager-inventory?page=${currentPage - 1}&keyword=${keyword}&categoryId=${categoryId}&stockStatus=${stockStatus}&status=${status}">
                                    <i class="fa-solid fa-chevron-left"></i>
                                </a>
                            </c:if>

                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a class="${i == currentPage ? 'active' : ''}"
                                   href="${pageContext.request.contextPath}/manager-inventory?page=${i}&keyword=${keyword}&categoryId=${categoryId}&stockStatus=${stockStatus}&status=${status}">
                                    ${i}
                                </a>
                            </c:forEach>

                            <c:if test="${currentPage < totalPages}">
                                <a href="${pageContext.request.contextPath}/manager-inventory?page=${currentPage + 1}&keyword=${keyword}&categoryId=${categoryId}&stockStatus=${stockStatus}&status=${status}">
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