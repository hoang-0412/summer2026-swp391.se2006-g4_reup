/**
 * staff-import-edit-ir.js
 * Pre-fill danh sách vật tư hiện có và validate form sửa phiếu nhập kho.
 */

function renderExistingImportRow(item) {
    var template = document.getElementById('materialOptionsTemplate');
    var tbody = document.getElementById('materialBody');
    var row = document.createElement('tr');

    var dropdownItems = '';
    for (var i = 0; i < template.options.length; i++) {
        var opt = template.options[i];
        var unit = opt.getAttribute('data-unit') || '';
        var cssClass = opt.value === '' ? 'dropdown-item text-muted' : 'dropdown-item';
        dropdownItems += '<button type="button" class="' + cssClass + '" onclick="selectOption(this, \'' + opt.value + '\', \'' + unit + '\')">'
            + opt.text + '</button>';
    }

    var displayLabel = item.materialName || '-- Chọn vật liệu --';

    row.innerHTML =
        '<td>' +
        '    <div class="dropdown">' +
        '        <select name="materialIds[]" class="select-real-value" required>' +
        '            <option value="" data-unit="">-- Chọn vật liệu --</option>' +
        buildImportSelectOptions(template) +
        '        </select>' +
        '        <button class="form-select text-start dropdown-toggle" type="button" data-bs-toggle="dropdown">'
        + escapeHtml(displayLabel) +
        '        </button>' +
        '        <div class="dropdown-menu w-100 p-2 dropdown-scroll">' +
        '            <input type="text" class="form-control form-control-sm mb-2" placeholder="Tìm kiếm..." oninput="filterOptions(this)" onclick="event.stopPropagation()">' +
        dropdownItems +
        '        </div>' +
        '    </div>' +
        '</td>' +
        '<td class="text-center material-unit">' +
        '    <select name="units[]" class="form-select form-select-sm text-center material-unit-select" style="min-width:90px;">' +
        '        <option value="Cây">Cây</option>' +
        '        <option value="Kg">Kg</option>' +
        '        <option value="Cuộn">Cuộn</option>' +
        '        <option value="Cái">Cái</option>' +
        '        <option value="Thùng">Thùng</option>' +
        '        <option value="Hộp">Hộp</option>' +
        '        <option value="Bao">Bao</option>' +
        '        <option value="Mét">Mét</option>' +
        '        <option value="Bộ">Bộ</option>' +
        '        <option value="Lít">Lít</option>' +
        '        <option value="Tấn">Tấn</option>' +
        '        <option value="m2">m2</option>' +
        '        <option value="m3">m3</option>' +
        '    </select>' +
        '</td>' +
        '<td>' +
        '    <input type="number" name="quantities[]" class="form-control" required min="1" placeholder="SL" value="' + item.quantity + '">' +
        '</td>' +
        '<td class="text-center">' +
        '    <button type="button" class="btn btn-outline-danger btn-sm" onclick="removeRow(this)"><i class="fa-solid fa-trash"></i></button>' +
        '</td>';

    tbody.appendChild(row);

    var select = row.querySelector('select.select-real-value');
    if (select) {
        select.value = String(item.materialId);
    }
    var unitSelect = row.querySelector('.material-unit-select');
    if (unitSelect && item.unit && typeof setSelectUnitValue === 'function') {
        setSelectUnitValue(unitSelect, item.unit);
    }
}

function buildImportSelectOptions(template) {
    var html = '';
    for (var i = 0; i < template.options.length; i++) {
        var opt = template.options[i];
        html += '<option value="' + opt.value + '" data-unit="' + (opt.getAttribute('data-unit') || '') + '">' + opt.text + '</option>';
    }
    return html;
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

document.addEventListener('DOMContentLoaded', function () {
    var tbody = document.getElementById('materialBody');
    if (tbody && typeof currentItems !== 'undefined' && currentItems.length > 0) {
        tbody.innerHTML = '';
        currentItems.forEach(function(item) {
            renderExistingImportRow(item);
        });
        if (typeof updateMaterialDropdowns === 'function') {
            updateMaterialDropdowns();
        }
    }

    var form = document.getElementById('editIRForm');
    if (form) {
        form.addEventListener('submit', validateForm);
    }
});
