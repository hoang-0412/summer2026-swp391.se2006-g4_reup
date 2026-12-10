<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Quản lý nhập kho</title>

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-import-menu.css">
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
                <section class="content-card">
                    <h2>Quản lý nhập kho</h2>

                    <div class="menu-grid">
                        <a class="menu-card" href="${pageContext.request.contextPath}/manager-import/irs">
                            <i class="fa-solid fa-file-circle-plus"></i>
                            <span>Yêu cầu nhập</span>
                        </a>

                        <a class="menu-card" href="${pageContext.request.contextPath}/manager-import/rfqs">
                            <i class="fa-solid fa-file-invoice-dollar"></i>
                            <span>Yêu cầu báo giá</span>
                        </a>

                        <a class="menu-card" href="${pageContext.request.contextPath}/manager-import-quotation">
                            <i class="fa-solid fa-tags"></i>
                            <span>Báo giá</span>
                        </a>

                        <a class="menu-card" href="${pageContext.request.contextPath}/manager-import-purchase-order">
                            <i class="fa-solid fa-cart-shopping"></i>
                            <span>Đơn đặt hàng</span>
                        </a>

                    </div>
                </section>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp"/>
    </body>
</html>
