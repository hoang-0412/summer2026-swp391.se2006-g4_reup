document.addEventListener('DOMContentLoaded', function () {
    const todayText = document.getElementById('todayText');

    if (todayText) {
        const today = new Date();

        todayText.textContent = today.toLocaleDateString('vi-VN', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric'
        });
    }
});