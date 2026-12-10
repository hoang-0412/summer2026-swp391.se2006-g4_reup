/**
 * CMMS Project - Supplier Quotation History Engine
 */
document.addEventListener("DOMContentLoaded", function () {
    /* Row hover effect */
    document.querySelectorAll('.rfq-row').forEach(function (row) {
        row.addEventListener('mouseenter', function () {
            this.style.boxShadow = 'inset 3px 0 0 #22c55e';
        });
        row.addEventListener('mouseleave', function () {
            this.style.boxShadow = '';
        });
    });

    // Cấu hình Flatpickr tiếng Việt theo yêu cầu
    var fpConfig = {
        dateFormat: "Y-m-d",
        altInput: true,
        altFormat: "d/m/Y",
        locale: {
            firstDayOfWeek: 1,
            weekdays: {
                shorthand: ["CN", "Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy"],
                longhand: ["Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy"]
            },
            months: {
                shorthand: ["Th1", "Th2", "Th3", "Th4", "Th5", "Th6", "Th7", "Th8", "Th9", "Th10", "Th11", "Th12"],
                longhand: ["Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6", "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"]
            },
            today: "Hôm nay",
            clear: "Xóa"
        },
        onChange: function () {
            toggleClearButton();
        }
    };
    var fpFrom = flatpickr("#fromDateInput", fpConfig);
    var fpTo = flatpickr("#toDateInput", fpConfig);

    // Script lọc theo khoảng ngày
    var btnApply = document.getElementById('btnApplyDateFilter');
    var btnClear = document.getElementById('btnClearDateFilter');
    var fromInput = document.getElementById('fromDateInput');
    var toInput = document.getElementById('toDateInput');

    function toggleClearButton() {
        if (fromInput && btnClear && (fromInput.value || toInput.value)) {
            btnClear.style.display = 'inline-block';
        } else if (btnClear) {
            btnClear.style.display = 'none';
        }
    }

    // Gọi ngay khi load để check trạng thái ban đầu
    toggleClearButton();

    var statusFilter = window.rfqHistoryConfig ? window.rfqHistoryConfig.statusFilter : "ALL";
    var sort = window.rfqHistoryConfig ? window.rfqHistoryConfig.sort : "newest";

    if (btnApply) {
        btnApply.addEventListener('click', function () {
            var fromVal = fromInput.value;
            var toVal = toInput.value;

            // 1. Kiểm tra bắt buộc phải nhập đủ cả hai ngày nếu chọn lọc theo ngày
            if ((fromVal && !toVal) || (!fromVal && toVal)) {
                alert("Vui lòng nhập đầy đủ thông tin");
                return;
            }

            // 2. Kiểm tra ngày bắt đầu phải sớm hơn hoặc bằng ngày kết thúc
            if (fromVal && toVal) {
                var fromDateObj = new Date(fromVal);
                var toDateObj = new Date(toVal);
                if (fromDateObj > toDateObj) {
                    alert("Thời gian bắt đầu phải sớm hơn hoặc bằng thời gian kết thúc. Vui lòng nhập thời gian hợp lệ");
                    return;
                }
            }

            var url = '?status=' + statusFilter + '&sort=' + sort + '&fromDate=' + fromVal + '&toDate=' + toVal;
            window.location.href = url;
        });
    }

    if (btnClear) {
        btnClear.addEventListener('click', function () {
            var url = '?status=' + statusFilter + '&sort=' + sort + '&fromDate=&toDate=';
            window.location.href = url;
        });
    }

    const selectAllMaster = document.getElementById('selectAllRFQs');
    if (selectAllMaster) {
        selectAllMaster.addEventListener('change', function () {
            const checkboxes = document.querySelectorAll('.rfq-select-checkbox');
            checkboxes.forEach(cb => cb.checked = selectAllMaster.checked);
            updateDeleteButtonState();
        });
    }

    document.addEventListener('change', function (e) {
        if (e.target && e.target.classList.contains('rfq-select-checkbox')) {
            updateDeleteButtonState();
        }
    });

    function updateDeleteButtonState() {
        const checkboxes = document.querySelectorAll('.rfq-select-checkbox');
        const checkedCount = Array.from(checkboxes).filter(cb => cb.checked).length;
        const btnDelete = document.getElementById('btnBatchDelete');
        if (btnDelete) {
            btnDelete.style.display = checkedCount > 0 ? 'inline-block' : 'none';
        }
        
        const master = document.getElementById('selectAllRFQs');
        if (master) {
            master.checked = checkedCount === checkboxes.length && checkboxes.length > 0;
        }
    }

    window.openDeleteModal = function () {
        const checkboxes = document.querySelectorAll('.rfq-select-checkbox');
        const checkedCount = Array.from(checkboxes).filter(cb => cb.checked).length;
        
        const msgEl = document.getElementById('deleteModalMessage');
        if (msgEl) {
            msgEl.textContent = checkedCount === 1 
                ? "Chắc chắn muốn xóa nội dung này?" 
                : "Chắc chắn muốn xóa những nội dung này?";
        }
        
        const modalEl = document.getElementById('deleteConfirmModal');
        const myModal = new bootstrap.Modal(modalEl);
        myModal.show();
    };

    const btnConfirm = document.getElementById('btnConfirmDelete');
    if (btnConfirm) {
        btnConfirm.addEventListener('click', function() {
            const checkboxes = document.querySelectorAll('.rfq-select-checkbox');
            const form = document.getElementById('deleteForm');
            
            form.querySelectorAll('input[name="rfqIds"]').forEach(el => el.remove());
            
            checkboxes.forEach(cb => {
                if (cb.checked) {
                    const hiddenInput = document.createElement('input');
                    hiddenInput.type = 'hidden';
                    hiddenInput.name = 'rfqIds';
                    hiddenInput.value = cb.value;
                    form.appendChild(hiddenInput);
                }
            });
            
            form.submit();
        });
    }
});
