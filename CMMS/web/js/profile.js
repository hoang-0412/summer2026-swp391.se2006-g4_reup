document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    // ==========================================
    // 1. XỬ LÝ CHUYỂN TAB
    // ==========================================
    var tabButtons = document.querySelectorAll(".tab-btn");
    var tabContents = document.querySelectorAll(".tab-content");

    tabButtons.forEach(function (btn) {
        btn.addEventListener("click", function () {
            tabButtons.forEach(function (b) {
                b.classList.remove("active");
            });

            tabContents.forEach(function (c) {
                c.classList.remove("active");
            });

            btn.classList.add("active");

            var target = document.getElementById(btn.dataset.tab);
            if (target) {
                target.classList.add("active");
            }
        });
    });

    // ==========================================
    // 2. LẤY ELEMENT MODAL
    // ==========================================
    var profileModal = document.getElementById("profileModal");
    var openProfileBtn = document.getElementById("openModalBtn");
    var closeProfileBtn = document.getElementById("closeModalBtn");
    var cancelProfileBtn = document.getElementById("cancelModalBtn");

    var passwordModal = document.getElementById("passwordModal");
    var openPasswordBtn = document.getElementById("openPasswordModalBtn");
    var closePasswordBtn = document.getElementById("closePasswordModalBtn");
    var cancelPasswordBtn = document.getElementById("cancelPasswordModalBtn");

    // ==========================================
    // 3. HÀM MỞ / ĐÓNG MODAL
    // ==========================================
    function openModal(modalEl) {
        if (!modalEl)
            return;

        modalEl.classList.add("active");
        modalEl.classList.add("show");
        modalEl.style.display = "flex";

        document.body.style.overflow = "hidden";
    }

    function closeModal(modalEl) {
        if (!modalEl)
            return;

        modalEl.classList.remove("active");
        modalEl.classList.remove("show");
        modalEl.style.display = "none";

        document.body.style.overflow = "";

        if (modalEl === profileModal) {
            clearAllProfileErrors();
        }

        if (modalEl === passwordModal) {
            clearAllPasswordErrors();
        }
    }

    // ==========================================
    // 4. SỰ KIỆN MỞ / ĐÓNG PROFILE MODAL
    // ==========================================
    if (openProfileBtn && profileModal) {
        openProfileBtn.addEventListener("click", function () {
            openModal(profileModal);
        });
    }

    if (closeProfileBtn && profileModal) {
        closeProfileBtn.addEventListener("click", function () {
            closeModal(profileModal);
        });
    }

    if (cancelProfileBtn && profileModal) {
        cancelProfileBtn.addEventListener("click", function () {
            closeModal(profileModal);
        });
    }

    // ==========================================
    // 5. SỰ KIỆN MỞ / ĐÓNG PASSWORD MODAL
    // ==========================================
    if (openPasswordBtn && passwordModal) {
        openPasswordBtn.addEventListener("click", function () {
            openModal(passwordModal);
        });
    }

    if (closePasswordBtn && passwordModal) {
        closePasswordBtn.addEventListener("click", function () {
            closeModal(passwordModal);
        });
    }

    if (cancelPasswordBtn && passwordModal) {
        cancelPasswordBtn.addEventListener("click", function () {
            closeModal(passwordModal);
        });
    }

    // ==========================================
    // 6. ĐÓNG MODAL KHI CLICK RA NGOÀI
    // ==========================================
    if (profileModal) {
        profileModal.addEventListener("click", function (e) {
            if (e.target === profileModal) {
                closeModal(profileModal);
            }
        });
    }

    if (passwordModal) {
        passwordModal.addEventListener("click", function (e) {
            if (e.target === passwordModal) {
                closeModal(passwordModal);
            }
        });
    }

    // ==========================================
    // 7. ĐÓNG MODAL KHI NHẤN ESC
    // ==========================================
    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
            closeModal(profileModal);
            closeModal(passwordModal);
        }
    });

    // ==========================================
    // 8. TỰ ĐỘNG MỞ MODAL KHI SERVER TRẢ VỀ MESSAGE
    // ==========================================
    if (typeof HAS_SERVER_ERROR !== "undefined" && HAS_SERVER_ERROR) {
        openModal(profileModal);
    }

    if (typeof HAS_SERVER_SUCCESS !== "undefined" && HAS_SERVER_SUCCESS) {
        openModal(profileModal);
    }

    if (typeof HAS_PASSWORD_ERROR !== "undefined" && HAS_PASSWORD_ERROR) {
        openModal(passwordModal);
    }

    if (typeof HAS_PASSWORD_SUCCESS !== "undefined" && HAS_PASSWORD_SUCCESS) {
        openModal(passwordModal);
    }

    // ==========================================
    // 9. VALIDATE FORM PROFILE
    // ==========================================
    var profileRules = {
        "inp-fullName": {
            validate: function (v) {
                if (!v)
                    return "Full name cannot be empty.";
                if (v.length > 100)
                    return "Full name must be less than 100 characters.";

                // Cho phép chữ tiếng Việt, khoảng trắng, dấu chấm, gạch nối, nháy đơn
                if (!/^[\p{L} .'-]+$/u.test(v)) {
                    return "Full name contains invalid characters.";
                }

                return null;
            }
        },

        "inp-email": {
            validate: function (v) {
                if (!v) {
                    return "Email không được để trống.";
                }

                var emailInput = document.getElementById("inp-email");
                var roleId = emailInput ? emailInput.getAttribute("data-role-id") : "";

                var generalEmailRegex = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
                var gmailRegex = /^[A-Za-z0-9._%+-]+@gmail\.com$/;

                var isInternalRole = roleId === "1" || roleId === "2" || roleId === "3";
                var isSupplier = roleId === "4";

                if (!generalEmailRegex.test(v)) {
                    return "Email không đúng định dạng.";
                }

                if (isInternalRole && !gmailRegex.test(v)) {
                    return "Email của Admin, Manager và Staff phải có đuôi @gmail.com.";
                }

                if (isSupplier && !generalEmailRegex.test(v)) {
                    return "Email của Supplier phải đúng định dạng email hợp lệ.";
                }

                return null;
            }
        },

        "inp-phone": {
            validate: function (v) {
                if (!v)
                    return "Số điện thoại không được để trống.";

                if (!/^0[35789][0-9]{8}$/.test(v)) {
                    return "Số điện thoại Việt Nam phải có 10 chữ số và bắt đầu bằng 03, 05, 07, 08 hoặc 09.";
                }

                return null;
            }
        },

        "inp-address": {
            validate: function (v) {
                if (v.length > 200) {
                    return "Address must be less than 200 characters.";
                }

                return null;
            }
        }
    };

    function showProfileError(fieldId, message) {
        var input = document.getElementById(fieldId);
        var span = document.getElementById("err-" + fieldId.replace("inp-", ""));

        if (input) {
            input.classList.add("input-invalid");
        }

        if (span) {
            span.textContent = message;
        }
    }

    function clearProfileError(fieldId) {
        var input = document.getElementById(fieldId);
        var span = document.getElementById("err-" + fieldId.replace("inp-", ""));

        if (input) {
            input.classList.remove("input-invalid");
        }

        if (span) {
            span.textContent = "";
        }
    }

    function clearAllProfileErrors() {
        Object.keys(profileRules).forEach(function (id) {
            clearProfileError(id);
        });
    }

    Object.keys(profileRules).forEach(function (id) {
        var input = document.getElementById(id);

        if (!input)
            return;

        input.addEventListener("input", function () {
            var value = input.value.trim();
            var err = profileRules[id].validate(value);

            if (err) {
                showProfileError(id, err);
            } else {
                clearProfileError(id);
            }
        });
    });

    var profileForm = document.getElementById("profileForm");

    if (profileForm) {
        profileForm.addEventListener("submit", function (e) {
            clearAllProfileErrors();

            var hasError = false;

            Object.keys(profileRules).forEach(function (id) {
                var input = document.getElementById(id);

                if (!input)
                    return;

                var value = input.value.trim();
                var err = profileRules[id].validate(value);

                if (err) {
                    showProfileError(id, err);
                    hasError = true;
                }
            });

            if (hasError) {
                e.preventDefault();
            }
        });
    }

    // ==========================================
    // 10. VALIDATE FORM CHANGE PASSWORD
    // ==========================================
    var passwordForm = document.getElementById("passwordForm");

    function clearAllPasswordErrors() {
        var errCurrent = document.getElementById("err-currentPassword");
        var errNew = document.getElementById("err-newPassword");
        var errConfirm = document.getElementById("err-confirmPassword");

        if (errCurrent)
            errCurrent.textContent = "";
        if (errNew)
            errNew.textContent = "";
        if (errConfirm)
            errConfirm.textContent = "";

        var currentPassword = document.getElementById("currentPassword");
        var newPassword = document.getElementById("newPassword");
        var confirmPassword = document.getElementById("confirmPassword");

        if (currentPassword)
            currentPassword.classList.remove("input-invalid");
        if (newPassword)
            newPassword.classList.remove("input-invalid");
        if (confirmPassword)
            confirmPassword.classList.remove("input-invalid");
    }

    function showPasswordError(inputId, errorId, message) {
        var input = document.getElementById(inputId);
        var error = document.getElementById(errorId);

        if (input) {
            input.classList.add("input-invalid");
        }

        if (error) {
            error.textContent = message;
        }
    }

    if (passwordForm) {
        passwordForm.addEventListener("submit", function (e) {
            var currentPasswordInput = document.getElementById("currentPassword");
            var newPasswordInput = document.getElementById("newPassword");
            var confirmPasswordInput = document.getElementById("confirmPassword");

            var currentPwd = currentPasswordInput ? currentPasswordInput.value.trim() : "";
            var newPwd = newPasswordInput ? newPasswordInput.value.trim() : "";
            var confirmPwd = confirmPasswordInput ? confirmPasswordInput.value.trim() : "";

            clearAllPasswordErrors();

            var hasError = false;

            if (!currentPwd) {
                showPasswordError(
                        "currentPassword",
                        "err-currentPassword",
                        "Mật khẩu hiện tại không được để trống."
                        );
                hasError = true;
            }

            if (!newPwd) {
                showPasswordError(
                        "newPassword",
                        "err-newPassword",
                        "Mật khẩu mới không được để trống."
                        );
                hasError = true;
            } else if (newPwd.length < 8) {
                showPasswordError(
                        "newPassword",
                        "err-newPassword",
                        "Mật khẩu mới phải dài tối thiểu 8 ký tự."
                        );
                hasError = true;
            } else if (!/^(?=.*[A-Za-z])(?=.*\d).{8,}$/.test(newPwd)) {
                showPasswordError(
                        "newPassword",
                        "err-newPassword",
                        "Mật khẩu mới phải bao gồm cả chữ và số."
                        );
                hasError = true;
            }

            if (!confirmPwd) {
                showPasswordError(
                        "confirmPassword",
                        "err-confirmPassword",
                        "Vui lòng xác nhận lại mật khẩu mới."
                        );
                hasError = true;
            } else if (newPwd !== confirmPwd) {
                showPasswordError(
                        "confirmPassword",
                        "err-confirmPassword",
                        "Mật khẩu xác nhận lại không trùng khớp với mật khẩu mới."
                        );
                hasError = true;
            }

            if (hasError) {
                e.preventDefault();
            }
        });
    }

    // ==========================================
    // 11. BẬT / TẮT HIỂN THỊ MẬT KHẨU
    // ==========================================
    var EYE_OPEN =
            '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>' +
            '<circle cx="12" cy="12" r="3"></circle>';

    var EYE_OFF =
            '<path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"></path>' +
            '<path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"></path>' +
            '<line x1="1" y1="1" x2="23" y2="23" stroke="currentColor" stroke-width="2"></line>';

    document.querySelectorAll(".toggle-password").forEach(function (button) {
        button.addEventListener("click", function () {
            var wrapper = button.closest(".password-wrapper");
            var input = null;

            if (wrapper) {
                input = wrapper.querySelector("input");
            }

            if (!input) {
                input = button.previousElementSibling;
            }

            var eyeIcon = button.querySelector(".eyeIcon");

            if (!input || !eyeIcon)
                return;

            var isHidden = input.type === "password";

            input.type = isHidden ? "text" : "password";
            eyeIcon.innerHTML = isHidden ? EYE_OFF : EYE_OPEN;
        });
    });
});