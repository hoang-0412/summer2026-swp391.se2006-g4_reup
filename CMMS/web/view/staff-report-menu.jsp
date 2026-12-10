<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Báo cáo & Kiểm kê</title>

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-report-menu.css">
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
                    <h2>Báo cáo & Kiểm kê</h2>

                    <div class="menu-grid">
                        <a class="menu-card" href="${pageContext.request.contextPath}/staff-import-audit-report">
                            <i class="fa-solid fa-file-invoice"></i>
                            <span>Báo cáo kiểm kho</span>
                        </a>

                        <a class="menu-card" href="${pageContext.request.contextPath}/staff-export-packing-checklist">
                            <i class="fa-solid fa-list-check"></i>
                            <span>Checklist đóng gói</span>
                        </a>
                    </div>
                </section>
            </main>
        </div>

        <jsp:include page="/components/footer.jsp"/>
    </body>
</html>
