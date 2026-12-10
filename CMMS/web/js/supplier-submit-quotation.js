/**
 * CMMS Project - Supplier Submit Quotation Calculator Engine
 */
document.addEventListener("DOMContentLoaded", function () {
    const priceInputs = document.querySelectorAll(".price-input");

    if (priceInputs.length > 0) {
        priceInputs.forEach(function (input) {
            // Lắng nghe liên tục hành động nhập đơn giá sản phẩm
            input.addEventListener("input", calculateQuotationAmounts);
            input.addEventListener("change", calculateQuotationAmounts);
        });

        // Khởi động tính toán ban đầu
        calculateQuotationAmounts();
    }

    initDeliveryDateCalculator();

    // Logic xác nhận gửi báo giá chính thức
    var submitQuoteBtn = document.getElementById('submitQuoteBtn');
    var quotationForm = document.getElementById('quotationForm');
    var confirmSubmitBtn = document.getElementById('confirmSubmitBtn');

    if (submitQuoteBtn && quotationForm && confirmSubmitBtn) {
        submitQuoteBtn.addEventListener('click', function (e) {
            // Kiểm tra tính hợp lệ của biểu mẫu (yêu cầu điền đầy đủ giá, chọn ngày giao hàng, v.v.)
            if (!quotationForm.checkValidity()) {
                quotationForm.reportValidity(); // Kích hoạt bong bóng thông báo lỗi HTML5
                return;
            }
            // Nếu hợp lệ, hiển thị Modal xác nhận gửi
            var modalEl = document.getElementById('confirmSubmitModal');
            var bootstrapModal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
            bootstrapModal.show();
        });

        confirmSubmitBtn.addEventListener('click', function () {
            // Khi chọn "Báo giá ngay", thực hiện submit form
            // Nếu chọn "Khác" thì copy giá trị từ text input vào select field
            var select = document.getElementById('paymentTermsSelect');
            var customInput = document.getElementById('paymentTermsCustomInput');
            if (select && select.value === 'OTHER' && customInput) {
                var customVal = customInput.value.trim();
                if (!customVal) {
                    customInput.focus();
                    customInput.style.borderColor = '#ef4444';
                    return;
                }
                // Gán giá trị tùy chỉnh vào tên field paymentTerms để backend nhận được
                select.innerHTML = '<option value="' + customVal + '" selected>' + customVal + '</option>';
            }
            quotationForm.submit();
        });
    }
});

/**
 * Xử lý thay đổi hình thức thanh toán
 */
function handlePaymentTermsChange(select) {
    var customInput = document.getElementById('paymentTermsCustomInput');
    if (!customInput) return;

    if (select.value === 'OTHER') {
        customInput.style.display = 'block';
        customInput.required = true;
        customInput.focus();
    } else {
        customInput.style.display = 'none';
        customInput.required = false;
        customInput.value = '';
        customInput.style.borderColor = '';
    }
}

/**
 * Thực hiện quét toàn bộ danh sách để tính thành tiền từng dòng và tổng chi phí thầu
 */
function calculateQuotationAmounts() {
    let totalNet = 0;
    let totalVat = 0;
    let grandTotal = 0;
    const isVatIncluded = (document.getElementById("isVatIncluded")?.value === "true");
    const rows = document.querySelectorAll(".material-row");

    if (rows.length === 0)
        return;

    rows.forEach(function (row) {
        const qty = parseInt(row.getAttribute("data-qty")) || 0;
        const vatPercent = parseFloat(row.getAttribute("data-vat")) || 0;
        const priceInput = row.querySelector(".price-input");

        if (priceInput) {
            const price = parseFloat(priceInput.value) || 0;
            const netAmount = qty * price;
            let vatAmount = 0;
            let rowTotal = netAmount;

            if (isVatIncluded && vatPercent > 0) {
                vatAmount = netAmount * (vatPercent / 100);
                rowTotal = netAmount + vatAmount;
            }

            totalNet += netAmount;
            totalVat += vatAmount;
            grandTotal += rowTotal;

            const rowTotalText = row.querySelector(".row-total-text");
            if (rowTotalText) {
                if (isVatIncluded && vatPercent > 0 && rowTotal > 0) {
                    rowTotalText.innerHTML = formatVNCurrency(rowTotal) + ` <small class="text-muted fw-normal ms-1" style="font-size:0.75rem;">(Gồm ${vatPercent}% VAT)</small>`;
                } else {
                    rowTotalText.textContent = formatVNCurrency(rowTotal);
                }
                rowTotalText.style.color = rowTotal > 0 ? "#10b981" : "#6b7280";
            }
        }
    });

    const netTotalText = document.getElementById("netTotalText");
    if (netTotalText) {
        netTotalText.textContent = formatVNCurrency(totalNet);
    }

    const vatTotalText = document.getElementById("vatTotalText");
    if (vatTotalText) {
        vatTotalText.textContent = formatVNCurrency(totalVat);
    }

    const grandTotalText = document.getElementById("grandTotalText");
    if (grandTotalText) {
        grandTotalText.textContent = formatVNCurrency(grandTotal);
    }
}

/**
 * Định dạng số thành chuỗi nội tệ tiền Việt Nam (VND)
 */
function formatVNCurrency(amount) {
    return amount.toLocaleString('vi-VN') + " đ";
}

function initDeliveryDateCalculator() {
    var dateSelector = document.getElementById('deliveryDateSelector');
    var hiddenLeadTime = document.getElementById('deliveryLeadTime');
    var previewText = document.getElementById('deliveryCalculationPreview');
    var calendarBtn = document.getElementById('calendarBtn');

    if (!dateSelector || !hiddenLeadTime || !previewText) return;

    // Thiết lập ngày tối thiểu là ngày mai
    var tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);

    // Khởi tạo Flatpickr
    var fp = flatpickr(dateSelector, {
        dateFormat: "Y-m-d",
        altInput: true,
        altFormat: "d/m/Y",
        minDate: tomorrow,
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
        onChange: function(selectedDates, dateStr, instance) {
            handleDateChange(dateStr);
        }
    });

    if (calendarBtn) {
        calendarBtn.addEventListener('click', function() {
            fp.open();
        });
    }

    function handleDateChange(value) {
        if (!value) {
            hiddenLeadTime.value = "";
            previewText.style.display = "none";
            previewText.innerHTML = "";
            return;
        }

        var selectedDate = new Date(value);
        selectedDate.setHours(0,0,0,0);
        
        var currentToday = new Date();
        currentToday.setHours(0,0,0,0);

        var diffTime = selectedDate.getTime() - currentToday.getTime();
        var totalDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

        if (isNaN(totalDays) || totalDays <= 0) {
            hiddenLeadTime.value = "";
            previewText.style.display = "block";
            previewText.innerHTML = '<i class="fa-solid fa-triangle-exclamation text-danger"></i> Vui lòng chọn ngày giao hàng hợp lý trong tương lai.';
            return;
        }

        hiddenLeadTime.value = totalDays; // Gửi số ngày lên backend
        previewText.style.display = "block";

        // Tính toán hiển thị văn bản chi tiết
        var text = "";
        if (totalDays < 7) {
            text = totalDays + " ngày";
        } else {
            // Tính toán chi tiết tháng, tuần, ngày thực tế
            let start = new Date(currentToday);
            let end = new Date(selectedDate);
            
            let months = 0;
            let temp = new Date(start);
            while (true) {
                temp.setMonth(temp.getMonth() + 1);
                if (temp <= end) {
                    months++;
                    start.setMonth(start.getMonth() + 1);
                } else {
                    break;
                }
            }
            
            let remTime = end.getTime() - start.getTime();
            let remDays = Math.round(remTime / (1000 * 60 * 60 * 24));
            
            let weeks = Math.floor(remDays / 7);
            let days = remDays % 7;
            
            let years = Math.floor(months / 12);
            let remainingMonths = months % 12;
            
            let parts = [];
            if (years > 0) {
                parts.push(years + " năm");
            }
            if (remainingMonths > 0) {
                parts.push(remainingMonths + " tháng");
            }
            if (weeks > 0) {
                parts.push(weeks + " tuần");
            }
            if (days > 0) {
                parts.push(days + " ngày");
            }
            
            text = parts.join(" ") + " (Tổng cộng: " + totalDays + " ngày)";
        }

        previewText.innerHTML = `<i class="fa-solid fa-hourglass-half"></i> Thời gian: <strong>${text}</strong>`;
    }
}