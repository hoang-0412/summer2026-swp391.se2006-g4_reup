<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ page import="model.RFQ" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    RFQ rfq = (RFQ) request.getAttribute("rfq");
    List<Map<String, Object>> rfqItems = (List<Map<String, Object>>) request.getAttribute("rfqItems");
    String errorMsg = (String) request.getAttribute("errorMsg");

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    SimpleDateFormat sdfShort = new SimpleDateFormat("dd/MM/yyyy");
    Date today = new Date();

    String st = "WAITING_QUOTATION";
    boolean isRfqOverdue = false;
    boolean isHistory = false;

    if (rfq != null) {
        st = rfq.getStatus() != null ? rfq.getStatus().toUpperCase() : "WAITING_QUOTATION";
        
        java.util.Calendar calToday = java.util.Calendar.getInstance();
        calToday.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calToday.set(java.util.Calendar.MINUTE, 0);
        calToday.set(java.util.Calendar.SECOND, 0);
        calToday.set(java.util.Calendar.MILLISECOND, 0);
        Date todayMidnight = calToday.getTime();
        isRfqOverdue = rfq.getDeadlineDate() != null && rfq.getDeadlineDate().getTime() < todayMidnight.getTime();
        
        isHistory = "CANCELLED".equals(st) || "QUOTED".equals(st) || isRfqOverdue;
    }
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Chi Tiết Yêu Cầu Báo Giá</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-list.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-detail.css">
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
                    <% if (isHistory) { %>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <a href="${pageContext.request.contextPath}/supplier-rfq-history">Lịch sử báo giá</a>
                    <% } %>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <span>Chi Tiết Phiếu</span>
                </nav>

                <div class="rfq-page-header">
                    <div>
                        <h1 class="rfq-title">
                            <i class="fa-solid fa-circle-info me-2" style="color:#3b82f6;font-size:1.5rem;"></i>
                            CHI TIẾT YÊU CẦU BÁO GIÁ
                        </h1>
                    </div>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/<%= isHistory ? "supplier-rfq-history" : "supplier-rfq" %>" class="rfq-action-btn btn-back bg-white text-dark border text-decoration-none">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                    </div>
                </div>

                <%
                    String successMsg = (String) session.getAttribute("successMsg");
                    if (successMsg != null) {
                        session.removeAttribute("successMsg");
                    }
                %>
                <% if (successMsg != null && !successMsg.isEmpty()) { %>
                <div class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-circle-check"></i>
                    <span><%= successMsg %></span>
                </div>
                <% } %>

                <% if (errorMsg != null && !errorMsg.isEmpty()) { %>
                <div class="alert alert-danger d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-triangle-exclamation"></i>
                    <span><%= errorMsg %></span>
                </div>
                <% } %>

                <% if (rfq == null) { %>
                <div class="rfq-empty-container card p-5 text-center shadow-sm">
                    <div class="text-warning mb-3" style="font-size: 3.5rem;">
                        <i class="fa-solid fa-folder-open"></i>
                    </div>
                    <h4 class="fw-bold text-dark">Không tìm thấy dữ liệu yêu cầu</h4>
                    <p class="text-muted mb-4">
                        Hệ thống không tìm thấy nội dung chi tiết của RFQ này, hoặc tài khoản Nhà cung cấp của bạn không có quyền sở hữu dữ liệu trên.
                    </p>
                    <div>
                        <a href="${pageContext.request.contextPath}/supplier-rfq-list" class="rfq-action-btn btn-view text-decoration-none px-4">
                            Quay về danh sách
                        </a>
                    </div>
                </div>
                <% } else { 
                     // Các biến st và isRfqOverdue đã được định nghĩa ở đầu trang

                     String badgeClass, badgeText;
                     if (isRfqOverdue && !"QUOTED".equals(st)) {
                         badgeClass = "badge-cancelled";
                         badgeText = "Đã quá hạn";
                     } else {
                         switch (st) {
                             case "QUOTED":
                                 badgeClass = "badge-quoted"; badgeText = "Đã báo giá"; break;
                             case "CANCELLED":
                                 badgeClass = "badge-cancelled"; badgeText = "Đã từ chối"; break;
                             default:
                                 badgeClass = "badge-pending"; badgeText = "Chờ báo giá"; break;
                         }
                     }
                
                    String deadlineClass = "rfq-deadline-normal";
                    String deadlineStr = "—";
                    if (rfq.getDeadlineDate() != null) {
                        deadlineStr = sdfShort.format(rfq.getDeadlineDate());
                        long diff = rfq.getDeadlineDate().getTime() - today.getTime();
                        long days = diff / (1000 * 60 * 60 * 24);
                        if (diff < 0)       deadlineClass = "rfq-deadline-passed";
                        else if (days <= 3) deadlineClass = "rfq-deadline-urgent";
                    }
                %>

                <div class="rfq-card mb-4 p-4">
                    <h5 class="mb-3 fw-bold text-primary d-flex align-items-center gap-2 border-bottom pb-2">
                        <i class="fa-solid fa-file-invoice"></i> Thông tin chung yêu cầu
                    </h5>
                    <div class="info-grid">
                        <div class="info-section">
                            <div class="info-row">
                                <span class="detail-info-label">Mã RFQ:</span>
                                <span class="detail-info-value fw-bold text-primary">#<%= rfq.getRfqCode() %></span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Tiêu đề:</span>
                                <span class="detail-info-value"><%= rfq.getTitle() != null ? rfq.getTitle() : "—" %></span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Người gửi:</span>
                                <span class="detail-info-value fw-medium"><%= rfq.getManagerName() %></span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Loại giá:</span>
                                <span class="detail-info-value fw-bold text-success"><%= rfq.getPricingType() != null ? rfq.getPricingType() : "Giá chưa bao gồm VAT" %></span>
                            </div>
                        </div>
                        <div class="info-section">
                            <div class="info-row">
                                <span class="detail-info-label">Trạng thái:</span>
                                <span class="rfq-status-badge <%= badgeClass %> inline-flex">
                                    <span class="dot"></span><%= badgeText %>
                                </span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Ngày nhận:</span>
                                <span class="detail-info-value"><%= rfq.getCreatedAt() != null ? sdf.format(rfq.getCreatedAt()) : "—" %></span>
                            </div>
                            <div class="info-row">
                                <span class="detail-info-label">Hạn chót báo giá:</span>
                                <span class="<%= deadlineClass %> fw-bold">
                                    <%= deadlineStr %>
                                </span>
                            </div>
                        </div>
                    </div>

                    <% if (rfq.getDescription() != null && !rfq.getDescription().trim().isEmpty() && !rfq.getDescription().equals("—")) { %>
                    <div class="mt-3 p-3 bg-light rounded info-note-box">
                        <strong class="d-block mb-1 text-secondary" style="font-size: 0.85rem;"><i class="fa-solid fa-comment-dots"></i> Ghi chú lý do từ Quản lý:</strong>
                        <span class="text-dark" style="white-space: pre-line;"><%= rfq.getDescription() %></span>
                    </div>
                    <% } %>

                    <% if (rfq.getRejectReason() != null && !rfq.getRejectReason().trim().isEmpty() && "CANCELLED".equals(st)) { %>
                    <div class="mt-3 p-3 rounded info-note-box" style="border-left-color: #ef4444; background-color: #fef2f2;">
                        <strong class="d-block mb-1 text-danger" style="font-size: 0.85rem;"><i class="fa-solid fa-circle-xmark"></i> Lý do từ chối:</strong>
                        <span class="text-danger fw-semibold" style="white-space: pre-line;"><%= rfq.getRejectReason().trim() %></span>
                    </div>
                    <% } %>
                </div>

                <div class="rfq-card">
                    <div class="p-3 border-bottom d-flex justify-content-between align-items-center flex-wrap gap-2 bg-light table-header-rounded">
                        <h5 class="mb-0 fw-bold text-dark d-flex align-items-center gap-2" style="font-size: 1.05rem;">
                            <i class="fa-solid fa-cubes text-secondary"></i> Danh sách vật tư yêu cầu báo giá
                        </h5>
                        <span class="badge bg-primary px-2.5 py-1" style="border-radius: 6px;"><%= rfqItems != null ? rfqItems.size() : 0 %> danh mục</span>
                    </div>

                    <div class="rfq-table-container">
                        <table class="rfq-table" id="rfqDetailTable" style="table-layout: fixed; width: 100%;">
                            <thead>
                                <tr>
                                    <th style="width: 6%;" class="center">STT</th>
                                    <th style="width: 18%;">Mã vật tư</th>
                                    <th style="width: 28%;">Vật tư</th>
                                    <th style="width: 11%;" class="center">Số lượng</th>
                                    <th style="width: 11%;" class="center">Đơn vị tính</th>
                                    <th style="width: 11%;" class="center">Thuế VAT</th>
                                    <th style="width: 15%;">Ghi chú dòng mặt hàng</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    if (rfqItems == null || rfqItems.isEmpty()) {
                                %>
                                <tr>
                                    <td colspan="7" class="text-center py-4 text-muted">
                                        Không tìm thấy danh sách vật tư chi tiết đính kèm cho RFQ này.
                                    </td>
                                </tr>
                                <%
                                    } else {
                                        int stt = 1;
                                        for (Map<String, Object> item : rfqItems) {
                                %>
                                <tr class="rfq-row">
                                    <td class="center fw-semibold text-muted"><%= stt++ %></td>
                                    <td class="fw-semibold text-dark" style="white-space: nowrap;"><%= item.get("material_code") != null ? item.get("material_code") : "—" %></td>
                                    <td class="fw-semibold text-dark"><%= item.get("material_name") != null ? item.get("material_name") : "—" %></td>
                                    <td class="center fw-bold text-success" style="font-size: 1.05rem;"><%= item.get("quantity") != null ? item.get("quantity") : 0 %></td>
                                    <td class="center fw-medium text-dark"><%= item.get("unit") != null ? item.get("unit") : "—" %></td>
                                    <td class="center">
                                        <span class="badge bg-success bg-opacity-10 text-success border border-success border-opacity-25 px-2 py-1">
                                            <%= item.get("tax_vat") != null ? item.get("tax_vat") : "10" %>%
                                        </span>
                                    </td>
                                    <td class="text-muted" style="font-size: 0.9rem;"><%= item.get("item_note") != null ? item.get("item_note") : "—" %></td>
                                </tr>
                                <%
                                        }
                                    }
                                %>
                            </tbody>
                        </table>
                    </div>
                    <div class="p-3 bg-light border-top d-flex justify-content-end gap-3 table-footer-rounded">
                        <% if (("PENDING".equalsIgnoreCase(st) || "WAITING_QUOTATION".equalsIgnoreCase(st) || "SENT".equalsIgnoreCase(st)) && !isRfqOverdue) { %>
                        <button type="button" class="btn btn-outline-danger px-4 py-2 d-inline-flex align-items-center gap-2" style="font-weight: 600;" data-bs-toggle="modal" data-bs-target="#rejectModal">
                            <i class="fa-solid fa-xmark"></i> Hủy
                        </button>
                        <a href="${pageContext.request.contextPath}/supplier-rfq-submit-quotation?id=<%= rfq.getRfqId() %>" class="btn btn-success text-white text-decoration-none px-4 py-2 d-inline-flex align-items-center gap-2" style="font-weight: 600; background-color: #10b981; border-color: #10b981;">
                            <i class="fa-solid fa-file-signature"></i> Tiến hành báo giá
                        </a>
                        <% } %>
                    </div>
                </div>
                <% } %>

            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/supplier-rfq-detail.js"></script>

        <!-- Modal Hủy / Từ Chối RFQ -->
        <div class="modal fade" id="rejectModal" tabindex="-1" aria-labelledby="rejectModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <form action="${pageContext.request.contextPath}/supplier-rfq-detail" method="post" id="rejectForm">
                        <input type="hidden" name="rfqId" value="<%= rfq != null ? rfq.getRfqId() : "" %>">
                        <input type="hidden" name="action" value="reject">
                        <div class="modal-header bg-danger text-white">
                            <h5 class="modal-title fw-bold" id="rejectModalLabel">
                                <i class="fa-solid fa-circle-exclamation me-2"></i>Vui lòng nhập lý do
                            </h5>
                            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <div class="modal-body text-start p-4">
                            <div class="mb-3">
                                <label for="rejectReason" class="form-label text-dark fw-bold mb-2">
                                    Lý do hủy <span class="text-danger">*</span>
                                </label>
                                <textarea class="form-control" id="rejectReason" name="reason" rows="3" placeholder="Vui lòng nhập lý do"></textarea>
                                <div class="invalid-feedback text-danger fw-semibold mt-2" id="reasonFeedback" style="display: none; font-size: 0.875rem;">
                                    Vui lòng không bỏ trống
                                </div>
                            </div>
                        </div>
                        <div class="modal-footer bg-light">
                            <button type="button" class="btn btn-secondary px-4" data-bs-dismiss="modal">Hủy</button>
                            <button type="submit" class="btn btn-danger px-4" id="confirmRejectBtn">Xác nhận</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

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

            document.addEventListener("DOMContentLoaded", function () {
                <% if (rfq != null) { %>
                markSupplierRfqAsViewed('<%= rfq.getRfqId() %>');
                <% } %>

                var rejectForm = document.getElementById('rejectForm');
                var reasonInput = document.getElementById('rejectReason');
                var feedback = document.getElementById('reasonFeedback');

                if (rejectForm && reasonInput && feedback) {
                    rejectForm.addEventListener('submit', function (e) {
                        var reasonVal = reasonInput.value.trim();

                        if (reasonVal === "") {
                            e.preventDefault();
                            feedback.textContent = "Vui lòng không bỏ trống";
                            feedback.style.display = 'block';
                            reasonInput.classList.add('is-invalid');
                            reasonInput.focus();
                            return false;
                        } else {
                            feedback.style.display = 'none';
                            reasonInput.classList.remove('is-invalid');
                        }
                    });

                    reasonInput.addEventListener('input', function () {
                        if (reasonInput.value.trim() !== "") {
                            feedback.style.display = 'none';
                            reasonInput.classList.remove('is-invalid');
                        }
                    });
                }
            });
        </script>
    </body>
</html>