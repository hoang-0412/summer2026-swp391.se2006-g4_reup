<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ page import="model.RFQ" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    RFQ rfq = (RFQ) request.getAttribute("rfq");
    List<Map<String, Object>> rfqItems = (List<Map<String, Object>>) request.getAttribute("rfqItems");
    String errorMsg = (String) request.getAttribute("errorMsg");
    SimpleDateFormat sdfShort = new SimpleDateFormat("dd/MM/yyyy");
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Lập Báo Giá Vật Tư</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-rfq-list.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-submit-quotation.css">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/flatpickr/dist/flatpickr.min.css">
    </head>
    <body>

        <jsp:include page="/components/header.jsp" />

        <div class="rfq-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="rfq-main">
                <nav class="rfq-breadcrumb">
                    <a href="${pageContext.request.contextPath}/dashboard"><i class="fa-solid fa-house-chimney"></i> Dashboard</a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <a href="${pageContext.request.contextPath}/supplier-rfq">Yêu Cầu Báo Giá</a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <a href="${pageContext.request.contextPath}/supplier-rfq-detail?id=<%= rfq.getRfqId() %>">Chi Tiết Phiếu</a>
                    <span class="separator"><i class="fa-solid fa-chevron-right"></i></span>
                    <span>Lập Báo Giá</span>
                </nav>

                <div class="rfq-page-header">
                    <h1 class="rfq-title">
                        <i class="fa-solid fa-file-signature me-2" style="color:#10b981;font-size:1.5rem;"></i>
                        Khai Báo Giá Sản Phẩm
                    </h1>
                </div>

                <% if (errorMsg != null && !errorMsg.isEmpty()) { %>
                <div class="alert alert-danger"><%= errorMsg %></div>
                <% } %>

                <% if (rfq != null) { %>
                <form action="${pageContext.request.contextPath}/supplier-rfq-submit-quotation" method="post" id="quotationForm">
                    <input type="hidden" name="rfqId" value="<%= rfq.getRfqId() %>">

                    <div class="quote-summary-card mb-4 p-3 bg-white border" style="border-radius: 8px;">
                        <div class="row text-secondary align-items-center" style="font-size: 0.9rem;">
                            <div class="col-md-3">Mã yêu cầu: <strong class="text-dark">#<%= rfq.getRfqCode() %></strong></div>
                            <div class="col-md-3">Người yêu cầu: <strong class="text-dark"><%= rfq.getManagerName() %></strong></div>
                            <div class="col-md-3">Loại giá: <strong class="text-success"><%= rfq.getPricingType() != null ? rfq.getPricingType() : "Giá chưa bao gồm VAT" %></strong></div>
                            <div class="col-md-3 text-end">Hạn chót nộp: <strong class="text-danger"><%= rfq.getDeadlineDate() != null ? sdfShort.format(rfq.getDeadlineDate()) : "—" %></strong></div>
                        </div>
                    </div>

                    <div class="rfq-card mb-4">
                        <div class="p-3 border-bottom bg-light fw-bold text-dark"><i class="fa-solid fa-list-check me-1"></i> Đơn giá chi tiết từng vật tư</div>
                        <div class="rfq-table-container">
                            <table class="rfq-table" id="submitQuoteTable">
                                <thead>
                                    <tr>
                                        <th style="width: 50px;" class="center">STT</th>
                                        <th style="width: 130px;">Mã vật tư</th>
                                        <th>Tên vật tư / Quy cách</th>
                                        <th style="width: 90px;" class="center">Số lượng</th>
                                        <th style="width: 80px;">ĐVT</th>
                                        <th style="width: 90px;" class="center">Thuế VAT</th>
                                        <th style="width: 180px;">Đơn giá dự thầu (VND)</th>
                                        <th style="width: 170px;">Thành tiền</th>
                                        <th>Ghi chú sản phẩm</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        if (rfqItems == null || rfqItems.isEmpty()) {
                                    %>
                                    <tr>
                                        <td colspan="9">
                                            <div class="text-center py-5 text-muted">
                                                <i class="fa-solid fa-triangle-exclamation mb-2" style="font-size: 2rem; color: #f59e0b;"></i>
                                                <p class="fw-bold mb-1">Không có danh mục vật tư yêu cầu</p>
                                            </div>
                                        </td>
                                    </tr>
                                    <%
                                        } else {
                                            int stt = 1;
                                            for (Map<String, Object> item : rfqItems) {
                                                int qty = (item.get("quantity") != null) ? (int) item.get("quantity") : 0;
                                        
                                                String mCode = (item.get("material_code") != null) ? item.get("material_code").toString() : "";
                                                if (mCode.isEmpty() && item.get("materialCode") != null) {
                                                    mCode = item.get("materialCode").toString();
                                                }
                                        
                                                String mName = (item.get("material_name") != null) ? item.get("material_name").toString() : "Vật tư";
                                                if (mName.equals("Vật tư") && item.get("materialName") != null) {
                                                    mName = item.get("materialName").toString();
                                                }
                                        
                                                String unitStr = (item.get("unit") != null) ? item.get("unit").toString() : "—";
                                                String itemNote = (item.get("item_note") != null) ? item.get("item_note").toString() : "";
                                                Object taxVal = item.get("tax_vat");
                                                double vatRate = (taxVal != null) ? Double.parseDouble(taxVal.toString()) : 10.0;
                                    %>
                                    <tr class="material-row" data-qty="<%= qty %>" data-vat="<%= vatRate %>">
                                        <td class="center text-muted"><%= stt++ %></td>
                                        <td class="text-secondary fw-medium"><%= mCode %></td>
                                        <td class="fw-semibold text-dark"><%= mName %></td>
                                        <td class="center fw-bold text-dark font-mono"><%= qty %></td>
                                        <td><span class="badge bg-light text-dark border"><%= unitStr %></span></td>
                                        <td class="center">
                                            <span class="badge bg-success bg-opacity-10 text-success border border-success border-opacity-25 px-2 py-1">
                                                <%= (int) vatRate %>%
                                            </span>
                                        </td>
                                        <td>
                                            <input type="number" name="price_<%= mCode %>" 
                                                   class="form-control price-input" placeholder="Nhập giá..." 
                                                   min="0" required style="border-radius:6px; font-weight:600;">
                                        </td>
                                        <td>
                                            <span class="row-total-text fw-bold text-secondary font-mono">0 đ</span>
                                        </td>
                                        <td>
                                            <input type="text" name="note_<%= mCode %>" 
                                                   class="form-control form-control-sm" placeholder="Ghi chú sản phẩm..." value="<%= itemNote %>">
                                        </td>
                                    </tr>
                                    <% 
                                            } 
                                        } 
                                    %>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="row">
                        <div class="col-md-6 mb-4">
                            <div class="rfq-card p-3 h-100">
                                <h5 class="fw-bold text-dark border-bottom pb-2 mb-3" style="font-size:1rem;"><i class="fa-solid fa-truck-ramp-box me-1"></i> Điều kiện thương mại</h5>
                                 <div class="mb-3">
                                     <label class="form-label fw-semibold text-secondary">Thời gian bàn giao dự kiến:</label>
                                     <div class="input-group">
                                          <input type="text" id="deliveryDateSelector" class="form-control bg-white" style="border-radius: 6px 0 0 6px;" placeholder="Chọn ngày" readonly required>
                                         <button class="btn btn-outline-secondary" type="button" id="calendarBtn" style="border-radius: 0 6px 6px 0; border-color: #ced4da; background-color: #f8f9fa;">
                                             <i class="fa-regular fa-calendar-days text-secondary"></i>
                                         </button>
                                     </div>
                                     <input type="hidden" name="deliveryLeadTime" id="deliveryLeadTime" required>
                                     <span id="deliveryCalculationPreview" class="text-success fw-semibold mt-2" style="font-size: 0.85rem; display: none;"></span>
                                 </div>
                                <div class="mb-2">
                                    <label class="form-label fw-semibold text-secondary">Hình thức thanh toán:</label>
                                    <select id="paymentTermsSelect" name="paymentTerms" class="form-select" style="border-radius:6px;" onchange="handlePaymentTermsChange(this)">
                                        <option value="CASH" selected>Thanh toán bằng tiền mặt khi nhận hàng</option>
                                        <option value="OTHER">Khác</option>
                                    </select>
                                    <input type="text" id="paymentTermsCustomInput" name="paymentTermsCustom"
                                           class="form-control mt-2" placeholder="Nhập hình thức thanh toán..."
                                           style="display:none; border-radius:6px;">
                                </div>
                            </div>
                        </div>
                        <div class="col-md-6 mb-4">
                            <div class="rfq-card p-3 h-100 d-flex flex-column justify-content-between">
                                <div>
                                    <h5 class="fw-bold text-dark border-bottom pb-2 mb-3" style="font-size:1rem;"><i class="fa-solid fa-calculator me-1"></i> Giá trị tổng hợp báo giá</h5>
                                    
                                    <input type="hidden" id="isVatIncluded" value="<%= "Giá đã bao gồm VAT".equalsIgnoreCase(rfq.getPricingType()) ? "true" : "false" %>">
                                    
                                    <div class="p-3 bg-light rounded mb-3">
                                        <% if ("Giá đã bao gồm VAT".equalsIgnoreCase(rfq.getPricingType())) { %>
                                        <div class="d-flex justify-content-between text-secondary mb-1" style="font-size: 0.9rem;">
                                            <span>Tiền hàng (chưa VAT):</span>
                                            <strong id="netTotalText" class="text-dark font-mono">0 đ</strong>
                                        </div>
                                        <div class="d-flex justify-content-between text-secondary mb-2 pb-2 border-bottom" style="font-size: 0.9rem;">
                                            <span>Tiền thuế VAT:</span>
                                            <strong id="vatTotalText" class="text-success font-mono">0 đ</strong>
                                        </div>
                                        <% } %>
                                        <div class="d-flex justify-content-between align-items-center">
                                            <span class="text-secondary fw-bold" style="font-size:0.85rem;">TỔNG CHI PHÍ BÁO GIÁ <%= "Giá đã bao gồm VAT".equalsIgnoreCase(rfq.getPricingType()) ? "(ĐÃ GỒM VAT)" : "DỰ KIẾN" %>:</span>
                                            <strong id="grandTotalText" class="text-success font-mono" style="font-size:1.6rem;">0 đ</strong>
                                        </div>
                                    </div>
                                </div>
                                <div class="mb-2">
                                    <label class="form-label fw-semibold text-secondary">Ý kiến/Phản hồi gửi Manager:</label>
                                    <textarea name="overallNote" class="form-control" rows="2" placeholder="Cam kết chất lượng hoặc giảm giá..." style="border-radius:6px;"></textarea>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="d-flex justify-content-end gap-2 mt-2">
                        <button type="button" class="rfq-action-btn btn-back bg-white text-dark border" data-bs-toggle="modal" data-bs-target="#cancelModal">Hủy bỏ</button>
                        <button type="button" id="submitQuoteBtn" class="rfq-action-btn text-white" style="background-color: #10b981;" <%= (rfqItems == null || rfqItems.isEmpty()) ? "disabled" : "" %>>Nộp báo giá chính thức</button>
                    </div>
                </form>
                <% } %>
            </main>
        </div>

        <!-- Modal Xác Nhận Hủy Báo Giá -->
        <div class="modal fade" id="cancelModal" tabindex="-1" aria-labelledby="cancelModalLabel" aria-hidden="true">
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
              <div class="modal-header">
                <h5 class="modal-title fw-bold text-dark" id="cancelModalLabel">Xác nhận hủy</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
              </div>
              <div class="modal-body text-start">
                <p class="text-dark fw-medium mb-0">Bạn chắc chắn muốn hủy báo giá?</p>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" style="min-width: 80px;">Không</button>
                <a href="${pageContext.request.contextPath}/supplier-rfq-detail?id=<%= rfq != null ? rfq.getRfqId() : "" %>" class="btn btn-danger text-white text-decoration-none" style="min-width: 80px;">Có</a>
              </div>
            </div>
          </div>
        </div>

        <!-- Modal Xác Nhận Gửi Báo Giá -->
        <div class="modal fade" id="confirmSubmitModal" tabindex="-1" aria-labelledby="confirmSubmitModalLabel" aria-hidden="true">
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
              <div class="modal-header">
                <h5 class="modal-title fw-bold text-dark" id="confirmSubmitModalLabel">Xác nhận gửi</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
              </div>
              <div class="modal-body text-start">
                <p class="text-dark fw-medium mb-0">Lập tức gửi báo giá?</p>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" style="min-width: 140px;">Tiếp tục chỉnh sửa</button>
                <button type="button" class="btn btn-success text-white" id="confirmSubmitBtn" style="min-width: 140px; background-color: #10b981; border-color: #10b981;">Báo giá ngay</button>
              </div>
            </div>
          </div>
        </div>

        <jsp:include page="/components/footer.jsp" />
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/flatpickr"></script>
        <script src="${pageContext.request.contextPath}/js/supplier-submit-quotation.js"></script>
    </body>
</html>