document.addEventListener("DOMContentLoaded", function () {
    // -------------------------------------------------------------
    // 0. BỘ LỌC TỔNG SỐ LƯỢNG (TUẦN / THÁNG / NĂM)
    // -------------------------------------------------------------
    const qtyFilter = document.getElementById("totalQtyPeriodFilter");
    const qtyValueEl = document.getElementById("totalQtyValue");
    if (qtyFilter && qtyValueEl) {
        qtyFilter.addEventListener("change", function () {
            const val = this.value;
            let qty = 0;
            if (val === 'week') {
                qty = parseInt(this.getAttribute('data-week') || '0', 10);
            } else if (val === 'month') {
                qty = parseInt(this.getAttribute('data-month') || '0', 10);
            } else if (val === 'year') {
                qty = parseInt(this.getAttribute('data-year') || '0', 10);
            }
            qtyValueEl.textContent = qty.toLocaleString();
        });
    }

    // Filter tổng giá trị theo Tuần / Tháng / Năm
    const valFilter = document.getElementById("totalValPeriodFilter");
    const valValueEl = document.getElementById("totalValValue");
    if (valFilter && valValueEl) {
        valFilter.addEventListener("change", function () {
            const val = this.value;
            let money = 0;
            if (val === 'week') {
                money = parseFloat(this.getAttribute('data-week') || '0');
            } else if (val === 'month') {
                money = parseFloat(this.getAttribute('data-month') || '0');
            } else if (val === 'year') {
                money = parseFloat(this.getAttribute('data-year') || '0');
            }
            valValueEl.textContent = money.toLocaleString();
        });
    }

    // Redirect khi click vào Card 3 (Tổng số lượng)
    const cardTotalQty = document.getElementById("cardTotalQty");
    if (cardTotalQty) {
        cardTotalQty.addEventListener("click", function (e) {
            if (e.target.closest("#totalQtyPeriodFilter")) return;
            const filterVal = document.getElementById("totalQtyPeriodFilter") ? document.getElementById("totalQtyPeriodFilter").value : "month";
            const historyUrl = this.getAttribute("data-history-url");
            window.location.href = historyUrl + "?status=COMPLETED&period=" + filterVal;
        });
    }

    // Redirect khi click vào Card 4 (Tổng giá trị)
    const cardTotalVal = document.getElementById("cardTotalVal");
    if (cardTotalVal) {
        cardTotalVal.addEventListener("click", function (e) {
            if (e.target.closest("#totalValPeriodFilter")) return;
            const filterVal = document.getElementById("totalValPeriodFilter") ? document.getElementById("totalValPeriodFilter").value : "month";
            const historyUrl = this.getAttribute("data-history-url");
            window.location.href = historyUrl + "?status=COMPLETED&period=" + filterVal;
        });
    }

    // -------------------------------------------------------------
    // 1. BIỂU ĐỒ HIỆU SUẤT CUNG CẤP VẬT TƯ (6 THÁNG GẦN NHẤT)
    // -------------------------------------------------------------
    const barCtx = document.getElementById("barChart").getContext("2d");

    // Tạo gradient cho cột Số lượng (Tông màu xanh dương premium)
    const blueGradient = barCtx.createLinearGradient(0, 0, 0, 300);
    blueGradient.addColorStop(0, '#2563eb');
    blueGradient.addColorStop(1, '#3b82f6');

    // Plugin hiển thị nhãn số liệu trực tiếp trên cột và trên đường
    const customDatalabels = {
        id: 'customDatalabels',
        afterDatasetsDraw(chart) {
            const { ctx } = chart;
            ctx.save();

            chart.data.datasets.forEach((dataset, datasetIndex) => {
                const meta = chart.getDatasetMeta(datasetIndex);
                meta.data.forEach((element, index) => {
                    const value = dataset.data[index];
                    let text = '';

                    if (dataset.type === 'line') {
                        // Định dạng giá trị sang dạng tỷ (1.1B, 1.8B...)
                        text = (value / 1e9).toFixed(1) + 'B';
                        ctx.font = 'bold 11px "Plus Jakarta Sans", sans-serif';
                        ctx.fillStyle = '#2563eb';
                        ctx.textAlign = 'center';
                        ctx.textBaseline = 'bottom';
                        ctx.fillText(text, element.x, element.y - 8);
                    } else if (dataset.type === 'bar') {
                        text = value.toString();
                        ctx.font = 'bold 11px "Plus Jakarta Sans", sans-serif';
                        ctx.fillStyle = '#ffffff';
                        ctx.textAlign = 'center';
                        ctx.textBaseline = 'middle';

                        // Hiển thị nhãn bên trong cột, sát đỉnh cột
                        const yPos = element.y + 15;
                        if (yPos < element.base) {
                            ctx.fillText(text, element.x, yPos);
                        } else {
                            ctx.fillStyle = '#475569';
                            ctx.textBaseline = 'bottom';
                            ctx.fillText(text, element.x, element.y - 4);
                        }
                    }
                });
            });
            ctx.restore();
        }
    };

    const barChart = new Chart(barCtx, {
        type: 'bar',
        data: {
            labels: typeof chartLabels !== 'undefined' ? chartLabels : ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6'],
            datasets: [
                {
                    type: 'bar',
                    label: 'Số lượng vật tư giao (đơn vị)',
                    data: typeof chartQuantities !== 'undefined' ? chartQuantities : [650, 980, 840, 720, 530, 690],
                    backgroundColor: blueGradient,
                    borderColor: '#2563eb',
                    borderWidth: 1,
                    borderRadius: 6,
                    borderSkipped: false,
                    barPercentage: 0.45,
                    categoryPercentage: 0.6,
                    yAxisID: 'yQuantity'
                },
                {
                    type: 'line',
                    label: 'Giá trị đơn hàng (VNĐ)',
                    data: typeof chartValues !== 'undefined' ? chartValues : [1100000000, 1800000000, 1500000000, 1300000000, 900000000, 1400000000],
                    borderColor: '#2563eb',
                    borderWidth: 2.5,
                    pointBackgroundColor: '#ffffff',
                    pointBorderColor: '#2563eb',
                    pointBorderWidth: 2,
                    pointRadius: 5,
                    pointHoverRadius: 7,
                    tension: 0.35,
                    yAxisID: 'yValue'
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'top',
                    labels: {
                        boxWidth: 40,
                        boxHeight: 12,
                        padding: 20,
                        font: {
                            family: "'Plus Jakarta Sans', sans-serif",
                            size: 12,
                            weight: '600'
                        },
                        color: '#475569'
                    }
                },
                tooltip: {
                    backgroundColor: '#001533',
                    titleFont: {
                        family: "'Plus Jakarta Sans', sans-serif",
                        size: 13,
                        weight: '700'
                    },
                    bodyFont: {
                        family: "'Plus Jakarta Sans', sans-serif",
                        size: 12
                    },
                    padding: 12,
                    boxPadding: 6,
                    cornerRadius: 8,
                    callbacks: {
                        label: function (context) {
                            let label = context.dataset.label || '';
                            if (label) {
                                label += ': ';
                            }
                            if (context.parsed.y !== null) {
                                if (context.dataset.yAxisID === 'yValue') {
                                    label += context.parsed.y.toLocaleString() + ' VNĐ';
                                } else {
                                    label += context.parsed.y.toLocaleString() + ' đơn vị';
                                }
                            }
                            return label;
                        }
                    }
                }
            },
            scales: {
                x: {
                    grid: {
                        display: false
                    },
                    ticks: {
                        font: {
                            family: "'Plus Jakarta Sans', sans-serif",
                            size: 12,
                            weight: '500'
                        },
                        color: '#64748b'
                    }
                },
                yQuantity: {
                    type: 'linear',
                    position: 'left',
                    min: 0,
                    ticks: {
                        font: {
                            family: "'Plus Jakarta Sans', sans-serif",
                            size: 11
                        },
                        color: '#64748b'
                    },
                    grid: {
                        color: '#f1f5f9'
                    },
                    border: {
                        dash: [4, 4]
                    },
                    title: {
                        display: true,
                        text: 'Số lượng (đơn vị)',
                        font: {
                            family: "'Plus Jakarta Sans', sans-serif",
                            size: 11,
                            weight: '600'
                        },
                        color: '#64748b'
                    }
                },
                yValue: {
                    type: 'linear',
                    position: 'right',
                    min: 0,
                    ticks: {
                        font: {
                            family: "'Plus Jakarta Sans', sans-serif",
                            size: 11
                        },
                        color: '#64748b',
                        callback: function (value) {
                            if (value === 0) return '0';
                            if (value >= 1e9) return (value / 1e9).toFixed(1) + 'B';
                            if (value >= 1e6) return (value / 1e6).toFixed(1) + 'M';
                            return value.toLocaleString();
                        }
                    },
                    grid: {
                        drawOnChartArea: false
                    },
                    title: {
                        display: true,
                        text: 'Giá trị (VNĐ)',
                        font: {
                            family: "'Plus Jakarta Sans', sans-serif",
                            size: 11,
                            weight: '600'
                        },
                        color: '#64748b'
                    }
                }
            }
        },
        plugins: [customDatalabels]
    });

    // -------------------------------------------------------------
    // 2. BIỂU ĐỒ TRÒN PHỦ KÍN: TỈ TRỌNG VẬT TƯ THEO LOẠI
    // -------------------------------------------------------------
    const pieCtx = document.getElementById("pieChart").getContext("2d");

    const pieChart = new Chart(pieCtx, {
        type: 'pie',
        data: {
            labels: typeof pieLabels !== 'undefined' && pieLabels.length > 0 ? pieLabels : ['Chưa có dữ liệu'],
            datasets: [{
                data: typeof pieData !== 'undefined' && pieData.length > 0 ? pieData : [0],
                backgroundColor: [
                    '#2563eb', // Blue
                    '#10b981', // Emerald
                    '#f59e0b', // Amber/Orange
                    '#8b5cf6', // Purple
                    '#ec4899', // Pink
                    '#06b6d4', // Cyan
                    '#3b82f6', // Bright Blue
                    '#14b8a6', // Teal
                    '#f97316', // Orange
                    '#a855f7', // Violet
                    '#f43f5e', // Rose
                    '#0284c7', // Sky Blue
                    '#16a34a', // Green
                    '#d97706', // Gold
                    '#9333ea', // Deep Purple
                    '#e11d48', // Red
                    '#0891b2', // Cyan Dark
                    '#4f46e5'  // Indigo
                ],
                borderWidth: 2,
                borderColor: '#ffffff',
                hoverOffset: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    backgroundColor: '#001533',
                    titleFont: {
                        family: "'Plus Jakarta Sans', sans-serif",
                        size: 13,
                        weight: '700'
                    },
                    bodyFont: {
                        family: "'Plus Jakarta Sans', sans-serif",
                        size: 12
                    },
                    padding: 12,
                    cornerRadius: 8,
                    callbacks: {
                        label: function (context) {
                            let label = context.label || '';
                            const rawValue = context.raw || 0;
                            const index = context.dataIndex;
                            const unit = (typeof pieUnits !== 'undefined' && pieUnits[index]) ? pieUnits[index] : 'đơn vị';
                            const dataset = context.dataset;
                            const total = dataset.data.reduce((acc, val) => acc + val, 0);
                            const percentage = total > 0 ? ((rawValue / total) * 100).toFixed(1) : '0';

                            return ' ' + label + ': ' + rawValue.toLocaleString() + ' ' + unit + ' (' + percentage + '%)';
                        }
                    }
                }
            }
        }
    });
});
