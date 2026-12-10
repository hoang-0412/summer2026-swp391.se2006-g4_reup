<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="model.User"%>
<%@page import="java.util.Map"%>
<%@page import="java.util.List"%>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    Map<String, Object> dbData = (Map<String, Object>) request.getAttribute("dashboardData");
%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CMMS - Dashboard Nhà Cung Cấp</title>

        <!-- Bootstrap 5.3.3 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <!-- FontAwesome 6.5.1 CSS -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" rel="stylesheet">

        <!-- Custom Dashboard styles -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/supplier-dashboard.css?v=<%= System.currentTimeMillis() %>">
    </head>

    <body>
        <!-- Include Header -->
        <jsp:include page="/components/header.jsp" />

        <div class="dashboard-wrapper">
            <!-- Left Sidebar -->
            <div class="sidebar-wrapper">
                <jsp:include page="/components/dashboard-sidebar.jsp"/>
            </div>

            <!-- Right Main Content Area -->
            <main class="dashboard-main">
                    <!-- Dashboard Header / Greeting -->
                    <div class="dashboard-header">
                        <div>
                            <h1 class="dashboard-title">DASHBOARD</h1>
                            <p class="dashboard-greeting">
                                Xin chào, <strong><%= (currentUser != null && currentUser.getFullName() != null) ? currentUser.getFullName() : "Công ty TNHH VLXD Nam Thắng" %></strong>
                            </p>
                        </div>
                    </div>

                    <!-- 4 Metric Cards Grid -->
                    <div class="metrics-grid">
                        <!-- Card 1: Yêu cầu nhập kho mới -->
                        <a href="${pageContext.request.contextPath}/supplier-po" class="metric-card metric-card-blue text-decoration-none">
                            <div class="metric-icon-box metric-icon-blue">
                                <i class="fa-solid fa-file-circle-plus"></i>
                            </div>
                            <div class="metric-details">
                                <span class="metric-label">Yêu cầu nhập kho mới</span>
                                <span class="metric-value"><%= dbData != null ? dbData.get("newImportRequestsCount") : 0 %></span>
                                <span class="metric-subtext"><i class="fa-solid fa-circle-dot text-primary me-1"></i>Chờ xử lý</span>
                            </div>
                        </a>

                        <!-- Card 2: Yêu cầu báo giá mới -->
                        <a href="${pageContext.request.contextPath}/supplier-rfq" class="metric-card metric-card-orange text-decoration-none">
                            <div class="metric-icon-box metric-icon-orange">
                                <i class="fa-solid fa-clock"></i>
                            </div>
                            <div class="metric-details">
                                <span class="metric-label">Yêu cầu báo giá mới</span>
                                <span class="metric-value"><%= (dbData != null && dbData.get("latestRFQs") != null) ? ((List<?>) dbData.get("latestRFQs")).size() : 0 %></span>
                                <span class="metric-subtext"><i class="fa-solid fa-hourglass-half text-warning me-1"></i>Cần phản hồi</span>
                            </div>
                        </a>

                        <!-- Card 3: Tổng số lượng -->
                        <div class="metric-card metric-card-purple" id="cardTotalQty" style="cursor: pointer;" data-history-url="${pageContext.request.contextPath}/supplier-po-history">
                            <div class="metric-icon-box metric-icon-purple">
                                <i class="fa-solid fa-boxes-stacked"></i>
                            </div>
                            <div class="metric-details">
                                <div class="d-flex align-items-center justify-content-between mb-1">
                                    <span class="metric-label mb-0">TỔNG SỐ LƯỢNG</span>
                                    <select id="totalQtyPeriodFilter" 
                                            data-week="<%= dbData != null && dbData.get("totalQtyWeek") != null ? dbData.get("totalQtyWeek") : 0 %>"
                                            data-month="<%= dbData != null && dbData.get("totalQtyMonth") != null ? dbData.get("totalQtyMonth") : (dbData != null ? dbData.get("totalQuantity") : 0) %>"
                                            data-year="<%= dbData != null && dbData.get("totalQtyYear") != null ? dbData.get("totalQtyYear") : 0 %>"
                                            class="form-select form-select-sm border-0 bg-light fw-bold text-dark py-0 pe-4 ps-2 rounded-pill" 
                                            style="width: auto; cursor: pointer; font-size: 11px; box-shadow: none;">
                                        <option value="week">Tuần</option>
                                        <option value="month" selected>Tháng</option>
                                        <option value="year">Năm</option>
                                    </select>
                                </div>
                                <span class="metric-value" id="totalQtyValue"><%= dbData != null ? String.format("%,d", dbData.get("totalQtyMonth") != null ? dbData.get("totalQtyMonth") : (dbData.get("totalQuantity") != null ? dbData.get("totalQuantity") : 0)) : 0 %></span>
                                <span class="metric-subtext"><i class="fa-solid fa-truck-ramp-box text-purple me-1"></i>Vật tư</span>
                            </div>
                        </div>

                        <!-- Card 4: Tổng giá trị -->
                        <div class="metric-card metric-card-emerald" id="cardTotalVal" style="cursor: pointer;" data-history-url="${pageContext.request.contextPath}/supplier-po-history">
                            <div class="metric-icon-box metric-icon-emerald">
                                <i class="fa-solid fa-wallet"></i>
                            </div>
                            <div class="metric-details">
                                <div class="d-flex align-items-center justify-content-between mb-1">
                                    <span class="metric-label mb-0">TỔNG GIÁ TRỊ</span>
                                    <select id="totalValPeriodFilter" 
                                            data-week="<%= dbData != null && dbData.get("totalValWeek") != null ? String.format("%.0f", (Double)dbData.get("totalValWeek")) : 0 %>"
                                            data-month="<%= dbData != null && dbData.get("totalValMonth") != null ? String.format("%.0f", (Double)dbData.get("totalValMonth")) : (dbData != null && dbData.get("totalValue") != null ? String.format("%.0f", (Double)dbData.get("totalValue")) : 0) %>"
                                            data-year="<%= dbData != null && dbData.get("totalValYear") != null ? String.format("%.0f", (Double)dbData.get("totalValYear")) : 0 %>"
                                            class="form-select form-select-sm border-0 bg-light fw-bold text-dark py-0 pe-4 ps-2 rounded-pill" 
                                            style="width: auto; cursor: pointer; font-size: 11px; box-shadow: none;">
                                        <option value="week">Tuần</option>
                                        <option value="month" selected>Tháng</option>
                                        <option value="year">Năm</option>
                                    </select>
                                </div>
                                <span class="metric-value metric-value-money" id="totalValValue"><%= dbData != null ? String.format("%,.0f", dbData.get("totalValMonth") != null ? (Double)dbData.get("totalValMonth") : (dbData.get("totalValue") != null ? (Double)dbData.get("totalValue") : 0.0)) : "0" %></span>
                                <span class="metric-subtext"><i class="fa-solid fa-coins text-emerald me-1"></i>VND</span>
                            </div>
                        </div>
                    </div>

                    <!-- Charts Grid -->
                    <div class="charts-grid">
                        <div class="chart-card">
                            <div class="chart-card-header">
                                <h2 class="chart-card-title">Hiệu suất cung cấp vật tư (6 tháng gần nhất)</h2>
                            </div>
                            <div class="chart-container bar-chart-container">
                                <canvas id="barChart"></canvas>
                            </div>
                        </div>

                        <div class="chart-card">
                            <div class="chart-card-header">
                                <h2 class="chart-card-title">Tỉ trọng vật tư</h2>
                            </div>
                            <div class="chart-container pie-chart-container">
                                <canvas id="pieChart"></canvas>
                            </div>
                        </div>
                    </div>

                    <!-- Tables Grid -->
                    <div class="tables-grid">
                        <!-- Table Left: Latest RFQs -->
                        <div class="table-card">
                            <div class="table-card-header">
                                <h2 class="table-card-title">Yêu cầu báo giá mới nhất</h2>
                                <a href="${pageContext.request.contextPath}/supplier-rfq" class="sidebar-link" data-page="rfq-list">Xem tất cả</a>
                            </div>
                            <div class="table-responsive">
                                <table class="table custom-table">
                                    <thead>
                                        <tr>
                                            <th>STT</th>
                                            <th>Mã RFQ</th>
                                            <th>Người gửi</th>
                                            <th>Số vật tư</th>
                                            <th>Hạn chót</th>
                                            <th>Trạng thái</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <%
                                            List<Map<String, Object>> latestRFQs = dbData != null ? (List<Map<String, Object>>) dbData.get("latestRFQs") : null;
                                            if (latestRFQs == null || latestRFQs.isEmpty()) {
                                        %>
                                            <tr>
                                                <td colspan="6" class="text-center text-muted">Không có yêu cầu mới nào</td>
                                            </tr>
                                        <%
                                            } else {
                                                int stt = 1;
                                                for (Map<String, Object> rfq : latestRFQs) {
                                                    String badgeClass = "badge-custom";
                                                    String statusText = "Chờ báo giá";
                                                    String extraStyle = "background-color: var(--icon-blue-bg); color: var(--icon-blue-fg);";

                                                    int daysLeft = rfq.get("daysLeft") != null ? (Integer) rfq.get("daysLeft") : -999;
                                                    boolean isUrgent = (daysLeft >= 0 && daysLeft <= 3);
                                                    String rowClass = isUrgent ? "row-urgent" : "";
                                        %>
                                        <tr class="<%= rowClass %>">
                                            <td><%= stt++ %></td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/supplier-rfq-detail?id=<%= rfq.get("rfqId") %>" class="text-decoration-none fw-bold text-primary">
                                                    <%= rfq.get("rfqCode") %>
                                                </a>
                                            </td>
                                            <td><%= rfq.get("managerName") %></td>
                                            <td><%= rfq.get("totalItems") %> vật tư</td>
                                            <td><%= rfq.get("deadline") %></td>
                                            <td><span class="<%= badgeClass %>" style="<%= extraStyle %>"><%= statusText %></span></td>
                                        </tr>
                                        <%
                                                }
                                            }
                                        %>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        <!-- Table Right: Latest Purchase Orders -->
                        <div class="table-card">
                            <div class="table-card-header">
                                <h2 class="table-card-title">Danh sách đơn nhập mới nhất</h2>
                                <a href="${pageContext.request.contextPath}/supplier-po" class="sidebar-link" data-page="purchase-orders">Xem tất cả</a>
                            </div>
                            <div class="table-responsive">
                                <table class="table custom-table">
                                    <thead>
                                        <tr>
                                            <th>STT</th>
                                            <th>Mã PO</th>
                                            <th>Giá đơn</th>
                                            <th>Hạn giao</th>
                                            <th>Trạng thái</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <%
                                            List<Map<String, Object>> latestPurchaseOrders = dbData != null ? (List<Map<String, Object>>) dbData.get("latestPurchaseOrders") : null;
                                            if (latestPurchaseOrders == null || latestPurchaseOrders.isEmpty()) {
                                        %>
                                            <tr>
                                                <td colspan="5" class="text-center text-muted">Không có đơn hàng nào của bạn</td>
                                            </tr>
                                        <%
                                            } else {
                                                int stt = 1;
                                                for (Map<String, Object> order : latestPurchaseOrders) {
                                                    String badgeClass = "badge-custom";
                                                    String statusText = "Chờ xử lý";
                                                    String extraStyle = "background-color: var(--icon-orange-bg); color: var(--icon-orange-fg);";
                                                    
                                                    int daysLeft = order.get("daysLeft") != null ? (Integer) order.get("daysLeft") : -999;
                                                    boolean isUrgent = (daysLeft >= 0 && daysLeft <= 3);
                                                    String rowClass = isUrgent ? "row-urgent" : "";
                                        %>
                                            <tr class="<%= rowClass %>">
                                                <td><%= stt++ %></td>
                                                <td>
                                                    <span class="fw-bold text-dark">
                                                        <%= order.get("poId") %>
                                                    </span>
                                                </td>
                                                <td>
                                                    <%= order.get("totalAmount") != null ? String.format("%,.0f đ", (Double) order.get("totalAmount")) : "0 đ" %>
                                                </td>
                                                <td>
                                                    <%= order.get("expectedDate") %>
                                                </td>
                                                <td>
                                                    <span class="<%= badgeClass %>" style="<%= extraStyle %>">
                                                        <%= statusText %>
                                                    </span>
                                                </td>
                                            </tr>
                                        <%
                                                }
                                            }
                                        %>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </main>

        </div>

        <!-- Include Footer -->
        <jsp:include page="/components/footer.jsp" />

        <!-- Bootstrap 5.3.3 JS Bundle -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <!-- Chart.js library via CDN -->
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

        <!-- Define global variables for Chart.js from database -->
        <script>
            <%
                List<String> chartMonths = dbData != null ? (List<String>) dbData.get("chartMonths") : new java.util.ArrayList<>();
                List<Integer> chartQuantities = dbData != null ? (List<Integer>) dbData.get("chartQuantities") : new java.util.ArrayList<>();
                List<Double> chartValues = dbData != null ? (List<Double>) dbData.get("chartValues") : new java.util.ArrayList<>();
                List<String> pieLabels = dbData != null ? (List<String>) dbData.get("pieLabels") : new java.util.ArrayList<>();
                List<Integer> pieData = dbData != null ? (List<Integer>) dbData.get("pieData") : new java.util.ArrayList<>();
                List<String> pieUnits = dbData != null ? (List<String>) dbData.get("pieUnits") : new java.util.ArrayList<>();
            %>
            var chartLabels = [
                <% for (int i = 0; i < chartMonths.size(); i++) { %>
                    '<%= chartMonths.get(i) %>'<%= i < chartMonths.size() - 1 ? "," : "" %>
                <% } %>
            ];
            var chartQuantities = [
                <% for (int i = 0; i < chartQuantities.size(); i++) { %>
                    <%= chartQuantities.get(i) %><%= i < chartQuantities.size() - 1 ? "," : "" %>
                <% } %>
            ];
            var chartValues = [
                <% for (int i = 0; i < chartValues.size(); i++) { %>
                    <%= chartValues.get(i) %><%= i < chartValues.size() - 1 ? "," : "" %>
                <% } %>
            ];
            var pieLabels = [
                <% for (int i = 0; i < pieLabels.size(); i++) { %>
                    '<%= pieLabels.get(i) %>'<%= i < pieLabels.size() - 1 ? "," : "" %>
                <% } %>
            ];
            var pieData = [
                <% for (int i = 0; i < pieData.size(); i++) { %>
                    <%= pieData.get(i) %><%= i < pieData.size() - 1 ? "," : "" %>
                <% } %>
            ];
            var pieUnits = [
                <% for (int i = 0; i < pieUnits.size(); i++) { %>
                    '<%= pieUnits.get(i) %>'<%= i < pieUnits.size() - 1 ? "," : "" %>
                <% } %>
            ];
        </script>

        <!-- Custom Dashboard JS -->
        <script src="${pageContext.request.contextPath}/js/supplier-dashboard.js?v=<%= System.currentTimeMillis() %>"></script>
    </body>
</html>
