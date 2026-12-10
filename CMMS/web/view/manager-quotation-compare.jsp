<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>So sánh báo giá - ${importRequest.requestCode}</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-quotation.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-quotation-compare.css">
    </head>
    <body>

        <jsp:include page="/components/header.jsp"/>

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <main class="quotation-content">

                <form id="compareForm"
                      method="post"
                      action="${pageContext.request.contextPath}/manager-import-quotation-compare"
                      class="quotation-card compare-card">

                    <input type="hidden" name="requestId" value="${requestId}">

                    <div class="detail-header-bar">
                        <a href="${pageContext.request.contextPath}/manager-import-quotation-detail?id=${requestId}" class="btn-back">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                        <h1>
                            BẢNG CHI TIẾT SO SÁNH VẬT LIỆU CHO ĐƠN: ${importRequest.requestCode}
                        </h1>
                    </div>

                    <%-- FILTER PANEL --%>
                    <div class="filter-panel">
                        <div class="filter-group">
                            <label class="filter-label">
                                <i class="fa-solid fa-truck-field"></i> Lọc nhà cung cấp:
                            </label>
                            <div id="supplierCheckboxes" class="supplier-checkboxes">
                                <%-- JS sẽ tự động tạo checkbox từ dữ liệu bảng --%>
                            </div>
                        </div>
                        <div class="filter-group">
                            <label class="filter-label">
                                <i class="fa-solid fa-box"></i> Lọc sản phẩm:
                            </label>
                            <select id="materialFilter" class="material-filter-select">
                                <option value="all">Tất cả sản phẩm</option>
                                <c:forEach items="${materialList}" var="material">
                                    <option value="material_${material.importRequestItemId}">
                                        ${material.itemIndex}. ${material.materialName}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${not empty materialList}">
                            <c:forEach items="${materialList}" var="material">
                                <section class="material-section" data-material-id="material_${material.importRequestItemId}">
                                    <div class="material-title">
                                        <div class="material-header">
                                            <h3 style="display: flex; align-items: center; gap: 10px;">
                                                <span class="material-index">#${material.itemIndex}</span>
                                                ${material.materialName}
                                                <c:if test="${material.fullyOrdered}">
                                                    <span class="badge bg-success" style="font-size: 0.9rem;">Đã đặt đủ hàng</span>
                                                </c:if>
                                            </h3>
                                            <div class="material-meta">
                                                <span><i class="fa-solid fa-boxes-stacked"></i> Số lượng cần: <strong><fmt:formatNumber value="${material.quantity}" groupingUsed="true" maxFractionDigits="0"/> ${material.unit}</strong></span>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="compare-table-wrap">
                                        <table class="compare-table">
                                            <thead>
                                                <tr>
                                                    <th>Nhà cung cấp</th>
                                                    <th>Đơn giá báo về</th>
                                                    <th>Ngày giao</th>
                                                    <th>Lựa chọn mua</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:choose>
                                                    <c:when test="${not empty material.offers}">
                                                        <c:forEach items="${material.offers}" var="offer">
                                                            <tr data-supplier="${offer.supplierName}">
                                                                <td>${offer.supplierName}</td>
                                                                <td class="price-cell">
                                                                    <fmt:formatNumber value="${offer.unitPrice}" groupingUsed="true" maxFractionDigits="0"/> đ
                                                                    <c:if test="${not empty offer.priceLabel}">
                                                                        <span class="tag tag-cheap">${offer.priceLabel}</span>
                                                                    </c:if>
                                                                </td>
                                                                <td>
                                                                    <c:choose>
                                                                        <c:when test="${not empty offer.deliveryTerms}">
                                                                            ${offer.deliveryTerms}
                                                                        </c:when>
                                                                        <c:otherwise><span class="text-muted">Đang cập nhật</span></c:otherwise>
                                                                    </c:choose>
                                                                </td>
                                                                <td class="select-cell text-center">
                                                                    <c:choose>
                                                                        <c:when test="${material.fullyOrdered}">
                                                                            <i class="fa-solid fa-check text-success" title="Đã đặt đủ hàng" style="font-size: 1.2rem;"></i>
                                                                            <input type="hidden" name="item_${material.importRequestItemId}_disabled" value="1">
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <input type="radio"
                                                                                   name="item_${material.importRequestItemId}"
                                                                                   value="${offer.quotationItemId}"
                                                                                   ${offer.selected ? 'checked' : ''}>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </td>
                                                            </tr>
                                                        </c:forEach>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <tr>
                                                            <td colspan="4">Chưa có báo giá nào cho vật liệu này.</td>
                                                        </tr>
                                                    </c:otherwise>
                                                </c:choose>
                                            </tbody>
                                        </table>
                                    </div>

                                    <c:if test="${not empty material.pendingSuppliers}">
                                        <p class="pending-note">
                                            (*
                                            <c:forEach items="${material.pendingSuppliers}" var="ps" varStatus="st">
                                                ${ps}<c:if test="${!st.last}">, </c:if>
                                            </c:forEach>
                                            chưa gửi báo giá)
                                        </p>
                                    </c:if>
                                </section>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-compare">
                                <p>Không có dữ liệu so sánh cho đơn này.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <div class="compare-actions">
                        <a href="${pageContext.request.contextPath}/manager-import-quotation-detail?id=${requestId}"
                           class="btn-cancel">
                            <i class="fa-solid fa-xmark"></i> Hủy bỏ
                        </a>
                        <button type="submit" class="btn-confirm">
                            <i class="fa-solid fa-cart-shopping"></i>
                            XÁC NHẬN CHỌN &amp; TỰ ĐỘNG TẠO ĐƠN MUA HÀNG
                        </button>
                    </div>

                </form>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp"/>

        <script src="${pageContext.request.contextPath}/js/manager-quotation-compare.js"></script>
    </body>
</html>

