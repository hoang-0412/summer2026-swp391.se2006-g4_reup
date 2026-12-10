/**
 * Staff Export Request Detail page logic
 */
document.addEventListener('DOMContentLoaded', function () {
    const printBtn = document.getElementById('btnPrintInvoice');
    if (printBtn) {
        printBtn.addEventListener('click', function () {
            window.print();
        });
    }
});
