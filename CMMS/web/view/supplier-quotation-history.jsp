<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    List<Map<String, Object>> quotationList = (List<Map<String, Object>>) request.getAttribute("quotationList");
    
    int totalRecords = (int)(request.getAttribute("totalRecords") != null ? request.getAttribute("totalRecords") : 0);
    int totalPages   = (int)(request.getAttribute("totalPages")   != null ? request.getAttribute("totalPages")   : 1);
    int currentPage  = (int)(request.getAttribute("currentPage")  != null ? request.getAttribute("currentPage")  : 1);
    int pageSize     = (int)(request.getAttribute("pageSize")     != null ? request.getAttribute("pageSize")     : 5);
    String statusFilter = (String) request.getAttribute("statusFilter");
    String sort         = (String) request.getAttribute("sort");
    
    if (statusFilter == null) statusFilter = "ALL";
    if (sort         == null) sort = "newest";

    int fromRecord = totalRecords == 0 ? 0 : (currentPage - 1) * pageSize + 1;

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Lịch Sử Báo Giá</title>
        <meta name="description" content="Lịch sử các báo giá">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/flatpickr/dist/flatpickr.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-list.css">
        <style>
            .badge-pending {
                background: #fff7ed !important;
                color: #c2410c !important;
                border: 1px solid #fed7aa !important;
            }
            .badge-approved {
                background: #f0fdf4 !important;
                color: #15803d !important;
                border: 1px solid #bbf7d0 !important;
            }
            .badge-rejected {
                background: #fef2f2 !important;
                color: #b91c1c !important;
                border: 1px solid #fecaca !important;
            }
            .rfq-history-back-btn {
                background: transparent;
                border: 1px solid var(--border);
                color: var(--text-slate);
                padding: 7px 14px;
                border-radius: var(--radius-sm);
                text-decoration: none;
                font-size: 13px;
                font-weight: 600;
                transition: all .2s;
                display: inline-flex;
                align-items: center;
                gap: 6px;
            }
            .rfq-history-back-btn:hover {
                background: var(--border-light);
                color: var(--text-navy);
                border-color: var(--text-muted);
            }
            .dropdown-toggle::after {
                vertical-align: middle;
                margin-left: 5px;
            }
            .rfq-pagination-row {
                justify-content: space-between !important;
            }
        </style>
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
                    <a href="${pageContext.request.contextPath}/supplier-rfq">Yêu Cầu Báo Giá</a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <span>Lịch Sử Báo Giá</span>
                </nav>
                
                <c:if test="${not empty errorMsg}">
                    <div class="alert alert-warning d-flex align-items-center gap-2 mb-4" role="alert" style="border-radius: var(--radius-sm); font-size: 14px; margin-top: 15px;">
                        <i class="fa-solid fa-triangle-exclamation"></i>
                        <span>${errorMsg}</span>
                    </div>
                </c:if>
                <c:if test="${not empty successMsg}">
                    <div class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert" style="border-radius: var(--radius-sm); font-size: 14px; margin-top: 15px;">
                        <i class="fa-solid fa-circle-check"></i>
                        <span>${successMsg}</span>
                    </div>
                </c:if>

                <div class="rfq-page-header">
                    <div>
                        <h1 class="rfq-title">
                            <i class="fa-solid fa-clock-rotate-left me-2" style="color:#22c55e;font-size:1.5rem;"></i>
                            LỊCH SỬ BÁO GIÁ
                        </h1>
                    </div>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/supplier-rfq" class="rfq-action-btn btn-back bg-white text-dark border text-decoration-none">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                    </div>
                </div>

                <div class="rfq-card">
                    <!-- Toolbar với bộ lọc và tìm kiếm -->
                    <div class="rfq-card-toolbar">
                        <div class="rfq-toolbar-top d-flex align-items-center justify-content-between flex-wrap gap-3">
                            <!-- Bộ lọc ngày From - To bên trái -->
                            <div class="d-flex align-items-center gap-2 flex-wrap" style="font-size: 13px;">
                                <div class="d-flex align-items-center gap-1">
                                    <span class="text-secondary fw-semibold">Từ:</span>
                                    <input type="text" id="fromDateInput" class="form-control form-control-sm bg-white" style="width: 140px; border-radius: var(--radius-sm);" value="<%= request.getAttribute("fromDate") != null ? request.getAttribute("fromDate") : "" %>" placeholder="Chọn ngày" readonly>
                                </div>
                                <div class="d-flex align-items-center gap-1">
                                    <span class="text-secondary fw-semibold">Đến:</span>
                                    <input type="text" id="toDateInput" class="form-control form-control-sm bg-white" style="width: 140px; border-radius: var(--radius-sm);" value="<%= request.getAttribute("toDate") != null ? request.getAttribute("toDate") : "" %>" placeholder="Chọn ngày" readonly>
                                </div>
                                <button type="button" class="btn btn-sm btn-primary text-white" id="btnApplyDateFilter" style="font-weight: 600; padding: 5px 12px; border-radius: var(--radius-sm); background-color: var(--primary); border-color: var(--primary);">Lọc</button>
                                <button type="button" class="btn btn-sm btn-outline-secondary" id="btnClearDateFilter" style="font-weight: 600; padding: 5px 12px; border-radius: var(--radius-sm); display: none;">Xóa</button>
                            </div>

                            <!-- Bộ lọc Dropdowns bên phải ngoài cùng -->
                            <div class="d-flex align-items-center gap-3">
                                <!-- Dropdown Lọc trạng thái -->
                                <div class="dropdown">
                                    <button class="btn btn-outline-secondary dropdown-toggle" type="button" id="statusDropdown" data-bs-toggle="dropdown" aria-expanded="false" style="font-size: 13px; font-weight: 600; padding: 7px 14px; border-radius: var(--radius-sm); border-color: var(--border);">
                                        <i class="fa-solid fa-filter me-1 text-muted"></i> 
                                        Trạng thái: 
                                        <% 
                                            if ("APPROVED".equalsIgnoreCase(statusFilter)) {
                                                out.print("Đã báo giá");
                                            } else if ("REJECTED".equalsIgnoreCase(statusFilter)) {
                                                out.print("Đã từ chối");
                                            } else if ("OVERDUE".equalsIgnoreCase(statusFilter)) {
                                                out.print("Đã quá hạn");
                                            } else {
                                                out.print("Tất cả");
                                            }
                                        %>
                                    </button>
                                    <ul class="dropdown-menu shadow-sm" aria-labelledby="statusDropdown" style="font-size: 13px;">
                                        <%
                                            String fDate = request.getAttribute("fromDate") != null ? request.getAttribute("fromDate").toString() : "";
                                            String tDate = request.getAttribute("toDate") != null ? request.getAttribute("toDate").toString() : "";
                                            String dateParams = "&fromDate=" + fDate + "&toDate=" + tDate;
                                        %>
                                        <li><a class="dropdown-item <%= "ALL".equalsIgnoreCase(statusFilter) ? "active" : "" %>" href="?status=ALL&sort=<%= sort %><%= dateParams %>">Tất cả</a></li>
                                        <li><a class="dropdown-item <%= "APPROVED".equalsIgnoreCase(statusFilter) ? "active" : "" %>" href="?status=APPROVED&sort=<%= sort %><%= dateParams %>">Đã báo giá</a></li>
                                        <li><a class="dropdown-item <%= "REJECTED".equalsIgnoreCase(statusFilter) ? "active" : "" %>" href="?status=REJECTED&sort=<%= sort %><%= dateParams %>">Đã từ chối</a></li>
                                        <li><a class="dropdown-item <%= "OVERDUE".equalsIgnoreCase(statusFilter) ? "active" : "" %>" href="?status=OVERDUE&sort=<%= sort %><%= dateParams %>">Đã quá hạn</a></li>
                                    </ul>
                                </div>

                                <!-- Dropdown Sắp xếp -->
                                <div class="dropdown">
                                    <button class="btn btn-outline-secondary dropdown-toggle" type="button" id="sortDropdown" data-bs-toggle="dropdown" aria-expanded="false" style="font-size: 13px; font-weight: 600; padding: 7px 14px; border-radius: var(--radius-sm); border-color: var(--border);">
                                        <i class="fa-solid fa-arrow-down-wide-short me-1 text-muted"></i> 
                                        Sắp xếp: <%= "oldest".equals(sort) ? "Cũ nhất" : "Mới nhất" %>
                                    </button>
                                    <ul class="dropdown-menu shadow-sm" aria-labelledby="sortDropdown" style="font-size: 13px;">
                                        <li><a class="dropdown-item <%= "newest".equals(sort) ? "active" : "" %>" href="?status=<%= statusFilter %>&sort=newest<%= dateParams %>">Mới nhất</a></li>
                                        <li><a class="dropdown-item <%= "oldest".equals(sort) ? "active" : "" %>" href="?status=<%= statusFilter %>&sort=oldest<%= dateParams %>">Cũ nhất</a></li>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="rfq-table-container">
                        <table class="rfq-table" id="historyTable">
                            <thead>
                                <tr>
                                    <th style="width: 50px; text-align: center;"><input type="checkbox" id="selectAllRFQs"></th>
                                    <th style="width:50px;" class="center">STT</th>
                                    <th style="width:140px;">Mã báo giá</th>
                                    <th style="width:140px;">Mã yêu cầu</th>
                                    <th style="width:190px;">Ngày nộp báo giá</th>
                                    <th style="width:150px;">Thời gian chuẩn bị</th>
                                    <th style="width:200px;">Điều khoản thanh toán</th>
                                    <th style="width:160px;" class="right">Tổng số tiền thầu</th>
                                    <th style="width:135px;" class="center">Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    if (quotationList == null || quotationList.isEmpty()) {
                                %>
                                <tr>
                                    <td colspan="9">
                                        <div class="rfq-empty-state">
                                            <div class="rfq-empty-icon">
                                                <i class="fa-solid fa-clock-rotate-left"></i>
                                            </div>
                                            <p class="rfq-empty-title">Không tìm thấy báo giá nào</p>
                                            <p class="rfq-empty-desc"></p>
                                        </div>
                                    </td>
                                </tr>
                                <%
                                    } else {
                                        int stt = fromRecord;
                                        for (Map<String, Object> quotation : quotationList) {
                                            String st = quotation.get("status") != null ? quotation.get("status").toString().toUpperCase() : "UNQUOTED";
                                            
                                            boolean isOverdue = false;
                                            Object deadlineObj = quotation.get("quotation_deadline");
                                            if (deadlineObj instanceof java.util.Date) {
                                                java.util.Calendar calToday = java.util.Calendar.getInstance();
                                                calToday.set(java.util.Calendar.HOUR_OF_DAY, 0);
                                                calToday.set(java.util.Calendar.MINUTE, 0);
                                                calToday.set(java.util.Calendar.SECOND, 0);
                                                calToday.set(java.util.Calendar.MILLISECOND, 0);
                                                java.util.Date todayMidnight = calToday.getTime();
                                                if (((java.util.Date) deadlineObj).getTime() < todayMidnight.getTime()) {
                                                    isOverdue = true;
                                                }
                                            }

                                            String badgeClass, badgeIcon, badgeText;
                                            String rfqSt = quotation.get("rfq_status") != null ? quotation.get("rfq_status").toString().toUpperCase() : "";
                                            boolean hasRealQuotation = (quotation.get("total_amount") != null);
                                            
                                            String rejectReason = null;
                                            if (hasRealQuotation) {
                                                rejectReason = quotation.get("quotation_reject_reason") != null ? quotation.get("quotation_reject_reason").toString() : null;
                                            } else {
                                                rejectReason = quotation.get("rfq_reject_reason") != null ? quotation.get("rfq_reject_reason").toString() : null;
                                            }

                                            if (hasRealQuotation) {
                                                if ("REJECTED".equals(st) || "CANCELLED".equals(st) || "CANCELED".equals(st)) {
                                                    badgeClass = "badge-rejected";
                                                    badgeIcon  = "fa-solid fa-circle-xmark";
                                                    badgeText  = "Đã từ chối";
                                                } else {
                                                    badgeClass = "badge-approved";
                                                    badgeIcon  = "fa-solid fa-circle-check";
                                                    badgeText  = "Đã báo giá";
                                                }
                                            } else {
                                                if (isOverdue) {
                                                    badgeClass = "badge-rejected";
                                                    badgeIcon  = "fa-solid fa-circle-exclamation";
                                                    badgeText  = "Đã quá hạn";
                                                } else if ("CANCELLED".equals(rfqSt) || "REJECTED".equals(rfqSt) || "CANCELED".equals(rfqSt)) {
                                                    badgeClass = "badge-rejected";
                                                    badgeIcon  = "fa-solid fa-circle-xmark";
                                                    badgeText  = "Đã từ chối";
                                                } else {
                                                    badgeClass = "badge-rejected";
                                                    badgeIcon  = "fa-solid fa-circle-exclamation";
                                                    badgeText  = "Đã quá hạn";
                                                }
                                            }
                                            
                                            String dateStr = "-";
                                            if ("Đã báo giá".equals(badgeText)) {
                                                Object dateObj = quotation.get("quotation_date");
                                                if (dateObj instanceof java.util.Date) {
                                                    dateStr = sdf.format((java.util.Date) dateObj);
                                                }
                                            }
                                            
                                            // Calculate display values for Delivery Lead Time
                                            String rawDelivery = quotation.get("delivery_terms") != null ? quotation.get("delivery_terms").toString().trim() : "";
                                            String displayDelivery = "—";
                                            if (!rawDelivery.isEmpty()) {
                                                try {
                                                    int days = Integer.parseInt(rawDelivery);
                                                    if (days <= 0) {
                                                        displayDelivery = "—";
                                                    } else if (days < 7) {
                                                        displayDelivery = days + " ngày";
                                                    } else {
                                                        int weeks = days / 7;
                                                        int remainingDays = days % 7;
                                                        if (remainingDays == 0) {
                                                            displayDelivery = weeks + " tuần";
                                                        } else {
                                                            displayDelivery = weeks + " tuần " + remainingDays + " ngày";
                                                        }
                                                    }
                                                } catch (NumberFormatException e) {
                                                    displayDelivery = rawDelivery;
                                                }
                                            }
                                            
                                            // Calculate display values for Payment Terms
                                            String rawPaymentTerms = quotation.get("payment_terms") != null ? quotation.get("payment_terms").toString() : "";
                                            String displayPaymentTerms = "—";
                                            if ("CASH".equalsIgnoreCase(rawPaymentTerms)) {
                                                displayPaymentTerms = "Thanh toán bằng tiền mặt khi nhận hàng";
                                            } else if ("BANK_TRANSFER_30".equalsIgnoreCase(rawPaymentTerms)) {
                                                displayPaymentTerms = "Chuyển khoản công nợ trong vòng 30 ngày";
                                            } else if ("ADVANCE_50".equalsIgnoreCase(rawPaymentTerms)) {
                                                displayPaymentTerms = "Tạm ứng trước 50%, 50% thanh toán sau bàn giao";
                                            } else if (!rawPaymentTerms.isEmpty()) {
                                                displayPaymentTerms = rawPaymentTerms;
                                            }
                                %>
                                <tr class="rfq-row">
                                    <td style="text-align: center;">
                                        <input type="checkbox" name="rfqIds" class="rfq-select-checkbox" value="<%= (quotation.get("quotation_id") != null && ((Number)quotation.get("quotation_id")).intValue() != 0) ? "Q_" + quotation.get("quotation_id") : "R_" + quotation.get("rfq_id") %>">
                                    </td>
                                    <td class="center fw-semibold text-muted"><%= stt++ %></td>
                                    <td>
                                        <% if (quotation.get("quotation_code") != null && quotation.get("total_amount") != null) { %>
                                        <a href="${pageContext.request.contextPath}/supplier-rfq-history-detail?id=<%= quotation.get("quotation_id") %>" class="rfq-code-link" style="color: var(--primary);">
                                            <i class="fa-solid fa-file-invoice me-1" style="font-size:11px;opacity:.6;"></i>
                                            <%= quotation.get("quotation_code") %>
                                        </a>
                                        <% } else { %>
                                            <span class="text-muted">-</span>
                                        <% } %>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/supplier-rfq-detail?id=<%= quotation.get("rfq_id") %>" class="rfq-code-link" style="color: var(--primary);">
                                            <%= quotation.get("rfq_code") %>
                                        </a>
                                    </td>
                                    <td>
                                        <span class="rfq-received-date">
                                            <i class="fa-regular fa-clock me-1" style="font-size:11px;"></i>
                                            <%= dateStr %>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="text-slate fw-semibold">
                                            <%= displayDelivery %>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="text-slate fw-semibold" style="white-space: nowrap;">
                                            <%= displayPaymentTerms %>
                                        </span>
                                    </td>
                                    <td class="right fw-bold text-navy">
                                        <% if (quotation.get("total_amount") != null) { %>
                                            <fmt:formatNumber value='<%= quotation.get("total_amount") %>' type="number" maxFractionDigits="0" /> VNĐ
                                        <% } else { %>
                                            <span class="text-muted">-</span>
                                        <% } %>
                                    </td>
                                    <td class="center">
                                        <span class="rfq-status-badge <%= badgeClass %>" <%= ("Đã từ chối".equals(badgeText) && rejectReason != null && !rejectReason.trim().isEmpty()) ? "title=\"Lý do từ chối: " + rejectReason.replace("\"", "&quot;") + "\"" : "" %>>
                                            <span class="dot"></span>
                                            <i class="<%= badgeIcon %> me-1"></i>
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

                    <div class="rfq-pagination-row d-flex justify-content-between align-items-center flex-wrap gap-3" style="padding-top: 15px;">
                        <div>
                            <nav class="rfq-pagination">
                                <%-- Nút trang trước --%>
                                <% if (currentPage > 1) { %>
                                <a href="?status=<%= statusFilter %>&sort=<%= sort %>&page=<%= currentPage-1 %><%= dateParams %>"
                                   class="rfq-page-btn" title="Trang trước"><i class="fa-solid fa-chevron-left"></i></a>
                                <% } else { %>
                                <span class="rfq-page-btn disabled"><i class="fa-solid fa-chevron-left"></i></span>
                                <% } %>

                                <%-- Dropdown chọn trang --%>
                                <select id="pageSelect" class="rfq-page-select"
                                        onchange="location.href='?status=<%= statusFilter %>&sort=<%= sort %><%= dateParams %>&page='+this.value">
                                    <% for (int p = 1; p <= totalPages; p++) { %>
                                    <option value="<%= p %>" <%= p == currentPage ? "selected" : "" %>>
                                        Trang <%= p %>
                                    </option>
                                    <% } %>
                                </select>

                                <%-- Nút trang sau --%>
                                <% if (currentPage < totalPages) { %>
                                <a href="?status=<%= statusFilter %>&sort=<%= sort %>&page=<%= currentPage+1 %><%= dateParams %>"
                                   class="rfq-page-btn" title="Trang sau"><i class="fa-solid fa-chevron-right"></i></a>
                                <% } else { %>
                                <span class="rfq-page-btn disabled"><i class="fa-solid fa-chevron-right"></i></span>
                                <% } %>
                            </nav>
                        </div>
                        <div>
                            <button type="button" class="btn btn-danger btn-sm" id="btnBatchDelete" style="display: none; font-weight: 600; padding: 7px 16px; border-radius: var(--radius-sm);" onclick="openDeleteModal()"><i class="fa-solid fa-trash-can me-1"></i> Xóa</button>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <!-- Form ẩn để gửi yêu cầu xóa -->
        <form id="deleteForm" action="${pageContext.request.contextPath}/supplier-rfq-history" method="POST" style="display: none;">
            <input type="hidden" name="action" value="delete">
        </form>

        <!-- Modal Xóa hàng loạt -->
        <div class="modal fade" id="deleteConfirmModal" data-bs-backdrop="static" tabindex="-1" aria-labelledby="deleteConfirmModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius: 12px; border: none; box-shadow: 0 10px 30px rgba(0,0,0,0.1);">
                    <div class="modal-header border-0 pb-0 justify-content-between">
                        <h5 class="modal-title fw-bold text-danger" id="deleteConfirmModalLabel">
                            <i class="fa-solid fa-triangle-exclamation me-1"></i> Xác nhận xóa
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body py-3">
                        <p id="deleteModalMessage" class="fw-semibold text-secondary mb-0"></p>
                    </div>
                    <div class="modal-footer border-0 pt-0">
                        <button type="button" class="btn btn-outline-secondary fw-semibold" data-bs-dismiss="modal" style="padding: 7px 16px; border-radius: 8px;">Hủy</button>
                        <button type="button" class="btn btn-danger fw-semibold" id="btnConfirmDelete" style="padding: 7px 16px; border-radius: 8px;">Xác nhận</button>
                    </div>
                </div>
            </div>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/flatpickr"></script>
        <script>
            window.rfqHistoryConfig = {
                statusFilter: "<%= statusFilter %>",
                sort: "<%= sort %>"
            };
        </script>
        <script src="${pageContext.request.contextPath}/js/supplier-quotation-history.js?v=<%= System.currentTimeMillis() %>"></script>
    </body>
</html>
