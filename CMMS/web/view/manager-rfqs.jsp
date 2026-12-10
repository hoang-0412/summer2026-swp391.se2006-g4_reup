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
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Danh sách yêu cầu báo giá</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-rfq-list.css">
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
                        <h2>Danh sách yêu cầu báo giá</h2>
                        <p>Quản lý các yêu cầu báo giá được gửi đến nhà cung cấp</p>
                    </div>

                    <a href="${pageContext.request.contextPath}/manager-import/irs"
                       class="btn btn-primary">
                        <i class="fa-solid fa-plus"></i>
                        Tạo RFQ
                    </a>
                </div>

                <div class="filter-card">
                    <form method="get"
                          action="${pageContext.request.contextPath}/manager-import/rfqs"
                          class="row g-3 align-items-end">

                        <input type="hidden" name="action" value="list">

                        <div class="col-md-3">
                            <label class="form-label">Mã RFQ</label>
                            <input type="text"
                                   name="rfqCode"
                                   class="form-control"
                                   placeholder="Nhập mã RFQ..."
                                   value="${rfqCode}">
                        </div>

                        <div class="col-md-3">
                            <label class="form-label">Mã yêu cầu nhập</label>
                            <input type="text"
                                   name="irCode"
                                   class="form-control"
                                   placeholder="Nhập mã phiếu nhập..."
                                   value="${irCode}">
                        </div>

                        <div class="col-md-2">
                            <label class="form-label">Trạng thái</label>
                            <select name="status" class="form-select">
                                <option value="">Tất cả</option>
                                <option value="DRAFT" ${status == 'DRAFT' ? 'selected' : ''}>Nháp</option>
                                <option value="SENT" ${status == 'SENT' ? 'selected' : ''}>Đã gửi</option>
                                <option value="QUOTED" ${status == 'QUOTED' ? 'selected' : ''}>Đã nhận báo giá</option>
                                <option value="CLOSED" ${status == 'CLOSED' ? 'selected' : ''}>Đã đóng</option>
                            </select>
                        </div>

                        <div class="col-md-2">
                            <label class="form-label">Hạn báo giá</label>
                            <select name="deadlineSort" class="form-select">
                                <option value="">Mặc định</option>
                                <option value="asc" ${deadlineSort == 'asc' ? 'selected' : ''}>Gần nhất trước</option>
                                <option value="desc" ${deadlineSort == 'desc' ? 'selected' : ''}>Xa nhất trước</option>
                            </select>
                        </div>

                        <div class="col-md-2 d-flex gap-2">
                            <button type="submit" class="btn btn-primary flex-fill">
                                <i class="fa-solid fa-magnifying-glass"></i>
                                Tìm kiếm
                            </button>

                            <a href="${pageContext.request.contextPath}/manager-import/rfqs"
                               class="btn btn-outline-secondary">
                                <i class="fa-solid fa-rotate-right"></i>
                            </a>
                        </div>

                    </form>
                </div>

                <div class="table-card">

                    <div class="table-card-header">
                        <h5>Danh sách yêu cầu báo giá</h5>
                        <span>Trang ${currentPage}/${totalPages} - Tổng ${totalItems} yêu cầu báo giá</span>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle">

                            <thead>
                                <tr>
                                    <th>Mã RFQ</th>
                                    <th>Mã YCNVL</th>
                                    <th>Nhà cung cấp</th>
                                    <th>Số vật tư</th>
                                    <th>Hạn báo giá</th>
                                    <th>Ngày tạo</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>

                            <tbody>
                                 <c:choose>

                                     <c:when test="${empty rfqs}">
                                         <tr>
                                             <td colspan="7" class="empty-message">
                                                 <i class="fa-regular fa-folder-open"></i>
                                                 <div>Không có yêu cầu báo giá nào</div>
                                             </td>
                                         </tr>
                                     </c:when>

                                     <c:otherwise>
                                        <c:forEach var="rfq" items="${rfqs}">
                                            <tr class="rfq-row" data-rfq-id="${rfq.rfqId}" data-created-at="${rfq.createdAt != null ? rfq.createdAt.time : 0}">
                                                <td>
                                                    <a class="rfq-link"
                                                       href="${pageContext.request.contextPath}/manager-import/rfqs?action=detail&id=${rfq.rfqId}"
                                                       onclick="markRfqAsViewed('${rfq.rfqId}')">
                                                        ${rfq.rfqCode}
                                                    </a>
                                                </td>

                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty rfq.importRequest.requestCode}">
                                                            <a class="ir-link"
                                                               href="${pageContext.request.contextPath}/manager-import/irs?action=detail&id=${rfq.importRequest.id}">
                                                                ${rfq.importRequest.requestCode}
                                                            </a>
                                                        </c:when>
                                                        <c:otherwise>-</c:otherwise>
                                                    </c:choose>
                                                </td>

                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty rfq.supplier.companyName}">
                                                            ${rfq.supplier.companyName}
                                                        </c:when>
                                                        <c:otherwise>-</c:otherwise>
                                                    </c:choose>
                                                </td>

                                                <td>
                                                    ${rfq.itemCount}
                                                </td>

                                                <td>
                                                    <fmt:formatDate value="${rfq.quotationDeadline}" pattern="dd/MM/yyyy"/>
                                                </td>

                                                <td>
                                                    <fmt:formatDate value="${rfq.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                </td>

                                                <td>
                                                    <c:choose>
                                                        <c:when test="${rfq.status == 'DRAFT'}">
                                                            <span class="status-badge status-draft">Nháp</span>
                                                        </c:when>

                                                        <c:when test="${rfq.status == 'SENT'}">
                                                            <span class="status-badge status-sent">Đã gửi</span>
                                                        </c:when>

                                                        <c:when test="${rfq.status == 'QUOTED'}">
                                                            <span class="status-badge status-quoted">Đã nhận báo giá</span>
                                                        </c:when>

                                                        <c:when test="${rfq.status == 'CANCELLED'}">
                                                            <span class="status-badge status-closed">Bị từ chối</span>
                                                        </c:when>

                                                        <c:when test="${rfq.status == 'CLOSED'}">
                                                            <span class="status-badge status-closed">Đã đóng</span>
                                                        </c:when>

                                                        <c:otherwise>
                                                            <span class="status-badge status-default">${rfq.status}</span>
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
                                       href="${pageContext.request.contextPath}/manager-import/rfqs?action=list&page=${currentPage - 1}&rfqCode=${rfqCode}&irCode=${irCode}&status=${status}&deadlineSort=${deadlineSort}">
                                        Trước
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${currentPage == i ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/manager-import/rfqs?action=list&page=${i}&rfqCode=${rfqCode}&irCode=${irCode}&status=${status}&deadlineSort=${deadlineSort}">
                                            ${i}
                                        </a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/manager-import/rfqs?action=list&page=${currentPage + 1}&rfqCode=${rfqCode}&irCode=${irCode}&status=${status}&deadlineSort=${deadlineSort}">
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

        <script>
            function markRfqAsViewed(rfqId) {
                if (!rfqId) return;
                try {
                    var viewed = JSON.parse(localStorage.getItem('viewedRfqIds') || '[]');
                    var strId = String(rfqId);
                    if (!viewed.includes(strId)) {
                        viewed.push(strId);
                        localStorage.setItem('viewedRfqIds', JSON.stringify(viewed));
                    }
                } catch (e) {
                    console.error(e);
                }
            }

            document.addEventListener('DOMContentLoaded', function () {
                try {
                    var viewedRfqIds = JSON.parse(localStorage.getItem('viewedRfqIds') || '[]');
                    var newRfqIds = JSON.parse(localStorage.getItem('newRfqIds') || '[]');

                    var prevVisitTime = localStorage.getItem('lastRfqVisitTime');
                    var now = Date.now();

                    if (!prevVisitTime) {
                        // Lần đầu mở: coi các RFQ trong 24 giờ qua là mới
                        prevVisitTime = now - (24 * 60 * 60 * 1000);
                    } else {
                        prevVisitTime = parseInt(prevVisitTime, 10);
                    }

                    var rows = document.querySelectorAll('.rfq-row');
                    rows.forEach(function (row) {
                        var rfqId = String(row.getAttribute('data-rfq-id') || '');
                        var createdAt = parseInt(row.getAttribute('data-created-at'), 10);

                        // Nếu RFQ được tạo kể từ mốc truy cập gần nhất, lưu vào newRfqIds
                        if (createdAt >= prevVisitTime && !newRfqIds.includes(rfqId)) {
                            newRfqIds.push(rfqId);
                        }

                        var isNew = newRfqIds.includes(rfqId);
                        var isViewed = viewedRfqIds.includes(rfqId);

                        // Highlight dòng nếu là RFQ mới tạo và chưa được mở ra xem
                        if (isNew && !isViewed) {
                            row.classList.add('row-new-rfq');
                            var link = row.querySelector('.rfq-link');
                            if (link && !link.querySelector('.badge-new-rfq')) {
                                var badge = document.createElement('span');
                                badge.className = 'badge-new-rfq';
                                badge.textContent = 'Mới';
                                link.appendChild(badge);
                            }
                        }
                    });

                    localStorage.setItem('newRfqIds', JSON.stringify(newRfqIds));
                    localStorage.setItem('lastRfqVisitTime', now.toString());

                } catch (err) {
                    console.error('Error in RFQ highlight script:', err);
                }
            });
        </script>

    </body>
</html>