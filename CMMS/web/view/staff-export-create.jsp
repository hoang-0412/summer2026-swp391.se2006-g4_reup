<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Tạo yêu cầu xuất kho</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-export-create.css">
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
                    <h5 class="mb-0"><i class="fa-solid fa-plus me-2"></i>Tạo yêu cầu xuất kho mới</h5>
                </div>
                <div class="card-body p-4">

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger alert-dismissible fade show" role="alert">
                            <i class="fa-solid fa-circle-exclamation me-2"></i> ${error}
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </c:if>

                    <form id="createERForm" action="staff-export" method="POST" novalidate>
                        <input type="hidden" name="action" value="save">

                        <div class="row">
                            <div class="col-md-12 mb-3">
                                <label class="form-label fw-bold">Ngày yêu cầu</label>
                                <input type="date" id="requestDate" name="requestDate" class="form-control" value="${param.requestDate}">
                                <div id="dateError" class="text-danger small mt-1 d-none"></div>
                            </div>
                        </div>

                        <div class="card p-3 mb-4 bg-light border-0">
                            <h6 class="fw-bold mb-3 text-primary"><i class="fa-solid fa-user-tag me-2"></i>Thông tin Khách hàng</h6>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label class="form-label fw-bold">Tên khách hàng / Công ty <span class="text-danger">*</span></label>
                                    <input type="text" id="companyName" name="companyName" class="form-control" placeholder="Nhập tên khách hàng/công ty..." value="${param.companyName}">
                                    <div id="companyNameError" class="text-danger small mt-1 d-none"></div>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label class="form-label fw-bold">Người đại diện liên hệ <span class="text-danger">*</span></label>
                                    <input type="text" id="contactPerson" name="contactPerson" class="form-control" placeholder="Nhập tên người liên hệ..." value="${param.contactPerson}">
                                    <div id="contactPersonError" class="text-danger small mt-1 d-none"></div>
                                </div>
                                 <div class="col-md-6 mb-3">
                                     <label class="form-label fw-bold">Số điện thoại <span class="text-danger">*</span></label>
                                     <input type="text" id="phone" name="phone" class="form-control" placeholder="Nhập số điện thoại liên lạc..." value="${param.phone}" oninput="validatePhoneField(false)" onblur="validatePhoneField(true)">
                                     <div id="phoneError" class="text-danger small mt-1 d-none"></div>
                                 </div>
                                <div class="col-md-6 mb-3">
                                    <label class="form-label fw-bold">Email (Không bắt buộc)</label>
                                    <input type="email" id="email" name="email" class="form-control" placeholder="Nhập email nếu có..." value="${param.email}">
                                </div>
                                <div class="col-md-12 mb-3">
                                    <label class="form-label fw-bold">Địa chỉ giao hàng <span class="text-danger">*</span></label>
                                    <input type="text" id="address" name="address" class="form-control" placeholder="Nhập địa chỉ giao nhận hàng..." value="${param.address}">
                                    <div id="addressError" class="text-danger small mt-1 d-none"></div>
                                </div>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="form-label fw-bold">Mục đích xuất</label>
                            <textarea id="purpose" name="purpose" class="form-control" rows="2" placeholder="Nhập lý do xuất kho...">${param.purpose}</textarea>
                            <div id="purposeError" class="text-danger small mt-1 d-none"></div>
                        </div>

                        <h6 class="fw-bold mb-3">Danh sách vật tư</h6>
                        <table class="table table-bordered align-middle" id="materialTable">
                            <thead class="table-light text-center">
                                <tr>
                                    <th class="col-w-35">Vật liệu</th>
                                    <th class="col-w-15">Đơn vị</th>
                                    <th class="col-w-15">Tồn kho</th>
                                    <th class="col-w-20">Số lượng</th>
                                    <th class="col-w-15">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody id="materialBody">
                                <tr>
                                    <td>
                                        <div class="dropdown">
                                            <select name="materialIds[]" class="select-real-value" required>
                                                <option value="" data-unit="" data-qty="0">-- Chọn vật liệu --</option>
                                                <c:forEach items="${listMaterials}" var="m">
                                                    <option value="${m.materialId}" data-unit="${m.unit}" data-qty="${m.quantity}">${m.materialName} (${m.materialCode})</option>
                                                </c:forEach>
                                            </select>
                                            <button class="form-select text-start dropdown-toggle" type="button" data-bs-toggle="dropdown">
                                                -- Chọn vật liệu --
                                            </button>
                                            <div class="dropdown-menu w-100 p-2 dropdown-scroll">
                                                <input type="text" class="form-control form-control-sm mb-2" placeholder="Tìm kiếm..." oninput="filterOptions(this)" onclick="event.stopPropagation()">
                                                <button type="button" class="dropdown-item text-muted" onclick="selectOption(this, '', '', 0)">-- Chọn vật liệu --</button>
                                                <c:forEach items="${listMaterials}" var="m">
                                                    <button type="button" class="dropdown-item" onclick="selectOption(this, '${m.materialId}', '${m.unit}', '${m.quantity}')">${m.materialName} (${m.materialCode})</button>
                                                </c:forEach>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="text-center material-unit">
                                        <select name="units[]" class="form-select form-select-sm text-center material-unit-select unit-select-width">
                                            <option value="Cây">Cây</option>
                                            <option value="Kg">Kg</option>
                                            <option value="Cuộn">Cuộn</option>
                                            <option value="Cái">Cái</option>
                                            <option value="Thùng">Thùng</option>
                                            <option value="Hộp">Hộp</option>
                                            <option value="Bao">Bao</option>
                                            <option value="Mét">Mét</option>
                                            <option value="Bộ">Bộ</option>
                                            <option value="Lít">Lít</option>
                                            <option value="Tấn">Tấn</option>
                                            <option value="m2">m2</option>
                                            <option value="m3">m3</option>
                                        </select>
                                    </td>
                                    <td class="text-center material-stock stock-value-cell">-</td>
                                    <td>
                                        <input type="number" name="quantities[]" class="form-control qty-input" required min="1" placeholder="SL" oninput="checkStock(this)">
                                        <div class="text-danger small stock-error-msg stock-error-hint"></div>
                                    </td>
                                    <td class="text-center">
                                        <button type="button" class="btn btn-outline-danger btn-sm" onclick="removeRow(this)">
                                            <i class="fa-solid fa-trash"></i>
                                        </button>
                                    </td>
                                </tr>
                            </tbody>
                        </table>

                        <div class="d-none">
                            <select id="materialOptionsTemplate">
                                <option value="" data-unit="" data-qty="0">-- Chọn vật liệu --</option>
                                <c:forEach items="${listMaterials}" var="m">
                                    <option value="${m.materialId}" data-unit="${m.unit}" data-qty="${m.quantity}">${m.materialName} (${m.materialCode})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <button type="button" class="btn btn-sm btn-outline-primary mb-4" onclick="addRow()">
                            <i class="fa-solid fa-plus me-1"></i> Thêm vật tư
                        </button>

                        <div id="materialError" class="alert alert-danger py-2 px-3 mb-3 d-none" role="alert"></div>
                        <div class="d-flex gap-2">
                            <button type="submit" class="btn btn-cmms-primary text-white">Lưu yêu cầu</button>
                            <a href="staff-export?action=list" class="btn btn-secondary">Quay lại</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
    <jsp:include page="/components/footer.jsp" />
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/staff-export-create.js?v=1.2"></script>
</body>

</html>
