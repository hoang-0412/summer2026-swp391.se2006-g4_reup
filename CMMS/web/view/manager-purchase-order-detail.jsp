<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi tiết đơn mua hàng - PO-${purchaseOrder.poId}</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-purchase-order.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-purchase-order-detail.css">
    </head>
    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <main class="po-content">
                <div class="po-detail-card">

                    <div class="po-detail-header">
                        <a href="${pageContext.request.contextPath}/manager-import-purchase-order" class="btn-back">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                        <h1>CHI TIẾT ĐƠN MUA HÀNG: PO-${purchaseOrder.poId}</h1>
                    </div>

                    <section class="po-info-section">
                        <h2><i class="fa-solid fa-circle-info"></i> Thông tin đơn hàng</h2>
                        <div class="po-info-grid">
                            <div class="po-info-item">
                                <span class="po-info-label">Mã đơn</span>
                                <strong>PO-${purchaseOrder.poId}</strong>
                            </div>
                            <div class="po-info-item">
                                <span class="po-info-label">Nhà cung cấp</span>
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty purchaseOrder.supplierName}">
                                            ${purchaseOrder.supplierName}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                            <div class="po-info-item">
                                <span class="po-info-label">Người tạo</span>
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty purchaseOrder.createdByName}">
                                            ${purchaseOrder.createdByName}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                            <div class="po-info-item">
                                <span class="po-info-label">Ngày đặt</span>
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty purchaseOrder.orderDate}">
                                            ${purchaseOrderService.formatDate(purchaseOrder.orderDate)}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                            <div class="po-info-item">
                                <span class="po-info-label">Ngày dự kiến</span>
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty purchaseOrder.expectedDate}">
                                            ${purchaseOrderService.formatDate(purchaseOrder.expectedDate)}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                            <div class="po-info-item">
                                <span class="po-info-label">Trạng thái</span>
                                <span class="status ${purchaseOrderService.getStatusCssClass(purchaseOrder.status)}">
                                    ${purchaseOrderService.getStatusLabel(purchaseOrder.status)}
                                </span>
                            </div>
                            <div class="po-info-item">
                                <span class="po-info-label">Tổng tiền</span>
                                <strong class="po-total-amount">
                                    <c:choose>
                                        <c:when test="${not empty purchaseOrder.totalAmount}">
                                            <fmt:formatNumber value="${purchaseOrder.totalAmount}" groupingUsed="true" maxFractionDigits="0"/> đ
                                        </c:when>
                                        <c:otherwise>0 đ</c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                            <div class="po-info-item po-info-note">
                                <span class="po-info-label">Ghi chú</span>
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty purchaseOrder.note}">
                                            ${purchaseOrder.note}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                        </div>
                    </section>

                    <section class="po-items-section">
                        <div class="po-items-head">
                            <h2><i class="fa-solid fa-boxes-stacked"></i> Chi tiết vật liệu</h2>
                            <span class="po-count">${itemDetails.size()} dòng</span>
                        </div>

                        <div class="table-responsive">
                            <table class="po-table po-detail-table">
                                <thead>
                                    <tr>
                                        <th>STT</th>
                                        <th>Vật liệu</th>
                                        <th>Số lượng đặt</th>
                                        <th>Đơn vị</th>
                                        <th>Đơn giá</th>
                                        <th>Thành tiền</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${not empty itemDetails}">
                                            <c:forEach items="${itemDetails}" var="item" varStatus="loop">
                                                <tr>
                                                    <td>${loop.index + 1}</td>
                                                    <td>${item.materialName}</td>
                                                    <td>${item.quantity}</td>
                                                    <td>${item.unit}</td>
                                                    <td>
                                                        <fmt:formatNumber value="${item.unitPrice}" groupingUsed="true" maxFractionDigits="0"/> đ
                                                    </td>
                                                    <td class="line-total">
                                                        <fmt:formatNumber value="${item.lineTotal}" groupingUsed="true" maxFractionDigits="0"/> đ
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <tr>
                                                <td colspan="6" class="empty-row">
                                                    <i class="fa-solid fa-inbox"></i>
                                                    Chưa có vật liệu nào trong đơn mua hàng này.
                                                </td>
                                            </tr>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </div>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />
        <script src="${pageContext.request.contextPath}/js/manager-purchase-order-detail.js"></script>
    </body>
</html>

