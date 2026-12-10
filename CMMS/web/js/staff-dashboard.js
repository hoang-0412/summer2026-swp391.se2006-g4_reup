window.onload = () => {
    const el = document.getElementById('lastUpdatedTime');
    if (el) el.innerText = new Date().toLocaleDateString('vi-VN') + ' ' + new Date().toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};

const zeros12 = [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0];


const barEl = document.getElementById('barChart');
if (barEl) {
    const importStr = barEl.getAttribute('data-import');
    const exportStr = barEl.getAttribute('data-export');
    const importData = importStr ? JSON.parse(importStr) : zeros12;
    const exportData = exportStr ? JSON.parse(exportStr) : zeros12;

    new Chart(barEl.getContext('2d'), {
        type: 'bar',
        data: {
            labels: ['T1', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'T8', 'T9', 'T10', 'T11', 'T12'],
            datasets: [
                { label: 'Nhập kho', data: importData, backgroundColor: '#2563eb', borderRadius: 4 },
                { label: 'Xuất kho', data: exportData, backgroundColor: '#94a3b8', borderRadius: 4 }
            ]
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            plugins: {
                legend: { position: 'top' },
                tooltip: { callbacks: { label: ctx => ` ${ctx.dataset.label}: ${ctx.raw} đơn` } }
            },
            scales: { y: { beginAtZero: true, ticks: { stepSize: 1, precision: 0 } } }
        }
    });
}


const pieEl = document.getElementById('pieChart');
if (pieEl) {
    const labelsStr = pieEl.getAttribute('data-labels');
    const valuesStr = pieEl.getAttribute('data-values');
    const labels = (labelsStr && JSON.parse(labelsStr).length) ? JSON.parse(labelsStr) : ['Chưa có dữ liệu'];
    const values = (valuesStr && JSON.parse(valuesStr).length) ? JSON.parse(valuesStr) : [1];
    const isEmpty = !valuesStr || JSON.parse(valuesStr).every(v => v === 0);
    const palette = ['#2563eb', '#3b82f6', '#60a5fa', '#93c5fd', '#1d4ed8', '#0ea5e9', '#38bdf8', '#7dd3fc', '#0284c7', '#0369a1'];

    new Chart(pieEl.getContext('2d'), {
        type: 'pie',
        data: {
            labels,
            datasets: [{ data: values, backgroundColor: isEmpty ? ['#e2e8f0'] : labels.map((_, i) => palette[i % palette.length]), borderWidth: isEmpty ? 0 : 1 }]
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            plugins: {
                legend: { position: 'bottom', labels: { boxWidth: 12, padding: 8, font: { size: 11 } } },
                tooltip: { callbacks: { label: ctx => isEmpty ? ' Chưa có dữ liệu' : ` ${ctx.label}: ${ctx.raw} vật tư` } }
            }
        }
    });
}