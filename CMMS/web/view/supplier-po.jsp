<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Đơn Nhập Hàng</title>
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
                    <span>Danh sách đơn nhập</span>
                </nav>

                <div class="po-page-header">
                    <div>
                        <h1 class="po-title">
                            <i class="fa-solid fa-file-import me-2" style="color:#0ea5e9;font-size:1.5rem;"></i>
                            DANH SÁCH ĐƠN NHẬP
                        </h1>
                    </div>
                    <div>
                        <a href="${pageContext.request.contextPath}/dashboard" class="po-back-btn">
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

                    <!-- Toolbar Lọc tổng giá trị -->
                    <div class="p-3 border-bottom d-flex justify-content-end align-items-center bg-white">
                        <div class="dropdown">
                            <button class="btn rfq-filter-dropdown-btn dropdown-toggle fw-semibold shadow-sm text-dark d-flex align-items-center gap-2"
                                    type="button" id="amountSortDropdown" data-bs-toggle="dropdown" aria-expanded="false">
                                <i class="fa-solid fa-arrow-down-short-wide filter-icon"></i>
                                <span>Tổng giá trị: <strong id="selectedSortText">Mặc định</strong></span>
                            </button>
                            <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0 rfq-dropdown-menu" aria-labelledby="amountSortDropdown">
                                <li><a class="dropdown-item fw-semibold active" href="#" onclick="applyAmountSort('DEFAULT', 'Mặc định', this); return false;">Mặc định</a></li>
                                <li><a class="dropdown-item fw-semibold" href="#" onclick="applyAmountSort('MOST', 'Lớn nhất', this); return false;">Lớn nhất</a></li>
                                <li><a class="dropdown-item fw-semibold" href="#" onclick="applyAmountSort('LEAST', 'Bé nhất', this); return false;">Bé nhất</a></li>
                            </ul>
                        </div>
                    </div>

                    <!-- Bảng dữ liệu PO -->
                    <div class="po-table-container">
                        <table class="po-table">
                            <thead>
                                <tr>
                                    <th style="width: 70px;">STT</th>
                                    <th style="width: 140px;">Mã đơn PO</th>
                                    <th style="width: 150px;">Ngày đặt hàng</th>
                                    <th style="width: 150px;">Ngày hẹn giao</th>
                                    <th style="width: 180px;">Tổng giá trị</th>
                                    <th>Ghi chú đơn hàng</th>
                                    <th class="text-center" style="width: 150px;">Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty purchaseOrders}">
                                        <tr>
                                            <td colspan="7">
                                                <div class="po-empty-state text-center py-5">
                                                    <div class="po-empty-icon text-muted mb-3" style="font-size: 3rem;">
                                                        <i class="fa-solid fa-folder-open"></i>
                                                    </div>
                                                    <p class="po-empty-title fw-bold text-secondary">Không tìm thấy đơn hàng nào</p>
                                                    <p class="po-empty-desc text-muted mb-0">
                                                        Hiện không có đơn nhập hàng nào phù hợp với bộ lọc tìm kiếm.
                                                    </p>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${purchaseOrders}" var="po" varStatus="loop">
                                            <c:set var="isWarning" value="${supplierPOService.isExpectedDateWarning(po.expectedDate)}" />
                                            <tr class="po-row ${isWarning ? 'po-row-urgent warning-highlight' : ''}"
                                                data-po-id="${po.poId}"
                                                data-total-amount="${po.totalAmount}"
                                                data-is-urgent="${isWarning ? 1 : 0}">
                                                <td class="text-muted fw-semibold">
                                                    ${(currentPage - 1) * pageSize + loop.index + 1}
                                                </td>
                                                <td class="fw-bold">
                                                    <a href="${pageContext.request.contextPath}/supplier-po-detail?id=${po.poId}" class="po-code-link">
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
                                                <td>
                                                    ${not empty po.note ? po.note : '<span class="text-muted">Không có ghi chú</span>'}
                                                </td>
                                                <td class="text-center">
                                                    <div class="d-flex flex-column align-items-center justify-content-center">
                                                        <span class="po-status-badge badge-${supplierPOService.getStatusCssClass(po.status)}">
                                                            <span class="status-dot"></span>${supplierPOService.getStatusLabel(po.status)}
                                                        </span>
                                                        <div id="new-tag-po-${po.poId}">
                                                            <span class="badge-tag-new mt-1">Mới nhất</span>
                                                        </div>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <!-- Thanh điều khiển chân bảng (Phân trang & Lịch sử) -->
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
                            <a href="${pageContext.request.contextPath}/supplier-po-delivery" class="btn btn-outline-primary btn-sm fw-semibold d-flex align-items-center gap-2" style="border-radius: 8px; padding: 6px 12px; font-size: 13px;">
                                <i class="fa-solid fa-truck-fast"></i> Đơn đang vận chuyển
                            </a>
                            <a href="${pageContext.request.contextPath}/supplier-po-history" class="btn btn-outline-primary btn-sm fw-semibold d-flex align-items-center gap-2" style="border-radius: 8px; padding: 6px 12px; font-size: 13px;">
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
            var currentAmountSort = 'DEFAULT';

            function updatePoStatusTagsAndSort() {
                var viewedPoIds = [];
                try {
                    viewedPoIds = JSON.parse(localStorage.getItem('viewedSupplierPoIds') || '[]');
                } catch (e) {
                    console.error('Error reading viewedSupplierPoIds from localStorage', e);
                }

                var tbody = document.querySelector('.po-table tbody');
                if (!tbody) return;
                var rows = Array.from(tbody.querySelectorAll('tr.po-row'));

                rows.forEach(function (row) {
                    var poId = parseInt(row.getAttribute('data-po-id'), 10);
                    var newTagEl = document.getElementById('new-tag-po-' + poId);
                    var isViewed = viewedPoIds.includes(poId);

                    if (isViewed) {
                        if (newTagEl) newTagEl.style.display = 'none';
                        row._isNew = false;
                        row.classList.remove('po-row-new');
                    } else {
                        if (newTagEl) newTagEl.style.display = 'block';
                        row._isNew = true;
                        row.classList.add('po-row-new');
                    }

                    var isUrgent = parseInt(row.getAttribute('data-is-urgent') || '0', 10);
                    if (isUrgent === 1) {
                        row._bucket = 1; // Sắp đến hạn
                    } else if (row._isNew) {
                        row._bucket = 2; // Mới nhất
                    } else {
                        row._bucket = 3; // Các đơn còn lại
                    }

                    row._totalAmount = parseFloat(row.getAttribute('data-total-amount') || '0');
                    row._poId = poId;
                });

                rows.sort(function (a, b) {
                    // 1. Nhóm Sắp đến hạn (Bucket 1) LUÔN ĐỨNG ĐẦU TIÊN
                    if (a._bucket === 1 || b._bucket === 1) {
                        if (a._bucket !== b._bucket) {
                            return a._bucket - b._bucket;
                        }
                    }

                    // 2. Trong cùng nhóm, áp dụng Lọc Tổng giá trị (MOST / LEAST):
                    if (currentAmountSort === 'MOST') {
                        if (a._totalAmount !== b._totalAmount) {
                            return b._totalAmount - a._totalAmount;
                        }
                    } else if (currentAmountSort === 'LEAST') {
                        if (a._totalAmount !== b._totalAmount) {
                            return a._totalAmount - b._totalAmount;
                        }
                    }

                    // 3. Khi Mặc định (DEFAULT) hoặc có cùng tổng giá trị:
                    if (a._bucket !== b._bucket) {
                        return a._bucket - b._bucket;
                    }
                    return b._poId - a._poId;
                });

                rows.forEach(function (row, index) {
                    tbody.appendChild(row);
                    var sttCell = row.querySelector('td:first-child');
                    if (sttCell) {
                        sttCell.textContent = index + 1;
                    }
                });
            }

            function applyAmountSort(sortType, labelText, element) {
                currentAmountSort = sortType;
                document.getElementById('selectedSortText').textContent = labelText;

                if (element) {
                    var items = document.querySelectorAll('.rfq-dropdown-menu .dropdown-item');
                    items.forEach(function(item) { item.classList.remove('active'); });
                    element.classList.add('active');
                }

                updatePoStatusTagsAndSort();
            }

            document.addEventListener("DOMContentLoaded", function() {
                updatePoStatusTagsAndSort();

                document.querySelectorAll('.po-row').forEach(function(row) {
                    row.addEventListener('mouseenter', function() {
                        this.style.boxShadow = 'inset 3px 0 0 #3b82f6';
                    });
                    row.addEventListener('mouseleave', function() {
                        this.style.boxShadow = '';
                    });
                });
            });
        </script>
    </body>
</html>
