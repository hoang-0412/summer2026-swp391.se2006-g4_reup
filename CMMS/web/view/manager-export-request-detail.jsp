<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Chi Tiết Yêu Cầu Xuất Kho</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard.css">
        <style>
            .col-w-30 {
                width: 25%;
            }
        </style>
    </head>

    <body>

        <!-- Header -->
        <jsp:include page="/components/header.jsp"/>

        <div class="dashboard-wrapper">

            <!-- Sidebar -->
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <!-- Main content -->
            <main class="content">

                <!-- Back button and Page Title -->
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <div>
                                    <h1 class="page-main-title m-0" style="font-size: 1.75rem; font-weight: 700; color: #0f172a;">Chi Tiết Yêu Cầu Xuất Kho</h1>
                                    <div class="breadcrumbs-text text-muted" style="font-size: 0.9rem;">Xuất kho &gt; Chi tiết</div>
                                </div>
                                <a href="${pageContext.request.contextPath}/manager-export" class="btn btn-outline-secondary btn-sm">
                                    <i class="fa-solid fa-arrow-left me-1"></i> Quay lại danh sách
                                </a>
                            </div>

                            <c:if test="${param.error == 'emptyReason'}">
                                <div class="alert alert-danger alert-dismissible fade show mb-3" role="alert">
                                    <i class="fa-solid fa-triangle-exclamation me-2"></i>Vui lòng nhập lý do từ chối trước khi thực hiện.
                                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                                </div>
                            </c:if>

                            <!-- Main Card -->
                            <div class="card shadow-sm border-0 mb-4">
                                <div class="card-header custom-card-header text-white py-3" style="background-color: #0d2a4d;">
                                    <h4 class="mb-0 fs-5 fw-bold"><i class="fa-solid fa-file-lines me-2"></i>YÊU CẦU XUẤT KHO CHI TIẾT - ${exportRequest.requestCode}</h4>
                                </div>

                                <div class="card-body p-4">

                                    <!-- Alert if REJECTED -->
                                    <c:if test="${exportRequest.status == 'REJECTED'}">
                                        <div class="alert alert-danger shadow-sm border-danger border-start border-4 mb-4 p-3">
                                            <h6 class="alert-heading fw-bold mb-2">
                                                <i class="fa-solid fa-circle-xmark me-2"></i>Thông Tin Từ Chối
                                            </h6>
                                            <p class="mb-1"><strong>Lý do từ chối:</strong> <c:out value="${not empty exportRequest.reviewNote ? exportRequest.reviewNote : 'Không có ghi chú'}"/></p>
                                            <c:if test="${not empty exportRequest.reviewedByName}">
                                                <small class="text-muted">Người xử lý: <strong>${exportRequest.reviewedByName}</strong>
                                                <c:if test="${not empty exportRequest.reviewedAt}">
                                                    - <fmt:formatDate value="${exportRequest.reviewedAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                </c:if>
                                                </small>
                                            </c:if>
                                        </div>
                                    </c:if>

                                    <!-- Thông tin chung -->
                                    <h5 class="mb-3 fw-bold text-dark"><i class="fa-solid fa-circle-info text-primary me-2"></i>Thông tin yêu cầu</h5>
                                    <div class="table-responsive shadow-sm rounded mb-4">
                                        <table class="table table-bordered table-striped align-middle mb-0">
                                            <tbody>
                                                <tr>
                                                    <th class="bg-light col-w-30">Mã yêu cầu</th>
                                                    <td class="fw-bold text-primary">${exportRequest.requestCode}</td>
                                                </tr>
                                                <tr>
                                                    <th class="bg-light">Khách hàng</th>
                                                    <td><c:out value="${exportRequest.customerName}"/></td>
                                                </tr>
                                                <tr>
                                                    <th class="bg-light">Người tạo yêu cầu</th>
                                                    <td><c:out value="${exportRequest.requestedByName}"/></td>
                                                </tr>
                                                <tr>
                                                    <th class="bg-light">Trạng thái</th>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${exportRequest.status == 'PENDING' || exportRequest.status == 'Pending'}">
                                                                <span class="status-badge status-pending">Chờ duyệt</span>
                                                            </c:when>
                                                            <c:when test="${exportRequest.status == 'APPROVED' || exportRequest.status == 'Approved'}">
                                                                <span class="status-badge status-approved">Đã duyệt</span>
                                                            </c:when>
                                                            <c:when test="${exportRequest.status == 'REJECTED' || exportRequest.status == 'Rejected'}">
                                                                <span class="status-badge status-rejected">Từ chối</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="status-badge status-default">${exportRequest.status}</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <th class="bg-light">Ngày yêu cầu</th>
                                                    <td><fmt:formatDate value="${exportRequest.requestDate}" pattern="dd/MM/yyyy" /></td>
                                                </tr>
                                                <tr>
                                                    <th class="bg-light">Ngày tạo phiếu</th>
                                                    <td><fmt:formatDate value="${exportRequest.createdAt}" pattern="dd/MM/yyyy HH:mm" /></td>
                                                </tr>
                                                <tr>
                                                    <th class="bg-light">Mục đích xuất</th>
                                                    <td><c:out value="${not empty exportRequest.purpose ? exportRequest.purpose : '-'}"/></td>
                                                </tr>
                                            </tbody>
                                        </table>
                                    </div>

                                    <!-- Danh sách vật tư -->
                                    <h5 class="mb-3 mt-4 fw-bold text-dark d-flex justify-content-between align-items-center">
                                        <span><i class="fa-solid fa-boxes-stacked text-primary me-2"></i>Danh sách vật tư yêu cầu</span>
                                        <span class="badge bg-primary rounded-pill">${items.size()} vật tư</span>
                                    </h5>
                                    <div class="table-responsive shadow-sm rounded mb-4">
                                        <table class="table table-hover table-bordered align-middle text-center mb-0">
                                            <thead class="bg-cmms-header text-white">
                                                <tr>
                                                    <th>STT</th>
                                                    <th>MÃ VẬT TƯ</th>
                                                    <th>TÊN VẬT TƯ</th>
                                                    <th>SỐ LƯỢNG YÊU CẦU</th>
                                                    <th>ĐƠN VỊ</th>
                                                    <th>TỒN KHO HIỆN TẠI</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:choose>
                                                    <c:when test="${empty items}">
                                                        <tr>
                                                            <td colspan="6" class="text-center text-muted p-4">Không có dữ liệu vật tư cho yêu cầu này.</td>
                                                        </tr>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:forEach var="item" items="${items}" varStatus="loop">
                                                            <tr>
                                                                <td>${loop.index + 1}</td>
                                                                <td class="fw-bold">${item.materialCode}</td>
                                                                <td class="text-start ps-3"><c:out value="${item.materialName}"/></td>
                                                                <td class="fw-bold text-primary">${item.quantity}</td>
                                                                <td>${item.unit}</td>
                                                                <td>
                                                                    <span class="badge ${item.currentQuantity >= item.quantity ? 'bg-success-subtle text-success border border-success' : 'bg-danger-subtle text-danger border border-danger'} px-2 py-1 fs-6">
                                                                        ${item.currentQuantity} ${item.unit}
                                                                    </span>
                                                                </td>
                                                            </tr>
                                                        </c:forEach>
                                                    </c:otherwise>
                                                </c:choose>
                                            </tbody>
                                        </table>
                                    </div>

                                    <!-- Panel Phê duyệt / Từ chối (Nếu PENDING) -->
                                    <c:if test="${exportRequest.status == 'PENDING'}">
                                        <div class="card p-3 bg-light border mt-4">
                                            <h5 class="fw-bold text-dark mb-3"><i class="fa-solid fa-user-check text-primary me-2"></i>Xử lý phê duyệt / từ chối</h5>
                                            <form id="processForm" method="post" action="${pageContext.request.contextPath}/manager-export">
                                                <input type="hidden" name="id" value="${exportRequest.exportId}"/>
                                                <input type="hidden" name="action" id="actionInput" value=""/>

                                                <div class="mb-3">
                                                    <label for="reviewNote" class="form-label text-secondary fw-semibold small">Ghi chú / Lý do từ chối (bắt buộc nhập nếu từ chối):</label>
                                                    <textarea name="reviewNote" id="reviewNote" class="form-control form-control-sm" rows="2" placeholder="Nhập ghi chú hoặc lý do từ chối..." oninput="document.getElementById('reasonErrorAlert').classList.add('d-none');"></textarea>
                                                    <div id="reasonErrorAlert" class="text-danger small mt-1.5 d-none fw-semibold">
                                                        <i class="fa-solid fa-circle-exclamation me-1"></i>Vui lòng không để trống!
                                                    </div>
                                                </div>

                                                <div class="d-flex justify-content-end gap-2">
                                                    <button type="button" class="btn btn-danger btn-sm px-4 fw-bold py-2" style="min-width: 170px;" onclick="handleReject()">
                                                        <i class="fa-solid fa-xmark me-1"></i> Từ chối yêu cầu
                                                    </button>
                                                    <button type="button" class="btn btn-success btn-sm px-4 fw-bold py-2" style="min-width: 170px;" onclick="handleApprove()">
                                                        <i class="fa-solid fa-check me-1"></i> Phê duyệt yêu cầu
                                                    </button>
                                                </div>
                                            </form>
                                        </div>

                                        <!-- Bootstrap 5 Confirmation Modal -->
                                        <div class="modal fade" id="confirmActionModal" tabindex="-1" aria-labelledby="confirmActionModalLabel" aria-hidden="true">
                                            <div class="modal-dialog modal-dialog-centered">
                                                <div class="modal-content border-0 shadow">
                                                    <div class="modal-header border-0 pb-0" id="confirmModalHeader">
                                                        <h5 class="modal-title fw-bold" id="confirmActionModalLabel">
                                                            <i class="fa-solid fa-circle-question me-2 text-primary" id="confirmModalIcon"></i>
                                                            <span id="confirmModalTitle">Xác Nhận</span>
                                                        </h5>
                                                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                                                    </div>
                                                    <div class="modal-body py-4 fs-6 text-dark" id="confirmModalBody">
                                                        Bạn có chắc chắn muốn thực hiện thao tác này?
                                                    </div>
                                                    <div class="modal-footer border-0 pt-0">
                                                        <button type="button" class="btn btn-secondary btn-sm px-4 fw-medium" data-bs-dismiss="modal">
                                                            Hủy bỏ
                                                        </button>
                                                        <button type="button" class="btn btn-primary btn-sm px-4 fw-bold" id="confirmModalSubmitBtn" onclick="submitConfirmedAction()">
                                                            Đồng ý
                                                        </button>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <script>
                                            var pendingAction = '';

                                            function handleReject() {
                                                var noteInput = document.getElementById('reviewNote');
                                                var errorAlert = document.getElementById('reasonErrorAlert');
                                                var note = noteInput ? noteInput.value.trim() : '';

                                                if (!note) {
                                                    if (errorAlert) {
                                                        errorAlert.classList.remove('d-none');
                                                    }
                                                    noteInput.focus();
                                                    return false;
                                                }

                                                if (errorAlert) {
                                                    errorAlert.classList.add('d-none');
                                                }

                                                pendingAction = 'reject';
                                                document.getElementById('confirmModalTitle').innerText = 'Xác Nhận Từ Chối';
                                                document.getElementById('confirmModalIcon').className = 'fa-solid fa-triangle-exclamation me-2 text-danger';
                                                document.getElementById('confirmModalBody').innerHTML = 'Bạn có chắc chắn muốn <strong class="text-danger">TỪ CHỐI</strong> yêu cầu xuất kho <strong class="text-primary">${exportRequest.requestCode}</strong> không?';
                                                
                                                var submitBtn = document.getElementById('confirmModalSubmitBtn');
                                                submitBtn.className = 'btn btn-danger btn-sm px-4 fw-bold';
                                                submitBtn.innerHTML = '<i class="fa-solid fa-xmark me-1"></i> Từ chối';

                                                var modal = new bootstrap.Modal(document.getElementById('confirmActionModal'));
                                                modal.show();
                                            }

                                            function handleApprove() {
                                                pendingAction = 'approve';
                                                document.getElementById('confirmModalTitle').innerText = 'Xác Nhận Phê Duyệt';
                                                document.getElementById('confirmModalIcon').className = 'fa-solid fa-circle-check me-2 text-success';
                                                document.getElementById('confirmModalBody').innerHTML = 'Bạn có chắc chắn muốn <strong class="text-success">PHÊ DUYỆT</strong> yêu cầu xuất kho <strong class="text-primary">${exportRequest.requestCode}</strong> không?';
                                                
                                                var submitBtn = document.getElementById('confirmModalSubmitBtn');
                                                submitBtn.className = 'btn btn-success btn-sm px-4 fw-bold';
                                                submitBtn.innerHTML = '<i class="fa-solid fa-check me-1"></i> Phê duyệt';

                                                var modal = new bootstrap.Modal(document.getElementById('confirmActionModal'));
                                                modal.show();
                                            }

                                            function submitConfirmedAction() {
                                                if (pendingAction) {
                                                    document.getElementById('actionInput').value = pendingAction;
                                                    document.getElementById('processForm').submit();
                                                }
                                            }
                                        </script>
                                    </c:if>

                                 </div>
                            </div>

            </main>
        </div>

        <!-- Footer -->
        <jsp:include page="/components/footer.jsp"/>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    </body>

</html>
