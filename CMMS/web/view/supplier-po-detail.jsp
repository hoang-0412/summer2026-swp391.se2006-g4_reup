<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Chi Tiết Đơn Nhập Hàng</title>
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
                <nav class="po-breadcrumb">
                    <a href="${pageContext.request.contextPath}/dashboard">
                        <i class="fa-solid fa-house-chimney"></i> Dashboard
                    </a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <a href="${pageContext.request.contextPath}/supplier-po">Danh sách đơn nhập</a>
                    
                    <c:if test="${param.from eq 'delivery' or purchaseOrder.status eq 'DELIVERIED'}">
                        <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                        <a href="${pageContext.request.contextPath}/supplier-po-delivery">Đơn đang vận chuyển</a>
                    </c:if>
                    
                    <c:if test="${param.from eq 'history' or purchaseOrder.status eq 'COMPLETED' or purchaseOrder.status eq 'REJECTED' or purchaseOrder.status eq 'ARRIVED' or purchaseOrder.status eq 'OVERDUO'}">
                        <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                        <a href="${pageContext.request.contextPath}/supplier-po-history?from=${param.from}">Lịch sử đơn nhập</a>
                    </c:if>
                    
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <span>Chi Tiết Đơn Nhập</span>
                </nav>

                <div class="po-page-header">
                    <div>
                        <h1 class="po-title">
                            <i class="fa-solid fa-file-invoice me-2" style="color:#0ea5e9;font-size:1.5rem;"></i>
                            CHI TIẾT ĐƠN NHẬP
                        </h1>
                    </div>
                    <div>
                        <c:choose>
                            <c:when test="${param.from eq 'history' or purchaseOrder.status eq 'COMPLETED' or purchaseOrder.status eq 'REJECTED' or purchaseOrder.status eq 'ARRIVED' or purchaseOrder.status eq 'OVERDUO'}">
                                <a href="${pageContext.request.contextPath}/supplier-po-history" class="po-back-btn">
                                    <i class="fa-solid fa-arrow-left"></i> Quay lại
                                </a>
                            </c:when>
                            <c:when test="${param.from eq 'delivery' or purchaseOrder.status eq 'DELIVERIED'}">
                                <a href="${pageContext.request.contextPath}/supplier-po-delivery" class="po-back-btn">
                                    <i class="fa-solid fa-arrow-left"></i> Quay lại
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/supplier-po" class="po-back-btn">
                                    <i class="fa-solid fa-arrow-left"></i> Quay lại
                                </a>
                            </c:otherwise>
                        </c:choose>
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

                <!-- Thẻ thông tin tổng quan của đơn PO -->
                <div class="row g-4 mb-4">
                    <div class="col-lg-8">
                        <div class="po-card shadow-sm bg-white p-4 h-100">
                            <h3 class="po-section-title mb-3">
                                <i class="fa-solid fa-circle-info me-2 text-primary"></i>Thông tin chung
                            </h3>
                            <div class="row g-3">
                                <div class="col-md-6">
                                    <div class="po-info-item">
                                        <span class="info-label text-muted d-block">Mã đơn hàng</span>
                                        <strong class="info-value text-dark" style="font-size: 1.1rem;">PO-${purchaseOrder.poId}</strong>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="po-info-item">
                                        <span class="info-label text-muted d-block">Trạng thái xử lý</span>
                                        <span class="po-status-badge badge-${supplierPOService.getStatusCssClass(purchaseOrder.status)} mt-1">
                                            <span class="status-dot"></span>
                                            ${supplierPOService.getStatusLabel(purchaseOrder.status)}
                                        </span>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="po-info-item">
                                        <span class="info-label text-muted d-block">Ngày đặt hàng</span>
                                        <span class="info-value text-dark fw-semibold">
                                            ${supplierPOService.formatDate(purchaseOrder.orderDate)}
                                        </span>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="po-info-item">
                                        <span class="info-label text-muted d-block">Hạn giao hàng dự kiến</span>
                                        <span class="info-value text-dark fw-semibold text-danger">
                                            <c:choose>
                                                <c:when test="${not empty purchaseOrder.expectedDate}">
                                                    ${supplierPOService.formatDate(purchaseOrder.expectedDate)}
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted fw-normal">Chưa xác định</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </span>
                                    </div>
                                </div>
                                <div class="col-12 border-top pt-3 mt-3">
                                    <div class="po-info-item">
                                        <span class="info-label text-muted d-block mb-1">Ghi chú từ Quản lý kho</span>
                                        <div class="p-3 bg-light rounded text-secondary" style="font-size: 14px; min-height: 60px;">
                                            <c:choose>
                                                <c:when test="${not empty purchaseOrder.note}">
                                                    ${purchaseOrder.note}
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted italic">Không có ghi chú nào đi kèm đơn hàng này.</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>
                                <c:if test="${purchaseOrder.status eq 'REJECTED' and not empty purchaseOrder.rejectReason}">
                                    <div class="col-12 border-top pt-3 mt-3">
                                        <div class="po-info-item">
                                            <span class="info-label text-danger d-block mb-1"><i class="fa-solid fa-circle-xmark me-1"></i> Lý do từ chối từ Nhà cung cấp</span>
                                            <div class="p-3 rounded text-danger bg-danger bg-opacity-10" style="font-size: 14px; min-height: 60px; border: 1px solid #fecaca;">
                                                ${purchaseOrder.rejectReason}
                                            </div>
                                        </div>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-4">
                        <div class="po-card shadow-sm bg-white p-4 h-100">
                            <h3 class="po-section-title mb-3">
                                <i class="fa-solid fa-user-tie me-2 text-primary"></i>Đơn vị liên hệ
                            </h3>
                            <div class="po-info-item mb-3">
                                <span class="info-label text-muted d-block">Người tạo đơn hàng</span>
                                <strong class="info-value text-dark d-block">
                                    ${not empty purchaseOrder.createdByName ? purchaseOrder.createdByName : 'Quản lý kho'}
                                </strong>
                                <span class="text-muted" style="font-size: 13px;">Phòng ban: Quản lý Vật tư CMMS</span>
                            </div>
                            <div class="po-info-item">
                                <span class="info-label text-muted d-block">Nhà cung cấp tiếp nhận</span>
                                <strong class="info-value text-dark d-block">${purchaseOrder.supplierName}</strong>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Bảng danh sách chi tiết vật tư PO -->
                <div class="po-card shadow-sm bg-white p-4 mb-4">
                    <h3 class="po-section-title mb-3">
                        <i class="fa-solid fa-boxes-stacked me-2 text-primary"></i>Danh mục vật tư đặt hàng
                    </h3>
                    <div class="po-table-container border rounded">
                        <table class="po-table mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th style="width: 60px;" class="text-center">STT</th>
                                    <th style="width: 120px;">Mã vật tư</th>
                                    <th>Tên vật tư đặt mua</th>
                                    <th style="width: 130px;" class="text-center">Đơn vị tính</th>
                                    <th style="width: 130px;" class="text-center">Số lượng</th>
                                    <th style="width: 160px; text-align: right;">Đơn giá (VND)</th>
                                    <th style="width: 180px; text-align: right;">Thành tiền (VND)</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${itemDetails}" var="item" varStatus="loop">
                                    <tr class="po-row-detail">
                                        <td class="text-center text-muted fw-semibold">${loop.index + 1}</td>
                                        <td class="text-secondary fw-semibold">MAT-${item.materialId}</td>
                                        <td class="fw-semibold text-dark">${item.materialName}</td>
                                        <td class="text-center"><span class="badge bg-secondary-subtle text-secondary-emphasis">${item.unit}</span></td>
                                        <td class="text-center fw-bold text-dark">${item.quantity}</td>
                                        <td class="text-end">
                                            <fmt:formatNumber value="${item.unitPrice}" type="currency" currencySymbol="" maxFractionDigits="0"/>
                                        </td>
                                        <td class="text-end fw-bold text-primary">
                                            <fmt:formatNumber value="${item.lineTotal}" type="currency" currencySymbol="" maxFractionDigits="0"/>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                            <tfoot>
                                <tr style="background-color: #fafafa; border-top: 2px solid #e2e8f0;">
                                    <td colspan="5" class="text-end fw-bold text-dark py-3">Tổng cộng:</td>
                                    <td colspan="2" class="text-end fw-bold text-primary py-3" style="font-size: 1.25rem;">
                                        <fmt:formatNumber value="${purchaseOrder.totalAmount}" type="currency" currencySymbol="" maxFractionDigits="0"/> VNĐ
                                    </td>
                                </tr>
                            </tfoot>
                        </table>
                    </div>
                    <c:if test="${purchaseOrder.status eq 'PENDING'}">
                        <div class="d-flex justify-content-end gap-2 mt-3">
                            <button class="btn btn-danger fw-semibold d-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#rejectPoModal" style="border-radius: var(--radius-sm); padding: 8px 20px; font-size: 14px;">
                                <i class="fa-solid fa-xmark"></i> Từ chối
                            </button>
                            <button class="btn btn-success fw-semibold text-white d-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#confirmPoModal" style="border-radius: var(--radius-sm); padding: 8px 20px; font-size: 14px;">
                                <i class="fa-solid fa-check"></i> Xác nhận
                            </button>
                        </div>
                    </c:if>
                    <c:if test="${purchaseOrder.status eq 'DELIVERIED'}">
                        <div class="d-flex justify-content-end gap-2 mt-3">
                            <button class="btn btn-primary fw-semibold text-white d-flex align-items-center gap-2" data-bs-toggle="modal" data-bs-target="#arrivePoModal" style="border-radius: var(--radius-sm); padding: 8px 20px; font-size: 14px; background-color: #0ea5e9; border-color: #0ea5e9;">
                                <i class="fa-solid fa-truck-ramp-box"></i> Báo hàng đã đến
                            </button>
                        </div>
                    </c:if>
                </div>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <!-- Confirm Modal -->
        <div class="modal fade" id="confirmPoModal" tabindex="-1" aria-labelledby="confirmPoModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius: 12px; border: none; box-shadow: 0 10px 25px rgba(0,0,0,0.1);">
                    <div class="modal-header border-0 pb-0">
                        <h5 class="modal-title fw-bold text-dark" id="confirmPoModalLabel">Xác nhận đơn hàng</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body py-3">
                        <p class="mb-0 text-secondary">Chắc chắn xác nhận đơn hàng <strong>PO-${purchaseOrder.poId}</strong>?</p>
                    </div>
                    <div class="modal-footer border-0 pt-0">
                        <button type="button" class="btn btn-light fw-semibold" data-bs-dismiss="modal" style="border-radius: 8px; padding: 8px 16px;">Hủy</button>
                        <form action="${pageContext.request.contextPath}/supplier-po-detail" method="POST" style="display:inline;">
                            <input type="hidden" name="id" value="${purchaseOrder.poId}">
                            <input type="hidden" name="action" value="confirm">
                            <button type="submit" class="btn btn-primary fw-semibold text-white" style="border-radius: 8px; padding: 8px 16px; background-color: #0ea5e9; border-color: #0ea5e9;">Đồng ý</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <!-- Reject Modal -->
        <div class="modal fade" id="rejectPoModal" tabindex="-1" aria-labelledby="rejectPoModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius: 12px; border: none; box-shadow: 0 10px 25px rgba(0,0,0,0.1);">
                    <form id="rejectPoForm" action="${pageContext.request.contextPath}/supplier-po-detail" method="POST">
                        <input type="hidden" name="id" value="${purchaseOrder.poId}">
                        <input type="hidden" name="action" value="reject">
                        <div class="modal-header border-0 pb-0">
                            <h5 class="modal-title fw-bold text-dark" id="rejectPoModalLabel">Từ chối đơn hàng</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <div class="modal-body py-3">
                            <p class="text-secondary mb-3">Chắc chắn từ chối đơn hàng <strong>PO-${purchaseOrder.poId}</strong>?</p>
                            <textarea name="reason" id="rejectReasonInput" class="form-control" placeholder="Nhập lý do từ chối..." rows="3" style="border-radius: 8px; font-size: 14px; border: 1px solid #cbd5e1;"></textarea>
                            <div class="text-danger mt-2 fw-semibold d-none" id="reasonValidationError" style="font-size: 13px;">
                                <i class="fa-solid fa-circle-exclamation me-1"></i> Vui lòng nhập lý do
                            </div>
                        </div>
                        <div class="modal-footer border-0 pt-0">
                            <button type="button" class="btn btn-light fw-semibold" data-bs-dismiss="modal" style="border-radius: 8px; padding: 8px 16px;">Hủy</button>
                            <button type="submit" class="btn btn-danger fw-semibold" style="border-radius: 8px; padding: 8px 16px;">Từ chối</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Arrive Modal -->
        <div class="modal fade" id="arrivePoModal" tabindex="-1" aria-labelledby="arrivePoModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius: 12px; border: none; box-shadow: 0 10px 25px rgba(0,0,0,0.1);">
                    <div class="modal-header border-0 pb-0">
                        <h5 class="modal-title fw-bold text-dark" id="arrivePoModalLabel">Xác nhận hàng đã đến nơi</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body py-3">
                        <p class="mb-0 text-secondary">Bạn muốn xác nhận đơn hàng <strong>PO-${purchaseOrder.poId}</strong> đã vận chuyển đến kho CMMS?</p>
                    </div>
                    <div class="modal-footer border-0 pt-0">
                        <button type="button" class="btn btn-light fw-semibold" data-bs-dismiss="modal" style="border-radius: 8px; padding: 8px 16px;">Hủy</button>
                        <form action="${pageContext.request.contextPath}/supplier-po-detail" method="POST" style="display:inline;">
                            <input type="hidden" name="id" value="${purchaseOrder.poId}">
                            <input type="hidden" name="action" value="arrived">
                            <button type="submit" class="btn btn-primary fw-semibold text-white" style="border-radius: 8px; padding: 8px 16px; background-color: #0ea5e9; border-color: #0ea5e9;">Xác nhận</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <script>
            document.addEventListener("DOMContentLoaded", function() {
                // Đánh dấu đơn PO đã được xem trong localStorage
                var currentPoId = ${purchaseOrder.poId};
                if (currentPoId) {
                    try {
                        var viewedIds = JSON.parse(localStorage.getItem('viewedSupplierPoIds') || '[]');
                        if (!viewedIds.includes(currentPoId)) {
                            viewedIds.push(currentPoId);
                            localStorage.setItem('viewedSupplierPoIds', JSON.stringify(viewedIds));
                        }
                    } catch (e) {
                        console.error('Error saving viewed PO ID to localStorage', e);
                    }
                }

                var rejectForm = document.getElementById('rejectPoForm');
                if (rejectForm) {
                    rejectForm.addEventListener('submit', function(e) {
                        var reasonInput = document.getElementById('rejectReasonInput');
                        var errorDiv = document.getElementById('reasonValidationError');
                        if (!reasonInput.value.trim()) {
                            e.preventDefault();
                            errorDiv.classList.remove('d-none');
                            reasonInput.style.borderColor = '#ef4444';
                        } else {
                            errorDiv.classList.add('d-none');
                            reasonInput.style.borderColor = '#cbd5e1';
                        }
                    });
                }
            });
        </script>
    </body>
</html>
