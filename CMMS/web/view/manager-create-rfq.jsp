<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Tạo yêu cầu báo giá</title>

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-create-rfq.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
    </head>

    <body>

        <jsp:include page="/components/header.jsp"/>

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <main class="main-content">

                <!--                <header class="topbar">
                                    <div>
                                        <h1>Tạo yêu cầu báo giá</h1>
                                        <p>Nhập vật liệu / Yêu cầu báo giá / Tạo mới</p>
                                    </div>
                                </header>-->

                <section class="content-card">

                    <div class="detail-header">

                        <a class="btn-back"
                           href="${pageContext.request.contextPath}/manager-import/irs?action=detail&id=${importRequest.id}">
                            <i class="fa-solid fa-arrow-left"></i>
                            Quay lại
                        </a>

                    </div>

                    <c:if test="${not empty param.error}">
                        <div class="alert alert-danger alert-dismissible fade show my-3" role="alert">
                            <c:choose>
                                <c:when test="${param.error eq 'noSupplier'}">
                                    <i class="fa-solid fa-circle-exclamation me-2"></i>Vui lòng chọn ít nhất 1 Nhà cung cấp cho các vật liệu!
                                </c:when>
                                <c:when test="${param.error eq 'emptyDeadline'}">
                                    <i class="fa-solid fa-circle-exclamation me-2"></i>Vui lòng chọn Hạn báo giá!
                                </c:when>
                                <c:when test="${param.error eq 'pastDeadline'}">
                                    <i class="fa-solid fa-circle-exclamation me-2"></i>Hạn báo giá không được chọn ngày trong quá khứ!
                                </c:when>
                                <c:when test="${param.error eq 'exceedDeadline'}">
                                    <i class="fa-solid fa-circle-exclamation me-2"></i>Hạn báo giá tối đa chỉ được 7 ngày tính từ thời điểm hiện tại!
                                </c:when>
                                <c:when test="${param.error eq 'invalidDeadline'}">
                                    <i class="fa-solid fa-circle-exclamation me-2"></i>Hạn báo giá phải từ hôm nay và tối đa 7 ngày tính từ thời điểm hiện tại!
                                </c:when>
                                <c:otherwise>
                                    <i class="fa-solid fa-circle-exclamation me-2"></i>Có lỗi xảy ra, vui lòng kiểm tra lại dữ liệu!
                                </c:otherwise>
                            </c:choose>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </c:if>


                    <form action="${pageContext.request.contextPath}/manager-import/rfqs"
                          method="post">    

                        <input type="hidden"
                               name="importRequestId"
                               value="${importRequest.id}">

                        <input type="hidden"
                               name="action"
                               value="create">

                        <!-- ========================= -->
                        <!-- THÔNG TIN YÊU CẦU NHẬP -->
                        <!-- ========================= -->

                        <div class="card-title">
                            <h2>Thông tin yêu cầu nhập</h2>
                        </div>

                        <div class="info-grid">

                            <div class="info-item">
                                <label>Mã yêu cầu nhập</label>
                                <p>${importRequest.requestCode}</p>
                            </div>

                            <div class="info-item">
                                <label>Trạng thái</label>
                                <p>${importRequest.status}</p>
                            </div>

                            <div class="info-item">
                                <label>Ngày cần hàng</label>
                                <p>${importRequest.expectedDate}</p>
                            </div>

                            <div class="info-item">
                                <label>Người tạo</label>
                                <p>${importRequest.createdBy}</p>
                            </div>

                        </div>

                        <div class="note-box">
                            <label>Lý do</label>
                            <p>${importRequest.reason}</p>
                        </div>

                        <!-- ========================= -->
                        <!-- THÔNG TIN RFQ -->
                        <!-- ========================= -->

<%
    java.time.LocalDate today = java.time.LocalDate.now();
    java.time.LocalDate maxDate = today.plusDays(7);
    request.setAttribute("minDeadline", today.toString());
    request.setAttribute("maxDeadline", maxDate.toString());
%>

                        <div class="card-title mt-4">
                            <h2>Thông tin yêu cầu báo giá</h2>
                        </div>

                        <div class="form-grid">

                            <div class="form-group">
                                <label>Hạn báo giá <span class="text-danger">*</span> <small class="text-muted">(Từ hôm nay, tối đa 7 ngày)</small></label>
                                <input type="date"
                                       id="quotationDeadline"
                                       name="quotationDeadline"
                                       class="form-control"
                                       min="${minDeadline}"
                                       max="${maxDeadline}"
                                       value="${minDeadline}"
                                       required>
                                <div id="deadlineError" class="text-danger small mt-1" style="display:none;font-weight:500;"></div>
                            </div>

                            <div class="form-group">
                                <label>Loại giá</label>

                                <select name="pricingType"
                                        class="form-select"
                                        required>

                                    <option value="Giá đã bao gồm VAT">
                                        Giá đã bao gồm VAT
                                    </option>

                                    <option value="Giá chưa bao gồm VAT">
                                        Giá chưa bao gồm VAT
                                    </option>

                                </select>
                            </div>

                        </div>

                        <div class="form-group mt-3">

                            <label>Nội dung gửi nhà cung cấp</label>

                            <textarea class="form-control"
                                      name="supplierMessage"
                                      rows="4"
                                      placeholder="Nhập nội dung yêu cầu báo giá..."></textarea>

                        </div>

                        <!-- ========================= -->
                        <!-- DANH SÁCH VẬT LIỆU -->
                        <!-- ========================= -->

                        <div class="card-title mt-4">
                            <h2>Chọn nhà cung cấp cho từng vật liệu</h2>
                        </div>

                        <table class="table">

                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>ID vật liệu</th>
                                    <th>Tên vật liệu</th>
                                    <th>ĐVT</th>
                                    <th>Số lượng</th>
                                    <th>Nhà cung cấp</th>
                                </tr>
                            </thead>

                            <tbody>

                                <c:forEach items="${items}"
                                           var="item"
                                           varStatus="loop">

                                    <tr>

                                        <td>${loop.index + 1}</td>

                                        <td>
                                            ${item.materialId}
                                        </td>

                                        <td>
                                            ${item.materialName}
                                        </td>

                                        <td>
                                            ${item.unit}
                                        </td>

                                        <td>
                                            ${item.quantity}
                                        </td>

                                        <td>

                                            <c:set var="suppliers"
                                                   value="${supplierMaterialMap[item.id]}"/>

                                            <c:choose>

                                                <c:when test="${empty suppliers}">

                                                    <span class="text-danger">
                                                        Chưa có nhà cung cấp
                                                    </span>

                                                </c:when>

                                                <c:otherwise>

                                                    <div class="supplier-list">

                                                        <c:forEach items="${suppliers}"
                                                                   var="sm">

                                                            <label class="supplier-option">

                                                                <input type="checkbox"
                                                                       name="supplier_${item.id}"
                                                                       value="${sm.supplier.supplierId}">

                                                                <span>
                                                                    ${sm.supplier.companyName}
                                                                </span>

                                                            </label>

                                                        </c:forEach>

                                                    </div>

                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                    </tr>

                                </c:forEach>

                            </tbody>

                        </table>

                        <!-- ========================= -->
                        <!-- BUTTON -->
                        <!-- ========================= -->

                        <!--                        <div class="action-buttons">
                        
                                                    <button type="submit"
                                                            class="btn btn-primary">
                        
                                                        <i class="fa-solid fa-paper-plane"></i>
                                                        Tạo và gửi yêu cầu báo giá
                        
                                                    </button>
                        
                                                </div>-->

                        <!--<form method="post" action="${pageContext.request.contextPath}/manager-import-rfqs&action=create">-->
                            <!--<input type="hidden" name="importRequestId" value="${importRequest.id}">-->

                        <!-- chọn nhà cung cấp, deadline, message... -->

                        <button type="submit" class="btn btn-primary">
                            Gửi RFQ
                        </button>
                        <!--</form>-->

                    </form>

                </section>

            </main>

        </div>

        <jsp:include page="/components/footer.jsp"/>

        <script>
            document.addEventListener('DOMContentLoaded', function() {
                var form = document.querySelector('form[action*="/manager-import/rfqs"]');
                var deadlineInput = document.getElementById('quotationDeadline');
                var errorDiv = document.getElementById('deadlineError');

                function validateDeadline() {
                    if (!deadlineInput || !deadlineInput.value) return true;

                    var selectedParts = deadlineInput.value.trim().split('-');
                    if (selectedParts.length !== 3) return true;

                    var selectedDate = new Date(parseInt(selectedParts[0]), parseInt(selectedParts[1]) - 1, parseInt(selectedParts[2]));
                    selectedDate.setHours(0, 0, 0, 0);

                    var today = new Date();
                    today.setHours(0, 0, 0, 0);

                    var maxDate = new Date();
                    maxDate.setHours(0, 0, 0, 0);
                    maxDate.setDate(maxDate.getDate() + 7);

                    if (selectedDate < today) {
                        if (errorDiv) {
                            errorDiv.textContent = 'Hạn báo giá không được chọn ngày trong quá khứ!';
                            errorDiv.style.display = 'block';
                        }
                        return false;
                    } else if (selectedDate > maxDate) {
                        if (errorDiv) {
                            errorDiv.textContent = 'Hạn báo giá tối đa chỉ được 7 ngày tính từ thời điểm hiện tại!';
                            errorDiv.style.display = 'block';
                        }
                        return false;
                    } else {
                        if (errorDiv) {
                            errorDiv.style.display = 'none';
                            errorDiv.textContent = '';
                        }
                        return true;
                    }
                }

                if (deadlineInput) {
                    deadlineInput.addEventListener('change', validateDeadline);
                    deadlineInput.addEventListener('input', validateDeadline);
                }

                if (form) {
                    form.addEventListener('submit', function(e) {
                        if (!validateDeadline()) {
                            e.preventDefault();
                            if (deadlineInput) deadlineInput.focus();
                        }
                    });
                }
            });
        </script>
    </body>
</html>