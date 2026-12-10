<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi tiết Vật tư - CMMS</title>
        <!-- Bootstrap 5 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <!-- Font Awesome -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link href="${pageContext.request.contextPath}/CSS/supplier-materials-catalog-detail.css?v=<%= System.currentTimeMillis() %>" rel="stylesheet">
    </head>
    <body>

        <jsp:include page="/components/header.jsp" />

        <div class="rfq-wrapper">
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>
            <main class="rfq-main">
            <!-- Breadcrumbs -->
            <nav class="rfq-breadcrumb mb-4">
                <a href="${pageContext.request.contextPath}/dashboard">
                    <i class="fa-solid fa-house"></i> Dashboard
                </a>
                <span class="separator"><i class="fa-solid fa-chevron-right text-xs"></i></span>
                <a href="${pageContext.request.contextPath}/supplier-materials-catalog">
                    Danh mục Vật tư
                </a>
                <span class="separator"><i class="fa-solid fa-chevron-right text-xs"></i></span>
                <span class="active text-neutral-800 font-semibold">${detail.material.name}</span>
            </nav>

            <!-- Page Header -->
            <div class="rfq-page-header mb-4">
                <div>
                    <h1 class="rfq-title">
                        <i class="fa-solid fa-circle-info me-2" style="color:#10b981;font-size:1.5rem;"></i>
                        CHI TIẾT VẬT TƯ
                    </h1>
                </div>
                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/supplier-materials-catalog" class="btn-back bg-white text-dark border text-decoration-none">
                        <i class="fa-solid fa-arrow-left"></i> Quay lại
                    </a>
                </div>
            </div>

            <!-- Alerts -->
            <c:if test="${not empty successMsg}">
                <div class="alert alert-emerald alert-dismissible fade show mb-4 border-0 shadow-sm" role="alert">
                    <i class="fa-solid fa-circle-check me-2"></i> ${successMsg}
                    <button type="button" class="btn-close btn-close-emerald" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>
            <c:if test="${not empty errorMsg}">
                <div class="alert alert-danger alert-dismissible fade show mb-4 border-0 shadow-sm" role="alert">
                    <i class="fa-solid fa-circle-xmark me-2"></i> ${errorMsg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <div class="row g-4">
                <!-- LEFT COLUMN: Images Gallery -->
                <div class="col-lg-6">
                    <div class="card border-0 shadow-sm rounded-4 overflow-hidden gallery-card">
                        <div class="position-relative main-img-container">
                            <c:choose>
                                <c:when test="${not empty detail.imageIds}">
                                    <img src="${pageContext.request.contextPath}/supplier-material-image?id=${detail.imageIds[0]}" id="main-display-img" class="img-fluid main-img" alt="${detail.material.name}" onerror="this.onerror=null; this.src='https://placehold.co/600x400?text=No+Image';">
                                </c:when>
                                <c:otherwise>
                                    <img src="https://placehold.co/600x400?text=No+Image" id="main-display-img" class="img-fluid main-img" alt="No image">
                                </c:otherwise>
                            </c:choose>

                            <c:if test="${fn:length(detail.imageIds) > 1}">
                                <button class="gallery-arrow gallery-arrow-prev" id="gallery-prev" onclick="galleryPrev()" title="Ảnh trước">
                                    <i class="fa-solid fa-chevron-left"></i>
                                </button>
                                <button class="gallery-arrow gallery-arrow-next" id="gallery-next" onclick="galleryNext()" title="Ảnh sau">
                                    <i class="fa-solid fa-chevron-right"></i>
                                </button>
                                <div class="gallery-counter" id="gallery-counter">1 / ${fn:length(detail.imageIds)}</div>
                            </c:if>
                        </div>

                        <c:if test="${not empty detail.imageIds}">
                            <div class="card-body bg-light border-top p-3">
                                <div class="d-flex flex-wrap gap-2 justify-content-center">
                                    <c:forEach var="imgId" items="${detail.imageIds}" varStatus="status">
                                        <div class="thumb-wrapper ${status.first ? 'active' : ''}">
                                            <img src="${pageContext.request.contextPath}/supplier-material-image?id=${imgId}" class="thumb-img" alt="Thumbnail">
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>

                            <%-- Embed image URLs as JSON for JS navigation --%>
                            <script id="gallery-data" type="application/json">
                                [<c:forEach var="imgId" items="${detail.imageIds}" varStatus="s">"${pageContext.request.contextPath}/supplier-material-image?id=${imgId}"<c:if test="${!s.last}">,</c:if></c:forEach>]
                            </script>
                        </c:if>
                    </div>
                </div>

                <!-- RIGHT COLUMN: Material Details & Pricing -->
                <div class="col-lg-6">
                    <div class="card border-0 shadow-sm rounded-4 p-4 p-md-5 h-100 detail-info-card">
                        <div class="d-flex justify-content-end align-items-center mb-3">
                            <span class="text-muted text-sm font-monospace">ID: #${detail.material.id}</span>
                        </div>

                        <h2 class="text-neutral-900 font-bold mb-3">${detail.material.name}</h2>
                        
                        <div class="row g-3 mb-4">
                            <div class="col-sm-6">
                                <div class="bg-white border border-light-subtle p-3 rounded-3 shadow-xs info-block h-100">
                                    <div class="text-xs text-muted mb-1 font-semibold">Mã Vật tư</div>
                                    <div class="font-bold text-neutral-800 font-monospace">${detail.material.materialCode}</div>
                                </div>
                            </div>
                            <div class="col-sm-6">
                                <div class="bg-white border border-light-subtle p-3 rounded-3 shadow-xs info-block h-100">
                                    <div class="text-xs text-muted mb-1 font-semibold">Đơn vị tính & Khối lượng</div>
                                    <div class="font-bold text-neutral-800">${detail.unit} ${not empty detail.weight and detail.weight > 0 ? '('.concat(detail.weight).concat(' kg)') : ''}</div>
                                </div>
                            </div>
                        </div>

                        <div class="mb-4">
                            <h5 class="text-neutral-700 font-semibold mb-2"><i class="fa-solid fa-file-lines me-2 text-muted"></i>Mô tả vật tư</h5>
                            <p class="text-neutral-600 bg-white border border-light-subtle p-3 rounded-3 mb-0 description-box shadow-xs info-block" style="white-space: pre-wrap;">${not empty detail.material.description ? detail.material.description : 'Không có mô tả chi tiết cho vật tư này.'}</p>
                        </div>

                        <hr class="my-4 text-muted opacity-25">

                        <!-- Pricing highlight -->
                        <div class="row g-3 mb-5">
                            <div class="col-md-6">
                                <div class="price-highlight-card p-3 rounded-4 bg-emerald-50 border border-emerald-100 h-100">
                                    <div class="highlight-label text-emerald-700 font-semibold uppercase tracking-wider mb-1">Giá cung cấp</div>
                                    <div class="price-value font-bold text-emerald-600">
                                        <fmt:formatNumber value="${detail.supplierPrice}" pattern="#,###"/> VNĐ
                                    </div>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="delivery-card p-3 rounded-4 bg-light border border-light-subtle h-100">
                                    <div class="highlight-label text-muted font-semibold uppercase tracking-wider mb-1">Thời gian giao hàng dự kiến</div>
                                    <div class="delivery-value font-bold text-neutral-800">
                                        ${detail.leadTimeDays} ngày
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Action Panel -->
                        <div class="row g-3 mt-auto">
                            <div class="col-6">
                                <button type="button" class="btn btn-outline-danger btn-lg w-100 py-3 rounded-3 font-semibold d-flex align-items-center justify-content-center" data-bs-toggle="modal" data-bs-target="#deleteMaterialModal" style="height: 54px;">
                                    <i class="fa-solid fa-trash-can me-2"></i> Xóa khỏi danh mục
                                </button>
                            </div>
                            <div class="col-6">
                                <button type="button" class="btn btn-emerald btn-lg w-100 py-3 rounded-3 font-semibold d-flex align-items-center justify-content-center" data-bs-toggle="modal" data-bs-target="#editMaterialModal" style="height: 54px;">
                                    <i class="fa-solid fa-pen-to-square me-2"></i> Chỉnh sửa thông tin
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>

        <!-- EDIT MATERIAL MODAL -->
        <div class="modal fade" id="editMaterialModal" tabindex="-1" aria-labelledby="editMaterialModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content border-0 shadow-lg rounded-4">
                    <div class="modal-header bg-emerald text-white p-3 px-4">
                        <h5 class="modal-title font-semibold" id="editMaterialModalLabel"><i class="fa-solid fa-pen-to-square me-2"></i>Chỉnh sửa thông tin vật tư</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/supplier-materials-catalog-detail" method="POST" enctype="multipart/form-data">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="materialId" value="${detail.material.id}">
                        <div class="modal-body p-4">
                            <!-- Row 1: Mã Vật tư & Tên Vật tư -->
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="editMaterialCode" class="form-label text-semibold">Mã Vật tư <span class="text-danger">*</span></label>
                                    <input type="text" name="materialCode" id="editMaterialCode" class="form-control" value="${detail.material.materialCode}" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="editMaterialName" class="form-label text-semibold">Tên Vật tư <span class="text-danger">*</span></label>
                                    <input type="text" name="materialName" id="editMaterialName" class="form-control" value="${detail.material.name}" required>
                                </div>
                            </div>

                            <!-- Row 2: Đơn vị tính & Khối lượng (kg/đơn vị) -->
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="editUnit" class="form-label text-semibold">Đơn vị tính <span class="text-danger">*</span></label>
                                    <input type="text" name="unit" id="editUnit" class="form-control" value="${detail.unit}" placeholder="Nhập đơn vị tính..." required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="editWeight" class="form-label text-semibold">Khối lượng (kg/đơn vị) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="number" step="0.01" min="0" name="weight" id="editWeight" class="form-control" value="${detail.weight}" placeholder="Ví dụ: 50" required>
                                        <span class="input-group-text bg-light">kg</span>
                                    </div>
                                </div>
                            </div>

                            <!-- Row 3: Giá cung cấp (VNĐ) & Thời gian giao hàng dự kiến (ngày) -->
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="editPrice" class="form-label text-semibold">Giá cung cấp (VNĐ) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="text" name="price" id="editPrice" class="form-control price-digit-only" inputmode="numeric" pattern="[0-9]*" value="<fmt:formatNumber value="${detail.supplierPrice}" pattern="0"/>" required>
                                        <span class="input-group-text bg-light">VNĐ</span>
                                    </div>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="editLeadTime" class="form-label text-semibold">Thời gian giao hàng (ngày) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="number" name="leadTimeDays" id="editLeadTime" class="form-control" min="0" value="${detail.leadTimeDays}" required>
                                        <span class="input-group-text bg-light">ngày</span>
                                    </div>
                                </div>
                            </div>

                            <!-- Row 4: Mô tả vật tư (Riêng 1 hàng) -->
                            <div class="row">
                                <div class="col-12 mb-3">
                                    <label for="editDescription" class="form-label text-semibold">Mô tả vật tư</label>
                                    <textarea name="description" id="editDescription" class="form-control" rows="2" placeholder="Mô tả chi tiết đặc tính kỹ thuật...">${detail.material.description}</textarea>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label class="form-label text-semibold mb-2">Ảnh hiện có trong danh mục</label>
                                <div id="edit-existing-images-container" class="d-flex flex-wrap gap-2 mb-3">
                                    <c:choose>
                                        <c:when test="${not empty detail.imageIds}">
                                            <c:forEach var="imgId" items="${detail.imageIds}">
                                                <div class="preview-image-wrapper">
                                                    <img src="${pageContext.request.contextPath}/supplier-material-image?id=${imgId}" alt="existing image">
                                                    <input type="hidden" name="existingImageId" value="${imgId}">
                                                    <button type="button" class="remove-btn remove-existing-image-btn" title="Xóa ảnh này"><i class="fa-solid fa-xmark"></i></button>
                                                </div>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted text-xs">Không có ảnh nào trong danh mục hiện tại.</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <label for="editImageFile" class="form-label text-semibold">Tải lên thêm ảnh mới từ thiết bị</label>
                                <input type="file" name="imageFile" id="editImageFile" class="form-control" accept="image/*" multiple>
                                <div id="edit-image-preview" class="mt-3 d-flex flex-wrap gap-2"></div>
                            </div>
                        </div>
                        <div class="modal-footer bg-light p-3 border-top rounded-bottom-4">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy bỏ</button>
                            <button type="submit" class="btn btn-emerald"><i class="fa-solid fa-circle-check me-1"></i> Lưu thay đổi</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- DELETE MATERIAL MODAL -->
        <div class="modal fade" id="deleteMaterialModal" tabindex="-1" aria-labelledby="deleteMaterialModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0 shadow-lg rounded-4">
                    <div class="modal-header bg-danger text-white p-3 px-4">
                        <h5 class="modal-title font-semibold" id="deleteMaterialModalLabel"><i class="fa-solid fa-triangle-exclamation me-2"></i>Xác nhận xóa vật tư</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/supplier-materials-catalog-detail" method="POST">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="materialId" value="${detail.material.id}">
                        <div class="modal-body p-4 text-center">
                            <i class="fa-solid fa-trash-can fa-4x text-danger mb-3"></i>
                            <h5 class="font-bold text-neutral-800">Xóa vật tư này khỏi danh mục cung cấp?</h5>
                            <p class="text-danger mb-0 font-monospace font-bold mt-2">${detail.material.name}</p>
                            <p class="text-muted text-sm mt-3 mb-0">Hành động này sẽ xóa hoàn toàn vật tư này. Bạn không thể hoàn tác thao tác này.</p>
                        </div>
                        <div class="modal-footer bg-light p-3 border-top justify-content-center rounded-bottom-4">
                            <button type="button" class="btn btn-secondary px-4" data-bs-dismiss="modal">Hủy bỏ</button>
                            <button type="submit" class="btn btn-danger px-4">Xóa ngay</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <!-- Bootstrap 5 Bundle JS -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <!-- Custom JS -->
        <script src="${pageContext.request.contextPath}/js/supplier-materials-catalog-detail.js?v=<%= System.currentTimeMillis() %>" defer></script>
    </body>
</html>
