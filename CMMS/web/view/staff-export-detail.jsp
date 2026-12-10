<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chi tiết yêu cầu xuất kho | CMMS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-export-detail.css">
</head>

<body>
    <jsp:include page="/components/header.jsp" />
    <div class="dashboard-wrapper">
        <div class="sidebar-wrapper">
            <jsp:include page="/components/dashboard-sidebar.jsp" />
        </div>
        <main class="content">
            <div class="card shadow-sm">
                <div class="card-header custom-card-header">
                    <h4 class="mb-0"><i class="fa-solid fa-file-lines me-2 no-print"></i>YÊU CẦU XUẤT KHO CHI TIẾT</h4>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${req != null}">
                            <h5 class="mb-3">Thông tin yêu cầu</h5>
                            <div class="table-responsive shadow-sm rounded mb-4">
                                <table class="table table-bordered table-striped align-middle mb-0">
                                    <tbody>
                                        <tr>
                                            <th class="bg-light col-w-25">Mã yêu cầu</th>
                                            <td class="fw-bold text-primary">${req.requestCode}</td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Khách hàng nhận</th>
                                            <td><c:out value="${req.customerName}"/></td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Mục đích xuất kho</th>
                                            <td><c:out value="${req.purpose}"/></td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Trạng thái</th>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${req.status == 'PENDING' || req.status == 'Pending'}">
                                                        <span class="badge bg-warning text-dark fs-6 px-3 py-1.5">Chờ duyệt</span>
                                                    </c:when>
                                                    <c:when test="${req.status == 'APPROVED' || req.status == 'Approved'}">
                                                        <span class="badge bg-success fs-6 px-3 py-1.5">Đã duyệt</span>
                                                    </c:when>
                                                    <c:when test="${req.status == 'REJECTED' || req.status == 'Rejected'}">
                                                        <span class="badge bg-danger fs-6 px-3 py-1.5">Từ chối</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary fs-6 px-3 py-1.5">${req.status}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Ngày yêu cầu xuất</th>
                                            <td><fmt:formatDate value="${req.requestDate}" pattern="dd/MM/yyyy" /></td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Ngày tạo phiếu</th>
                                            <td><fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" /></td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>

                            <c:if test="${req.status == 'REJECTED' || req.status == 'Rejected'}">
                                <div class="alert alert-danger mb-4">
                                    <h6 class="alert-heading fw-bold mb-1"><i class="fa-solid fa-circle-xmark me-2"></i>Lý do từ chối:</h6>
                                    <p class="mb-0"><c:out value="${not empty req.reviewNote ? req.reviewNote : 'Không có lý do cụ thể'}"/></p>
                                </div>
                            </c:if>

                            <h5 class="mb-3 mt-4">Danh sách vật tư yêu cầu</h5>
                            <div class="table-responsive shadow-sm rounded">
                                <table class="table table-hover table-bordered align-middle text-center mb-0">
                                    <thead class="table-light">
                                        <tr>
                                            <th>STT</th>
                                            <th>Mã Vật Tư</th>
                                            <th>Tên Vật Tư</th>
                                            <th>Số Lượng Yêu Cầu</th>
                                            <th>Đơn Vị Tính</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                            <c:when test="${not empty listDetails}">
                                                <c:forEach var="item" items="${listDetails}" varStatus="loop">
                                                    <tr>
                                                        <td>${loop.index + 1}</td>
                                                        <td class="fw-bold">${item.materialCode}</td>
                                                        <td class="text-start ps-3"><c:out value="${item.materialName}"/></td>
                                                        <td class="fw-bold text-primary">${item.quantity}</td>
                                                        <td>${item.unit}</td>
                                                    </tr>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <tr>
                                                    <td colspan="5" class="text-center text-muted p-4">Không có dữ liệu vật tư cho yêu cầu này.</td>
                                                </tr>
                                            </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>

                            <div class="mt-4 d-flex gap-2 justify-content-start">
                                <a href="${pageContext.request.contextPath}/staff-export?action=list" class="btn btn-outline-secondary">
                                    <i class="fa-solid fa-arrow-left me-1"></i> Quay lại danh sách
                                </a>
                                <c:if test="${req.status == 'REJECTED' || req.status == 'Rejected' || req.status == 'PENDING' || req.status == 'Pending'}">
                                    <a href="${pageContext.request.contextPath}/staff-export?action=edit&id=${req.exportId}" class="btn btn-warning text-dark fw-medium">
                                        <i class="fa-solid fa-pen-to-square me-1"></i>Chỉnh sửa
                                    </a>
                                </c:if>
                                <c:if test="${req.status == 'APPROVED' || req.status == 'Approved'}">
                                    <button type="button" id="btnPrintInvoice" class="btn btn-primary bg-cmms-header border-0">
                                        <i class="fa-solid fa-print me-1"></i> In phiếu xuất kho
                                    </button>
                                </c:if>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-danger">Không tìm thấy yêu cầu!</div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </main>
    </div>

    <!-- Mẫu in hóa đơn/phiếu xuất kho chuyên nghiệp (Chỉ hiển thị khi in) -->
    <div class="print-invoice container py-5 px-4">
        <div class="row align-items-center mb-4">
            <div class="col-8">
                <h4 class="fw-bold m-0 print-invoice-title">HỆ THỐNG QUẢN LÝ THIẾT BỊ & VẬT TƯ CMMS</h4>
                <p class="small text-muted m-0 print-invoice-subtitle">Đơn vị chủ quản: FPT University - SE2006-G4</p>
                <p class="small text-muted m-0 print-invoice-subtitle">Địa chỉ kho hàng: Khu Công Nghệ Cao Hòa Lạc, Thạch Thất, Hà Nội</p>
            </div>
            <div class="col-4 text-end">
                <h5 class="fw-bold m-0 print-invoice-form-no">Mẫu số: 01-VT/Export</h5>
                <p class="text-muted m-0 print-invoice-form-sub">Ban hành theo TT số 200/2014/TT-BTC</p>
            </div>
        </div>
        
        <hr class="print-invoice-divider">
        
        <div class="text-center my-4">
            <h2 class="fw-bold m-0 print-invoice-header-title">PHIẾU YÊU CẦU XUẤT KHO VẬT TƯ</h2>
            <p class="mt-1 print-invoice-code">Mã phiếu: <strong>${req.requestCode}</strong></p>
            <p class="print-invoice-date">Ngày lập: <fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy" /> | Ngày yêu cầu xuất: <fmt:formatDate value="${req.requestDate}" pattern="dd/MM/yyyy" /></p>
        </div>

        <div class="row mb-4 print-invoice-info-row">
            <div class="col-6">
                <p class="m-0"><strong>Họ tên người yêu cầu xuất:</strong> ${currentUser.fullName}</p>
                <p class="m-0"><strong>Chức vụ / Bộ phận:</strong> Nhân viên Kho (Staff)</p>
                <p class="m-0"><strong>Mục đích xuất kho:</strong> <c:out value="${req.purpose}"/></p>
            </div>
            <div class="col-6">
                <p class="m-0"><strong>Đơn vị / Khách hàng nhận:</strong> <c:out value="${req.customerName}"/></p>
                <p class="m-0"><strong>Trạng thái phiếu:</strong> 
                    <c:choose>
                        <c:when test="${req.status == 'APPROVED' || req.status == 'Approved'}">Đã duyệt</c:when>
                        <c:when test="${req.status == 'PENDING' || req.status == 'Pending'}">Chờ duyệt</c:when>
                        <c:otherwise>Từ chối</c:otherwise>
                    </c:choose>
                </p>
            </div>
        </div>

        <table class="table table-bordered border-dark text-center align-middle print-invoice-table">
            <thead>
                <tr>
                    <th class="col-w-8">STT</th>
                    <th class="col-w-25">Mã Vật Tư</th>
                    <th>Tên Vật Tư / Quy cách</th>
                    <th class="col-w-15">Số Lượng Yêu Cầu</th>
                    <th class="col-w-15">Đơn Vị Tính</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${listDetails}" varStatus="loop">
                    <tr>
                        <td>${loop.index + 1}</td>
                        <td>${item.materialCode}</td>
                        <td class="text-start">${item.materialName}</td>
                        <td><strong>${item.quantity}</strong></td>
                        <td>${item.unit}</td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <div class="row text-center print-invoice-signature-row">
            <div class="col-4">
                <strong>Người Lập Phiếu</strong><br>
                <span class="small text-muted print-invoice-signature-role">(Ký, ghi rõ họ tên)</span>
                <br><br><br><br><br>
                <strong>${currentUser.fullName}</strong>
            </div>
            <div class="col-4">
                <strong>Người Nhận Hàng</strong><br>
                <span class="small text-muted print-invoice-signature-role">(Ký, ghi rõ họ tên)</span>
                <br><br><br><br><br>
                <strong>${req.customerName}</strong>
            </div>
            <div class="col-4">
                <strong>Thủ Kho Xác Nhận</strong><br>
                <span class="small text-muted print-invoice-signature-role">(Ký, ghi rõ họ tên)</span>
                <br><br><br><br><br>
                <strong>................................</strong>
            </div>
        </div>
    </div>
    
    <jsp:include page="/components/footer.jsp" />
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/staff-export-detail.js"></script>
</body>

</html>
