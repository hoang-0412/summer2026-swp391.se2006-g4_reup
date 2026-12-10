// Automatically fill packing quantity when checked
function handleTickChange(detailId, reqQty) {
    const chk = document.getElementById('chk_' + detailId);
    const qtyInput = document.getElementById('qty_' + detailId);
    if (chk.checked) {
        if (parseInt(qtyInput.value) === 0 || qtyInput.value === '') {
            qtyInput.value = reqQty;
        }
    }
}

// Automatically check or uncheck based on quantity input match
function handleQuantityInput(detailId, reqQty) {
    const chk = document.getElementById('chk_' + detailId);
    const qtyInput = document.getElementById('qty_' + detailId);
    const val = parseInt(qtyInput.value);
    if (val === reqQty) {
        chk.checked = true;
    } else if (val === 0) {
        chk.checked = false;
    }
}

// Form action routing
function submitForm(actionValue) {
    document.getElementById('formAction').value = actionValue;
    if (actionValue === 'complete') {
        if (confirm('Bạn có chắc chắn muốn hoàn thành đóng gói? Các dữ liệu sau khi lưu sẽ không thể sửa đổi!')) {
            document.getElementById('checklistForm').submit();
        }
    } else {
        document.getElementById('checklistForm').submit();
    }
}
