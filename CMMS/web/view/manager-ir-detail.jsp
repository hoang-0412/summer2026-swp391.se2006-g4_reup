<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<%
    User currentUser = (User) session.getAttribute("currentUser");
%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>CMMS - Chi tiết yêu cầu nhập</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-import-request-detail.css">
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
                        <a href="${pageContext.request.contextPath}/manager-import/irs"
                           class="back-link">
                            <i class="fa-solid fa-arrow-left"></i>
                            Quay lại danh sách
                        </a>

                        <h2>Chi tiết yêu cầu nhập</h2>
                        <p>Mã yêu cầu nhập: <strong>${importRequest.requestCode}</strong></p>
                    </div>

                    <div>
                        <c:choose>
                            <c:when test="${importRequest.status == 'Pending'}">
                                <span class="status-badge status-pending">Chờ duyệt</span>
                            </c:when>

                            <c:when test="${importRequest.status == 'Approved'}">
                                <span class="status-badge status-approved">Đã duyệt</span>
                            </c:when>

                            <c:when test="${importRequest.status == 'Rejected'}">
                                <span class="status-badge status-rejected">Đã từ chối</span>
                            </c:when>

                            <c:otherwise>
                                <span class="status-badge status-default">${importRequest.status}</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <c:if test="${param.error == 'emptyReason'}">
                    <div class="alert alert-danger">
                        Vui lòng nhập lý do từ chối.
                    </div>
                </c:if>

                <div class="detail-card">

                    <div class="card-title">
                        <h5>Thông tin yêu cầu nhập</h5>
                    </div>

                    <div class="info-grid">

                        <div class="info-item">
                            <span>Mã yêu cầu nhập</span>
                            <strong>${importRequest.requestCode}</strong>
                        </div>

                        <div class="info-item">
                            <span>Ngày tạo</span>
                            <strong>
                                <fmt:formatDate value="${importRequest.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                            </strong>
                        </div>

                        <div class="info-item">
                            <span>Ngày cần hàng</span>
                            <strong>
                                <fmt:formatDate value="${importRequest.expectedDate}" pattern="dd/MM/yyyy"/>
                            </strong>
                        </div>

                        <div class="info-item">
                            <span>Người tạo</span>
                            <strong>User #${importRequest.createdBy}</strong>
                        </div>

                        <div class="info-item full">
                            <span>Lý do nhập</span>
                            <strong>
                                <c:choose>
                                    <c:when test="${not empty importRequest.reason}">
                                        ${importRequest.reason}
                                    </c:when>
                                    <c:otherwise>
                                        -
                                    </c:otherwise>
                                </c:choose>
                            </strong>
                        </div>

                    </div>

                </div>

                <div class="detail-card">

                    <div class="card-title">
                        <h5>Danh sách vật liệu yêu cầu</h5>
                        <span>${items.size()} vật liệu</span>
                    </div>

                    <div class="table-responsive">
                        <table class="table align-middle">
                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>Tên vật liệu</th>
                                    <th>Số lượng</th>
                                    <th>Đơn vị</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:choose>
                                    <c:when test="${empty items}">
                                        <tr>
                                            <td colspan="4" class="empty-message">
                                                Không có vật liệu nào trong yêu cầu nhập
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>
                                        <c:forEach var="item" items="${items}" varStatus="loop">
                                            <tr>
                                                <td>${loop.index + 1}</td>
                                                <td>
                                                    <strong>${item.materialName}</strong>
                                                </td>
                                                <td>${item.quantity}</td>
                                                <td>${item.unit}</td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                </div>

                <c:if test="${importRequest.status == 'Pending'}">

                    <div class="action-card">

                        <div class="reject-box">
                            <h5>Từ chối yêu cầu nhập</h5>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/manager-import/irs">

                                <input type="hidden" name="id" value="${importRequest.id}">
                                <input type="hidden" name="action" value="reject">

                                <textarea name="rejectReason"
                                          class="form-control"
                                          rows="3"
                                          placeholder="Nhập lý do từ chối..."></textarea>

                                <button type="submit"
                                        class="btn btn-danger mt-3"
                                        onclick="return confirm('Bạn chắc chắn muốn từ chối yêu cầu nhập này?')">
                                    <i class="fa-solid fa-xmark"></i>
                                    Từ chối
                                </button>

                            </form>
                        </div>

<!--                        <a href="${pageContext.request.contextPath}/manager-create-rfq?id=${importRequest.id}"
                           class="btn btn-primary">
                            <i class="fa-solid fa-file-invoice-dollar"></i>
                            Tạo RFQ
                        </a>-->

                        <div class="create-rfq-box">
                            <h5>Tạo yêu cầu báo giá</h5>
                            <p>Chuyển sang màn hình chọn nhà cung cấp và tạo RFQ cho yêu cầu nhập này.</p>

                            <a href="${pageContext.request.contextPath}/manager-import/rfqs?action=create&id=${importRequest.id}"
                               class="btn btn-primary">
                                <i class="fa-solid fa-file-invoice-dollar"></i>
                                Tạo RFQ
                            </a>
                        </div>

                    </div>

                </c:if>

            </main>

        </div>

        <jsp:include page="/components/footer.jsp" />

    </body>
</html>