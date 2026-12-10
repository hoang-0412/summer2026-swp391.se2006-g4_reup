<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">

    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Chỉnh sửa yêu cầu nhập kho | CMMS</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/create-import-request.css">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <div class="content">
                <div class="card form-card">
                    <div class="card-header py-3">
                        <h5 class="mb-0"><i class="fa-solid fa-pen-to-square me-2"></i>Chỉnh sửa yêu cầu nhập kho - ${req.requestCode}</h5>
                    </div>
                    <div class="card-body p-4">

                        <c:if test="${not empty error}">
                            <div class="alert alert-danger alert-dismissible fade show mb-3" role="alert">
                                <i class="fa-solid fa-circle-exclamation me-2"></i> ${error}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <form id="editIRForm" action="${pageContext.request.contextPath}/staff-import" method="POST" novalidate>
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="${req.id}">

                            <div class="row">
                                <div class="col-md-12 mb-3">
                                    <label class="form-label fw-bold">Ngày dự kiến</label>
                                    <input type="date" id="expectedDate" name="expectedDate" class="form-control" value="<fmt:formatDate value='${req.expectedDate}' pattern='yyyy-MM-dd'/>">
                                    <div id="dateError" class="text-danger small mt-1 d-none"></div>
                                </div>
                            </div>

                            <div class="mb-4">
                                <label class="form-label fw-bold">Lý do nhập kho</label>
                                <textarea id="reason" name="reason" class="form-control" rows="2" placeholder="Nhập lý do nhập kho..."><c:out value="${req.reason}"/></textarea>
                                <div id="reasonError" class="text-danger small mt-1 d-none"></div>
                            </div>

                            <h6 class="fw-bold mb-3">Danh sách vật tư</h6>
                            <table class="table table-bordered align-middle" id="materialTable">
                                <thead class="table-light text-center">
                                    <tr>
                                        <th class="col-w-45">Vật liệu</th>
                                        <th class="col-w-15">Đơn vị</th>
                                        <th class="col-w-25">Số lượng</th>
                                        <th class="col-w-15">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody id="materialBody">
                                    <!-- Dynamic rows rendered by JS -->
                                </tbody>
                            </table>

                            <!-- Template select used for cloning options -->
                            <div class="d-none">
                                <select id="materialOptionsTemplate">
                                    <option value="" data-unit="">-- Chọn vật liệu --</option>
                                    <c:forEach items="${listMaterials}" var="m">
                                        <option value="${m.id}" data-unit="${m.unit}">${m.name}</option>
                                    </c:forEach>
                                </select>
                            </div>

                            <button type="button" class="btn btn-sm btn-outline-primary mb-4" onclick="addRow()">
                                <i class="fa-solid fa-plus me-1"></i> Thêm vật tư
                            </button>

                            <div id="materialError" class="alert alert-danger py-2 px-3 mb-3 d-none" role="alert"></div>

                            <div class="d-flex gap-2">
                                <button type="submit" class="btn btn-cmms-primary text-white">Lưu thay đổi</button>
                                <a href="${pageContext.request.contextPath}/staff-import?action=detail&id=${req.id}" class="btn btn-secondary">Hủy bỏ</a>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script>
            var currentItems = [
                <c:forEach items="${currentItems}" var="item" varStatus="loop">
                    {
                        materialId: "${item.materialId}",
                        materialName: "<c:out value='${item.materialName}'/>",
                        unit: "<c:out value='${item.unit}'/>",
                        quantity: ${item.quantity}
                    }<c:if test="${!loop.last}">,</c:if>
                </c:forEach>
            ];
        </script>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/staff-import-create-ir.js?v=1.2"></script>
        <script src="${pageContext.request.contextPath}/js/staff-import-edit-ir.js?v=1.2"></script>
    </body>

</html>
