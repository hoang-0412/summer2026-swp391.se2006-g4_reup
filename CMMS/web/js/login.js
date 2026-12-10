// js/login.js

/* ── Toast helper ── */
var toastEl = document.getElementById('toastError');
var toastTimer = null;

function showToast(msg) {
    if (!toastEl) return;
    toastEl.textContent = msg;
    toastEl.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
        toastEl.classList.remove('show');
    }, 2500);
}

/* ── Toggle password visibility ── */
var toggleBtn = document.getElementById('togglePassword');
var pwdInput  = document.getElementById('password');
/* ── Client validation → toast, tidak ubah ukuran card ── */
var form      = document.getElementById('loginForm');
var btnSignIn = document.getElementById('btnSignIn');

if (form) {
    form.addEventListener('submit', function (e) {
        var user = document.getElementById('username').value.trim();
        var pass = document.getElementById('password').value;

        if (!user && !pass) {
            e.preventDefault();
            showToast('Vui lòng nhập tài khoản và mật khẩu.');
            return;
        }
        if (!user) {
            e.preventDefault();
            showToast('Vui lòng nhập tên tài khoản.');
            return;
        }
        if (!pass) {
            e.preventDefault();
            showToast('Vui lòng nhập mật khẩu.');
            return;
        }

        /* Loading state — Loader2 spinner */
        if (btnSignIn) {
            btnSignIn.disabled = true;
            btnSignIn.innerHTML = '<div class="spinner"></div> Signing In...';
        }
    });
    
}