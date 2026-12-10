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
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Danh sách yêu cầu nhập</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-import-request-list.css">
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
                        <h2>Danh sách yêu cầu nhập vật liệu</h2>
                        <p>Quản lý các yêu cầu nhập vật liệu do nhân viên gửi lên</p>
                    </div>
                </div>

                <div class="filter-card">
                    <form method="get"
                          action="${pageContext.request.contextPath}/manager-import/irs"
                          class="row g-3 align-items-end">

                        <div class="col-md-5">
                            <label class="form-label">Mã yêu cầu nhập</label>
                            <input type="text"
                                   name="keyword"
                                   class="form-control"
                                   placeholder="Nhập mã yêu cầu nhập..."
                                   value="${keyword}">
                        </div>

                        <div class="col-md-4">
                            <label class="form-label">Trạng thái</label>
                            <select name="status" class="form-select">
                                <option value="">Tất cả trạng thái</option>
                                <option value="Pending" ${status == 'Pending' ? 'selected' : ''}>Chờ duyệt</option>
                                <option value="Approved" ${status == 'Approved' ? 'selected' : ''}>Đã duyệt</option>
                                <option value="Rejected" ${status == 'Rejected' ? 'selected' : ''}>Đã từ chối</option>
                            </select>
                        </div>

                        <div class="col-md-3 d-flex gap-2">
                            <button type="submit" class="btn btn-primary flex-fill">
                                <i class="fa-solid fa-magnifying-glass"></i>
                                Tìm kiếm
                            </button>

                            <a href="${pageContext.request.contextPath}/manager-import/irs"
                               class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-right"></i>
                            </a>
                        </div>

                    </form>
                </div>

                <div class="table-card">

                    <div class="table-card-header">
                        <h5>Danh sách yêu cầu nhập</h5>
                        <span>Trang ${currentPage}/${totalPages} - Tổng ${totalItems} phiếu</span>
                        <!--<span>${totalItems} phiếu</span>-->
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle">

                            <thead>
                                <tr>
                                    <th>Mã yêu cầu nhập</th>
                                    <th>Ngày tạo</th>
                                    <th>Ngày cần hàng</th>
                                    <th>Người tạo</th>
                                    <th>Lý do nhập</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:choose>

                                    <c:when test="${empty requests}">
                                        <tr>
                                            <td colspan="6" class="empty-message">
                                                <i class="fa-regular fa-folder-open"></i>
                                                <div>Không có yêu cầu nhập vật liệu nào</div>
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>
                                        <c:forEach var="r" items="${requests}">
                                            <tr>
                                                <td>
                                                    <a class="request-link"
                                                       href="${pageContext.request.contextPath}/manager-import/irs?action=detail&id=${r.id}">
                                                        ${r.requestCode}
                                                    </a>
                                                </td>

                                                <td>
                                                    <fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                </td>

                                                <td>
                                                    <fmt:formatDate value="${r.expectedDate}" pattern="dd/MM/yyyy"/>
                                                </td>

                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty r.createdByName}">
                                                            ${r.createdByName}
                                                        </c:when>
                                                        <c:otherwise>
                                                            User #${r.createdBy}
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>

                                                <td class="reason-cell">
                                                    <c:choose>
                                                        <c:when test="${not empty r.reason}">
                                                            ${r.reason}
                                                        </c:when>
                                                        <c:otherwise>
                                                            -
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>

                                                <td>
                                                    <c:choose>
                                                        <c:when test="${r.status == 'Pending'}">
                                                            <span class="status-badge status-pending">Chờ duyệt</span>
                                                        </c:when>

                                                        <c:when test="${r.status == 'Approved'}">
                                                            <span class="status-badge status-approved">Đã duyệt</span>
                                                        </c:when>

                                                        <c:when test="${r.status == 'Rejected'}">
                                                            <span class="status-badge status-rejected">Đã từ chối</span>
                                                        </c:when>

                                                        <c:otherwise>
                                                            <span class="status-badge status-default">${r.status}</span>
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
                    <c:if test="${totalPages > 1}">
                        <nav class="mt-4">
                            <ul class="pagination justify-content-center">

                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/manager-import/irs?page=${currentPage - 1}&keyword=${keyword}&status=${status}">
                                        Trước
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${currentPage == i ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/manager-import/irs?page=${i}&keyword=${keyword}&status=${status}">
                                            ${i}
                                        </a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/manager-import/irs?page=${currentPage + 1}&keyword=${keyword}&status=${status}">
                                        Sau
                                    </a>
                                </li>

                            </ul>
                        </nav>
                    </c:if>
                </div>

            </main>

        </div>

        <jsp:include page="/components/footer.jsp" />

    </body>
</html>