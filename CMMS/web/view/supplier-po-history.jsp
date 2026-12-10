<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Lịch Sử Đơn Nhập</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/flatpickr/dist/flatpickr.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-po.css">
        <style>
            .po-filter-form {
                background-color: #f8fafc;
                border-radius: var(--radius-md) var(--radius-md) 0 0;
            }
            .po-history-back-btn {
                background: transparent;
                border: 1px solid var(--border);
                color: var(--text-muted);
                padding: 7px 14px;
                border-radius: var(--radius-sm);
                text-decoration: none;
                font-size: 13px;
                font-weight: 600;
                transition: var(--transition);
                display: inline-flex;
                align-items: center;
                gap: 6px;
            }
            .po-history-back-btn:hover {
                background: #f1f5f9;
                color: var(--text-main);
                border-color: #cbd5e1;
            }
            .po-pagination-row {
                justify-content: space-between !important;
            }
        </style>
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
                        <c:if test="${param.from eq 'delivery'}">
                            <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                            <a href="${pageContext.request.contextPath}/supplier-po-delivery">Đơn đang vận chuyển</a>
                        </c:if>
                        <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                        <span>Lịch sử đơn nhập</span>
                    </nav>

                    <div class="po-page-header">
                        <div>
                            <h1 class="po-title">
                                <i class="fa-solid fa-clock-rotate-left me-2" style="color:#22c55e;font-size:1.5rem;"></i>
                                LỊCH SỬ ĐƠN NHẬP
                            </h1>
                        </div>
                        <div>
                            <a href="${pageContext.request.contextPath}/${param.from eq 'delivery' ? 'supplier-po-delivery' : 'supplier-po'}" class="po-back-btn">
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
                        <!-- Toolbar với bộ lọc và tìm kiếm -->
                        <form action="${pageContext.request.contextPath}/supplier-po-history" method="GET" class="po-filter-form p-3 border-bottom d-flex align-items-center justify-content-between flex-wrap gap-3">
                            <input type="hidden" name="from" value="${param.from}" />
                            <input type="hidden" name="period" value="${param.period}" />
                            <div class="d-flex align-items-center gap-2 flex-wrap" style="font-size: 13px;">
                                <div class="d-flex align-items-center gap-1">
                                    <span class="text-secondary fw-semibold">Từ:</span>
                                    <input type="text" id="fromDateInput" name="fromDate" class="form-control form-control-sm bg-white" style="width: 140px; border-radius: var(--radius-sm);" value="${fromDate}" placeholder="Chọn ngày" readonly>
                                </div>
                                <div class="d-flex align-items-center gap-1">
                                    <span class="text-secondary fw-semibold">Đến:</span>
                                    <input type="text" id="toDateInput" name="toDate" class="form-control form-control-sm bg-white" style="width: 140px; border-radius: var(--radius-sm);" value="${toDate}" placeholder="Chọn ngày" readonly>
                                </div>
                                <button type="button" class="btn btn-sm btn-primary text-white" id="btnApplyDateFilter" style="font-weight: 600; padding: 5px 12px; border-radius: var(--radius-sm); background-color: var(--primary); border-color: var(--primary);">Lọc</button>
                                <button type="button" class="btn btn-sm btn-outline-secondary" id="btnClearDateFilter" style="font-weight: 600; padding: 5px 12px; border-radius: var(--radius-sm); display: none;">Xóa</button>
                            </div>

                            <!-- Right filters: Status & Sort -->
                            <div class="d-flex align-items-center gap-3">
                                <!-- Status Select -->
                                <div class="d-flex align-items-center gap-2">
                                    <span class="text-secondary fw-semibold text-nowrap" style="font-size: 13px;">Trạng thái:</span>
                                    <select name="status" class="form-select form-select-sm" style="width: 140px; border-radius: var(--radius-sm);" onchange="this.form.submit()">
                                        <option value="ALL" ${statusFilter == 'ALL' ? 'selected' : ''}>Tất cả</option>
                                        <option value="COMPLETED" ${statusFilter == 'COMPLETED' or statusFilter == 'DONE' ? 'selected' : ''}>Đã hoàn thành</option>
                                        <option value="ARRIVED" ${statusFilter == 'ARRIVED' ? 'selected' : ''}>Đã đến nơi</option>
                                        <option value="REJECTED" ${statusFilter == 'REJECTED' or statusFilter == 'CANCELLED' or statusFilter == 'ABANDON' ? 'selected' : ''}>Bị từ chối</option>
                                        <option value="OVERDUO" ${statusFilter == 'OVERDUO' ? 'selected' : ''}>Quá hạn</option>
                                    </select>
                                </div>

                                <!-- Sort Select -->
                                <div class="d-flex align-items-center gap-2">
                                    <span class="text-secondary fw-semibold text-nowrap" style="font-size: 13px;">Sắp xếp:</span>
                                    <select name="sort" class="form-select form-select-sm" style="width: 120px; border-radius: var(--radius-sm);" onchange="this.form.submit()">
                                        <option value="desc" ${sort == 'desc' ? 'selected' : ''}>Mới nhất</option>
                                        <option value="asc" ${sort == 'asc' ? 'selected' : ''}>Cũ nhất</option>
                                    </select>
                                </div>
                            </div>
                        </form>

                        <!-- Bảng dữ liệu PO -->
                        <div class="po-table-container">
                            <table class="po-table">
                                <thead>
                                    <tr>
                                        <th style="width: 50px; text-align: center;"><input type="checkbox" id="selectAllPOs"></th>
                                        <th style="width: 70px;">STT</th>
                                        <th style="width: 140px;">Mã đơn PO</th>
                                        <th style="width: 150px;">Ngày đặt hàng</th>
                                        <th style="width: 150px;">Ngày hẹn giao</th>
                                        <th style="width: 180px;">Tổng giá trị</th>
                                        <th style="width: 160px;">Trạng thái</th>
                                        <th>Ghi chú đơn hàng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty purchaseOrders}">
                                            <tr>
                                                <td colspan="8">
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
                                                <tr class="po-row">
                                                    <td style="text-align: center;">
                                                        <input type="checkbox" name="poIds" class="po-select-checkbox" value="${po.poId}">
                                                    </td>
                                                    <td class="text-muted fw-semibold">
                                                        ${(currentPage - 1) * pageSize + loop.index + 1}
                                                    </td>
                                                    <td class="fw-bold">
                                                        <a href="${pageContext.request.contextPath}/supplier-po-detail?id=${po.poId}&from=${param.from eq 'delivery' ? 'delivery' : 'history'}" class="po-code-link">
                                                            PO-${po.poId}
                                                        </a>
                                                    </td>
                                                    <td>
                                                        ${supplierPOService.formatDate(po.orderDate)}
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${not empty po.expectedDate}">
                                                                ${supplierPOService.formatDate(po.expectedDate)}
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
                                                        <span class="po-status-badge badge-${supplierPOService.getStatusCssClass(po.status)}">
                                                            <span class="status-dot"></span>
                                                            ${supplierPOService.getStatusLabel(po.status)}
                                                        </span>
                                                    </td>
                                                    <c:choose>
                                                        <c:when test="${po.status eq 'REJECTED'}">
                                                            <td title="${po.rejectReason}">
                                                                ${not empty po.rejectReason ? po.rejectReason : '<span class="text-muted">Không có lý do từ chối</span>'}
                                                            </td>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <td title="${po.note}">
                                                                ${not empty po.note ? po.note : '<span class="text-muted">Không có ghi chú</span>'}
                                                            </td>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </tr>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>

                        <!-- Thanh điều khiển chân bảng (Phân trang & Đơn hàng hiện hành) -->
                        <div class="po-pagination-row p-3 border-top d-flex justify-content-between align-items-center flex-wrap gap-3">
                            <div class="d-flex align-items-center gap-3">
                                <nav class="po-pagination d-flex gap-2">
                                    <c:choose>
                                        <c:when test="${currentPage > 1}">
                                            <a href="?status=${statusFilter}&sort=${sort}&fromDate=${fromDate}&toDate=${toDate}&from=${param.from}&page=${currentPage - 1}" class="po-page-btn" title="Trang trước">
                                                <i class="fa-solid fa-chevron-left"></i>
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                                        </c:otherwise>
                                    </c:choose>

                                    <select id="pageSelect" class="po-page-select" onchange="location.href='?status=${statusFilter}&sort=${sort}&fromDate=${fromDate}&toDate=${toDate}&from=${param.from}&page='+this.value">
                                        <c:forEach begin="1" end="${totalPages > 0 ? totalPages : 1}" var="p">
                                            <option value="${p}" ${p == currentPage ? 'selected' : ''}>
                                                Trang ${p}
                                            </option>
                                        </c:forEach>
                                    </select>

                                    <c:choose>
                                        <c:when test="${currentPage < totalPages}">
                                            <a href="?status=${statusFilter}&sort=${sort}&fromDate=${fromDate}&toDate=${toDate}&from=${param.from}&page=${currentPage + 1}" class="po-page-btn" title="Trang sau">
                                                <i class="fa-solid fa-chevron-right"></i>
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                                        </c:otherwise>
                                    </c:choose>
                                </nav>
                            </div>
                            <div>
                                <button type="button" class="btn btn-danger btn-sm" id="btnBatchDelete" style="display: none; font-weight: 600; padding: 7px 16px; border-radius: var(--radius-sm);" onclick="openDeleteModal()"><i class="fa-solid fa-trash-can me-1"></i> Xóa</button>
                            </div>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <!-- Form ẩn để gửi yêu cầu xóa -->
        <form id="deleteForm" action="${pageContext.request.contextPath}/supplier-po-history" method="POST" style="display: none;">
            <input type="hidden" name="action" value="delete">
        </form>

        <!-- Modal Xóa hàng loạt -->
        <div class="modal fade" id="deleteConfirmModal" data-bs-backdrop="static" tabindex="-1" aria-labelledby="deleteConfirmModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius: 12px; border: none; box-shadow: 0 10px 30px rgba(0,0,0,0.1);">
                    <div class="modal-header border-0 pb-0 justify-content-between">
                        <h5 class="modal-title fw-bold text-danger" id="deleteConfirmModalLabel">
                            <i class="fa-solid fa-triangle-exclamation me-1"></i> Xác nhận xóa
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body py-3">
                        <p id="deleteModalMessage" class="fw-semibold text-secondary mb-0"></p>
                    </div>
                    <div class="modal-footer border-0 pt-0">
                        <button type="button" class="btn btn-outline-secondary fw-semibold" data-bs-dismiss="modal" style="padding: 7px 16px; border-radius: 8px;">Hủy</button>
                        <button type="button" class="btn btn-danger fw-semibold" id="btnConfirmDelete" style="padding: 7px 16px; border-radius: 8px;">Xác nhận</button>
                    </div>
                </div>
            </div>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/flatpickr"></script>
        <script src="${pageContext.request.contextPath}/js/supplier-po-history.js?v=<%= System.currentTimeMillis() %>"></script>
    </body>
</html>
