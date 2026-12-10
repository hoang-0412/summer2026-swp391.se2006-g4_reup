document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("compareForm");
    if (!form) {
        return;
    }

    // ===== 1. BUILD SUPPLIER CHECKBOXES FROM TABLE DATA =====
    const supplierSet = new Set();
    document.querySelectorAll("tr[data-supplier]").forEach((row) => {
        supplierSet.add(row.getAttribute("data-supplier"));
    });

    const checkboxContainer = document.getElementById("supplierCheckboxes");
    if (checkboxContainer && supplierSet.size > 0) {
        supplierSet.forEach((name) => {
            const label = document.createElement("label");
            label.className = "supplier-chip";

            const cb = document.createElement("input");
            cb.type = "checkbox";
            cb.value = name;
            cb.checked = true;
            cb.addEventListener("change", applyFilters);

            label.appendChild(cb);
            label.appendChild(document.createTextNode(" " + name));
            checkboxContainer.appendChild(label);
        });
    }

    // ===== 2. MATERIAL FILTER DROPDOWN =====
    const materialFilter = document.getElementById("materialFilter");
    if (materialFilter) {
        materialFilter.addEventListener("change", applyFilters);
    }

    // ===== 3. APPLY FILTERS =====
    function applyFilters() {
        // Get active suppliers
        const activeSuppliers = new Set();
        checkboxContainer.querySelectorAll('input[type="checkbox"]').forEach((cb) => {
            if (cb.checked) {
                activeSuppliers.add(cb.value);
            }
        });

        // Get selected material
        const selectedMaterial = materialFilter ? materialFilter.value : "all";

        // Filter material sections
        document.querySelectorAll(".material-section").forEach((section) => {
            const materialId = section.getAttribute("data-material-id");

            // Material filter
            if (selectedMaterial !== "all" && materialId !== selectedMaterial) {
                section.style.display = "none";
                return;
            }
            section.style.display = "";

            // Supplier filter on rows
            const rows = section.querySelectorAll("tr[data-supplier]");
            let visibleCount = 0;

            rows.forEach((row) => {
                const supplier = row.getAttribute("data-supplier");
                if (activeSuppliers.has(supplier)) {
                    row.style.display = "";
                    visibleCount++;
                } else {
                    row.style.display = "none";
                    // Uncheck radio if supplier is hidden
                    const radio = row.querySelector('input[type="radio"]');
                    if (radio && radio.checked) {
                        radio.checked = false;
                    }
                }
            });

            // If no visible rows, hide the whole section
            if (visibleCount === 0 && rows.length > 0) {
                section.style.display = "none";
            }
        });
    }

    // ===== 4. RADIO TOGGLE (click again to uncheck) =====
    let lastCheckedRadio = null;

    form.addEventListener("click", (e) => {
        const radio = e.target.closest('input[type="radio"]');
        if (!radio) return;

        if (radio === lastCheckedRadio) {
            // Clicking the same radio again → uncheck it
            radio.checked = false;
            lastCheckedRadio = null;
        } else {
            lastCheckedRadio = radio;
        }
    });

    // ===== 5. FORM VALIDATION =====
    form.addEventListener("submit", (event) => {
        const checkedRadios = form.querySelectorAll('input[type="radio"]:checked');
        
        if (checkedRadios.length === 0) {
            event.preventDefault();
            alert("Vui lòng tích chọn nhà cung cấp cho ít nhất một vật liệu trước khi xác nhận tạo PO.");
        }
    });
});
