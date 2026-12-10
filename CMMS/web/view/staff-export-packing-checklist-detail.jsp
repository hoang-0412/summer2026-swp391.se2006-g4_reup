<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi tiết kiểm tra đóng gói - CMMS</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-export-packing-checklist-detail.css">
    </head>
    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="content">
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-triangle-exclamation me-2"></i>
                        ${errorMessage}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <!-- Toast alert message -->
                <c:if test="${not empty sessionScope.toastMessage}">
                    <div class="alert alert-${sessionScope.toastType == 'success' ? 'success' : 'info'} alert-dismissible fade show toast-msg" role="alert">
                        <i class="fa-solid ${sessionScope.toastType == 'success' ? 'fa-circle-check' : 'fa-circle-info'} me-2"></i>
                        ${sessionScope.toastMessage}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                    <% session.removeAttribute("toastMessage"); %>
                    <% session.removeAttribute("toastType"); %>
                </c:if>

                <div class="packing-card">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <h2 class="packing-title m-0">
                            <i class="fa-solid fa-clipboard-check text-success"></i>
                            Chi tiết kiểm tra đóng gói: ${checklist.requestCode}
                        </h2>
                        <a href="staff-export-packing-checklist" class="btn btn-outline-secondary">
                            <i class="fa-solid fa-arrow-left me-2"></i>Quay lại danh sách
                        </a>
                    </div>

                    <!-- General Info (Top Header Block) -->
                    <div class="info-row mb-4">
                        <div class="info-item">
                            <div class="info-label">Mã phiếu xuất</div>
                            <div class="info-value text-primary">${checklist.requestCode}</div>
                        </div>
                        <div class="info-item">
                            <div class="info-label">Ngày xuất dự kiến</div>
                            <div class="info-value">
                                <fmt:formatDate value="${checklist.expectedExportDate}" pattern="dd/MM/yyyy" />
                            </div>
                        </div>
                        <div class="info-item">
                            <div class="info-label">Điểm đến</div>
                            <div class="info-value">${checklist.destination}</div>
                        </div>
                        <div class="info-item">
                            <div class="info-label">Người kiểm tra</div>
                            <div class="info-value">${checklist.checkedByName}</div>
                        </div>
                        <div class="info-item">
                            <div class="info-label">Trạng thái</div>
                            <div class="info-value">
                                <c:choose>
                                    <c:when test="${checklist.status == 'COMPLETED'}">
                                        <span class="badge-completed">Đã hoàn thành</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge-in-progress">Đang đóng gói</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>

                    <!-- Customer & Worker Info Grid -->
                    <div class="row g-4 mb-4">
                        <!-- Customer Info Column -->
                        <div class="col-md-6">
                            <div class="card h-100 border border-light-subtle shadow-sm rounded-3">
                                <div class="card-body p-4">
                                    <h5 class="card-title text-primary fw-bold mb-4 d-flex align-items-center info-card-header">
                                        <i class="fa-solid fa-user-tie me-2 fs-5"></i>
                                        THÔNG TIN KHÁCH HÀNG
                                    </h5>
                                    <div class="d-flex flex-column gap-3">
                                        <div class="row">
                                            <div class="col-sm-4 text-muted fw-semibold fs-7">Khách hàng:</div>
                                            <div class="col-sm-8 fw-bold text-dark fs-7">${checklist.customerName}</div>
                                        </div>
                                        <div class="row">
                                            <div class="col-sm-4 text-muted fw-semibold fs-7">Địa chỉ:</div>
                                            <div class="col-sm-8 text-secondary fs-7">${checklist.customerAddress}</div>
                                        </div>
                                        <div class="row">
                                            <div class="col-sm-4 text-muted fw-semibold fs-7">Ngày yêu cầu:</div>
                                            <div class="col-sm-8 text-secondary fs-7">
                                                <fmt:formatDate value="${checklist.requestDate}" pattern="dd/MM/yyyy" />
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        
                        <!-- Worker Info Column -->
                        <div class="col-md-6">
                            <div class="card h-100 border border-light-subtle shadow-sm rounded-3">
                                <div class="card-body p-4">
                                    <h5 class="card-title text-primary fw-bold mb-4 d-flex align-items-center info-card-header">
                                        <i class="fa-solid fa-user-gear me-2 fs-5"></i>
                                        THÔNG TIN NGƯỜI LÀM
                                    </h5>
                                    <div class="d-flex flex-column gap-3">
                                        <div class="row">
                                            <div class="col-sm-4 text-muted fw-semibold fs-7">Người thực hiện:</div>
                                            <div class="col-sm-8 fw-bold text-dark fs-7">NV Kho: ${checklist.checkedByName}</div>
                                        </div>
                                        <div class="row">
                                            <div class="col-sm-4 text-muted fw-semibold fs-7">Ngày kiểm:</div>
                                            <div class="col-sm-8 text-secondary fs-7">
                                                <fmt:formatDate value="${checklist.checkedAt}" pattern="dd/MM/yyyy" />
                                            </div>
                                        </div>
                                        <div class="row align-items-center">
                                            <div class="col-sm-4 text-muted fw-semibold fs-7">Trạng thái:</div>
                                            <div class="col-sm-8">
                                                <c:choose>
                                                    <c:when test="${checklist.status == 'COMPLETED'}">
                                                        <span class="badge-custom-completed">Đã hoàn thành</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge-custom-in-progress">Đang kiểm tra...</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Checklist items form -->
                    <form id="checklistForm" method="POST" action="staff-export-packing-checklist-detail">
                        <input type="hidden" name="checklistId" value="${checklist.packingChecklistId}" />
                        <input type="hidden" name="exportId" value="${checklist.exportId}" />
                        <input type="hidden" id="formAction" name="action" value="save" />

                        <div class="table-responsive mb-4">
                            <table class="table table-custom">
                                <thead>
                                     <tr>
                                         <th class="col-w-60px text-center">Tick</th>
                                         <th>Tên vật tư / Thiết bị</th>
                                         <th class="col-w-100px">Đơn vị</th>
                                         <th class="col-w-150px text-center">Yêu cầu xuất</th>
                                         <th class="col-w-180px text-center">Số lượng đóng gói</th>
                                         <th>Ghi chú vật tư</th>
                                     </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${details}" var="d">
                                        <tr>
                                            <td class="text-center">
                                                <input type="hidden" name="detailId" value="${d.detailId}" />
                                                <input type="checkbox" name="isChecked_${d.detailId}" value="true"
                                                       class="checkbox-custom" id="chk_${d.detailId}"
                                                       ${d.checked ? 'checked' : ''} 
                                                       ${checklist.status == 'COMPLETED' ? 'disabled' : ''}
                                                       onchange="handleTickChange(${d.detailId}, ${d.requestedQuantity})" />
                                            </td>
                                            <td>
                                                <label for="chk_${d.detailId}" class="clickable-label">
                                                    ${d.materialName}
                                                </label>
                                            </td>
                                            <td>${d.unit}</td>
                                            <td class="text-center"><strong class="text-primary">${d.requestedQuantity}</strong></td>
                                            <td class="text-center">
                                                <input type="number" name="actualPackedQuantity_${d.detailId}" 
                                                       class="form-control packed-qty-input mx-auto" 
                                                       id="qty_${d.detailId}"
                                                       value="${d.actualPackedQuantity}" min="0" max="${d.requestedQuantity}"
                                                       ${checklist.status == 'COMPLETED' ? 'disabled' : ''}
                                                       oninput="handleQuantityInput(${d.detailId}, ${d.requestedQuantity})" required />
                                            </td>
                                            <td>
                                                <input type="text" name="remarks_${d.detailId}" 
                                                       class="form-control remarks-input" 
                                                       value="${d.remarks}" placeholder="Nhập ghi chú (nếu có)..."
                                                       ${checklist.status == 'COMPLETED' ? 'readonly' : ''} />
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <!-- Checklist Note -->
                        <div class="mb-4">
                            <label for="notes" class="form-label notes-label">
                                <i class="fa-solid fa-comment-dots text-secondary me-1"></i>Ghi chú chung cho đợt kiểm tra này:
                            </label>
                            <textarea id="notes" name="notes" class="form-control" rows="3" 
                                      placeholder="Nhập ghi chú chung..." ${checklist.status == 'COMPLETED' ? 'readonly' : ''}>${checklist.notes}</textarea>
                        </div>

                        <!-- Action buttons -->
                        <div class="d-flex justify-content-end gap-3">
                            <c:if test="${checklist.status != 'COMPLETED'}">
                                <button type="button" class="btn btn-secondary-custom" onclick="submitForm('save')">
                                    <i class="fa-solid fa-floppy-disk me-2"></i>Lưu nháp
                                </button>
                                <button type="button" class="btn btn-success-custom" onclick="submitForm('complete')">
                                    <i class="fa-solid fa-circle-check me-2"></i>Hoàn thành Đóng gói
                                </button>
                            </c:if>
                            <c:if test="${checklist.status == 'COMPLETED'}">
                                <div class="alert alert-success m-0 py-2 px-3 d-flex align-items-center">
                                    <i class="fa-solid fa-circle-check fa-lg me-2"></i>
                                    <strong>Đã đóng gói hoàn tất. Bản ghi này hiện ở trạng thái chỉ đọc.</strong>
                                </div>
                            </c:if>
                        </div>
                    </form>
                </div>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/staff-export-packing-checklist-detail.js"></script>
    </body>
</html>
