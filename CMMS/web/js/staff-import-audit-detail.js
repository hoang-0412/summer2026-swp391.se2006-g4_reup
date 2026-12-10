/**
 * CMMS Audit Report Detail Interactive Client Logic
 */
document.addEventListener("DOMContentLoaded", () => {
    const qtyInputs = document.querySelectorAll(".qty-input");
    const totalPoQtyEl = document.getElementById("total-po-qty");
    const totalReceivedQtyEl = document.getElementById("total-received-qty");
    const totalDiffQtyEl = document.getElementById("total-diff-qty");
    const auditForm = document.getElementById("audit-detail-form");

    // Initialize statistics and difference displays on page load
    updateAllCalculations();

    // Listen for inputs on received quantities
    qtyInputs.forEach(input => {
        input.addEventListener("input", () => {
            // Validate value is non-negative
            if (input.value !== "" && parseInt(input.value) < 0) {
                input.value = 0;
            }
            updateRowCalculation(input);
            updateSummaryStatistics();
        });
    });

    // Form submission validation & confirm prompts
    if (auditForm) {
        auditForm.addEventListener("submit", (e) => {
            const submitter = e.submitter || document.activeElement;
            const action = submitter ? submitter.getAttribute("value") : "";
            
            // Validate inputs
            let isValid = true;
            qtyInputs.forEach(input => {
                if (input.value.trim() === "" || isNaN(input.value) || parseInt(input.value) < 0) {
                    isValid = false;
                    input.classList.add("is-invalid");
                } else {
                    input.classList.remove("is-invalid");
                }
            });

            if (!isValid) {
                e.preventDefault();
                alert("Vui lòng nhập đầy đủ số lượng thực nhận hợp lệ (lớn hơn hoặc bằng 0) cho tất cả các vật tư.");
                return;
            }

            // If action is confirm, ask user for confirmation
            if (action === "confirm") {
                const confirmed = confirm("Bạn có chắc chắn muốn hoàn thành báo cáo này? \nHành động này sẽ cập nhật trạng thái phiếu nhập và không thể chỉnh sửa số liệu sau khi gửi.");
                if (!confirmed) {
                    e.preventDefault();
                }
            }
        });
    }

    /**
     * Update calculations for a specific row
     */
    function updateRowCalculation(inputEl) {
        const row = inputEl.closest("tr");
        if (!row) return;

        const poQty = parseFloat(inputEl.getAttribute("data-po-qty")) || 0;
        const receivedQty = parseFloat(inputEl.value) || 0;
        const diff = receivedQty - poQty;

        const diffContainer = row.querySelector(".diff-col");
        if (diffContainer) {
            let badgeClass = "badge-diff none";
            let displayVal = "0";

            if (diff > 0) {
                badgeClass = "badge-diff surplus";
                displayVal = "+" + diff;
            } else if (diff < 0) {
                badgeClass = "badge-diff deficit";
                displayVal = diff; // Negative sign is auto-included
            }

            diffContainer.innerHTML = `<span class="${badgeClass}"><i class="fa-solid ${diff > 0 ? 'fa-arrow-up-long' : diff < 0 ? 'fa-arrow-down-long' : 'fa-equals'} me-1"></i>${displayVal}</span>`;
        }
    }

    /**
     * Compute statistics for all rows and update top panels
     */
    function updateSummaryStatistics() {
        let totalPo = 0;
        let totalReceived = 0;
        let totalDiff = 0;

        qtyInputs.forEach(input => {
            const poQty = parseFloat(input.getAttribute("data-po-qty")) || 0;
            const receivedQty = parseFloat(input.value) || 0;

            totalPo += poQty;
            totalReceived += receivedQty;
        });

        totalDiff = totalReceived - totalPo;

        if (totalPoQtyEl) totalPoQtyEl.textContent = formatNumber(totalPo);
        if (totalReceivedQtyEl) totalReceivedQtyEl.textContent = formatNumber(totalReceived);
        
        if (totalDiffQtyEl) {
            totalDiffQtyEl.textContent = (totalDiff > 0 ? "+" : "") + formatNumber(totalDiff);
            
            // Color code the statistics summary deviation card
            const card = totalDiffQtyEl.closest(".stat-item");
            if (card) {
                const icon = card.querySelector(".stat-icon");
                if (totalDiff > 0) {
                    totalDiffQtyEl.style.color = "#16a34a";
                    if (icon) {
                        icon.className = "stat-icon green";
                        icon.innerHTML = '<i class="fa-solid fa-square-plus"></i>';
                    }
                } else if (totalDiff < 0) {
                    totalDiffQtyEl.style.color = "#b91c1c";
                    if (icon) {
                        icon.className = "stat-icon amber"; // Or red style
                        icon.innerHTML = '<i class="fa-solid fa-square-minus"></i>';
                    }
                } else {
                    totalDiffQtyEl.style.color = "#64748b";
                    if (icon) {
                        icon.className = "stat-icon blue";
                        icon.innerHTML = '<i class="fa-solid fa-scale-balanced"></i>';
                    }
                }
            }
        }
    }

    /**
     * Helper to run calculations for all elements initially
     */
    function updateAllCalculations() {
        qtyInputs.forEach(input => {
            updateRowCalculation(input);
        });
        updateSummaryStatistics();
    }

    /**
     * Helper to format numbers (remove tailing zeroes if integer)
     */
    function formatNumber(num) {
        return Number(num.toFixed(2)).toString();
    }
});
