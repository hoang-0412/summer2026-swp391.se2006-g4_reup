<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Đơn Đang Vận Chuyển</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-po.css">
    </head>
    <body>

        <jsp:include page="/components/header.jsp" />

        <div class="po-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="po-main">
                <div class="po-list-container">
                    <nav class="po-breadcrumb">
                        <a href="${pageContext.request.contextPath}/dashboard">
                            <i class="fa-solid fa-house-chimney"></i> Dashboard
                        </a>
                        <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                        <a href="${pageContext.request.contextPath}/supplier-po">Danh sách đơn nhập</a>
                        <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                        <span>Đơn đang vận chuyển</span>
                    </nav>

                    <div class="po-page-header">
                        <div>
                            <h1 class="po-title">
                                <i class="fa-solid fa-truck-fast me-2" style="color:#0ea5e9;font-size:1.5rem;"></i>
                                ĐƠN ĐANG VẬN CHUYỂN
                            </h1>
                        </div>
                        <div>
                            <a href="${pageContext.request.contextPath}/supplier-po" class="po-back-btn">
                                <i class="fa-solid fa-arrow-left"></i> Quay lại
                            </a>
                        </div>
                    </div>

                    <!-- Alert hiển thị thông báo -->
                    <c:if test="${not empty errorMsg}">
                        <div class="alert alert-warning d-flex align-items-center gap-2 mb-4" role="alert">
                            <i class="fa-solid fa-triangle-exclamation"></i>
                            <span>${errorMsg}</span>
                        </div>
                    </c:if>
                    <c:if test="${not empty successMsg}">
                        <div class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert">
                            <i class="fa-solid fa-circle-check"></i>
                            <span>${successMsg}</span>
                        </div>
                    </c:if>

                    <div class="po-card shadow-sm bg-white">

                        <!-- Bảng dữ liệu PO -->
                        <div class="po-table-container">
                            <table class="po-table">
                                <thead>
                                    <tr>
                                        <th style="width: 80px;">STT</th>
                                        <th style="width: 160px;">Mã đơn PO</th>
                                        <th style="width: 180px;">Ngày đặt hàng</th>
                                        <th style="width: 180px;">Ngày hẹn giao</th>
                                        <th style="width: 220px;">Tổng giá trị</th>
                                        <th>Ghi chú đơn hàng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty purchaseOrders}">
                                            <tr>
                                                <td colspan="6">
                                                    <div class="po-empty-state text-center py-5">
                                                        <div class="po-empty-icon text-muted mb-3" style="font-size: 3rem;">
                                                            <i class="fa-solid fa-truck-ramp-box"></i>
                                                        </div>
                                                        <p class="po-empty-title fw-bold text-secondary">Không tìm thấy đơn hàng nào</p>
                                                        <p class="po-empty-desc text-muted mb-0">
                                                            Hiện không có đơn hàng đang vận chuyển nào.
                                                        </p>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach items="${purchaseOrders}" var="po" varStatus="loop">
                                                <c:set var="isWarning" value="${supplierPOService.isExpectedDateWarning(po.expectedDate)}" />
                                                <tr class="po-row ${isWarning ? 'warning-highlight' : ''}">
                                                    <td class="text-muted fw-semibold">
                                                        ${(currentPage - 1) * pageSize + loop.index + 1}
                                                    </td>
                                                    <td class="fw-bold">
                                                        <a href="${pageContext.request.contextPath}/supplier-po-detail?id=${po.poId}&from=delivery" class="po-code-link">
                                                            PO-${po.poId}
                                                        </a>
                                                    </td>
                                                    <td>
                                                        ${supplierPOService.formatDate(po.orderDate)}
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${not empty po.expectedDate}">
                                                                <c:choose>
                                                                    <c:when test="${isWarning}">
                                                                        <span class="text-danger fw-bold" title="Hạn giao hàng gấp!"><i class="fa-solid fa-triangle-exclamation me-1"></i>${supplierPOService.formatDate(po.expectedDate)}</span>
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        ${supplierPOService.formatDate(po.expectedDate)}
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="text-muted">—</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="fw-semibold text-dark">
                                                        <fmt:formatNumber value="${po.totalAmount}" type="number" maxFractionDigits="0"/> VNĐ
                                                    </td>
                                                    <td title="${po.note}">
                                                        ${not empty po.note ? po.note : '<span class="text-muted">Không có ghi chú</span>'}
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>

                        <!-- Thanh điều khiển chân bảng (Phân trang & Hành động) -->
                        <div class="po-pagination-row p-3 border-top d-flex justify-content-between align-items-center">
                            <div class="d-flex align-items-center gap-3">
                                <nav class="po-pagination d-flex gap-2">
                                    <c:choose>
                                        <c:when test="${currentPage > 1}">
                                            <a href="?page=${currentPage - 1}" class="po-page-btn" title="Trang trước">
                                                <i class="fa-solid fa-chevron-left"></i>
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                                        </c:otherwise>
                                    </c:choose>

                                    <select id="pageSelect" class="po-page-select" onchange="location.href='?page='+this.value">
                                        <c:forEach begin="1" end="${totalPages > 0 ? totalPages : 1}" var="p">
                                            <option value="${p}" ${p == currentPage ? 'selected' : ''}>
                                                Trang ${p}
                                            </option>
                                        </c:forEach>
                                    </select>

                                    <c:choose>
                                        <c:when test="${currentPage < totalPages}">
                                            <a href="?page=${currentPage + 1}" class="po-page-btn" title="Trang sau">
                                                <i class="fa-solid fa-chevron-right"></i>
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                                        </c:otherwise>
                                    </c:choose>
                                </nav>
                            </div>
                            <div class="d-flex gap-2">
                                <a href="${pageContext.request.contextPath}/supplier-po-history?from=delivery" class="btn btn-outline-primary btn-sm fw-semibold d-flex align-items-center gap-2" style="border-radius: 8px; padding: 6px 12px; font-size: 13px;">
                                    <i class="fa-solid fa-clock-rotate-left"></i> Lịch sử đơn nhập
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            // Hiệu ứng hover cho dòng bảng đơn hàng
            document.querySelectorAll('.po-row').forEach(function(row) {
                row.addEventListener('mouseenter', function() {
                    this.style.boxShadow = 'inset 3px 0 0 #0ea5e9';
                });
                row.addEventListener('mouseleave', function() {
                    this.style.boxShadow = '';
                });
            });
        </script>
    </body>
</html>
