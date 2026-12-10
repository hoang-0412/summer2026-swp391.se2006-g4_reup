<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Danh sách kiểm tra đóng gói - CMMS</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-packing-checklist.css">
    </head>
    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="content">
                <!-- Toast alert message -->
                <c:if test="${not empty sessionScope.toastMessage}">
                    <div class="alert alert-${sessionScope.toastType == 'success' ? 'success' : 'info'} alert-dismissible fade show toast-msg" role="alert">
                        <i class="fa-solid ${sessionScope.toastType == 'success' ? 'fa-circle-check' : 'fa-circle-info'} me-2"></i>
                        ${sessionScope.toastMessage}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                    <% session.removeAttribute("toastMessage"); %>
                    <% session.removeAttribute("toastType"); %>
                </c:if>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-triangle-exclamation me-2"></i>
                        ${errorMessage}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <div class="packing-card">
                    <h2 class="packing-title">
                        <i class="fa-solid fa-boxes-packing text-primary"></i>
                        Quản lý kiểm tra đóng gói hàng xuất
                    </h2>

                    <!-- Status Filter Tabs -->
                    <div class="report-tab-bar">
                        <a href="${pageContext.request.contextPath}/staff-export-packing-checklist?status=NOT_STARTED"
                           class="report-tab ${status == 'NOT_STARTED' ? 'active' : ''}">
                            <i class="fa-solid fa-clock"></i>
                            Chờ đóng gói
                        </a>
                        <a href="${pageContext.request.contextPath}/staff-export-packing-checklist?status=IN_PROGRESS"
                           class="report-tab ${status == 'IN_PROGRESS' ? 'active' : ''}">
                            <i class="fa-solid fa-boxes-packing"></i>
                            Đang đóng gói
                        </a>
                        <a href="${pageContext.request.contextPath}/staff-export-packing-checklist?status=COMPLETED"
                           class="report-tab ${status == 'COMPLETED' ? 'active' : ''}">
                            <i class="fa-solid fa-circle-check"></i>
                            Đã hoàn thành
                        </a>
                    </div>

                    <!-- Table Data -->
                    <div class="table-responsive">
                        <table class="table table-custom">
                            <thead>
                                <tr>
                                    <th>Mã yêu cầu xuất</th>
                                    <th>Ngày xuất dự kiến</th>
                                    <th>Điểm đến</th>
                                    <th class="text-center">Số mặt hàng</th>
                                    <th>Trạng thái kiểm tra</th>
                                    <th>Người thực hiện</th>
                                    <th>Cập nhật cuối</th>
                                    <th class="text-center">Hành động</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty checklists}">
                                        <c:forEach items="${checklists}" var="c">
                                            <tr>
                                                <td><strong>${c.requestCode}</strong></td>
                                                <td><fmt:formatDate value="${c.expectedExportDate}" pattern="dd/MM/yyyy" /></td>
                                                <td>${c.destination}</td>
                                                <td class="text-center">${c.itemCount}</td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${c.status == 'NOT_STARTED'}">
                                                            <span class="badge-not-started">Chờ đóng gói</span>
                                                        </c:when>
                                                        <c:when test="${c.status == 'IN_PROGRESS'}">
                                                            <span class="badge-in-progress">Đang đóng gói</span>
                                                        </c:when>
                                                        <c:when test="${c.status == 'COMPLETED'}">
                                                            <span class="badge-completed">Đã hoàn thành</span>
                                                        </c:when>
                                                    </c:choose>
                                                </td>
                                                <td>${empty c.checkedByName ? '--' : c.checkedByName}</td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty c.checkedAt}">
                                                            <fmt:formatDate value="${c.checkedAt}" pattern="dd/MM/yyyy HH:mm" />
                                                        </c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="text-center">
                                                    <c:choose>
                                                        <c:when test="${c.status == 'NOT_STARTED'}">
                                                            <a href="staff-export-packing-checklist-detail?exportId=${c.exportId}" class="btn btn-sm btn-primary-custom">
                                                                <i class="fa-solid fa-play me-1"></i> Bắt đầu
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${c.status == 'IN_PROGRESS'}">
                                                            <a href="staff-export-packing-checklist-detail?exportId=${c.exportId}" class="btn btn-sm btn-warning text-white btn-checklist-action">
                                                                <i class="fa-solid fa-pen me-1"></i> Tiếp tục
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${c.status == 'COMPLETED'}">
                                                            <a href="staff-export-packing-checklist-detail?exportId=${c.exportId}" class="btn btn-sm btn-secondary-custom">
                                                                <i class="fa-solid fa-eye me-1"></i> Xem chi tiết
                                                            </a>
                                                        </c:when>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="8" class="text-center py-4 text-muted">
                                                <i class="fa-solid fa-inbox fa-2x mb-2 d-block"></i>
                                                Không tìm thấy dữ liệu kiểm tra đóng gói hàng nào.
                                            </td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <!-- Pagination -->
                    <div class="po-pagination-row p-3 border-top d-flex justify-content-between align-items-center">
                        <div class="d-flex align-items-center gap-3">
                            <nav class="po-pagination d-flex gap-2">
                                <c:choose>
                                    <c:when test="${currentPage > 1}">
                                        <a href="staff-export-packing-checklist?status=${status}&page=${currentPage - 1}" class="po-page-btn" title="Trang trước">
                                            <i class="fa-solid fa-chevron-left"></i>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                                    </c:otherwise>
                                </c:choose>

                                <select id="pageSelect" class="po-page-select" onchange="location.href='staff-export-packing-checklist?status=${status}&page='+this.value">
                                    <c:forEach begin="1" end="${totalPages > 0 ? totalPages : 1}" var="p">
                                        <option value="${p}" ${p == currentPage ? 'selected' : ''}>
                                            Trang ${p}
                                        </option>
                                    </c:forEach>
                                </select>

                                <c:choose>
                                    <c:when test="${currentPage < totalPages}">
                                        <a href="staff-export-packing-checklist?status=${status}&page=${currentPage + 1}" class="po-page-btn" title="Trang sau">
                                            <i class="fa-solid fa-chevron-right"></i>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                                    </c:otherwise>
                                </c:choose>
                            </nav>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
