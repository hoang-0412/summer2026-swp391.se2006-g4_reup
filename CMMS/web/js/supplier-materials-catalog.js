// JS for Supplier Materials Catalog Page

document.addEventListener("DOMContentLoaded", function () {
    
    // Restrict price input to digits only
    document.querySelectorAll(".price-digit-only").forEach(input => {
        input.addEventListener("input", function () {
            this.value = this.value.replace(/[^0-9]/g, '');
        });
    });

    // Allow Enter key to create new lines inside textarea without submitting form
    document.querySelectorAll("textarea").forEach(textarea => {
        textarea.addEventListener("keydown", function (e) {
            if (e.key === "Enter") {
                e.stopPropagation();
            }
        });
    });
    
    // File Queue for Add Modal
    let addFilesQueue = [];
    const addInput = document.getElementById("addImageFile");
    const addPreview = document.getElementById("add-image-preview");

    if (addInput && addPreview) {
        addInput.addEventListener("change", function () {
            if (this.files.length === 0) return;
            
            // Append new files to queue
            Array.from(this.files).forEach(file => {
                addFilesQueue.push(file);
            });
            
            renderAddPreviews();
        });
    }

    function renderAddPreviews() {
        addPreview.innerHTML = "";
        const dt = new DataTransfer();
        
        addFilesQueue.forEach((file, index) => {
            dt.items.add(file);
            
            if (file.type.startsWith("image/")) {
                const reader = new FileReader();
                reader.onload = function (e) {
                    const wrapper = document.createElement("div");
                    wrapper.className = "preview-image-wrapper";
                    wrapper.innerHTML = `
                        <img src="${e.target.result}" alt="Preview">
                        <button type="button" class="remove-btn remove-queued-image-btn" data-index="${index}" title="Xóa ảnh này"><i class="fa-solid fa-xmark"></i></button>
                    `;
                    addPreview.appendChild(wrapper);
                };
                reader.readAsDataURL(file);
            }
        });
        
        // Update input files
        addInput.files = dt.files;
    }


    // Global Event Listener for removing queued files
    document.addEventListener("click", function (event) {
        // Remove queued file in ADD modal
        if (event.target.closest(".remove-queued-image-btn")) {
            const btn = event.target.closest(".remove-queued-image-btn");
            const index = parseInt(btn.getAttribute("data-index"));
            addFilesQueue.splice(index, 1);
            renderAddPreviews();
        }
    });

    // Reset add modal on close/open
    const addModal = document.getElementById("addMaterialModal");
    if (addModal) {
        addModal.addEventListener("show.bs.modal", function () {
            addFilesQueue = [];
            if (addInput) addInput.value = "";
            if (addPreview) addPreview.innerHTML = "";
        });
    }
});
