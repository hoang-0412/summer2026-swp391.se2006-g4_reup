<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Danh sách báo giá - ${importRequest.requestCode}</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-quotation.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-quotation-detail.css">
    </head>
    <body>

        <jsp:include page="/components/header.jsp"/>

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <main class="quotation-content">

                <div class="quotation-card detail-card">

                    <div class="detail-header-bar">
                        <a href="${pageContext.request.contextPath}/manager-import-quotation" class="btn-back">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                        <h1>
                            DANH SÁCH BÁO GIÁ ĐÃ NHẬN CHO ĐƠN: ${importRequest.requestCode}
                        </h1>
                    </div>

                    <c:if test="${not empty sessionScope.successMessage}">
                        <div class="alert-banner success">
                            <i class="fa-solid fa-circle-check"></i>
                            ${sessionScope.successMessage}
                        </div>
                        <c:remove var="successMessage" scope="session"/>
                    </c:if>

                    <c:if test="${not empty sessionScope.errorMessage}">
                        <div class="alert-banner error">
                            <i class="fa-solid fa-circle-exclamation"></i>
                            ${sessionScope.errorMessage}
                        </div>
                        <c:remove var="errorMessage" scope="session"/>
                    </c:if>

                    <div class="table-section detail-table-section">
                        <table>
                            <thead>
                                <tr>
                                    <th>Mã Báo Giá</th>
                                    <th>Nhà cung cấp</th>
                                    <th>Tổng tiền</th>
                                    <th>Trạng thái dòng</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty quotationList}">
                                        <c:forEach items="${quotationList}" var="q">
                                            <tr>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty q.quotationCode}">
                                                            <span class="quote-code">${q.quotationCode}</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-muted">${q.rfqCode}</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>${q.supplierName}</td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty q.totalAmount}">
                                                            <fmt:formatNumber value="${q.totalAmount}" groupingUsed="true" maxFractionDigits="0"/> đ
                                                        </c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <span class="row-status ${q.rowStatusClass}">
                                                        ${q.rowStatusLabel}
                                                    </span>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="4">Chưa có yêu cầu báo giá nào cho đơn này.</td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <div class="detail-actions">
                        <c:choose>
                            <c:when test="${hasPO}">
                                <div class="btn-compare-disabled">
                                    <i class="fa-solid fa-lock"></i>
                                    ĐÃ ĐẶT ĐỦ HÀNG CHO ĐƠN NÀY — KHÔNG THỂ SO SÁNH THÊM
                                </div>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/manager-import-quotation-compare?id=${requestId}"
                                   class="btn-compare">
                                    <i class="fa-solid fa-chart-simple"></i>
                                    SO SÁNH CHI TIẾT TỪNG VẬT LIỆU
                                    <small>(Tự động đưa tất cả các bên vào ma trận)</small>
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>

                </div>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp"/>

    </body>
</html>

