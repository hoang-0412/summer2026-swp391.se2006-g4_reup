/**
 * Client-side behavior for manager purchase order detail page.
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", initPurchaseOrderDetailPage);

    function initPurchaseOrderDetailPage() {
        highlightTotalAmount();
    }

    function highlightTotalAmount() {
        const totalElement = document.querySelector(".po-total-amount");
        if (!totalElement) {
            return;
        }
        totalElement.setAttribute("title", "Tổng giá trị đơn mua hàng");
    }
})();
