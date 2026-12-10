<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    Map<String, Object> quotation = (Map<String, Object>) request.getAttribute("quotation");
    List<Map<String, Object>> quotationItems = (List<Map<String, Object>>) request.getAttribute("quotationItems");
    String errorMsg = (String) request.getAttribute("errorMsg");

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    // Thiết lập nhãn trạng thái và CSS class mặc định là "Đã báo giá"
    String badgeClass = "badge-approved";
    String badgeText = "Đã báo giá";
    String badgeIcon = "fa-solid fa-circle-check";

    String rawStatus = (quotation != null && quotation.get("status") != null) ? quotation.get("status").toString().toUpperCase() : "";
    if ("REJECTED".equals(rawStatus) || "CANCELLED".equals(rawStatus) || "CANCELED".equals(rawStatus)) {
        badgeClass = "badge-rejected";
        badgeText = "Đã từ chối";
        badgeIcon = "fa-solid fa-circle-xmark";
    }

    // Thời gian chuẩn bị bàn giao
    String rawDelivery = "";
    if (quotation != null && quotation.get("delivery_terms") != null) {
        rawDelivery = quotation.get("delivery_terms").toString().trim();
    }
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

    // Điều khoản thanh toán
    String rawPayment = "";
    if (quotation != null && quotation.get("payment_terms") != null) {
        rawPayment = quotation.get("payment_terms").toString().trim();
    }
    String displayPayment = "—";
    if ("CASH".equalsIgnoreCase(rawPayment)) {
        displayPayment = "Thanh toán bằng tiền mặt khi nhận hàng";
    } else if ("BANK_TRANSFER_30".equalsIgnoreCase(rawPayment)) {
        displayPayment = "Chuyển khoản công nợ trong vòng 30 ngày";
    } else if ("ADVANCE_50".equalsIgnoreCase(rawPayment)) {
        displayPayment = "Tạm ứng 50%, thanh toán 50% còn lại khi giao hàng";
    } else if (!rawPayment.isEmpty()) {
        displayPayment = rawPayment;
    }

    // Tính toán tổng tiền
    double totalBaseAmount = 0;
    double totalDiscountAmount = 0;
    double totalTaxAmount = 0;
    double totalNetAmount = 0;

    if (quotationItems != null) {
        for (Map<String, Object> item : quotationItems) {
            double qty = 0;
            if (item.get("quantity") != null) {
                qty = ((Number) item.get("quantity")).doubleValue();
            }
            double price = 0;
            if (item.get("unit_price") != null) {
                price = ((Number) item.get("unit_price")).doubleValue();
            }
            double discountPct = 0;
            if (item.get("discount_percent") != null) {
                discountPct = ((Number) item.get("discount_percent")).doubleValue();
            }
            double taxPct = 0;
            if (item.get("tax_percent") != null) {
                taxPct = ((Number) item.get("tax_percent")).doubleValue();
            }
            double lineTotal = 0;
            if (item.get("line_total") != null) {
                lineTotal = ((Number) item.get("line_total")).doubleValue();
            } else {
                lineTotal = (qty * price) * (1 - discountPct / 100.0) * (1 + taxPct / 100.0);
            }

            double base = qty * price;
            double disc = base * (discountPct / 100.0);
            double tax = (base - disc) * (taxPct / 100.0);

            totalBaseAmount += base;
            totalDiscountAmount += disc;
            totalTaxAmount += tax;
            totalNetAmount += lineTotal;
        }
    }
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Chi Tiết Báo Giá</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-list.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-detail.css">
        <style>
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
            .badge-pending {
                background: #fff7ed !important;
                color: #c2410c !important;
                border: 1px solid #fed7aa !important;
            }
            .summary-label {
                font-weight: 600;
                color: #475569;
                text-align: right;
                padding-right: 1.5rem;
                white-space: nowrap;
            }
            .summary-val {
                font-weight: 700;
                color: #0f172a;
                text-align: right;
                font-family: monospace;
                font-size: 1.05rem;
                white-space: nowrap;
            }
            .rfq-table th.right { text-align: right; }
            .rfq-table td.right { text-align: right; }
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
                    <a href="${pageContext.request.contextPath}/supplier-rfq-history">Lịch sử báo giá</a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <span>Chi Tiết Báo Giá</span>
                </nav>

                <div class="rfq-page-header">
                    <div>
                        <h1 class="rfq-title">
                            <i class="fa-solid fa-file-contract me-2" style="color:#10b981;font-size:1.5rem;"></i>
                            CHI TIẾT BÁO GIÁ
                        </h1>
                    </div>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/supplier-rfq-history" class="rfq-action-btn btn-back bg-white text-dark border text-decoration-none">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                    </div>
                </div>

                <% if (errorMsg != null && !errorMsg.isEmpty()) { %>
                <div class="alert alert-danger d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-triangle-exclamation"></i>
                    <span><%= errorMsg %></span>
                </div>
                <% } %>

                <% if (quotation == null) { %>
                <div class="rfq-empty-container card p-5 text-center shadow-sm">
                    <div class="text-warning mb-3" style="font-size: 3.5rem;">
                        <i class="fa-solid fa-folder-open"></i>
                    </div>
                    <h4 class="fw-bold text-dark">Không tìm thấy dữ liệu báo giá</h4>
                    <p class="text-muted mb-4">
                        Hệ thống không tìm thấy nội dung chi tiết của bản báo giá này, hoặc tài khoản của bạn không có quyền sở hữu dữ liệu trên.
                    </p>
                    <div>
                        <a href="${pageContext.request.contextPath}/supplier-rfq-history" class="rfq-action-btn btn-view text-decoration-none px-4">
                            Quay về lịch sử báo giá
                        </a>
                    </div>
                </div>
                <% } else { %>
                
                <% 
                    String rejectReason = (quotation.get("reject_reason") != null) ? quotation.get("reject_reason").toString().trim() : "";
                    if ("Đã từ chối".equals(badgeText) && !rejectReason.isEmpty()) { 
                %>
                <div class="alert alert-danger d-flex align-items-center gap-2 mb-4" role="alert" style="border-radius: 8px;">
                    <i class="fa-solid fa-circle-xmark" style="font-size: 1.1rem;"></i>
                    <div>
                        <span class="fw-bold">Lý do từ chối:</span> <%= rejectReason %>
                    </div>
                </div>
                <% } %>

                <div class="rfq-card mb-4 p-4">
                    <h5 class="mb-3 fw-bold text-primary d-flex align-items-center gap-2 border-bottom pb-2">
                        <i class="fa-solid fa-circle-info"></i> Thông tin chung báo giá
                    </h5>
                    <div class="info-grid">
                        <div class="info-section">
                            <div class="info-row">
                                <span class="detail-info-label">Mã báo giá:</span>
                                <span class="detail-info-value fw-bold text-primary"><%= quotation.get("quotation_code") %></span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Mã yêu cầu gốc:</span>
                                <span class="detail-info-value fw-semibold text-secondary">
                                    <a href="${pageContext.request.contextPath}/supplier-rfq-detail?id=<%= quotation.get("rfq_id") %>" class="text-decoration-none">
                                        #<%= quotation.get("rfq_code") %>
                                    </a>
                                </span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Người yêu cầu:</span>
                                <span class="detail-info-value fw-medium"><%= quotation.get("manager_name") != null ? quotation.get("manager_name") : "—" %></span>
                            </div>
                        </div>
                        <div class="info-section">
                            <div class="info-row">
                                <span class="detail-info-label">Trạng thái:</span>
                                <span class="rfq-status-badge <%= badgeClass %> inline-flex">
                                    <span class="dot"></span>
                                    <i class="<%= badgeIcon %> me-1"></i>
                                    <%= badgeText %>
                                </span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Ngày nộp:</span>
                                <span class="detail-info-value">
                                    <%= quotation.get("quotation_date") != null ? sdf.format(quotation.get("quotation_date")) : "—" %>
                                </span>
                            </div>
                        </div>
                    </div>

                    <% if (quotation.get("quotation_note") != null && !quotation.get("quotation_note").toString().trim().isEmpty()) { %>
                    <div class="mt-3 p-3 bg-light rounded info-note-box">
                        <div class="fw-semibold text-secondary mb-1" style="font-size:0.85rem;"><i class="fa-regular fa-comment-dots me-1"></i>GHI CHÚ CỦA BÁO GIÁ:</div>
                        <div class="text-dark" style="font-size:0.92rem;"><%= quotation.get("quotation_note").toString().trim() %></div>
                    </div>
                    <% } %>
                    
                    <% if (quotation.get("manager_message") != null && !quotation.get("manager_message").toString().trim().isEmpty()) { %>
                    <div class="mt-2 p-3 bg-light rounded info-note-box" style="border-left-color: #f59e0b;">
                        <div class="fw-semibold text-warning mb-1" style="font-size:0.85rem;"><i class="fa-solid fa-comment-medical me-1"></i>LƯU Ý TỪ QUẢN LÝ KHO:</div>
                        <div class="text-dark" style="font-size:0.92rem;"><%= quotation.get("manager_message").toString().trim() %></div>
                    </div>
                    <% } %>
                </div>

                <div class="rfq-card mb-4 p-4">
                    <h5 class="mb-3 fw-bold text-primary d-flex align-items-center gap-2 border-bottom pb-2">
                        <i class="fa-solid fa-truck-ramp-box"></i> Điều kiện thương mại
                    </h5>
                    <div class="info-grid">
                        <div class="info-section">
                            <div class="info-row">
                                <span class="detail-info-label" style="min-width: 220px;">Thời gian bàn giao dự kiến:</span>
                                <span class="detail-info-value fw-bold text-dark"><%= displayDelivery %></span>
                            </div>
                        </div>
                        <div class="info-section">
                            <div class="info-row">
                                <span class="detail-info-label" style="min-width: 200px;">Điều khoản thanh toán:</span>
                                <span class="detail-info-value fw-medium text-dark"><%= displayPayment %></span>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="rfq-card mb-4">
                    <div class="p-3 border-bottom bg-light fw-bold text-dark d-flex align-items-center justify-content-between">
                        <span><i class="fa-solid fa-list-check me-1"></i> Bảng giá chi tiết từng vật tư</span>
                        <span class="badge bg-primary"><%= quotationItems != null ? quotationItems.size() : 0 %> mục vật tư</span>
                    </div>
                    <div class="rfq-table-container">
                        <table class="rfq-table">
                            <thead>
                                <tr>
                                    <th style="width: 60px;" class="center">STT</th>
                                    <th style="width: 150px;">Mã vật tư</th>
                                    <th>Tên vật tư / Quy cách</th>
                                    <th style="width: 110px;" class="center">Số lượng</th>
                                    <th style="width: 90px;" class="center">ĐVT</th>
                                    <th style="width: 190px;" class="right">Đơn giá báo giá</th>
                                    <th style="width: 130px;" class="center">Thuế VAT (%)</th>
                                    <th style="width: 200px;" class="right">Thành tiền (VND)</th>
                                    <th style="width: 180px;">Ghi chú</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    if (quotationItems == null || quotationItems.isEmpty()) {
                                %>
                                <tr>
                                    <td colspan="9">
                                        <div class="text-center py-5 text-muted">
                                            <i class="fa-solid fa-circle-exclamation mb-2" style="font-size: 2rem; color: #94a3b8;"></i>
                                            <p class="fw-bold mb-1">Không có chi tiết vật tư báo giá</p>
                                        </div>
                                    </td>
                                </tr>
                                <%
                                    } else {
                                        int stt = 1;
                                        for (Map<String, Object> item : quotationItems) {
                                %>
                                <tr>
                                    <td class="center text-muted"><%= stt++ %></td>
                                    <td class="text-secondary fw-semibold"><%= item.get("material_code") %></td>
                                    <td class="fw-semibold text-dark"><%= item.get("material_name") %></td>
                                    <td class="center fw-bold text-dark font-mono">
                                        <fmt:formatNumber value='<%= item.get("quantity") %>' type="number" maxFractionDigits="2" />
                                    </td>
                                    <td class="center"><span class="badge bg-light text-dark border"><%= item.get("unit") != null ? item.get("unit") : "—" %></span></td>
                                    <td class="right fw-medium font-mono text-slate">
                                        <fmt:formatNumber value='<%= item.get("unit_price") %>' type="number" maxFractionDigits="0" />
                                    </td>
                                    <td class="center font-mono">
                                        <%= item.get("tax_percent") != null ? item.get("tax_percent") + " %" : "0 %" %>
                                    </td>
                                    <td class="right fw-bold text-navy font-mono">
                                        <fmt:formatNumber value='<%= item.get("line_total") %>' type="number" maxFractionDigits="0" />
                                    </td>
                                    <td class="text-secondary" style="font-size: 0.85rem;"><%= item.get("item_note") != null ? item.get("item_note") : "—" %></td>
                                </tr>
                                <% 
                                        } 
                                    } 
                                %>
                                
                                <% if (quotationItems != null && !quotationItems.isEmpty()) { %>
                                <!-- Hàng tổng tiền chi tiết -->
                                <tr style="background-color: #f8fafc; border-top: 2px solid var(--border);">
                                    <td colspan="7" class="summary-label" style="padding: 12px 20px;">Tổng tiền hàng:</td>
                                    <td class="summary-val" style="padding: 12px 20px;">
                                        <fmt:formatNumber value="<%= totalBaseAmount %>" type="number" maxFractionDigits="0" /> đ
                                    </td>
                                    <td style="background-color: #f8fafc;"></td>
                                </tr>
                                <tr style="background-color: #f8fafc;">
                                    <td colspan="7" class="summary-label" style="padding: 8px 20px;">Tổng thuế VAT:</td>
                                    <td class="summary-val" style="color: #2563eb; padding: 8px 20px;">
                                        + <fmt:formatNumber value="<%= totalTaxAmount %>" type="number" maxFractionDigits="0" /> đ
                                    </td>
                                    <td style="background-color: #f8fafc;"></td>
                                </tr>
                                <tr style="background-color: #f1f5f9; border-top: 1.5px solid #cbd5e1; border-bottom: 2px solid #cbd5e1;">
                                    <td colspan="7" class="summary-label" style="font-size: 1.05rem; color: var(--text-navy); font-weight: 700; padding: 15px 20px;">Tổng giá trị thầu:</td>
                                    <td class="summary-val" style="font-size: 1.25rem; color: #16a34a; font-weight: 800; padding: 15px 20px;">
                                        <fmt:formatNumber value="<%= totalNetAmount %>" type="number" maxFractionDigits="0" /> đ
                                    </td>
                                    <td style="background-color: #f1f5f9;"></td>
                                </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
                <% } %>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
