<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>CMMS - Tồn kho</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-inventory-list.css">
</head>
<body>
<jsp:include page="/components/header.jsp"/>
<div class="dashboard-wrapper">
    <div class="sidebar-wrapper">
        <jsp:include page="/components/dashboard-sidebar.jsp"/>
    </div>
    <main class="main-content">

        <div class="page-header">
            <div>
                <h1>Tồn Kho</h1>
            </div>
            <div class="d-flex gap-2">
                <a href="${pageContext.request.contextPath}/staff-import-create-ir" class="btn btn-outline-primary btn-sm">
                    <i class="fa-solid fa-arrow-down me-1"></i> Tạo phiếu nhập kho
                </a>
                <a href="${pageContext.request.contextPath}/staff-export-create" class="btn btn-outline-success btn-sm">
                    <i class="fa-solid fa-arrow-up me-1"></i> Tạo phiếu xuất kho
                </a>
            </div>
        </div>

        <div class="kpi-grid">
            <div class="kpi-card">
                <div>
                    <p>Tổng vật liệu</p>
                    <h3>${totalMaterials}</h3>
                    <span>Vật liệu đang hoạt động</span>
                </div>
                <div class="kpi-icon blue"><i class="fa-solid fa-box"></i></div>
            </div>
            <div class="kpi-card">
                <div>
                    <p>Tổng số lượng tồn</p>
                    <h3><fmt:formatNumber value="${totalQuantity}" pattern="#,##0.##"/></h3>
                    <span>Tổng tồn kho hiện tại</span>
                </div>
                <div class="kpi-icon cyan"><i class="fa-solid fa-cubes"></i></div>
            </div>
            <div class="kpi-card">
                <div>
                    <p>Sắp hết hàng</p>
                    <h3 class="text-warning">${lowStockCount}</h3>
                    <span>Vật liệu dưới mức tối thiểu</span>
                </div>
                <div class="kpi-icon orange"><i class="fa-solid fa-triangle-exclamation"></i></div>
            </div>
            <div class="kpi-card">
                <div>
                    <p>Hết hàng</p>
                    <h3 class="text-danger">${outOfStockCount}</h3>
                    <span>Vật liệu hết tồn kho</span>
                </div>
                <div class="kpi-icon red"><i class="fa-solid fa-circle-xmark"></i></div>
            </div>
        </div>

        <section class="inventory-card">
            <form class="filter-form" method="get" action="${pageContext.request.contextPath}/staff-inventory">
                <div class="search-box">
                    <i class="fa-solid fa-magnifying-glass"></i>
                    <input type="text" name="keyword" value="${keyword}" placeholder="Tìm theo tên hoặc mã vật liệu...">
                </div>
                <div class="filter-group">
                    <label>Danh mục</label>
                    <select name="categoryId">
                        <option value="">Tất cả danh mục</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.categoryId}" <c:if test="${categoryId == cat.categoryId}">selected</c:if>>${cat.categoryName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="filter-group">
                    <label>Trạng thái tồn kho</label>
                    <select name="stockStatus">
                        <option value="">Tất cả</option>
                        <option value="NORMAL"       <c:if test="${stockStatus == 'NORMAL'}">selected</c:if>>Bình thường</option>
                        <option value="LOW_STOCK"    <c:if test="${stockStatus == 'LOW_STOCK'}">selected</c:if>>Sắp hết</option>
                        <option value="OUT_OF_STOCK" <c:if test="${stockStatus == 'OUT_OF_STOCK'}">selected</c:if>>Hết hàng</option>
                    </select>
                </div>
                <%-- Staff chỉ xem vật liệu ACTIVE --%>
                <input type="hidden" name="status" value="ACTIVE">
                <button type="submit" class="btn-search"><i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm</button>
                <a class="btn-reset" href="${pageContext.request.contextPath}/staff-inventory"><i class="fa-solid fa-rotate-right"></i> Đặt lại</a>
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
                            <th>Tồn tối thiểu</th>
                            <th>Trạng thái tồn kho</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty inventoryList}">
                                <tr><td colspan="9" class="empty-row">Không tìm thấy dữ liệu tồn kho.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="item" items="${inventoryList}" varStatus="loop">
                                    <c:set var="qtyClass" value="${item.stockStatus == 'OUT_OF_STOCK' ? 'danger' : item.stockStatus == 'LOW_STOCK' ? 'warning' : 'normal'}"/>
                                    <tr>
                                        <td>${(currentPage - 1) * pageSize + loop.index + 1}</td>
                                        <td><span class="material-code-link">${item.materialCode}</span></td>
                                        <td>${item.materialName}</td>
                                        <td>${item.categoryName}</td>
                                        <td>${item.unit}</td>
                                        <td class="qty-cell ${qtyClass}"><fmt:formatNumber value="${item.quantity}" pattern="#,##0.##"/></td>
                                        <td><fmt:formatNumber value="${item.minStock}" pattern="#,##0.##"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.stockStatus == 'NORMAL'}">
                                                    <span class="badge-status NORMAL">Bình thường</span>
                                                </c:when>
                                                <c:when test="${item.stockStatus == 'LOW_STOCK'}">
                                                    <span class="badge-status LOW_STOCK">Sắp hết</span>
                                                </c:when>
                                                <c:when test="${item.stockStatus == 'OUT_OF_STOCK'}">
                                                    <span class="badge-status OUT_OF_STOCK">Hết hàng</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge-status NORMAL">${item.stockStatus}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/staff-inventory-detail?id=${item.inventoryId}"
                                               class="btn btn-sm btn-outline-primary">
                                                <i class="fa-solid fa-eye me-1"></i>Xem chi tiết
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>

            <div class="card-footer bg-white d-flex justify-content-center align-items-center py-3">
                <c:set var="params" value="keyword=${keyword}&categoryId=${categoryId}&stockStatus=${stockStatus}&status=ACTIVE"/>
                <nav aria-label="Page navigation">
                    <ul class="pagination pagination-sm mb-0">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/staff-inventory?page=${currentPage - 1}&${params}">
                                <i class="fa-solid fa-angle-left"></i>
                            </a>
                        </li>
                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/staff-inventory?page=${i}&${params}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/staff-inventory?page=${currentPage + 1}&${params}">
                                <i class="fa-solid fa-angle-right"></i>
                            </a>
                        </li>
                    </ul>
                </nav>
            </div>
        </section>

    </main>
</div>
<jsp:include page="/components/footer.jsp"/>
</body>
</html>
