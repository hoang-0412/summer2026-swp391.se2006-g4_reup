<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@page import="model.User" %>
        <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <% User currentUser=(User) session.getAttribute("currentUser"); %>
                <!DOCTYPE html>
                <html lang="en">

                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>CMMS - Staff-Dashboard</title>

                    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
                        rel="stylesheet">

                    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css"
                        rel="stylesheet">

                    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/staff-dashboard.css">
                </head>

                <body>
                    <jsp:include page="/components/header.jsp" />

                    <%-- Khung Wrapper chính bọc Sidebar và Nội dung Staff --%>
                        <div class="dashboard-wrapper">

                            <div class="sidebar-wrapper">
                                <jsp:include page="/components/dashboard-sidebar.jsp" />
                            </div>

                            <main class="content">
                                <div class="dashboard-title-row">
                                    <h1>Dashboard</h1>
                                    <div class="last-updated">
                                        Last updated: <span id="lastUpdatedTime">N/A</span>
                                    </div>
                                </div>

                                <div class="kpi-grid">
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-truck"></i></span> Đơn nhập mới chờ duyệt</h3>
                                        <p>${pendingImport != null ? pendingImport : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-dolly"></i></span> Đơn xuất mới chờ duyệt</h3>
                                        <p>${pendingExport != null ? pendingExport : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-box-open"></i></span> Hàng chờ</h3>
                                        <p>${packingQueue != null ? packingQueue : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-triangle-exclamation"></i></span> Thiếu hụt</h3>
                                        <p>${shortageAlerts != null ? shortageAlerts : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-download"></i></span> Nhập kho</h3>
                                        <p>${monthlyImportQty != null ? monthlyImportQty : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-upload"></i></span> Xuất kho</h3>
                                        <p>${monthlyExportQty != null ? monthlyExportQty : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-cubes"></i></span> Tổng vật tư</h3>
                                        <p>${totalMaterials != null ? totalMaterials : 0}</p>
                                    </div>
                                    <div class="card">
                                        <h3><span class="icon-box"><i class="fa-solid fa-list-ul"></i></span> Tổng danh mục</h3>
                                        <p>${totalCategories != null ? totalCategories : 0}</p>
                                    </div>
                                </div>

                                <div class="chart-row">
                                    <div class="chart-box">
                                        <h3>Số đơn Nhập &amp; Xuất</h3>
                                        <canvas id="barChart" data-import='${importDataJson}' data-export='${exportDataJson}'></canvas>
                                    </div>
                                    <div class="chart-box">
                                        <h3>Tỉ trọng vật tư</h3>
                                        <canvas id="pieChart" data-labels='${categoryLabelsJson}' data-values='${categoryValuesJson}'></canvas>
                                    </div>
                                </div>
                            </main>
                        </div>

                        <jsp:include page="/components/footer.jsp" />

                        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
                        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
                        <script src="${pageContext.request.contextPath}/js/staff-dashboard.js"></script>
                </body>