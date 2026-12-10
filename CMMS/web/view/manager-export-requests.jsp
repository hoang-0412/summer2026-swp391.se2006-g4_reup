<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Quản Lý Xuất Vật Tư</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-export-requests.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>

        <!-- Header -->
        <jsp:include page="/components/header.jsp"/>

        <div class="dashboard-wrapper">

            <!-- Sidebar -->
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <!-- Main content -->
            <main class="content">

                <!-- Header Row -->
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h1 class="page-main-title m-0" style="font-size: 1.75rem; font-weight: 700; color: #0f172a;">Yêu Cầu Xuất Kho</h1>
                    <div class="breadcrumbs-text text-muted" style="font-size: 0.9rem;">Yêu cầu xuất kho</div>
                </div>

                <!-- Alert Messages -->
                <c:if test="${param.message == 'approved'}">
                    <div class="alert alert-success alert-dismissible fade show mb-3" role="alert">
                        <i class="fa-solid fa-circle-check me-2"></i>Phê duyệt yêu cầu xuất kho thành công!
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>
                <c:if test="${param.message == 'rejected'}">
                    <div class="alert alert-warning alert-dismissible fade show mb-3" role="alert">
                        <i class="fa-solid fa-circle-exclamation me-2"></i>Đã từ chối yêu cầu xuất kho!
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>
                <c:if test="${not empty param.error}">
                    <div class="alert alert-danger alert-dismissible fade show mb-3" role="alert">
                        <i class="fa-solid fa-circle-xmark me-2"></i>Thao tác thất bại. Vui lòng thử lại!
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <!-- KPI Grid Cards -->
                <div class="kpi-grid mb-4" style="display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px;">
                    <div class="card shadow-sm border-0 bg-white">
                        <h3 class="d-flex align-items-center gap-2 mb-2 text-muted" style="font-size:0.9rem;">
                            <i class="fa-solid fa-list-check text-primary"></i>
                            <span>TỔNG YÊU CẦU</span>
                        </h3>
                        <p class="fs-3 fw-bold text-dark m-0">${totalRequests}</p>
                    </div>
                    <div class="card shadow-sm border-0 bg-white">
                        <h3 class="d-flex align-items-center gap-2 mb-2 text-muted" style="font-size:0.9rem;">
                            <i class="fa-solid fa-hourglass-half text-warning"></i>
                            <span>CHỜ PHÊ DUYỆT</span>
                        </h3>
                        <p class="fs-3 fw-bold text-warning m-0">${pendingRequests}</p>
                    </div>
                    <div class="card shadow-sm border-0 bg-white">
                        <h3 class="d-flex align-items-center gap-2 mb-2 text-muted" style="font-size:0.9rem;">
                            <i class="fa-solid fa-circle-check text-success"></i>
                            <span>ĐÃ PHÊ DUYỆT</span>
                        </h3>
                        <p class="fs-3 fw-bold text-success m-0">${approvedRequests}</p>
                    </div>
                </div>

                <!-- Export Request Main Card -->
                <div class="card import-card shadow-sm border-0">

                    <!-- Filter Bar -->
                    <div class="card-header bg-white py-3">
                        <form class="d-flex align-items-center flex-wrap gap-3 w-100" method="get" action="${pageContext.request.contextPath}/manager-export">
                            <input type="hidden" name="action" value="list"/>

                            <div class="search-box me-2" style="min-width: 280px; flex: 1;">
                                <div class="input-group input-group-sm">
                                    <span class="input-group-text bg-light border-end-0"><i class="fa-solid fa-magnifying-glass text-muted"></i></span>
                                    <input type="text" name="keyword" class="form-control border-start-0" value="<c:out value='${keyword}'/>" placeholder="Tìm theo mã yêu cầu, khách hàng hoặc người tạo...">
                                </div>
                            </div>

                            <div class="filter-group d-flex align-items-center gap-2">
                                <label class="form-label mb-0 text-muted small fw-semibold">Trạng thái:</label>
                                <select name="status" class="form-select form-select-sm" onchange="this.form.submit()">
                                    <option value="ALL" ${status == 'ALL' || status == 'All' ? 'selected' : ''}>Tất cả</option>
                                    <option value="PENDING" ${status == 'PENDING' || status == 'Pending' ? 'selected' : ''}>Chờ duyệt</option>
                                    <option value="APPROVED" ${status == 'APPROVED' || status == 'Approved' ? 'selected' : ''}>Đã duyệt</option>
                                    <option value="REJECTED" ${status == 'REJECTED' || status == 'Rejected' ? 'selected' : ''}>Từ chối</option>
                                </select>
                            </div>

                            <button type="submit" class="btn btn-sm btn-cmms-primary px-3">
                                <i class="fa-solid fa-magnifying-glass me-1"></i> Tìm kiếm
                            </button>

                            <a href="${pageContext.request.contextPath}/manager-export" class="btn btn-sm btn-outline-secondary px-3">
                                <i class="fa-solid fa-rotate-right me-1"></i> Làm mới
                            </a>
                        </form>
                    </div>

                    <!-- Table -->
                    <div class="card-body p-0 table-responsive">
                        <table class="table table-hover table-custom align-middle text-center mb-0" id="exportTable">
                            <thead class="bg-cmms-header">
                                <tr>
                                    <th>STT</th>
                                    <th>MÃ YÊU CẦU</th>
                                    <th>KHÁCH HÀNG</th>
                                    <th>NGƯỜI TẠO</th>
                                    <th>SỐ VẬT TƯ</th>
                                    <th>NGÀY YÊU CẦU</th>
                                    <th>TRẠNG THÁI</th>
                                    <th>THAO TÁC</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty exportRequests}">
                                        <tr>
                                            <td colspan="8" class="p-4 text-muted">
                                                <i class="fa-regular fa-folder-open me-2 fs-4"></i>Không tìm thấy yêu cầu xuất kho phù hợp.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="req" items="${exportRequests}" varStatus="loop">
                                            <tr>
                                                <td class="stt-cell">${(currentPage - 1) * pageSize + loop.index + 1}</td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/manager-export?action=detail&id=${req.exportId}" class="fw-bold text-primary text-decoration-none">${req.requestCode}</a>
                                                </td>
                                                <td class="text-start ps-3"><c:out value="${req.customerName}"/></td>
                                                <td><c:out value="${req.requestedByName}"/></td>
                                                <td>
                                                    <span class="badge bg-primary-subtle text-primary rounded-pill px-2.5 py-1 fw-bold">${req.itemCount}</span>
                                                </td>
                                                <td>
                                                    <i class="fa-regular fa-calendar-days text-muted me-1"></i>
                                                    <fmt:formatDate value="${req.requestDate}" pattern="dd/MM/yyyy" />
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${req.status == 'PENDING' || req.status == 'Pending'}">
                                                            <span class="status-badge status-pending">Chờ duyệt</span>
                                                        </c:when>
                                                        <c:when test="${req.status == 'APPROVED' || req.status == 'Approved'}">
                                                            <span class="status-badge status-approved">Đã duyệt</span>
                                                        </c:when>
                                                        <c:when test="${req.status == 'REJECTED' || req.status == 'Rejected'}">
                                                            <span class="status-badge status-rejected">Từ chối</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="status-badge status-default">${req.status}</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/manager-export?action=detail&id=${req.exportId}" class="btn btn-sm btn-outline-primary px-3 py-1 fw-medium">
                                                        <i class="fa-solid fa-eye me-1"></i> Chi tiết
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <!-- Pagination Footer -->
                    <div class="card-footer bg-white d-flex justify-content-center align-items-center flex-wrap gap-2 py-3">
                        <c:if test="${totalPages > 0}">
                            <nav aria-label="Page navigation">
                                <ul class="pagination pagination-sm mb-0">
                                    <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/manager-export?action=list&page=${currentPage - 1}&keyword=${keyword}&status=${status}">
                                            <i class="fa-solid fa-angle-left"></i>
                                        </a>
                                    </li>
                                    <c:forEach var="i" begin="1" end="${totalPages}">
                                        <li class="page-item ${currentPage == i ? 'active' : ''}">
                                            <a class="page-link" href="${pageContext.request.contextPath}/manager-export?action=list&page=${i}&keyword=${keyword}&status=${status}">
                                                ${i}
                                            </a>
                                        </li>
                                    </c:forEach>
                                    <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/manager-export?action=list&page=${currentPage + 1}&keyword=${keyword}&status=${status}">
                                            <i class="fa-solid fa-angle-right"></i>
                                        </a>
                                    </li>
                                </ul>
                            </nav>
                        </c:if>
                    </div>

                </div>

            </main>

        </div>

        <!-- Footer -->
        <jsp:include page="/components/footer.jsp"/>

    </body>

</html>