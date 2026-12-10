<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ page import="model.RFQ" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    List<RFQ> rfqList = (List<RFQ>) request.getAttribute("rfqList");
    Map<String,Integer> statusCounts = (Map<String,Integer>) request.getAttribute("statusCounts");
    
    // Phòng vệ an toàn tránh lỗi NullPointerException cho các thuộc tính số
    int totalRecords = (int)(request.getAttribute("totalRecords") != null ? request.getAttribute("totalRecords") : 0);
    int totalPages   = (int)(request.getAttribute("totalPages")   != null ? request.getAttribute("totalPages")   : 1);
    int currentPage  = (int)(request.getAttribute("currentPage")  != null ? request.getAttribute("currentPage")  : 1);
    int pageSize     = (int)(request.getAttribute("pageSize")     != null ? request.getAttribute("pageSize")     : 10);
    String statusFilter = (String) request.getAttribute("statusFilter");
    String keyword      = (String) request.getAttribute("keyword");
    String errorMsg     = (String) request.getAttribute("errorMsg");
    String successMsg   = (String) request.getAttribute("successMsg");
    if (statusFilter == null) statusFilter = "WAITING_QUOTATION";
    if (keyword      == null) keyword      = "";

    // Khởi tạo Map an toàn nếu từ Controller truyền xuống bị Null
    if (statusCounts == null) {
        statusCounts = new java.util.HashMap<String, Integer>();
    }
    if (!statusCounts.containsKey("ALL")) statusCounts.put("ALL", 0);
    if (!statusCounts.containsKey("WAITING_QUOTATION")) statusCounts.put("WAITING_QUOTATION", 0);
    if (!statusCounts.containsKey("SENT")) statusCounts.put("SENT", 0);
    if (!statusCounts.containsKey("QUOTED")) statusCounts.put("QUOTED", 0);
    if (!statusCounts.containsKey("CANCELLED")) statusCounts.put("CANCELLED", 0);

    int fromRecord = totalRecords == 0 ? 0 : (currentPage - 1) * pageSize + 1;

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Yêu Cầu Báo Giá</title>
        <meta name="description" content="Danh sách các yêu cầu báo giá (RFQ) mà Manager đã gửi tới nhà cung cấp.">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-list.css">
    </head>
    <body>

        <jsp:include page="/components/header.jsp" />

        <div class="rfq-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="rfq-main">

                <nav class="rfq-breadcrumb">
                    <a href="${pageContext.request.contextPath}/dashboard">
                        <i class="fa-solid fa-house-chimney"></i> Dashboard
                    </a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <span>Yêu Cầu Báo Giá</span>
                </nav>

                <div class="rfq-page-header">
                    <div>
                        <h1 class="rfq-title">
                            <i class="fa-solid fa-file-invoice-dollar me-2" style="color:#3b82f6;font-size:1.5rem;"></i>
                            YÊU CẦU BÁO GIÁ
                        </h1>
                    </div>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/dashboard" class="rfq-action-btn btn-back bg-white text-dark border text-decoration-none">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                    </div>
                </div>

                <% if (errorMsg != null && !errorMsg.isEmpty()) { %>
                <div class="alert alert-warning d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-triangle-exclamation"></i>
                    <span><%= errorMsg %></span>
                </div>
                <% } %>
                <% if (successMsg != null && !successMsg.isEmpty()) { %>
                <div class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-circle-check"></i>
                    <span><%= successMsg %></span>
                </div>
                <% } %>



                <div class="rfq-card">
                    <!-- Toolbar với bộ lọc -->
                    <div class="rfq-card-toolbar p-3 border-bottom d-flex justify-content-end align-items-center flex-wrap gap-3 bg-light" style="border-radius: var(--radius-sm) var(--radius-sm) 0 0;">
                        <div class="d-flex align-items-center gap-3">
                            <!-- Dropdown Lọc Số Vật Tư -->
                            <div class="dropdown">
                                <button class="btn rfq-filter-dropdown-btn dropdown-toggle" type="button" id="itemsSortDropdown" data-bs-toggle="dropdown" aria-expanded="false">
                                    <i class="fa-solid fa-arrow-down-wide-short me-1 filter-icon"></i> 
                                    Số vật tư: 
                                    <% 
                                        String itemsSort = (String) request.getAttribute("itemsSort");
                                        if (itemsSort == null) itemsSort = "DEFAULT";
                                        if ("MOST".equalsIgnoreCase(itemsSort)) {
                                            out.print("Nhiều nhất");
                                        } else if ("LEAST".equalsIgnoreCase(itemsSort)) {
                                            out.print("Ít nhất");
                                        } else {
                                            out.print("Mặc định");
                                        }
                                    %>
                                </button>
                                <ul class="dropdown-menu rfq-dropdown-menu shadow-sm" aria-labelledby="itemsSortDropdown">
                                    <li><a class="dropdown-item <%= "DEFAULT".equalsIgnoreCase(itemsSort) ? "active" : "" %>" href="?itemsSort=DEFAULT">Mặc định</a></li>
                                    <li><a class="dropdown-item <%= "MOST".equalsIgnoreCase(itemsSort) ? "active" : "" %>" href="?itemsSort=MOST">Nhiều nhất</a></li>
                                    <li><a class="dropdown-item <%= "LEAST".equalsIgnoreCase(itemsSort) ? "active" : "" %>" href="?itemsSort=LEAST">Ít nhất</a></li>
                                </ul>
                            </div>
                        </div>
                    </div>

                    <div class="rfq-table-container">
                        <table class="rfq-table" id="rfqTable">
                            <thead>
                                <tr>
                                    <th style="width:50px;" class="center">STT</th>
                                    <th style="width:140px;">Mã RFQ</th>
                                    <th style="width:300px;">Tiêu đề-Ghi chú</th>
                                    <th style="width:110px;" class="center">Số vật tư</th>
                                    <th style="width:170px;">Người gửi</th>
                                    <th style="width:125px;">Ngày nhận</th>
                                    <th style="width:125px;">Hạn chót</th>
                                    <th style="width:135px;" class="center">Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    if (rfqList == null || rfqList.isEmpty()) {
                                %>
                                <tr>
                                    <td colspan="8">
                                        <div class="rfq-empty-state">
                                            <div class="rfq-empty-icon">
                                                <i class="fa-solid fa-inbox"></i>
                                            </div>
                                            <p class="rfq-empty-title">Không có yêu cầu báo giá nào</p>
                                            <p class="rfq-empty-desc">
                                                Hiện tại chưa có RFQ nào được gửi tới bạn.<br>
                                                Vui lòng kiểm tra lại sau hoặc liên hệ Manager.
                                            </p>
                                        </div>
                                    </td>
                                </tr>
                                <%
                                    } else {
                                        int stt = fromRecord;
                                        for (RFQ rfq : rfqList) {
                                            String st = rfq.getStatus() != null ? rfq.getStatus().toUpperCase() : "WAITING_QUOTATION";

                                            boolean isOverdue = false;
                                            if (rfq.getDeadlineDate() != null) {
                                                java.util.Calendar calToday = java.util.Calendar.getInstance();
                                                calToday.set(java.util.Calendar.HOUR_OF_DAY, 0);
                                                calToday.set(java.util.Calendar.MINUTE, 0);
                                                calToday.set(java.util.Calendar.SECOND, 0);
                                                calToday.set(java.util.Calendar.MILLISECOND, 0);
                                                java.util.Date todayMidnight = calToday.getTime();
                                                if (rfq.getDeadlineDate().getTime() < todayMidnight.getTime()) {
                                                    isOverdue = true;
                                                }
                                            }

                                            String badgeClass, badgeIcon, badgeText;
                                            if ("QUOTED".equals(st) || "APPROVED".equals(st)) {
                                                badgeClass = "badge-quoted";
                                                badgeIcon  = "fa-solid fa-check-double";
                                                badgeText  = "Đã báo giá";
                                            } else if ("CANCELLED".equals(st) || "CANCELED".equals(st)) {
                                                badgeClass = "badge-cancelled";
                                                badgeIcon  = "fa-solid fa-ban";
                                                badgeText  = "Đã từ chối";
                                            } else if (isOverdue) {
                                                badgeClass = "badge-cancelled";
                                                badgeIcon  = "fa-solid fa-circle-xmark";
                                                badgeText  = "Đã quá hạn";
                                            } else {
                                                badgeClass = "badge-pending";
                                                badgeIcon  = "fa-solid fa-hourglass-half";
                                                badgeText  = "Chờ báo giá";
                                            }

                                            String deadlineClass = "rfq-deadline-normal";
                                            String deadlineStr   = "--";
                                            if (rfq.getDeadlineDate() != null) {
                                                deadlineStr = sdf.format(rfq.getDeadlineDate());
                                                
                                                java.util.Calendar calToday = java.util.Calendar.getInstance();
                                                calToday.set(java.util.Calendar.HOUR_OF_DAY, 0);
                                                calToday.set(java.util.Calendar.MINUTE, 0);
                                                calToday.set(java.util.Calendar.SECOND, 0);
                                                calToday.set(java.util.Calendar.MILLISECOND, 0);
                                                java.util.Date todayMidnight = calToday.getTime();
                                                
                                                long diff = rfq.getDeadlineDate().getTime() - todayMidnight.getTime();
                                                long days = diff / (1000 * 60 * 60 * 24);
                                                if (diff < 0)       deadlineClass = "rfq-deadline-passed";
                                                else if (days <= 3) deadlineClass = "rfq-deadline-urgent";
                                            }

                                            String mgrName = rfq.getManagerName() != null ? rfq.getManagerName() : "?";
                                            String[] parts = mgrName.trim().split("\\s+");
                                            String initials = parts.length >= 2
                                                    ? ("" + parts[0].charAt(0) + parts[parts.length-1].charAt(0)).toUpperCase()
                                                    : (parts[0].length() > 0 ? ("" + parts[0].charAt(0)).toUpperCase() : "?");
                                %>
                                <tr class="rfq-row"
                                     data-rfq-id="<%= rfq.getRfqId() %>"
                                     data-total-items="<%= rfq.getTotalItems() %>"
                                     data-deadline-time="<%= rfq.getDeadlineDate() != null ? rfq.getDeadlineDate().getTime() : 9999999999999L %>"
                                     data-created-time="<%= rfq.getCreatedAt() != null ? rfq.getCreatedAt().getTime() : (rfq.getSentAt() != null ? rfq.getSentAt().getTime() : 0) %>">
                                     <td class="center fw-semibold text-muted"><%= stt++ %></td>
                                     <td>
                                         <a href="${pageContext.request.contextPath}/supplier-rfq-detail?id=<%= rfq.getRfqId() %>"
                                            class="rfq-code-link"
                                            onclick="markSupplierRfqAsViewed('<%= rfq.getRfqId() %>')">
                                             <i class="fa-solid fa-hashtag me-1" style="font-size:11px;opacity:.6;"></i>
                                             <%= rfq.getRfqCode() %>
                                         </a>
                                     </td>
                                     <td class="rfq-title-cell">
                                         <div class="rfq-title-header">
                                             <span class="rfq-title-text"><%= rfq.getTitle() != null ? rfq.getTitle() : "—" %></span>
                                             <span class="rfq-tags-inline" id="tags-rfq-<%= rfq.getRfqId() %>"></span>
                                         </div>
                                         <span class="rfq-desc-text"><%= rfq.getDescription() != null ? rfq.getDescription() : "" %></span>
                                     </td>
                                     <td class="center">
                                         <span class="rfq-items-count">
                                             <i class="fa-solid fa-cubes" style="font-size:11px;"></i>
                                             <%= rfq.getTotalItems() %>
                                         </span>
                                     </td>
                                     <td>
                                         <div class="rfq-manager-cell">
                                             <div class="rfq-avatar"><%= initials %></div>
                                             <span class="rfq-manager-name"><%= mgrName %></span>
                                         </div>
                                     </td>
                                     <td>
                                         <span class="rfq-received-date">
                                             <i class="fa-regular fa-clock me-1" style="font-size:11px;"></i>
                                             <%= rfq.getSentAt() != null ? sdf.format(rfq.getSentAt()) : (rfq.getCreatedAt() != null ? sdf.format(rfq.getCreatedAt()) : "--") %>
                                         </span>
                                     </td>
                                     <td>
                                         <span class="<%= deadlineClass %>">
                                             <% if ("rfq-deadline-urgent".equals(deadlineClass)) { %>
                                             <i class="fa-solid fa-triangle-exclamation me-1" style="font-size:11px;"></i>
                                             <% } else if ("rfq-deadline-passed".equals(deadlineClass)) { %>
                                             <i class="fa-solid fa-circle-xmark me-1" style="font-size:11px;opacity:.6;"></i>
                                             <% } else { %>
                                             <i class="fa-regular fa-calendar me-1" style="font-size:11px;"></i>
                                             <% } %>
                                             <%= deadlineStr %>
                                         </span>
                                     </td>
                                     <td class="center">
                                         <span class="rfq-status-badge <%= badgeClass %>">
                                             <span class="dot"></span>
                                             <%= badgeText %>
                                         </span>
                                     </td>
                                 </tr>
                                <%
                                        }
                                    }
                                %>
                            </tbody>
                        </table>
                    </div>

                    <div class="rfq-pagination-row">
                        <%
                            String iSort = request.getAttribute("itemsSort") != null ? request.getAttribute("itemsSort").toString() : "DEFAULT";
                        %>
                        <nav class="rfq-pagination">
                            <%-- Nút trang trước --%>
                            <% if (currentPage > 1) { %>
                            <a href="?status=WAITING_QUOTATION&itemsSort=<%= iSort %>&page=<%= currentPage-1 %>"
                               class="rfq-page-btn" title="Trang trước"><i class="fa-solid fa-chevron-left"></i></a>
                            <% } else { %>
                            <span class="rfq-page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                            <% } %>

                            <%-- Dropdown chọn trang --%>
                            <select id="pageSelect" class="rfq-page-select"
                                    onchange="location.href='?status=WAITING_QUOTATION&itemsSort=<%= iSort %>&page='+this.value">
                                <% for (int p = 1; p <= totalPages; p++) { %>
                                <option value="<%= p %>" <%= p == currentPage ? "selected" : "" %>>
                                    Trang <%= p %>
                                </option>
                                <% } %>
                            </select>

                            <%-- Nút trang sau --%>
                            <% if (currentPage < totalPages) { %>
                            <a href="?status=WAITING_QUOTATION&itemsSort=<%= iSort %>&page=<%= currentPage+1 %>"
                               class="rfq-page-btn" title="Trang sau"><i class="fa-solid fa-chevron-right"></i></a>
                            <% } else { %>
                            <span class="rfq-page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                            <% } %>
                        </nav>

                        <a href="${pageContext.request.contextPath}/supplier-rfq-history" class="rfq-history-link">
                            <i class="fa-solid fa-clock-rotate-left me-1"></i>Lịch sử báo giá
                        </a>
                    </div>

                </div></main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            function markSupplierRfqAsViewed(rfqId) {
                if (!rfqId) return;
                try {
                    var viewed = JSON.parse(localStorage.getItem('viewedSupplierRfqIds') || '[]');
                    var strId = String(rfqId);
                    if (!viewed.includes(strId)) {
                        viewed.push(strId);
                        localStorage.setItem('viewedSupplierRfqIds', JSON.stringify(viewed));
                    }
                } catch (e) {
                    console.error(e);
                }
            }

            document.addEventListener('DOMContentLoaded', function () {
                try {
                    var viewedSupplierRfqIds = JSON.parse(localStorage.getItem('viewedSupplierRfqIds') || '[]');
                    var currentItemsSort = "<%= itemsSort %>";

                    var today = new Date();
                    today.setHours(0, 0, 0, 0);
                    var todayMidnightTime = today.getTime();

                    var tbody = document.querySelector('#rfqTable tbody');
                    if (!tbody) return;

                    var rows = Array.from(tbody.querySelectorAll('tr.rfq-row'));
                    if (rows.length === 0) return;

                    rows.forEach(function (row) {
                        var rfqId = String(row.getAttribute('data-rfq-id') || '');
                        var deadlineTime = parseInt(row.getAttribute('data-deadline-time'), 10);
                        var createdTime = parseInt(row.getAttribute('data-created-time'), 10);
                        var totalItems = parseInt(row.getAttribute('data-total-items'), 10) || 0;

                        var diffDays = Math.ceil((deadlineTime - todayMidnightTime) / (1000 * 60 * 60 * 24));

                        // Đơn Sắp hết hạn: hạn chót còn trong vòng 3 ngày nữa
                        var isUrgent = (deadlineTime > 0 && diffDays >= 0 && diffDays <= 3);

                        // Đơn Mới nhất: chưa từng mở xem
                        var isNew = !viewedSupplierRfqIds.includes(rfqId);

                        row._isUrgent = isUrgent;
                        row._isNew = isNew;
                        row._deadlineTime = deadlineTime;
                        row._createdTime = createdTime;
                        row._totalItems = totalItems;

                        // Render tag Mới nhất cùng hàng với Tiêu đề-Ghi chú
                        var tagContainer = row.querySelector('#tags-rfq-' + rfqId);
                        if (tagContainer) {
                            if (isNew) {
                                tagContainer.innerHTML = '<span class="badge-tag-new ms-1">Mới nhất</span>';
                            } else {
                                tagContainer.innerHTML = '';
                            }
                        }

                        // Phân nhóm thứ tự ưu tiên (Bucket):
                        // Bucket 1: Đơn Sắp hết hạn (được ưu tiên gần hạn chót nhất đứng đầu)
                        // Bucket 2: Đơn Mới nhất (chưa xem)
                        // Bucket 3: Đơn bình thường (đã xem, hạn chót bình thường)
                        if (isUrgent) {
                            row._bucket = 1;
                            row.classList.add('rfq-row-urgent');
                        } else if (isNew) {
                            row._bucket = 2;
                            row.classList.add('rfq-row-new');
                        } else {
                            row._bucket = 3;
                        }
                    });

                    // Sắp xếp các dòng theo filter và bucket
                    rows.sort(function (a, b) {
                        // 1. Nhóm Sắp hết hạn (Bucket 1) LUÔN ĐỨNG ĐẦU TIÊN
                        if (a._bucket === 1 || b._bucket === 1) {
                            if (a._bucket !== b._bucket) {
                                return a._bucket - b._bucket;
                            }
                        }

                        // 2. Với các dòng trong cùng nhóm (Bucket 1 hoặc Bucket 2/3), áp dụng Lọc Số Vật Tư (MOST / LEAST):
                        if (currentItemsSort === 'MOST') {
                            if (a._totalItems !== b._totalItems) {
                                return b._totalItems - a._totalItems; // Nhiều nhất xếp trước
                            }
                        } else if (currentItemsSort === 'LEAST') {
                            if (a._totalItems !== b._totalItems) {
                                return a._totalItems - b._totalItems; // Ít nhất xếp trước
                            }
                        }

                        // 3. Khi Mặc định (DEFAULT) hoặc có cùng số lượng vật tư:
                        if (a._bucket !== b._bucket) {
                            return a._bucket - b._bucket;
                        }
                        if (a._deadlineTime !== b._deadlineTime) {
                            return a._deadlineTime - b._deadlineTime;
                        }
                        return b._createdTime - a._createdTime;
                    });

                    // Cập nhật lại vị trí DOM và STT
                    rows.forEach(function (row, index) {
                        tbody.appendChild(row);
                        var sttCell = row.querySelector('td:first-child');
                        if (sttCell) {
                            sttCell.textContent = index + 1;
                        }
                    });

                    /* Row hover left border */
                    rows.forEach(function (row) {
                        row.addEventListener('mouseenter', function () {
                            this.style.boxShadow = 'inset 3px 0 0 #3b82f6';
                        });
                        row.addEventListener('mouseleave', function () {
                            this.style.boxShadow = '';
                        });
                    });

                } catch (err) {
                    console.error('Error sorting and tagging RFQ list:', err);
                }
            });
        </script>
    </body>
</html>