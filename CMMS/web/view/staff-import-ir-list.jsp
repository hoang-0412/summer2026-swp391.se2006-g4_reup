<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="model.User" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <!DOCTYPE html>
                    <html lang="vi">

                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>CMMS - Danh Sách Yêu Cầu Nhập Kho</title>
                        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
                            rel="stylesheet">
                        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css"
                            rel="stylesheet">
                        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
                    </head>

                    <body>
                        <jsp:include page="/components/header.jsp" />
                        <div class="dashboard-wrapper">
                            <div class="sidebar-wrapper">
                                <jsp:include page="/components/dashboard-sidebar.jsp" />
                            </div>
                            <main class="content">
                                <div class="import-header-row mb-3">
                                    <h1 class="page-main-title">Yêu Cầu Nhập Vật Tư</h1>
                                    <div class="breadcrumbs-text">Yêu cầu nhập kho</div>
                                </div>
                                <div class="card import-card shadow-sm">
                                    <div
                                        class="card-header bg-white d-flex justify-content-between align-items-center flex-wrap gap-3 py-3">
                                        <div class="d-flex align-items-center flex-wrap gap-3">
                                            <div class="filter-group d-flex align-items-center gap-2">
                                                <label class="form-label mb-0 text-muted">Trạng thái:</label>
                                                <select id="statusFilter" class="form-select form-select-sm"
                                                    onchange="filterAndSort(this.value, null)">
                                                    <option value="All" ${status=='All' ? 'selected' : '' }>Tất cả
                                                    </option>
                                                    <option value="Pending" ${status=='Pending' ? 'selected' : '' }>Chờ
                                                        duyệt</option>
                                                    <option value="Approved" ${status=='Approved' ? 'selected' : '' }>Đã
                                                        duyệt</option>
                                                    <option value="Rejected" ${status=='Rejected' ? 'selected' : '' }>Từ
                                                        chối</option>
                                                </select>
                                            </div>
                                            <div class="sort-group d-flex align-items-center gap-2">
                                                <label class="form-label mb-0 text-muted">Sắp xếp:</label>
                                                <select id="dateSort" class="form-select form-select-sm"
                                                    onchange="filterAndSort(null, this.value)">
                                                    <option value="newest" ${sort=='newest' ? 'selected' : '' }>Mới nhất
                                                    </option>
                                                    <option value="oldest" ${sort=='oldest' ? 'selected' : '' }>Cũ nhất
                                                    </option>
                                                </select>
                                            </div>
                                        </div>
                                        <a href="staff-import-create-ir" class="btn btn-sm btn-cmms-primary">
                                            <i class="fa-solid fa-plus me-1"></i> Tạo Yêu Cầu Mới
                                        </a>
                                    </div>
                                    <div class="card-body p-0">
                                        <table class="table table-hover table-custom align-middle text-center mb-0"
                                            id="importTable">
                                            <thead class="bg-cmms-header">
                                                <tr>
                                                    <th>STT</th>
                                                    <th>Mã Yêu Cầu</th>
                                                    <th>Ngày Dự Kiến</th>
                                                    <th>Ngày Hoàn Thành</th>
                                                    <th>Ngày Tạo Phiếu</th>
                                                    <th>Lý Do</th>
                                                    <th>Trạng Thái</th>
                                                </tr>
                                            </thead>
                                            <tbody id="tableBody">
                                                <c:forEach var="req" items="${listRequests}" varStatus="loopStatus">
                                                    <tr class="request-row" data-status="${req.status}">
                                                        <td class="stt-cell">${(currentPage - 1) * pageSize +
                                                            loopStatus.count}</td>
                                                        <td><a
                                                                href="${pageContext.request.contextPath}/staff-import?action=detail&id=${req.id}">${req.requestCode}</a>
                                                        </td>
                                                        <td><i class="fa-regular fa-calendar-days text-muted me-1"></i>
                                                            <fmt:formatDate value="${req.expectedDate}"
                                                                pattern="dd/MM/yyyy" />
                                                        </td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when
                                                                    test="${req.status == 'Approved' && not empty req.updatedAt}">
                                                                    <fmt:formatDate value="${req.updatedAt}"
                                                                        pattern="dd/MM/yyyy HH:mm" />
                                                                </c:when>
                                                                <c:otherwise><span class="text-muted">--/--/----</span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                        <td><i class="fa-regular fa-clock text-muted me-1"></i>
                                                            <fmt:formatDate value="${req.createdAt}"
                                                                pattern="dd/MM/yyyy HH:mm" />
                                                        </td>
                                                        <td class="td-truncate" title="${req.reason}">${req.reason}</td>
                                                        <td>
                                                            <span
                                                                class="status-badge status-${req.status.toLowerCase()}">
                                                                ${req.status == 'Approved' ? 'Đã duyệt' : (req.status ==
                                                                'Pending' ? 'Chờ duyệt' : 'Từ chối')}
                                                            </span>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                                <c:if test="${empty listRequests}">
                                                    <tr id="noDataRow">
                                                        <td colspan="7" class="p-4 text-muted">Không có yêu cầu phù hợp.
                                                        </td>
                                                    </tr>
                                                </c:if>
                                            </tbody>
                                        </table>
                                    </div>
                                    <div
                                        class="card-footer bg-white d-flex justify-content-center align-items-center flex-wrap gap-2 py-3">
                                        <nav aria-label="Page navigation">
                                            <ul class="pagination pagination-sm mb-0">
                                                <!-- Nút trang trước -->
                                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                                    <a class="page-link"
                                                        href="staff-import?action=list&page=${currentPage - 1}&status=${status}&sort=${sort}">
                                                        <i class="fa-solid fa-angle-left"></i>
                                                    </a>
                                                </li>

                                                <!-- Các trang -->
                                                <c:forEach var="i" begin="1" end="${totalPages}">
                                                    <li class="page-item ${currentPage == i ? 'active' : ''}">
                                                        <a class="page-link"
                                                            href="staff-import?action=list&page=${i}&status=${status}&sort=${sort}">
                                                            ${i}
                                                        </a>
                                                    </li>
                                                </c:forEach>

                                                <!-- Nút trang sau -->
                                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                                    <a class="page-link"
                                                        href="staff-import?action=list&page=${currentPage + 1}&status=${status}&sort=${sort}">
                                                        <i class="fa-solid fa-angle-right"></i>
                                                    </a>
                                                </li>
                                            </ul>
                                        </nav>
                                    </div>
                                </div>
                            </main>
                        </div>
                        <jsp:include page="/components/footer.jsp" />
                        <script
                            src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
                        <script src="${pageContext.request.contextPath}/js/staff-import-ir-list.js"></script>
                    </body>

                    </html>