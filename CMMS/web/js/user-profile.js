/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener("DOMContentLoaded", () => {

    const btnChangePassword =
        document.getElementById("btnChangePassword");

    const twoFactorSwitch =
        document.getElementById("twoFactorSwitch");

    btnChangePassword?.addEventListener("click", () => {
        window.location.href = "change-password";
    });

    twoFactorSwitch?.addEventListener("change", function () {

        if (this.checked) {
            console.log("Đã bật xác thực 2 lớp");
        } else {
            console.log("Đã tắt xác thực 2 lớp");
        }

        // TODO: gọi AJAX cập nhật DB
    });

});
