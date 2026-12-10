<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="model.User"%>
<%
    User currentUser = (User) session.getAttribute("currentUser");
%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Staff-Dashboard</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/manager-dashboard1.css">

    </head>

    <body>
        <jsp:include page="/components/header.jsp" />

        <%-- Khung Wrapper chính bọc Sidebar và Nội dung Staff --%>
        <div class="dashboard-wrapper">

            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp" />
            </div>

            <main class="content">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                    <h1>Dashboard</h1>
                    <div class="last-updated">
                        Last updated: <span id="lastUpdatedTime">N/A</span>
                    </div>
                </div>

                <div class="kpi-grid">
                    <div class="card"><h3><span class="icon-box"><i class="fa-solid fa-truck"></i></span> Yêu cầu xuất kho</h3><p>${pendingImport != null ? pendingImport : 0}</p></div>
                    <div class="card"><h3><span class="icon-box"><i class="fa-solid fa-dolly"></i></span> Yêu cầu nhập kho</h3><p>${pendingExport != null ? pendingExport : 0}</p></div>
                    <div class="card"><h3><span class="icon-box"><i class="fa-solid fa-triangle-exclamation"></i></span> Báo giá</h3><p>${quote != null ? quote : 0}</p></div>
                    <div class="card"><h3><span class="icon-box"><i class="fa-solid fa-download"></i></span> Giá trị tồn kho</h3><p>${inventoryValue != null ? inventoryValue : 0}</p></div>
                    <div class="card"><h3><span class="icon-box"><i class="fa-solid fa-upload"></i></span> Công nợ khách hàng</h3><p>${customerDebt != null ? customerDebt : 0}</p></div>
                    <div class="card"><h3><span class="icon-box"><i class="fa-solid fa-cubes"></i></span> Công nợ nhà cung cấp</h3><p>${supplierDebt != null ? supplierDebt : 0}</p></div>
                </div>

                <!-- Row 1 -->
                <div class="chart-row">

                    <div class="chart-card">
                        <h3>Thống kê nhập kho</h3>
                        <canvas id="importChart"></canvas>
                    </div>

                    <div class="chart-card">
                        <h3>Thống kê xuất kho</h3>
                        <canvas id="exportChart"></canvas>
                    </div>

                </div>

                <!-- Row 2 -->
                <div class="chart-row">

                    <div class="chart-card">
                        <h3>Doanh thu theo tháng</h3>
                        <canvas id="revenueChart"></canvas>
                    </div>

                    <div class="chart-card">
                        <h3>Vật liệu bán chạy</h3>
                        <canvas id="materialChart"></canvas>
                    </div>

                </div>

                <!-- Tasks -->
                <div class="chart-card">

                    <h3>Công việc cần xử lý</h3>

                    <table class="activity-table">

                        <thead>
                            <tr>
                                <th>Nội dung</th>
                                <th>Số lượng</th>
                            </tr>
                        </thead>

                        <tbody>

                            <tr>
                                <td>Nhu cầu nhập hàng chờ duyệt</td>
                                <td>5</td>
                            </tr>

                            <tr>
                                <td>Báo giá cần xem xét</td>
                                <td>3</td>
                            </tr>

                            <tr>
                                <td>Đơn bán hàng chờ duyệt</td>
                                <td>8</td>
                            </tr>

                            <tr>
                                <td>Đơn đặt hàng chờ giao</td>
                                <td>4</td>
                            </tr>

                        </tbody>

                    </table>

                </div>

            </main>
        </div>

        <jsp:include page="/components/footer.jsp" />

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

        <script src="${pageContext.request.contextPath}/js/manager-dashboard.js"></script>
    </body>
</html>