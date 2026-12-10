<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
            <!DOCTYPE html>
            <html lang="vi">

            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>CMMS - Danh sách Đơn mua hàng</title>
                <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
                <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
                <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-purchase-order.css">
    </head>

            <body data-po-base-url="${pageContext.request.contextPath}/manager-import-purchase-order">
                <jsp:include page="/components/header.jsp" />

                <div class="dashboard-wrapper">
                    <div class="sidebar-wrapper">
                        <jsp:include page="/components/dashboard-sidebar.jsp" />
                    </div>

                    <main class="po-content">
                        <header class="po-header">
                            <div class="title-section">
                                <h1>Danh sách Đơn mua hàng</h1>
                            </div>
                        </header>


                        <section class="filter-card">
                            <div class="filter-card-head">
                                <h2><i class="fa-solid fa-filter"></i> Bộ lọc</h2>
                            </div>

                            <form id="poFilterForm" method="get"
                                action="${pageContext.request.contextPath}/manager-import-purchase-order"
                                class="filter-form">

                                <div class="filter-field">
                                    <label for="keyword">Tìm kiếm</label>
                                    <input type="text" id="keyword" name="keyword" value="${keyword}"
                                        placeholder="Mã PO, nhà cung cấp, ghi chú...">
                                </div>

                                <div class="filter-field">
                                    <label for="supplier">Nhà cung cấp</label>
                                    <select id="supplier" name="supplier">
                                        <option value="">Tất cả nhà cung cấp</option>
                                        <c:forEach items="${suppliers}" var="supplier">
                                            <option value="${supplier.supplierId}"
                                                ${supplier.supplierId==selectedSupplierId ? 'selected' : '' }>
                                                ${supplier.companyName}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="filter-field">
                                    <label for="sortDate">Sắp xếp theo ngày</label>
                                    <select id="sortDate" name="sortDate">
                                        <option value="">Mặc định</option>
                                        <option value="desc" ${selectedSortDate=='desc' ? 'selected' : '' }>Mới nhất
                                            trước</option>
                                        <option value="asc" ${selectedSortDate=='asc' ? 'selected' : '' }>Cũ nhất trước
                                        </option>
                                    </select>
                                </div>

                                <div class="filter-field">
                                    <label for="status">Trạng thái</label>
                                    <select id="status" name="status">
                                        <option value="">Tất cả trạng thái</option>
                                        <c:forEach items="${supportedStatuses}" var="statusCode">
                                            <option value="${statusCode}" ${selectedStatus==statusCode ? 'selected' : ''}>
                                                ${purchaseOrderService.getStatusLabel(statusCode)}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="filter-actions">
                                    <a href="${pageContext.request.contextPath}/manager-import-purchase-order"
                                        class="btn-reset">
                                        <i class="fa-solid fa-rotate-right"></i> Thiết lập lại
                                    </a>
                                    <button type="submit" class="btn-filter">
                                        <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
                                    </button>
                                </div>
                            </form>
                        </section>

                        <section class="table-card">
                            <div class="table-card-head">
                                <h2><i class="fa-solid fa-list"></i> Đơn mua hàng</h2>
                                <span class="po-count">${purchaseOrders.size()} đơn đặt hàng</span>
                            </div>

                            <div class="table-responsive">
                                <table class="po-table">
                                    <thead>
                                        <tr>
                                            <th>STT</th>
                                            <th>Mã PO</th>
                                            <th>Ngày đặt hàng</th>
                                            <th>Nhà cung cấp</th>
                                            <th>Tổng tiền</th>
                                            <th>Ghi chú</th>
                                            <th>Trạng thái</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:if test="${empty purchaseOrders}">
                                            <tr>
                                                <td colspan="7" class="empty-row">
                                                    <i class="fa-solid fa-inbox"></i>
                                                    Không tìm thấy đơn đặt mua hàng nào trong cơ sở dữ liệu.
                                                </td>
                                            </tr>
                                        </c:if>

                                        <c:forEach items="${purchaseOrders}" var="po" varStatus="loop">
                                            <tr>
                                                <td>${loop.index + 1}</td>
                                                <td>
                                                    <a class="po-link"
                                                        href="${pageContext.request.contextPath}/manager-import-purchase-order-detail?id=${po.poId}">
                                                        PO-${po.poId}
                                                    </a>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty po.orderDate}">
                                                            ${purchaseOrderService.formatDate(po.orderDate)}
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-muted">—</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty po.supplierName}">
                                                            ${po.supplierName}
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-muted">—</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty po.totalAmount}">
                                                            <fmt:formatNumber value="${po.totalAmount}"
                                                                groupingUsed="true" maxFractionDigits="0" /> đ
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-muted">0 đ</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="note-cell">
                                                    <c:choose>
                                                        <c:when test="${not empty po.note}">
                                                            ${po.note}
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-muted">—</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <span
                                                        class="status ${purchaseOrderService.getStatusCssClass(po.status)}">
                                                        ${purchaseOrderService.getStatusLabel(po.status)}
                                                    </span>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>

                            <!-- PAGINATION -->
                            <div class="pagination">
                                <c:choose>
                                    <c:when test="${currentPage > 1}">
                                        <a href="?page=${currentPage - 1}&keyword=${keyword}&supplier=${selectedSupplierId}&sortDate=${selectedSortDate}&status=${selectedStatus}"
                                            class="page-btn" title="Trang trước">
                                            <i class="fa-solid fa-chevron-left"></i>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                                    </c:otherwise>
                                </c:choose>

                                <select id="pageSelect" class="page-select"
                                    onchange="location.href='?page='+this.value+'&keyword=${keyword}&supplier=${selectedSupplierId}&sortDate=${selectedSortDate}&status=${selectedStatus}'">
                                    <c:forEach begin="1" end="${totalPages > 0 ? totalPages : 1}" var="p">
                                        <option value="${p}" ${p==currentPage ? 'selected' : '' }>
                                            Trang ${p}
                                        </option>
                                    </c:forEach>
                                </select>

                                <c:choose>
                                    <c:when test="${currentPage < totalPages}">
                                        <a href="?page=${currentPage + 1}&keyword=${keyword}&supplier=${selectedSupplierId}&sortDate=${selectedSortDate}&status=${selectedStatus}"
                                            class="page-btn" title="Trang sau">
                                            <i class="fa-solid fa-chevron-right"></i>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </section>
                    </main>
                </div>

                <jsp:include page="/components/footer.jsp" />
                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
                <script src="${pageContext.request.contextPath}/js/manager-purchase-order.js"></script>
            </body>

            </html>