<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%
    User currentUser = (User) session.getAttribute("currentUser");
%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>CMMS - Chi tiết tồn kho</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-inventory-detail.css">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="main-content">

                <div class="page-header">
                    <div>
                        <h1>Chi tiết tồn kho</h1>
                        <div class="breadcrumb-text">
                            Trang chủ <i class="fa-solid fa-chevron-right"></i>
                            Tồn kho <i class="fa-solid fa-chevron-right"></i>
                            <span>${inventory.materialCode}</span>
                        </div>
                    </div>

                    <a href="${pageContext.request.contextPath}/manager-inventory" class="btn-back">
                        <i class="fa-solid fa-arrow-left"></i>
                        Quay lại
                    </a>
                </div>

                <div class="summary-grid">

                    <div class="summary-card">
                        <p>Số lượng tồn</p>
                        <h3>
                            <fmt:formatNumber value="${inventory.quantity}" pattern="#,##0.##" />
                            <span>${inventory.unit}</span>
                        </h3>
                    </div>

                    <div class="summary-card">
                        <p>Tồn tối thiểu</p>
                        <h3>
                            <fmt:formatNumber value="${inventory.minStock}" pattern="#,##0.##" />
                            <span>${inventory.unit}</span>
                        </h3>
                    </div>

                    <div class="summary-card">
                        <p>Giá vốn trung bình</p>
                        <h3>
                            <fmt:formatNumber value="${inventory.averageCostPrice}" pattern="#,##0" />
                            <span>VNĐ</span>
                        </h3>
                    </div>

                    <div class="summary-card">
                        <p>Giá trị tồn kho</p>
                        <h3>
                            <fmt:formatNumber value="${inventory.inventoryValue}" pattern="#,##0" />
                            <span>VNĐ</span>
                        </h3>
                    </div>

                </div>

                <section class="detail-card">
                    <div class="card-title">
                        <h2>Thông tin vật liệu</h2>
                    </div>

                    <div class="info-grid">
                        <div class="info-item">
                            <label>Mã vật liệu</label>
                            <p>${inventory.materialCode}</p>
                        </div>

                        <div class="info-item">
                            <label>Tên vật liệu</label>
                            <p>${inventory.materialName}</p>
                        </div>

                        <div class="info-item">
                            <label>Danh mục</label>
                            <p>${inventory.categoryName}</p>
                        </div>

                        <div class="info-item">
                            <label>Đơn vị tính</label>
                            <p>${inventory.unit}</p>
                        </div>

                        <div class="info-item">
                            <label>Trạng thái tồn kho</label>
                            <p>
                                <span class="badge-status ${inventory.stockStatus}">
                                    ${inventory.stockStatus}
                                </span>
                            </p>
                        </div>

                        <div class="info-item">
                            <label>Trạng thái sử dụng</label>
                            <p>
                                <span class="badge-active ${inventory.status}">
                                    ${inventory.status}
                                </span>
                            </p>
                        </div>
                    </div>
                </section>

                <section class="detail-card">
                    <div class="card-title">
                        <h2>Lịch sử nhập vật liệu</h2>
                    </div>

                    <div class="table-responsive">
                        <table class="history-table">
                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>Mã phiếu nhập</th>
                                    <th>Nhà cung cấp</th>
                                    <th>Ngày nhập</th>
                                    <th>Số lượng</th>
                                    <th>Đơn giá</th>
                                    <th>Thành tiền</th>
                                    <th>Người nhập</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:choose>
                                    <c:when test="${empty importReceiptHistories}">
                                        <tr>
                                            <td colspan="8" class="empty-row">
                                                Chưa có lịch sử nhập kho cho vật liệu này.
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>
                                        <c:forEach var="h" items="${importReceiptHistories}" varStatus="loop">
                                            <tr>
                                                <td>${loop.index + 1}</td>
                                                <td class="code-cell">${h.receiptCode}</td>
                                                <td>${h.supplierName}</td>
                                                <td>
                                                    <fmt:formatDate value="${h.receiptDate}" pattern="dd/MM/yyyy HH:mm" />
                                                </td>
                                                <td>
                                                    <fmt:formatNumber value="${h.quantity}" pattern="#,##0.##" />
                                                    ${inventory.unit}
                                                </td>
                                                <td>
                                                    <fmt:formatNumber value="${h.unitPrice}" pattern="#,##0" />
                                                </td>
                                                <td>
                                                    <fmt:formatNumber value="${h.totalAmount}" pattern="#,##0" />
                                                </td>
                                                <td>${h.createdByName}</td>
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