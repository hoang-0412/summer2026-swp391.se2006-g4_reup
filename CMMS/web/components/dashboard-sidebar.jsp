<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/dashboard-sidebar.css?v=<%= System.currentTimeMillis() %>">

<script src="${pageContext.request.contextPath}/js/dashboard-sidebar.js"
defer></script>

<aside class="dashboard-sidebar">

    <ul class="dashboard-sidebar-nav">

        <c:forEach items="${sessionScope.sidebarMenus}" var="menu">

            <li>
                <a href="${pageContext.request.contextPath}${menu.menuUrl}"
                   class="dashboard-sidebar-link">

                    <i class="${menu.iconClass}"></i>

                    <span>${menu.menuName}</span>

                </a>
            </li>

        </c:forEach>

    </ul>

</aside>