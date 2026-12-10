<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.User" %>
<%@ page import="model.SupplierMaterial" %>
<%@ page import="java.util.List" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    List<SupplierMaterial> catalogList = (List<SupplierMaterial>) request.getAttribute("catalogList");
    String keyword = (String) request.getAttribute("keyword");
    String successMsg = (String) request.getAttribute("successMsg");
    String errorMsg = (String) request.getAttribute("errorMsg");
    if (keyword == null) keyword = "";
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS – Danh mục Vật tư</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-materials-catalog.css?v=<%= System.currentTimeMillis() %>">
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
                    <span>Danh mục Vật tư</span>
                </nav>

                <div class="rfq-page-header">
                    <div>
                        <h1 class="rfq-title">
                            <i class="fa-solid fa-boxes-stacked me-2" style="color:#10b981;font-size:1.5rem;"></i>
                            DANH MỤC VẬT TƯ CỦA BẠN
                        </h1>
                        <p class="text-muted text-sm mt-1 mb-0 fw-medium">
                            <i class="fa-solid fa-circle-check text-success me-1"></i>
                            Hiện tại đang cung cấp được <strong class="text-emerald fs-6">${totalItems != null ? totalItems : 0}</strong> vật tư
                        </p>
                    </div>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn-back bg-white text-dark border text-decoration-none">
                            <i class="fa-solid fa-arrow-left"></i> Quay lại
                        </a>
                        <button type="button" class="btn btn-emerald" data-bs-toggle="modal" data-bs-target="#addMaterialModal">
                            <i class="fa-solid fa-plus me-1"></i> Thêm vật tư mới
                        </button>
                    </div>
                </div>

                <!-- Alert Messages -->
                <% if (errorMsg != null && !errorMsg.isEmpty()) { %>
                <div class="alert alert-danger d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-triangle-exclamation"></i>
                    <span><%= errorMsg %></span>
                </div>
                <% } %>
                <% if (successMsg != null && !successMsg.isEmpty()) { %>
                <div class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert">
                    <i class="fa-solid fa-circle-check"></i>
                    <span><%= successMsg %></span>
                </div>
                <% } %>

                <!-- Search & Filter Panel -->
                <div class="search-panel mb-4 p-3 bg-white border rounded shadow-sm">
                    <form method="GET" action="${pageContext.request.contextPath}/supplier-materials-catalog" class="row g-2 align-items-center">
                        <div class="col-lg-6 col-md-5 col-sm-12">
                            <div class="input-group">
                                <span class="input-group-text bg-light text-muted"><i class="fa-solid fa-magnifying-glass"></i></span>
                                <input type="text" name="keyword" class="form-control" placeholder="Tìm kiếm theo tên, mã vật tư hoặc ID (ví dụ: 39, #39)..." value="<%= keyword %>">
                            </div>
                        </div>
                        <div class="col-lg-3 col-md-4 col-sm-6">
                            <select name="sort" class="form-select" onchange="this.form.submit()">
                                <option value="" ${empty sort ? 'selected' : ''}>-- Sắp xếp theo giá --</option>
                                <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Giá thấp nhất &rarr; Cao nhất</option>
                                <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Giá cao nhất &rarr; Thấp nhất</option>
                            </select>
                        </div>
                        <div class="col-lg-3 col-md-3 col-sm-6 d-flex gap-2">
                            <button type="submit" class="btn btn-emerald flex-grow-1"><i class="fa-solid fa-filter me-1"></i> Lọc</button>
                            <a href="${pageContext.request.contextPath}/supplier-materials-catalog" class="btn btn-light border d-inline-flex align-items-center justify-content-center px-3" title="Đặt lại bộ lọc"><i class="fa-solid fa-rotate-left"></i> Reset</a>
                        </div>
                    </form>
                </div>

                <!-- Catalog Grid -->
                <div class="row">
                    <c:choose>
                        <c:when test="${not empty catalogList}">
                            <c:forEach var="item" items="${catalogList}">
                                <div class="col-xl-4 col-lg-6 col-md-6 col-sm-12 mb-4">
                                    <div class="material-card shadow-sm border rounded bg-white h-100 d-flex flex-column">
                                        <!-- Carousel of images -->
                                        <div class="card-image-container bg-light position-relative">
                                            <c:choose>
                                                <c:when test="${not empty item.imageIds}">
                                                    <div id="carousel-${item.material.id}" class="carousel slide" data-bs-ride="carousel">
                                                        <div class="carousel-indicators">
                                                            <c:forEach var="imgId" items="${item.imageIds}" varStatus="status">
                                                                <button type="button" data-bs-target="#carousel-${item.material.id}" data-bs-slide-to="${status.index}" class="${status.index == 0 ? 'active' : ''}" aria-current="${status.index == 0 ? 'true' : 'false'}"></button>
                                                            </c:forEach>
                                                        </div>
                                                        <div class="carousel-inner">
                                                            <c:forEach var="imgId" items="${item.imageIds}" varStatus="status">
                                                                <div class="carousel-item ${status.index == 0 ? 'active' : ''}">
                                                                    <a href="${pageContext.request.contextPath}/supplier-materials-catalog-detail?id=${item.material.id}">
                                                                        <img src="${pageContext.request.contextPath}/supplier-material-image?id=${imgId}" class="d-block w-100 object-fit-cover card-img" alt="${item.material.name}" onerror="this.onerror=null; this.src='https://placehold.co/600x400?text=No+Image';">
                                                                    </a>
                                                                </div>
                                                            </c:forEach>
                                                        </div>
                                                        <button class="carousel-control-prev" type="button" data-bs-target="#carousel-${item.material.id}" data-bs-slide="prev">
                                                            <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                                                        </button>
                                                        <button class="carousel-control-next" type="button" data-bs-target="#carousel-${item.material.id}" data-bs-slide="next">
                                                            <span class="carousel-control-next-icon" aria-hidden="true"></span>
                                                        </button>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${pageContext.request.contextPath}/supplier-materials-catalog-detail?id=${item.material.id}" class="d-block h-100 text-decoration-none">
                                                        <div class="no-image-placeholder d-flex flex-column align-items-center justify-content-center h-100">
                                                            <i class="fa-regular fa-image fa-3x text-muted mb-2"></i>
                                                            <span class="text-muted text-xs">Không có hình ảnh</span>
                                                        </div>
                                                    </a>
                                                </c:otherwise>
                                            </c:choose>
                                            
                                            <!-- Lead Time Tag -->
                                            <span class="badge badge-leadtime position-absolute top-2 end-2 bg-dark bg-opacity-75">
                                                <i class="fa-solid fa-clock me-1"></i> Giao hàng: ${item.leadTimeDays} ngày
                                            </span>
                                        </div>

                                        <!-- Card Body -->
                                        <div class="card-body p-3 d-flex flex-column flex-grow-1">
                                             <h5 class="card-title mb-1">
                                                 <a href="${pageContext.request.contextPath}/supplier-materials-catalog-detail?id=${item.material.id}" class="text-emerald text-semibold text-decoration-none card-title-link">
                                                     ${item.material.name}
                                                 </a>
                                             </h5>
                                            <div class="d-flex justify-content-between align-items-center mb-1">
                                                <span class="text-muted text-sm">Đơn vị: <strong>${item.unit}</strong></span>
                                                <span class="text-xs text-muted">ID: #${item.material.id}</span>
                                            </div>
                                            
                                            <div class="price-section p-2 bg-light rounded d-flex justify-content-center align-items-center gap-2 mb-3 mt-auto">
                                                 <span class="price-text text-emerald text-bold">Giá cung cấp:</span>
                                                 <span class="price-text text-emerald text-bold">
                                                     <fmt:formatNumber value="${item.supplierPrice}" type="number" maxFractionDigits="0"/> VNĐ
                                                 </span>
                                             </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="col-12 text-center py-5">
                                <div class="bg-white border rounded p-5 shadow-sm">
                                    <i class="fa-solid fa-boxes-packing fa-4x text-muted mb-3"></i>
                                    <h4 class="text-muted">Danh mục của bạn đang trống!</h4>
                                    <p class="text-muted text-sm">Bạn chưa cung cấp vật tư nào trong danh mục. Bấm nút "Thêm vật tư mới" để bắt đầu thiết lập catalog.</p>
                                    <button class="btn btn-emerald mt-2" data-bs-toggle="modal" data-bs-target="#addMaterialModal">
                                        <i class="fa-solid fa-plus me-1"></i> Thêm ngay
                                    </button>
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Pagination Control -->
                <c:if test="${not empty catalogList and totalPages > 1}">
                    <div class="d-flex flex-column flex-md-row justify-content-between align-items-center mt-3 pt-3 border-top gap-3">
                        <nav aria-label="Catalog pagination">
                            <ul class="pagination pagination-sm mb-0">
                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/supplier-materials-catalog?page=${currentPage - 1}&keyword=${keyword}&sort=${sort}" aria-label="Trang trước">
                                        <i class="fa-solid fa-chevron-left"></i>
                                    </a>
                                </li>
                                <c:forEach var="p" begin="1" end="${totalPages}">
                                    <li class="page-item ${p == currentPage ? 'active' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/supplier-materials-catalog?page=${p}&keyword=${keyword}&sort=${sort}">${p}</a>
                                    </li>
                                </c:forEach>
                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/supplier-materials-catalog?page=${currentPage + 1}&keyword=${keyword}&sort=${sort}" aria-label="Trang sau">
                                        <i class="fa-solid fa-chevron-right"></i>
                                    </a>
                                </li>
                            </ul>
                        </nav>
                    </div>
                </c:if>
            </main>
        </div>

        <!-- ADD MATERIAL MODAL -->
        <div class="modal fade" id="addMaterialModal" tabindex="-1" aria-labelledby="addMaterialModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content border-0 shadow-lg">
                    <div class="modal-header bg-emerald text-white">
                        <h5 class="modal-title" id="addMaterialModalLabel"><i class="fa-solid fa-plus-circle me-1"></i> Thêm vật tư vào danh mục</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/supplier-materials-catalog" method="POST" enctype="multipart/form-data">
                        <input type="hidden" name="action" value="add">
                        <div class="modal-body p-4">
                            <!-- Row 1: Mã Vật tư & Tên Vật tư -->
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="addMaterialCode" class="form-label text-semibold">Mã Vật tư <span class="text-danger">*</span></label>
                                    <input type="text" name="materialCode" id="addMaterialCode" class="form-control" placeholder="Ví dụ: THEP-HP-D10..." required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="addMaterialName" class="form-label text-semibold">Tên Vật tư <span class="text-danger">*</span></label>
                                    <input type="text" name="materialName" id="addMaterialName" class="form-control" placeholder="Ví dụ: Thép cây D10 Hòa Phát..." required>
                                </div>
                            </div>

                            <!-- Row 2: Đơn vị tính & Khối lượng (kg/đơn vị) -->
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="addUnit" class="form-label text-semibold">Đơn vị tính <span class="text-danger">*</span></label>
                                    <input type="text" name="unit" id="addUnit" class="form-control" placeholder="Nhập đơn vị tính (ví dụ: Bao, Cây, Tấn, m3...)" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="addWeight" class="form-label text-semibold">Khối lượng (kg/đơn vị) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="number" step="0.01" min="0" name="weight" id="addWeight" class="form-control" placeholder="Ví dụ: 50" required>
                                        <span class="input-group-text bg-light">kg</span>
                                    </div>
                                </div>
                            </div>

                            <!-- Row 3: Giá cung cấp (VNĐ) & Thời gian giao hàng dự kiến (ngày) -->
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="addPrice" class="form-label text-semibold">Giá cung cấp (VNĐ) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="text" name="price" id="addPrice" class="form-control price-digit-only" inputmode="numeric" pattern="[0-9]*" placeholder="Nhập đơn giá bán..." required>
                                        <span class="input-group-text bg-light">VNĐ</span>
                                    </div>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="addLeadTime" class="form-label text-semibold">Thời gian giao hàng dự kiến(ngày) <span class="text-danger">*</span></label>
                                    <div class="input-group">
                                        <input type="number" name="leadTimeDays" id="addLeadTime" class="form-control" min="0" placeholder="Số ngày giao..." required>
                                        <span class="input-group-text bg-light">ngày</span>
                                    </div>
                                </div>
                            </div>

                            <!-- Row 4: Mô tả vật tư (Riêng 1 hàng) -->
                            <div class="row">
                                <div class="col-12 mb-3">
                                    <label for="addDescription" class="form-label text-semibold">Mô tả vật tư</label>
                                    <textarea name="description" id="addDescription" class="form-control" rows="2" placeholder="Mô tả chi tiết đặc tính kỹ thuật..."></textarea>
                                </div>
                            </div>

                            <!-- Image Upload -->
                            <div class="mb-3">
                                <label for="addImageFile" class="form-label text-semibold">Tải lên hình ảnh từ thiết bị</label>
                                <input type="file" name="imageFile" id="addImageFile" class="form-control" accept="image/*" multiple>
                                <div id="add-image-preview" class="mt-3 d-flex flex-wrap gap-2"></div>
                            </div>
                        </div>
                        <div class="modal-footer bg-light p-3 border-top">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy bỏ</button>
                            <button type="submit" class="btn btn-emerald"><i class="fa-solid fa-save me-1"></i> Thêm vật tư</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="${pageContext.request.contextPath}/js/supplier-materials-catalog.js?v=<%= System.currentTimeMillis() %>" defer></script>
    </body>
</html>
