<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Chi Tiết Báo Cáo Kiểm Kê</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-import-audit-detail.css">
    </head>
    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>
            
            <main class="audit-content">
                <c:set var="isEditable" value="${receipt.status == 'PENDING' && receipt.poStatus == 'ARRIVED'}" />

                <!-- Error feedback -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger alert-dismissible fade show shadow-sm mb-4" role="alert">
                        <i class="fa-solid fa-triangle-exclamation me-2"></i> ${error}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <header class="audit-detail-header">
                    <div class="header-title-area">
                        <a href="${pageContext.request.contextPath}/staff-import-audit-report" class="btn-back">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                        <h1>Chi Tiết Báo Cáo Kiểm Kê</h1>
                        <span class="status-badge status-${receipt.status}">
                            <c:choose>
                                <c:when test="${receipt.status == 'PENDING'}">Chưa báo cáo</c:when>
                                <c:when test="${receipt.status == 'APPROVED'}">Đã báo cáo</c:when>
                                <c:when test="${receipt.status == 'REJECTED'}">Đã từ chối</c:when>
                                <c:otherwise>${receipt.status}</c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                </header>

                <!-- Rejection Alert Box (if status is REJECTED) -->
                <c:if test="${receipt.status == 'REJECTED' && not empty receipt.reject_reason}">
                    <div class="reject-box shadow-sm">
                        <h4><i class="fa-solid fa-circle-xmark"></i> Lý do từ chối kiểm kho từ quản lý:</h4>
                        <p class="mb-0 fs-5 fw-semibold">${receipt.reject_reason}</p>
                    </div>
                </c:if>

                <!-- Info Cards Section -->
                <section class="info-card-grid">
                    <!-- Import Receipt Information -->
                    <div class="info-card">
                        <div class="info-card-title">
                            <i class="fa-solid fa-file-invoice"></i> Thông tin phiếu nhập kho
                        </div>
                        <div class="info-grid">
                            <div class="info-label">Mã phiếu:</div>
                            <div class="info-value text-primary">IR-${receipt.receipt_id}</div>
                            
                            <div class="info-label">Ngày nhận hàng:</div>
                            <div class="info-value">
                                <fmt:formatDate value="${receipt.receipt_date}" pattern="dd/MM/yyyy HH:mm"/>
                            </div>
                            
                            <div class="info-label">Người kiểm kho:</div>
                            <div class="info-value">${receipt.account_owner_name}</div>
                            
                            <c:if test="${not empty receipt.image_url}">
                                <div class="info-label">Ảnh chứng từ:</div>
                                <div class="info-value">
                                    <a href="${receipt.image_url}" target="_blank" class="btn btn-sm btn-outline-primary py-0 px-2">
                                        <i class="fa-solid fa-image me-1"></i> Xem ảnh đính kèm
                                    </a>
                                </div>
                            </c:if>
                        </div>
                    </div>

                    <!-- PO Information -->
                    <div class="info-card">
                        <div class="info-card-title">
                            <i class="fa-solid fa-receipt"></i> Đơn mua hàng đối chiếu
                        </div>
                        <div class="info-grid">
                            <div class="info-label">Mã đơn hàng:</div>
                            <div class="info-value text-success">PO-${receipt.po_id}</div>
                            
                            <div class="info-label">Nhà cung cấp:</div>
                            <div class="info-value">${receipt.supplier_name}</div>
                            
                            <div class="info-label">Đơn vị tiền tệ:</div>
                            <div class="info-value text-uppercase">${receipt.currency_unit}</div>
                            
                            <div class="info-label">Số mặt hàng:</div>
                            <div class="info-value">${receipt.totalItems} loại vật tư</div>
                        </div>
                    </div>
                </section>

                <!-- Stats summary dashboard -->
                <section class="stats-bar">
                    <div class="stat-item">
                        <div class="stat-icon blue">
                            <i class="fa-solid fa-cubes"></i>
                        </div>
                        <div class="stat-info">
                            <span class="stat-label">Loại Vật Tư</span>
                            <span class="stat-value">${receipt.totalItems}</span>
                        </div>
                    </div>

                    <div class="stat-item">
                        <div class="stat-icon indigo">
                            <i class="fa-solid fa-cart-shopping"></i>
                        </div>
                        <div class="stat-info">
                            <span class="stat-label">Tổng số lượng theo đơn hàng</span>
                            <span class="stat-value" id="total-po-qty">0</span>
                        </div>
                    </div>

                    <div class="stat-item">
                        <div class="stat-icon green">
                            <i class="fa-solid fa-boxes-stacked"></i>
                        </div>
                        <div class="stat-info">
                            <span class="stat-label">Tổng số lượng thực nhận</span>
                            <span class="stat-value" id="total-received-qty">0</span>
                        </div>
                    </div>

                    <div class="stat-item">
                        <div class="stat-icon blue">
                            <i class="fa-solid fa-scale-balanced"></i>
                        </div>
                        <div class="stat-info">
                            <span class="stat-label">Chênh Lệch Thừa/Thiếu</span>
                            <span class="stat-value" id="total-diff-qty">0</span>
                        </div>
                    </div>
                </section>

                <!-- Interactive Comparison Form -->
                <form id="audit-detail-form" action="${pageContext.request.contextPath}/staff-import-audit-detail" method="POST">
                    <input type="hidden" name="receiptId" value="${receipt.receipt_id}">

                    <section class="detail-card">
                        <div class="detail-card-header">
                            <h2>
                                <i class="fa-solid fa-list-check text-primary"></i>
                                Bảng đối soát chi tiết vật tư
                            </h2>
                        </div>

                        <div class="detail-table-responsive">
                            <table class="detail-table">
                                <thead>
                                    <tr>
                                        <th class="text-center col-w-5p">STT</th>
                                        <th class="col-w-12p">Mã vật tư</th>
                                        <th class="col-w-25p">Tên vật tư</th>
                                        <th class="text-center col-w-8p">Đơn vị</th>
                                        <th class="text-end col-w-12p">Đơn giá</th>
                                        <th class="text-end col-w-10p">Số lượng theo đơn hàng</th>
                                        <th class="text-center col-w-12p">Số lượng thực nhận</th>
                                        <th class="text-center col-w-12p">Chênh lệch</th>
                                        <th class="text-center col-w-15p">Chất lượng</th>
                                        <th class="col-w-20p">Ghi chú chất lượng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="item" items="${receipt.items}" varStatus="loop">
                                        <tr>
                                            <td class="text-center font-monospace">${loop.index + 1}</td>
                                            <td class="font-monospace fw-semibold">${item.material_code}</td>
                                            <td>
                                                <div class="fw-semibold text-dark">${item.material_name}</div>
                                            </td>
                                            <td class="text-center"><span class="badge bg-light text-secondary border px-2 py-1">${item.unit}</span></td>
                                            <td class="text-end font-monospace">
                                                <fmt:formatNumber value="${item.unit_price}" pattern="#,##0" />
                                            </td>
                                            <td class="text-end font-monospace fw-bold text-secondary">
                                                <fmt:formatNumber value="${item.po_quantity}" pattern="#,##0" />
                                            </td>
                                            <td class="text-center">
                                                <!-- Hidden element containing ID to map back to list in doPost -->
                                                <input type="hidden" name="receiptItemId" value="${item.receipt_item_id}">
                                                
                                                <c:choose>
                                                    <c:when test="${isEditable}">
                                                        <input type="number" 
                                                               name="quantityReceived" 
                                                               class="qty-input" 
                                                               value="${item.quantity_received}" 
                                                               min="0" 
                                                               step="1"
                                                               required
                                                               data-po-qty="${item.po_quantity}">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <input type="number" 
                                                               name="quantityReceived" 
                                                               class="qty-input" 
                                                               value="${item.quantity_received}" 
                                                               disabled
                                                               data-po-qty="${item.po_quantity}">
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center diff-col font-monospace">
                                                <!-- Populated dynamically via JS -->
                                                <span class="badge-diff none">0</span>
                                            </td>
                                            <td class="text-center">
                                                <c:choose>
                                                    <c:when test="${isEditable}">
                                                        <select name="qualityStatus" class="quality-select">
                                                            <option value="GOOD" ${item.quality_status == 'GOOD' ? 'selected' : ''}>Tốt</option>
                                                            <option value="POOR" ${item.quality_status == 'POOR' ? 'selected' : ''}>Kém</option>
                                                            <option value="DAMAGED" ${item.quality_status == 'DAMAGED' ? 'selected' : ''}>Không thể sử dụng</option>
                                                        </select>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge-quality ${item.quality_status}">
                                                            <c:choose>
                                                                <c:when test="${item.quality_status == 'GOOD'}">Tốt</c:when>
                                                                <c:when test="${item.quality_status == 'POOR'}">Kém</c:when>
                                                                <c:when test="${item.quality_status == 'DAMAGED'}">Không thể sử dụng</c:when>
                                                                <c:otherwise>${item.quality_status}</c:otherwise>
                                                            </c:choose>
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${isEditable}">
                                                        <input type="text" 
                                                               name="qualityNote" 
                                                               class="quality-note-input" 
                                                               value="${item.quality_note}" 
                                                               placeholder="Ghi chú lỗi, móp méo...">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <input type="text" 
                                                               name="qualityNote" 
                                                               class="quality-note-input" 
                                                               value="${item.quality_note}" 
                                                               disabled>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </section>

                    <!-- General Note Section -->
                    <section class="general-note-card">
                        <h3><i class="fa-solid fa-comment-dots text-primary"></i> Ghi chú tổng hợp</h3>
                        <c:choose>
                            <c:when test="${isEditable}">
                                <textarea id="note" 
                                          name="note" 
                                          class="general-note-textarea" 
                                          placeholder="Nhập ý kiến">${receipt.note}</textarea>
                            </c:when>
                            <c:otherwise>
                                <textarea id="note" 
                                          name="note" 
                                          class="general-note-textarea" 
                                          disabled>${receipt.note}</textarea>
                            </c:otherwise>
                        </c:choose>
                    </section>

                    <!-- Form actions -->
                    <c:if test="${isEditable}">
                        <div class="action-row">
                            <button type="submit" name="action" value="draft" class="btn-action draft">
                                <i class="fa-solid fa-floppy-disk"></i> Lưu bản nháp
                            </button>
                            <button type="submit" name="action" value="confirm" class="btn-action confirm">
                                <i class="fa-solid fa-circle-check"></i> Xác nhận hoàn thành báo cáo
                            </button>
                        </div>
                    </c:if>
                </form>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/staff-import-audit-detail.js"></script>
    </body>
</html>
