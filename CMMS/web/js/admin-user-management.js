/* =========================================================
 ADMIN USER MANAGEMENT JS
 File: web/js/admin-user-management.js
 ========================================================= */

console.log("admin-user-management.js loaded");

document.addEventListener("DOMContentLoaded", function () {
    console.log("Admin User Management DOM ready");

    /* ---------- Helper functions ---------- */
    function resetSubmitButton(form) {
        var submitButton = form.querySelector("button[type='submit']");

        if (submitButton) {
            submitButton.disabled = false;
            submitButton.classList.remove("disabled");

            var oldText = submitButton.getAttribute("data-old-text");
            if (oldText) {
                submitButton.innerHTML = oldText;
            }
        }
    }
    function openModal(modalId) {
        var modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.add("active");
        } else {
            console.warn("Không tìm thấy modal:", modalId);
        }
    }

    function closeModal(modalId) {
        var modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.remove("active");
        }
    }

    function closeAllModals() {
        var modals = document.querySelectorAll(".user-modal-backdrop.active");
        modals.forEach(function (modal) {
            modal.classList.remove("active");
        });
    }

    /* ---------- Open modal by data-open-modal ---------- */

    var openModalButtons = document.querySelectorAll("[data-open-modal]");

    openModalButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            var modalId = button.getAttribute("data-open-modal");
            openModal(modalId);
        });
    });
    /* ---------- Close modal by data-close-modal ---------- */

    var closeModalButtons = document.querySelectorAll("[data-close-modal]");

    closeModalButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            var modalId = button.getAttribute("data-close-modal");
            closeModal(modalId);
        });
    });

    /* ---------- Click backdrop to close ---------- */

    var backdrops = document.querySelectorAll(".user-modal-backdrop");

    backdrops.forEach(function (backdrop) {
        backdrop.addEventListener("click", function (event) {
            if (event.target === backdrop) {
                backdrop.classList.remove("active");
            }
        });
    });

    /* ---------- ESC to close ---------- */

    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") {
            closeAllModals();
        }
    });

    /* ---------- Open update role modal ---------- */

    var roleButtons = document.querySelectorAll("[data-open-role-modal='true']");

    roleButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            var userId = button.getAttribute("data-user-id");
            var username = button.getAttribute("data-username");
            var roleId = button.getAttribute("data-role-id");

            var modal = document.getElementById("updateRoleModal");
            var userIdInput = document.getElementById("roleModalUserId");
            var usernameLabel = document.getElementById("roleModalUsername");
            var roleSelect = document.getElementById("roleModalRoleId");

            if (userIdInput) {
                userIdInput.value = userId;
            }

            if (usernameLabel) {
                usernameLabel.textContent = username;
            }

            if (roleSelect) {
                roleSelect.value = roleId;
            }

            if (modal) {
                modal.classList.add("active");
            } else {
                console.warn("Không tìm thấy modal đổi role: updateRoleModal");
            }
        });
    });

    /* ---------- Confirm lock/unlock ---------- */

    var confirmButtons = document.querySelectorAll("[data-confirm]");

    confirmButtons.forEach(function (button) {
        button.addEventListener("click", function (event) {
            var message = button.getAttribute("data-confirm");

            if (message && !window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    /* ---------- Optional: prevent double submit ---------- */

    var forms = document.querySelectorAll("form");

    forms.forEach(function (form) {
        form.addEventListener("submit", function () {
            var submitButton = form.querySelector("button[type='submit']");

            if (submitButton) {
                submitButton.disabled = true;
                submitButton.classList.add("disabled");

                var oldText = submitButton.innerHTML;
                submitButton.setAttribute("data-old-text", oldText);
                submitButton.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Đang xử lý...';
            }
        });
    });
    /* ---------- Action dropdown - giữ nguyên thao tác, chỉ sửa vị trí hiển thị ---------- */

    var actionToggles = document.querySelectorAll("[data-action-toggle]");

    function closeAllActionDropdowns() {
        document.querySelectorAll(".user-action-dropdown.open").forEach(function (dropdown) {
            dropdown.classList.remove("open");

            var menu = dropdown.querySelector(".user-action-menu");
            if (menu) {
                menu.style.top = "";
                menu.style.left = "";
            }
        });
    }

    function setActionMenuPosition(button, menu) {
        var buttonRect = button.getBoundingClientRect();

        // Mở trước để lấy đúng kích thước menu
        menu.style.visibility = "hidden";
        menu.style.display = "block";

        var menuRect = menu.getBoundingClientRect();

        var gap = 8;
        var padding = 8;

        var top = buttonRect.bottom + gap;
        var left = buttonRect.right - menuRect.width;

        // Không cho menu bị tràn trái
        if (left < padding) {
            left = padding;
        }

        // Không cho menu bị tràn phải
        if (left + menuRect.width > window.innerWidth - padding) {
            left = window.innerWidth - menuRect.width - padding;
        }

        // Nếu gần cuối màn hình thì mở menu lên phía trên
        if (top + menuRect.height > window.innerHeight - padding) {
            top = buttonRect.top - menuRect.height - gap;
        }

        // Không cho menu bị tràn lên trên
        if (top < padding) {
            top = padding;
        }

        menu.style.left = left + "px";
        menu.style.top = top + "px";

        menu.style.visibility = "";
        menu.style.display = "";
    }

    actionToggles.forEach(function (button) {
        button.addEventListener("click", function (event) {
            event.preventDefault();
            event.stopPropagation();

            var dropdown = button.closest(".user-action-dropdown");
            if (!dropdown) {
                return;
            }

            var menu = dropdown.querySelector(".user-action-menu");
            if (!menu) {
                return;
            }

            var isOpening = !dropdown.classList.contains("open");

            closeAllActionDropdowns();

            if (isOpening) {
                dropdown.classList.add("open");
                setActionMenuPosition(button, menu);
            }
        });
    });

    document.addEventListener("click", function () {
        closeAllActionDropdowns();
    });

    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") {
            closeAllActionDropdowns();
        }
    });

    window.addEventListener("resize", function () {
        closeAllActionDropdowns();
    });

    window.addEventListener(
            "scroll",
            function () {
                closeAllActionDropdowns();
            },
            true
            );

    document.querySelectorAll(".user-action-menu").forEach(function (menu) {
        menu.addEventListener("click", function (event) {
            // Giữ nguyên thao tác bên trong menu:
            // - Đổi role vẫn mở modal
            // - Khóa/Mở khóa vẫn submit form
            // Chỉ chặn click lan ra document để menu không tự đóng trước khi xử lý.
            event.stopPropagation();
        });
    });
});