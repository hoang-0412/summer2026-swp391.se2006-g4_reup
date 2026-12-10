/**
 * CMMS Project - Supplier RFQ Detail Module Interaction Logic
 */
document.addEventListener("DOMContentLoaded", function () {
    // Kích hoạt hiệu ứng đường viền và bóng đổ khi di chuột vào các dòng vật tư
    initTableRowsHover();

    // Kiểm tra và thay đổi thiết kế khối thông tin nếu RFQ đã quá hạn báo giá
    checkPassedDeadlineStatus();
});

/**
 * Hiệu ứng vạch xanh bên trái khi rê chuột qua các dòng bảng nguyên vật liệu
 */
function initTableRowsHover() {
    const rows = document.querySelectorAll('.rfq-row');
    if (rows.length > 0) {
        rows.forEach(function (row) {
            row.addEventListener('mouseenter', function () {
                this.style.boxShadow = 'inset 3px 0 0 #3b82f6';
                this.style.cursor = 'default';
            });
            row.addEventListener('mouseleave', function () {
                this.style.boxShadow = '';
            });
        });
    }
}

/**
 * Nếu phát hiện phiếu đã hết hạn, đổi màu viền bên trái thành đỏ
 */
function checkPassedDeadlineStatus() {
    const passedDeadlineElement = document.querySelector('.rfq-deadline-passed');
    if (passedDeadlineElement) {
        const infoSection = passedDeadlineElement.closest('.info-section');
        if (infoSection) {
            infoSection.style.borderLeft = '4px solid #ef4444';
            infoSection.style.backgroundColor = 'rgba(254, 242, 242, 0.4)';
        }
    }
}