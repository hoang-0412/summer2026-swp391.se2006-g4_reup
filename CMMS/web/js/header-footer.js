document.addEventListener("DOMContentLoaded", function () {
    // 1. Dynamic Scroll Effect for Navbar
    const navbar = document.querySelector(".navbar-custom");
    if (navbar) {
        window.addEventListener("scroll", function () {
            if (window.scrollY > 50) {
                navbar.classList.add("scrolled");
            } else {
                navbar.classList.remove("scrolled");
            }
        });
    }

    // 2. Automatically highlight the active navigation item based on window.location
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll(".navbar-custom .nav-link");

    if (navLinks.length > 0) {
        navLinks.forEach(link => {
            const href = link.getAttribute("href");
            if (href && href !== "#" && currentPath.includes(href)) {
                navLinks.forEach(item => item.classList.remove("active"));
                link.classList.add("active");
            }
        });
    }

    // 3. User avatar dropdown toggle
    const avatarBtn = document.getElementById("userAvatarBtn");
    const userMenu  = document.getElementById("userMenu");

    if (avatarBtn && userMenu) {
        avatarBtn.addEventListener("click", function (e) {
            e.stopPropagation();
            const isOpen = userMenu.classList.toggle("show");
            avatarBtn.setAttribute("aria-expanded", isOpen ? "true" : "false");

            // Re-trigger slide-in animation on every open
            if (isOpen) {
                userMenu.style.animation = "none";
                userMenu.offsetHeight; // force reflow
                userMenu.style.animation = "";
            }
        });

        // Close when clicking anywhere outside the dropdown
        document.addEventListener("click", function () {
            if (userMenu.classList.contains("show")) {
                userMenu.classList.remove("show");
                avatarBtn.setAttribute("aria-expanded", "false");
            }
        });

        // Prevent clicks inside the menu from closing it immediately
        userMenu.addEventListener("click", function (e) {
            e.stopPropagation();
        });
    }

    console.log("CMMS Header-Footer Components Loaded Successfully.");
});