<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Quản lý báo giá</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-quotation.css">
    </head>

    <body>

        <jsp:include page="/components/header.jsp"/>

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <main class="quotation-content">

                <div class="quotation-card">

                    <!-- HEADER -->

                    <div class="quotation-header">

                        <div class="page-title">

                            <i class="fa-solid fa-clipboard-list"></i>

                            <span>
                                HỆ THỐNG MUA HÀNG &gt;
                                QUẢN LÝ BÁO GIÁ THEO ĐƠN YÊU CẦU
                            </span>

                        </div>

                    </div>

                    <!-- FILTER -->

                    <form method="get"
                          action="${pageContext.request.contextPath}/manager-import-quotation"
                          class="filter-section"
                          style="justify-content: space-between; width: 100%;">

                        <div style="display: flex; gap: 16px; align-items: center;">
                            <div class="search-box">
                                <i class="fa-solid fa-magnifying-glass"></i>

                                <input type="text"
                                       name="keyword"
                                       value="${keyword}"
                                       placeholder="Tìm kiếm theo mã YCNVL...">
                            </div>

                            <input type="hidden" name="status" value="${selectedStatus}">
                            <button type="submit" class="btn-filter" style="background-color: #0f2f6f; color: white; border: none; font-weight: 500;">
                                <i class="fa-solid fa-magnifying-glass"></i> Tìm kiếm
                            </button>
                        </div>

                        <div>
                            <c:choose>
                                <c:when test="${selectedStatus eq 'APPROVED'}">
                                    <a href="${pageContext.request.contextPath}/manager-import-quotation?status=PENDING" 
                                       class="btn-filter" style="display: inline-flex; align-items: center; justify-content: center; gap: 8px; text-decoration: none; color: #333; line-height: 46px; height: 46px; box-sizing: border-box; font-weight: 500;">
                                        <i class="fa-solid fa-list-check"></i>
                                        Danh sách chờ duyệt
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/manager-import-quotation?status=APPROVED" 
                                       class="btn-filter" style="display: inline-flex; align-items: center; justify-content: center; gap: 8px; text-decoration: none; color: #333; line-height: 46px; height: 46px; box-sizing: border-box; font-weight: 500;">
                                        <i class="fa-solid fa-history"></i>
                                        Lịch sử đã duyệt
                                    </a>
                                </c:otherwise>
                            </c:choose>
                        </div>

                    </form>

                    <!-- TABLE -->

                    <div class="table-section">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Mã YCNVL
                                    </th>

                                    <th>
                                        Người yêu cầu
                                    </th>

                                    <th>
                                        Ngày cần hàng
                                    </th>

                                    <th>
                                        Số lượng báo giá
                                    </th>

                                    <th>
                                        Trạng thái
                                    </th>

                                    <th>
                                        Hành động
                                    </th>

                                </tr>

                            </thead>

                            <tbody>

                                <c:choose>

                                    <c:when test="${not empty quotationList}">

                                        <c:forEach items="${quotationList}" var="item">

                                            <tr>

                                                <td>${item.requestCode}</td>

                                                <td>${item.requesterName}</td>

                                                <td>${item.expectedDate}</td>

                                                <td>

                                                    <span class="quote-count">
                                                        ${item.quotationCount} Báo giá
                                                    </span>

                                                </td>

                                                <td>

                                                    <span class="status-badge ${item.statusClass}">
                                                        ${item.statusLabel}
                                                    </span>

                                                </td>

                                                <td>

                                                    <c:choose>
                                                        <c:when test="${item.isFullyOrdered}">
                                                            <span class="btn-view" style="background-color: #6c757d; cursor: not-allowed; opacity: 0.7; color: white;">
                                                                <i class="fa-solid fa-lock"></i>
                                                                Đã hoàn thành
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a href="${pageContext.request.contextPath}/manager-import-quotation-detail?id=${item.id}"
                                                               class="btn-view">
                                                                <i class="fa-solid fa-eye"></i>
                                                                Xem báo giá
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>

                                                </td>

                                            </tr>

                                        </c:forEach>

                                    </c:when>

                                    <c:otherwise>

                                        <tr>

                                            <td colspan="6">

                                                Không tìm thấy yêu cầu vật tư nào.

                                            </td>

                                        </tr>

                                    </c:otherwise>

                                </c:choose>

                            </tbody>

                        </table>

                    </div>

                    <!-- PAGINATION -->
                    <div class="pagination">
                        <c:choose>
                            <c:when test="${currentPage > 1}">
                                <a href="?page=${currentPage - 1}&keyword=${keyword}&status=${selectedStatus}" class="page-btn" title="Trang trước">
                                    <i class="fa-solid fa-chevron-left"></i>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                            </c:otherwise>
                        </c:choose>

                        <select id="pageSelect" class="page-select" onchange="location.href='?page='+this.value+'&keyword=${keyword}&status=${selectedStatus}'">
                            <c:forEach begin="1" end="${totalPages > 0 ? totalPages : 1}" var="p">
                                <option value="${p}" ${p == currentPage ? 'selected' : ''}>
                                    Trang ${p}
                                </option>
                            </c:forEach>
                        </select>

                        <c:choose>
                            <c:when test="${currentPage < totalPages}">
                                <a href="?page=${currentPage + 1}&keyword=${keyword}&status=${selectedStatus}" class="page-btn" title="Trang sau">
                                    <i class="fa-solid fa-chevron-right"></i>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <span class="page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                </div>

            </main>

        </div>

        <jsp:include page="/components/footer.jsp"/>

        <script src="${pageContext.request.contextPath}/js/manager-quotation.js"></script>

    </body>
</html>
