document.addEventListener("DOMContentLoaded", function () {
    const sidebarLinks = document.querySelectorAll(".sidebar-link");
    const currentPath = window.location.pathname;

    // Tự động gán class "active" cho mục khớp với đường dẫn URL hiện tại
    sidebarLinks.forEach(link => {
        const href = link.getAttribute("href");
        if (href && href !== "#") {
            // So sánh phần cuối URL (tránh trường hợp context path khác nhau)
            const linkPath = new URL(href, window.location.origin).pathname;
            if (currentPath === linkPath || currentPath.startsWith(linkPath + "/")) {
                sidebarLinks.forEach(item => item.classList.remove("active"));
                link.classList.add("active");
            }
        }
    });

    // Nếu không có mục nào được đánh dấu active, mặc định kích hoạt "Bảng điều khiển"
    const anyActive = document.querySelector(".sidebar-link.active");
    if (!anyActive) {
        const dashboardLink = document.querySelector(".sidebar-link[data-page='dashboard']");
        if (dashboardLink)
            dashboardLink.classList.add("active");
    }
});