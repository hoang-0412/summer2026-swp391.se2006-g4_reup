/**
 * Client-side behavior for manager purchase order list page.
 * Filter submit is handled by HTML form; JS only adds UX helpers.
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", initPurchaseOrderPage);

    function initPurchaseOrderPage() {
        bindFilterEnterSubmit();
    }

    function bindFilterEnterSubmit() {
        const filterForm = document.getElementById("poFilterForm");
        if (!filterForm) {
            return;
        }

        filterForm.addEventListener("keydown", function (event) {
            if (event.key === "Enter" && event.target.tagName !== "BUTTON") {
                event.preventDefault();
                filterForm.requestSubmit();
            }
        });
    }
})();
