<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chi tiết yêu cầu | CMMS</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/import-request-detail.css">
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
                    <h4 class="mb-0"><i class="fa-solid fa-file-lines me-2"></i>Yêu cầu nhập kho - Chi tiết</h4>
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
                                            <td>${req.requestCode}</td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Lý do</th>
                                            <td><c:out value="${req.reason}"/></td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Trạng thái</th>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${req.status == 'Pending'}">
                                                        <span class="badge bg-warning text-dark">Chờ duyệt</span>
                                                    </c:when>
                                                    <c:when test="${req.status == 'Approved'}">
                                                        <span class="badge bg-success">Đã duyệt</span>
                                                    </c:when>
                                                    <c:when test="${req.status == 'Rejected'}">
                                                        <span class="badge bg-danger">Từ chối</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary">${req.status}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Ngày dự kiến</th>
                                            <td>
                                                <fmt:formatDate value="${req.expectedDate}" pattern="dd/MM/yyyy" />
                                            </td>
                                        </tr>
                                        <tr>
                                            <th class="bg-light">Ngày tạo</th>
                                            <td>
                                                <fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>

                            <h5 class="mb-3 mt-4">Chi tiết vật tư</h5>
                            <div class="table-responsive shadow-sm rounded">
                                <table class="table table-hover table-bordered align-middle mb-0 table-center-text">
                                    <thead class="table-light">
                                        <tr>
                                            <th>STT</th>
                                            <th>Vật tư</th>
                                            <th>Số lượng</th>
                                            <th>Đơn vị</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                            <c:when test="${not empty listDetails}">
                                                <c:forEach var="item" items="${listDetails}" varStatus="loop">
                                                    <tr>
                                                        <td>${loop.index + 1}</td>
                                                        <td><c:out value="${item.materialName}"/></td>
                                                        <td>${item.quantity}</td>
                                                        <td>${item.unit}</td>
                                                    </tr>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <tr>
                                                    <td colspan="4" class="text-center text-muted">Không có dữ liệu vật tư.</td>
                                                </tr>
                                            </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>
                            <div class="mt-4 d-flex gap-2">
                                <a href="${pageContext.request.contextPath}/staff-import?action=list" class="btn btn-outline-secondary">
                                    <i class="fa-solid fa-arrow-left me-1"></i> Quay lại danh sách
                                </a>
                                <c:if test="${req.status == 'PENDING' || req.status == 'Pending'}">
                                    <a href="${pageContext.request.contextPath}/staff-import?action=edit&id=${req.id}" class="btn btn-warning text-dark fw-medium">
                                        <i class="fa-solid fa-pen-to-square me-1"></i> Chỉnh sửa
                                    </a>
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
    <jsp:include page="/components/footer.jsp" />
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>

</html>