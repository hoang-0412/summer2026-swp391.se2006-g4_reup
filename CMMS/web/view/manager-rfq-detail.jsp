<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Chi tiết yêu cầu báo giá</title>

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-rfq-detail.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">
    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="main-content">

                <!--                <header class="topbar">
                                    <div>
                                        <h1>Chi tiết Yêu cầu báo giá</h1>
                                        <p>Nhập vật liệu / Yêu cầu báo giá / Chi tiết</p>
                                    </div>
                                </header>-->

                <section class="content-card">

                    <div class="detail-header">
                        <a class="btn-back" href="${pageContext.request.contextPath}/manager-import/rfqs">
                            <i class="fa-solid fa-arrow-left"></i>
                            Quay lại
                        </a>
                    </div>

                    <div class="card-title">
                        <h2>Thông tin yêu cầu báo giá</h2>

                        <c:choose>
                            <c:when test="${rfq.status == 'SENT'}">
                                <span class="badge sent">Đã gửi</span>
                            </c:when>
                            <c:when test="${rfq.status == 'QUOTED'}">
                                <span class="badge quoted">Đã nhận báo giá</span>
                            </c:when>
                            <c:when test="${rfq.status == 'CLOSED'}">
                                <span class="badge closed">Đã đóng</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge draft">${rfq.status}</span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="rfq-info-box">
                        <div class="info-grid">

                            <div class="info-item">
                                <label>Mã YCBG</label>
                                <p>${rfq.rfqCode}</p>
                            </div>

                            <div class="info-item">
                                <label>Mã yêu cầu nhập</label>
                                <p>
                                    <a class="import-request-link"
                                       href="${pageContext.request.contextPath}/manager-import/irs?action=detail&id=${rfq.importRequest.id}">
                                        ${rfq.importRequest.requestCode}
                                    </a>
                                </p>
                            </div>

                            <div class="info-item">
                                <label>Nhà cung cấp</label>
                                <p>${rfq.supplier.companyName}</p>
                            </div>

                            <div class="info-item">
                                <label>Người tạo</label>
                                <p>
                                    <c:choose>
                                        <c:when test="${not empty rfq.createdBy.fullName}">
                                            ${rfq.createdBy.fullName}
                                        </c:when>
                                        <c:otherwise>-</c:otherwise>
                                    </c:choose>
                                </p>
                            </div>

                            <div class="info-item">
                                <label>Ngày tạo</label>
                                <p>
                                    <fmt:formatDate value="${rfq.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                </p>
                            </div>

                            <div class="info-item">
                                <label>Hạn báo giá</label>
                                <p>
                                    <fmt:formatDate value="${rfq.quotationDeadline}" pattern="dd/MM/yyyy"/>
                                </p>
                            </div>

                            <div class="info-item">
                                <label>Hình thức báo giá</label>
                                <p>${rfq.pricingType}</p>
                            </div>

                            <div class="info-item">
                                <label>Thời gian gửi</label>
                                <p>
                                    <fmt:formatDate value="${rfq.sentAt}" pattern="dd/MM/yyyy HH:mm"/>
                                </p>
                            </div>

                            <div class="info-item">
                                <label>Số loại vật liệu</label>
                                <p>${rfq.itemCount}</p>
                            </div>
                        </div>

                        <div class="message-box">
                            <label>Nội dung gửi nhà cung cấp</label>
                            <p>
                                <c:choose>
                                    <c:when test="${empty rfq.supplierMessage}">
                                        -
                                    </c:when>
                                    <c:otherwise>
                                        ${rfq.supplierMessage}
                                    </c:otherwise>
                                </c:choose>
                            </p>
                        </div>
                    </div>

                    <div class="supplier-card">
                        <h2>Thông tin nhà cung cấp</h2>

                        <div class="supplier-grid">
                            <div class="info-item">
                                <label>Tên nhà cung cấp</label>
                                <p>${rfq.supplier.companyName}</p>
                            </div>

                            <div class="info-item">
                                <label>Người liên hệ</label>
                                <p>${rfq.supplier.contactPerson}</p>
                            </div>

                            <div class="info-item">
                                <label>Email</label>
                                <p>${rfq.supplier.email}</p>
                            </div>

                            <div class="info-item">
                                <label>Số điện thoại</label>
                                <p>${rfq.supplier.phone}</p>
                            </div>

                            <div class="info-item full">
                                <label>Địa chỉ</label>
                                <p>${rfq.supplier.address}</p>
                            </div>
                        </div>
                    </div>

                    <div class="section-title">
                        <h2>Danh sách vật liệu yêu cầu báo giá</h2>
                    </div>

                    <div class="table-wrapper">
                        <table>
                            <thead>
                                <tr>
                                    <th>STT</th>
                                    <th>ID vật liệu</th>
                                    <th>Tên vật liệu</th>
                                    <th>ĐVT</th>
                                    <th>Số lượng</th>
                                    <th>Ghi chú</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:choose>
                                    <c:when test="${empty items}">
                                        <tr>
                                            <td colspan="6" style="text-align:center;">
                                                Không có vật liệu nào trong yêu cầu báo giá
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>
                                        <c:forEach var="item" items="${items}" varStatus="loop">
                                            <tr>
                                                <td>${loop.index + 1}</td>
                                                <td>${item.importRequestItem.materialId}</td>
                                                <td>${item.importRequestItem.materialName}</td>
                                                <td>${item.importRequestItem.unit}</td>
                                                <td>${item.importRequestItem.quantity}</td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${empty item.note}">
                                                            -
                                                        </c:when>
                                                        <c:otherwise>
                                                            ${item.note}
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                </section>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script>
            (function() {
                var rfqId = "${rfq.rfqId}";
                if (rfqId) {
                    try {
                        var viewed = JSON.parse(localStorage.getItem('viewedRfqIds') || '[]');
                        var strId = String(rfqId);
                        if (!viewed.includes(strId)) {
                            viewed.push(strId);
                            localStorage.setItem('viewedRfqIds', JSON.stringify(viewed));
                        }
                    } catch (e) {
                        console.error(e);
                    }
                }
            })();
        </script>
    </body>
</html>