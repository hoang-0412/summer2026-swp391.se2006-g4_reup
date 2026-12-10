document.addEventListener("DOMContentLoaded", () => {
    const rows = document.querySelectorAll(".audit-table tbody tr:not(.empty-row)");
    rows.forEach(row => {
        row.addEventListener("mouseenter", () => {
            row.style.cursor = "default";
        });
    });
});
