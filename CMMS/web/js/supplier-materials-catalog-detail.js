// JS for Supplier Materials Catalog Detail Page

let galleryImages = [];
let currentGalleryIndex = 0;

// Function to swap the main gallery image when clicking thumbnails
function changeMainImage(url, element) {
    const mainImg = document.getElementById("main-display-img");
    if (mainImg) {
        mainImg.style.opacity = "0.15";
        setTimeout(() => {
            mainImg.src = url;
            mainImg.style.opacity = "1";
        }, 150);
    }

    // Update thumbnail active state
    document.querySelectorAll(".thumb-wrapper").forEach(wrapper => wrapper.classList.remove("active"));
    if (element) {
        const wrapper = element.closest(".thumb-wrapper");
        if (wrapper) wrapper.classList.add("active");
    }

    // Sync currentGalleryIndex
    const idx = galleryImages.indexOf(url);
    if (idx !== -1) {
        currentGalleryIndex = idx;
        updateCounter();
    }
}

function galleryPrev() {
    if (galleryImages.length === 0) return;
    currentGalleryIndex = (currentGalleryIndex - 1 + galleryImages.length) % galleryImages.length;
    navigateToIndex(currentGalleryIndex);
}

function galleryNext() {
    if (galleryImages.length === 0) return;
    currentGalleryIndex = (currentGalleryIndex + 1) % galleryImages.length;
    navigateToIndex(currentGalleryIndex);
}

function navigateToIndex(index) {
    const mainImg = document.getElementById("main-display-img");
    if (!mainImg) return;

    mainImg.style.opacity = "0.15";
    setTimeout(() => {
        mainImg.src = galleryImages[index];
        mainImg.style.opacity = "1";
    }, 150);

    // Update thumbnail active state
    document.querySelectorAll(".thumb-wrapper").forEach((wrapper, i) => {
        wrapper.classList.toggle("active", i === index);
    });

    updateCounter();
}

function updateCounter() {
    const counter = document.getElementById("gallery-counter");
    if (counter && galleryImages.length > 0) {
        counter.textContent = (currentGalleryIndex + 1) + " / " + galleryImages.length;
    }
}

document.addEventListener("DOMContentLoaded", function () {

    // Load image URLs from embedded JSON
    const galleryDataEl = document.getElementById("gallery-data");
    if (galleryDataEl) {
        try {
            galleryImages = JSON.parse(galleryDataEl.textContent.trim());
        } catch (e) {
            galleryImages = [];
        }
    }

    // Initialize main image transition style
    const mainImg = document.getElementById("main-display-img");
    if (mainImg) {
        mainImg.style.transition = "opacity 0.15s ease";
    }

    // Make thumbnails clickable to swap images
    document.querySelectorAll(".thumb-wrapper").forEach((wrapper, i) => {
        wrapper.addEventListener("click", function () {
            const img = this.querySelector(".thumb-img");
            if (img) {
                currentGalleryIndex = i;
                changeMainImage(img.src, img);
            }
        });
    });

    // Keyboard navigation
    document.addEventListener("keydown", function (e) {
        if (galleryImages.length <= 1) return;
        if (e.key === "ArrowLeft") galleryPrev();
        if (e.key === "ArrowRight") galleryNext();
    });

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

    // File Queue for Edit Modal
    let editFilesQueue = [];
    const editInput = document.getElementById("editImageFile");
    const editPreview = document.getElementById("edit-image-preview");

    if (editInput && editPreview) {
        editInput.addEventListener("change", function () {
            if (this.files.length === 0) return;
            Array.from(this.files).forEach(file => editFilesQueue.push(file));
            renderEditPreviews();
        });
    }

    function renderEditPreviews() {
        editPreview.innerHTML = "";
        const dt = new DataTransfer();

        editFilesQueue.forEach((file, index) => {
            dt.items.add(file);
            if (file.type.startsWith("image/")) {
                const reader = new FileReader();
                reader.onload = function (e) {
                    const wrapper = document.createElement("div");
                    wrapper.className = "preview-image-wrapper";
                    wrapper.innerHTML = `
                        <img src="${e.target.result}" alt="Preview">
                        <button type="button" class="remove-btn remove-queued-edit-image-btn" data-index="${index}" title="Xóa ảnh này"><i class="fa-solid fa-xmark"></i></button>
                    `;
                    editPreview.appendChild(wrapper);
                };
                reader.readAsDataURL(file);
            }
        });

        editInput.files = dt.files;
    }

    // Global Event Listener for dynamic clicks
    document.addEventListener("click", function (event) {
        if (event.target.closest(".remove-queued-edit-image-btn")) {
            const btn = event.target.closest(".remove-queued-edit-image-btn");
            const index = parseInt(btn.getAttribute("data-index"));
            editFilesQueue.splice(index, 1);
            renderEditPreviews();
        }

        if (event.target.closest(".remove-existing-image-btn")) {
            const btn = event.target.closest(".remove-existing-image-btn");
            const wrapper = btn.closest(".preview-image-wrapper");
            const container = wrapper.parentElement;
            if (wrapper) wrapper.remove();
            if (container.querySelectorAll(".preview-image-wrapper").length === 0) {
                container.innerHTML = `<span class="text-muted text-xs">Không có ảnh nào trong danh mục hiện tại.</span>`;
            }
        }
    });

    // Reset upload queue and elements when edit modal is shown
    const editModal = document.getElementById("editMaterialModal");
    if (editModal) {
        editModal.addEventListener("show.bs.modal", function () {
            editFilesQueue = [];
            if (editInput) editInput.value = "";
            if (editPreview) editPreview.innerHTML = "";
        });
    }
});
