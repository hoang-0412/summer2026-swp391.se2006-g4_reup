<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>CMMS - Chi tiết tồn kho</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-inventory-detail.css">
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
                <h1>Chi tiết tồn kho</h1>
            </div>
            <a href="${pageContext.request.contextPath}/staff-inventory" class="btn-back">
                <i class="fa-solid fa-arrow-left"></i> Quay lại
            </a>
        </div>

        <div class="summary-grid">
            <div class="summary-card">
                <p>Số lượng tồn</p>
                <h3><fmt:formatNumber value="${inventory.quantity}" pattern="#,##0.##"/> <span>${inventory.unit}</span></h3>
            </div>
            <div class="summary-card">
                <p>Tồn tối thiểu</p>
                <h3><fmt:formatNumber value="${inventory.minStock}" pattern="#,##0.##"/> <span>${inventory.unit}</span></h3>
            </div>
        </div>

        <section class="detail-card">
            <div class="card-title"><h2>Thông tin vật liệu</h2></div>
            <div class="info-grid">
                <div class="info-item"><label>Mã vật liệu</label>    <p>${inventory.materialCode}</p></div>
                <div class="info-item"><label>Tên vật liệu</label>   <p>${inventory.materialName}</p></div>
                <div class="info-item"><label>Danh mục</label>       <p>${inventory.categoryName}</p></div>
                <div class="info-item"><label>Đơn vị tính</label>    <p>${inventory.unit}</p></div>
                <div class="info-item">
                    <label>Trạng thái tồn kho</label>
                    <p>
                        <c:choose>
                            <c:when test="${inventory.stockStatus == 'NORMAL'}">
                                <span class="badge-status NORMAL">Bình thường</span>
                            </c:when>
                            <c:when test="${inventory.stockStatus == 'LOW_STOCK'}">
                                <span class="badge-status LOW_STOCK">Sắp hết</span>
                            </c:when>
                            <c:when test="${inventory.stockStatus == 'OUT_OF_STOCK'}">
                                <span class="badge-status OUT_OF_STOCK">Hết hàng</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge-status NORMAL">${inventory.stockStatus}</span>
                            </c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <div class="info-item">
                    <label>Trạng thái sử dụng</label>
                    <p><span class="badge-active ${inventory.status}">${inventory.status == 'ACTIVE' ? 'Đang sử dụng' : 'Ngừng sử dụng'}</span></p>
                </div>
            </div>
        </section>

        <%-- Lịch sử nhập kho --%>
        <section class="detail-card">
            <div class="card-title"><h2>Lịch sử nhập kho</h2></div>
            <div class="table-responsive">
                <table class="history-table">
                    <thead>
                        <tr>
                            <th>STT</th>
                            <th>Mã phiếu nhập</th>
                            <th>Nhà cung cấp</th>
                            <th>Ngày nhập</th>
                            <th>Số lượng</th>
                            <th>Người nhập</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty importReceiptHistories}">
                                <tr><td colspan="6" class="empty-row">Chưa có lịch sử nhập kho cho vật liệu này.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="h" items="${importReceiptHistories}" varStatus="loop">
                                    <tr>
                                        <td>${loop.index + 1}</td>
                                        <td class="code-cell">${h.receiptCode}</td>
                                        <td>${h.supplierName}</td>
                                        <td><fmt:formatDate value="${h.receiptDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td><fmt:formatNumber value="${h.quantity}" pattern="#,##0.##"/> ${inventory.unit}</td>
                                        <td>${h.createdByName}</td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </section>

        <%-- Lịch sử xuất kho --%>
        <section class="detail-card">
            <div class="card-title"><h2>Lịch sử xuất kho</h2></div>
            <div class="table-responsive">
                <table class="history-table">
                    <thead>
                        <tr>
                            <th>STT</th>
                            <th>Mã phiếu xuất</th>
                            <th>Khách hàng</th>
                            <th>Ngày yêu cầu</th>
                            <th>Số lượng</th>
                            <th>Người tạo</th>
                            <th>Trạng thái</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty exportHistories}">
                                <tr><td colspan="7" class="empty-row">Chưa có lịch sử xuất kho cho vật liệu này.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="e" items="${exportHistories}" varStatus="loop">
                                    <tr>
                                        <td>${loop.index + 1}</td>
                                        <td class="code-cell">${e.exportCode}</td>
                                        <td>${e.customerName}</td>
                                        <td><fmt:formatDate value="${e.requestDate}" pattern="dd/MM/yyyy"/></td>
                                        <td><strong>${e.quantity}</strong> ${inventory.unit}</td>
                                        <td>${e.requestedByName}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${e.status == 'PENDING'}">
                                                    <span class="badge bg-warning text-dark badge-sm">Chờ duyệt</span>
                                                </c:when>
                                                <c:when test="${e.status == 'APPROVED'}">
                                                    <span class="badge bg-success badge-sm">Đã duyệt</span>
                                                </c:when>
                                                <c:when test="${e.status == 'REJECTED'}">
                                                    <span class="badge bg-danger badge-sm">Từ chối</span>
                                                </c:when>
                                                <c:when test="${e.status == 'CANCELLED'}">
                                                    <span class="badge bg-secondary badge-sm">Đã hủy</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary badge-sm">${e.status}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </section>

    </main>
</div>
<jsp:include page="/components/footer.jsp"/>
</body>
</html>

