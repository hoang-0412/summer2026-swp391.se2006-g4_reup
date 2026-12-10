// THỐNG KÊ NHẬP KHO

new Chart(document.getElementById('importChart'), {
    type: 'bar',
    data: {
        labels: ['T1', 'T2', 'T3', 'T4', 'T5', 'T6'],
        datasets: [{
            label: 'Nhập kho',
            data: [120, 180, 140, 220, 190, 250]
        }]
    }
});

// THỐNG KÊ XUẤT KHO

new Chart(document.getElementById('exportChart'), {
    type: 'pie',
    data: {
        labels: ['Xi măng', 'Cát xây', 'Đá 1x2', 'Thép'],
        datasets: [{
            data: [35, 20, 15, 30]
        }]
    }
});

// DOANH THU

new Chart(document.getElementById('revenueChart'), {
    type: 'line',
    data: {
        labels: ['T1', 'T2', 'T3', 'T4', 'T5', 'T6'],
        datasets: [{
            label: 'Doanh thu (triệu VNĐ)',
            data: [450, 520, 480, 610, 700, 830]
        }]
    }
});

// VẬT LIỆU BÁN CHẠY

new Chart(document.getElementById('materialChart'), {
    type: 'doughnut',
    data: {
        labels: [
            'Xi măng',
            'Cát vàng',
            'Đá mi',
            'Thép D10'
        ],
        datasets: [{
            data: [40, 25, 15, 20]
        }]
    }
});

document.querySelectorAll(".menu-link").forEach(item => {

    item.addEventListener("click", function (e) {

        e.preventDefault();

        this.parentElement.classList.toggle("open");

    });

});

