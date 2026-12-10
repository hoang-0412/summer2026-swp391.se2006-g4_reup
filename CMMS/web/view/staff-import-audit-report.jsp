<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Báo Cáo Kiểm Kê</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-import-audit-report.css">
    </head>
    <body data-audit-base-url="${pageContext.request.contextPath}/staff-import-audit-report">
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>
            <main class="audit-content">

                <header class="audit-header">
                    <div class="title-section">
                        <h1>Báo Cáo Kiểm Kê</h1>
                        <p>Kiểm tra hàng nhập kho theo đơn mua hàng trước khi xác nhận.</p>
                    </div>
                </header>

                <div class="report-tab-bar">
                    <a href="${pageContext.request.contextPath}/staff-import-audit-report?tab=pending"
                       class="report-tab ${reportTab == 'pending' ? 'active' : ''}">
                        <i class="fa-solid fa-clock"></i>
                        Chưa báo cáo
                    </a>
                    <a href="${pageContext.request.contextPath}/staff-import-audit-report?tab=reported"
                       class="report-tab ${reportTab == 'reported' ? 'active' : ''}">
                        <i class="fa-solid fa-circle-check"></i>
                        Đã báo cáo
                    </a>
                </div>

                <section class="table-card">
                    <div class="table-card-head">
                        <h2>
                            <i class="fa-solid fa-clipboard-check"></i>
                            Danh sách phiếu nhập kho
                        </h2>
                        <span class="audit-count">${totalRecord} bản ghi</span>
                    </div>

                    <div class="table-responsive">
                        <table class="audit-table">
                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>Mã phiếu</th>
                                    <th>Mã PO</th>
                                    <th>Nhà cung cấp</th>
                                    <th>Ngày nhận</th>
                                    <th>Số mặt hàng</th>
                                    <th>Trạng thái</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:if test="${empty auditList}">
                                    <tr>
                                        <td colspan="8" class="empty-row">
                                            <i class="fa-solid fa-box-open"></i>
                                            <c:choose>
                                                <c:when test="${reportTab == 'reported'}">
                                                    Chưa có báo cáo nào được hoàn thành.
                                                </c:when>
                                                <c:otherwise>
                                                    Không có phiếu nhập kho cần báo cáo.
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:if>

                                <c:forEach items="${auditList}" var="audit" varStatus="loop">
                                    <tr>
                                        <td>${(currentPage - 1) * pageSize + loop.index + 1}</td>
                                        <td>IR-${audit.receipt_id}</td>
                                        <td>PO-${audit.po_id}</td>
                                        <td>${audit.supplier_name}</td>
                                        <td>
                                            <fmt:formatDate value="${audit.receipt_date}" pattern="dd/MM/yyyy"/>
                                        </td>
                                        <td>${audit.totalItems}</td>
                                        <td>
                                            <span class="status-badge status-${audit.status}">
                                                ${audit.statusLabel}
                                            </span>
                                        </td>
                                        <td>
                                            <a class="btn-view"
                                               href="${pageContext.request.contextPath}/staff-import-audit-detail?id=${audit.receipt_id}">
                                                <i class="fa-solid fa-eye"></i>
                                                Xem chi tiết
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <div class="po-pagination-row p-3 border-top d-flex justify-content-between align-items-center">
                        <div class="d-flex align-items-center gap-3">
                            <nav class="po-pagination d-flex gap-2">
                                <c:choose>
                                    <c:when test="${currentPage > 1}">
                                        <a href="?tab=${reportTab}&page=${currentPage - 1}" class="po-page-btn" title="Trang trước">
                                            <i class="fa-solid fa-chevron-left"></i>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="po-page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                                    </c:otherwise>
                                </c:choose>

                                <select id="pageSelect" class="po-page-select" onchange="location.href='?tab=${reportTab}&page='+this.value">
                                    <c:forEach begin="1" end="${totalPage > 0 ? totalPage : 1}" var="p">
                                        <option value="${p}" ${p == currentPage ? 'selected' : ''}>
                                            Trang ${p}
                                        </option>
                                    </c:forEach>
                                </select>

                                <c:choose>
                                    <c:when test="${currentPage < totalPage}">
                                        <a href="?tab=${reportTab}&page=${currentPage + 1}" class="po-page-btn" title="Trang sau">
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
                </section>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/staff-import-audit-report.js"></script>
    </body>
</html>
