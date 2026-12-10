/**
 * staff-export-edit.js
 * Pre-fill danh sách vật tư hiện có và validate form sửa phiếu xuất kho.
 * Dùng chung addRow(), removeRow(), selectOption(), checkStock(),
 * filterOptions(), removeAccents() từ staff-export-create.js (load trước).
 */

/**
 * Render một row vật tư vào tbody với dữ liệu có sẵn.
 * @param {Object} item - { materialId, materialName, materialCode, unit, quantity, currentQuantity }
 */
function renderExistingRow(item) {
    var template = document.getElementById('materialOptionsTemplate');
    var tbody = document.getElementById('materialBody');
    var row = document.createElement('tr');

    // Tạo dropdown items
    var dropdownItems = '';
    for (var i = 0; i < template.options.length; i++) {
        var opt = template.options[i];
        var unit = opt.getAttribute('data-unit') || '';
        var qty = opt.getAttribute('data-qty') || '0';
        var cssClass = opt.value === '' ? 'dropdown-item text-muted' : 'dropdown-item';
        var isSelected = String(opt.value) === String(item.materialId);
        dropdownItems += '<button type="button" class="' + cssClass + '" onclick="selectOption(this, \'' + opt.value + '\', \'' + unit + '\', ' + qty + ')">'
            + opt.text + '</button>';
    }

    // Label hiển thị trên nút dropdown
    var displayLabel = item.materialName + ' (' + item.materialCode + ')';

    row.innerHTML =
        '<td>' +
        '    <div class="dropdown">' +
        '        <select name="materialIds[]" class="select-real-value" required>' +
        '            <option value="" data-unit="" data-qty="0">-- Chọn vật liệu --</option>' +
        buildSelectOptions(template) +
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
        '<td class="text-center material-stock" style="font-weight:600;color:#0d2a4d;">' + item.currentQuantity + '</td>' +
        '<td>' +
        '    <input type="number" name="quantities[]" class="form-control qty-input" required min="1" placeholder="SL" oninput="checkStock(this)" value="' + item.quantity + '">' +
        '    <div class="text-danger small stock-error-msg" style="display:none;font-size:11px;margin-top:2px;line-height:1.2;"></div>' +
        '</td>' +
        '<td class="text-center">' +
        '    <button type="button" class="btn btn-outline-danger btn-sm" onclick="removeRow(this)"><i class="fa-solid fa-trash"></i></button>' +
        '</td>';

    tbody.appendChild(row);

    // Sau khi append, sync giá trị select ẩn và kiềm tra tồn kho
    var select = row.querySelector('select.select-real-value');
    if (select) {
        select.value = String(item.materialId);
    }
    var unitSelect = row.querySelector('.material-unit-select');
    if (unitSelect && item.unit && typeof setSelectUnitValue === 'function') {
        setSelectUnitValue(unitSelect, item.unit);
    }
    var qtyInput = row.querySelector('.qty-input');
    if (qtyInput && typeof checkStock === 'function') {
        checkStock(qtyInput);
    }
}

function buildSelectOptions(template) {
    var html = '';
    for (var i = 0; i < template.options.length; i++) {
        var opt = template.options[i];
        html += '<option value="' + opt.value + '" data-unit="' + (opt.getAttribute('data-unit') || '') + '" data-qty="' + (opt.getAttribute('data-qty') || '0') + '">' + opt.text + '</option>';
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

var initialEditState = null;

function captureCurrentEditState() {
    var date = (document.getElementById('requestDate') ? document.getElementById('requestDate').value : '').trim();
    var company = (document.getElementById('companyName') ? document.getElementById('companyName').value : '').trim();
    var contact = (document.getElementById('contactPerson') ? document.getElementById('contactPerson').value : '').trim();
    var phone = (document.getElementById('phone') ? document.getElementById('phone').value : '').trim();
    var email = (document.getElementById('email') ? document.getElementById('email').value : '').trim();
    var address = (document.getElementById('address') ? document.getElementById('address').value : '').trim();
    var purpose = (document.getElementById('purpose') ? document.getElementById('purpose').value : '').trim();

    var materials = [];
    document.querySelectorAll('#materialBody tr').forEach(function(row) {
        var select = row.querySelector('select.select-real-value');
        var qtyInput = row.querySelector("input[name='quantities[]']");
        if (select && qtyInput) {
            materials.push(select.value.trim() + ':' + qtyInput.value.trim());
        }
    });
    materials.sort();

    return [date, company, contact, phone, email, address, purpose, materials.join(',')].join('||');
}

// Validate form sửa (giống create nhưng bind vào editERForm)
function validateEditForm(e) {
    var isValid = true;

    ['companyNameError','contactPersonError','phoneError','addressError','purposeError','materialError','dateError'].forEach(function(id) {
        var el = document.getElementById(id);
        if (el) { el.textContent = ''; el.style.display = 'none'; }
    });

    var dateInput = document.getElementById('requestDate');
    if (!dateInput || !dateInput.value) {
        var de = document.getElementById('dateError');
        if (de) { de.textContent = 'Vui lòng nhập ngày yêu cầu.'; de.style.display = 'block'; }
        isValid = false;
    } else {
        var today = new Date(); today.setHours(0,0,0,0);
        var sel = new Date(dateInput.value);
        if (sel < today) {
            var de2 = document.getElementById('dateError');
            if (de2) { de2.textContent = 'Ngày yêu cầu không được trong quá khứ.'; de2.style.display = 'block'; }
            isValid = false;
        }
    }

    var phoneRegex = /^(0|\+84)(3|5|7|8|9)[0-9]{8}$/;
    ['companyName','contactPerson','address'].forEach(function(field) {
        var input = document.getElementById(field);
        var errEl = document.getElementById(field + 'Error');
        if (!input || !input.value.trim()) {
            if (errEl) { errEl.textContent = 'Vui lòng điền thông tin này.'; errEl.style.display = 'block'; }
            isValid = false;
        }
    });

    var phoneInp = document.getElementById('phone');
    var phoneErrEl = document.getElementById('phoneError');
    var phoneVal = phoneInp ? phoneInp.value.trim() : '';
    if (!phoneVal) {
        if (phoneErrEl) { phoneErrEl.textContent = 'Vui lòng điền số điện thoại.'; phoneErrEl.style.display = 'block'; }
        isValid = false;
    } else if (!phoneRegex.test(phoneVal)) {
        if (phoneErrEl) { phoneErrEl.textContent = 'Số điện thoại không đúng định dạng Việt Nam (phải gồm 10 chữ số bắt đầu bằng 03, 05, 07, 08, 09 hoặc dạng +84).'; phoneErrEl.style.display = 'block'; }
        isValid = false;
    }

    var rows = document.querySelectorAll('#materialBody tr');
    if (rows.length === 0) {
        var me = document.getElementById('materialError');
        if (me) { me.textContent = 'Vui lòng thêm ít nhất một vật tư.'; me.style.display = 'block'; }
        isValid = false;
    } else {
        var hasError = false;
        var selectedMap = {};
        var hasDuplicate = false;

        rows.forEach(function(row) {
            var select = row.querySelector('select.select-real-value');
            var qtyInput = row.querySelector("input[name='quantities[]']");
            var stockCell = row.querySelector('.material-stock');
            if (select && (!select.value || select.value.trim() === '')) { 
                hasError = true; 
            } else if (select && select.value) {
                var val = String(select.value).trim();
                if (selectedMap[val]) {
                    hasDuplicate = true;
                } else {
                    selectedMap[val] = true;
                }
            }
            if (qtyInput) {
                var qty = parseInt(qtyInput.value, 10);
                if (isNaN(qty) || qty <= 0) { hasError = true; }
                else if (stockCell) {
                    var stock = parseInt(stockCell.textContent, 10);
                    if (!isNaN(stock) && qty > stock) { hasError = true; }
                }
            }
        });
        if (hasDuplicate) {
            var meDup = document.getElementById('materialError');
            if (meDup) { meDup.textContent = 'Không được chọn lặp vật tư trong danh sách. Vui lòng kiểm tra lại!'; meDup.style.display = 'block'; }
            isValid = false;
        } else if (hasError) {
            var me2 = document.getElementById('materialError');
            if (me2) { me2.textContent = 'Vui lòng kiểm tra lại danh sách vật tư (chọn vật tư, số lượng hợp lệ và không vượt tồn kho).'; me2.style.display = 'block'; }
            isValid = false;
        }
    }

    // Kiểm tra xem có thay đổi thông tin nào không
    if (isValid && initialEditState) {
        var currentState = captureCurrentEditState();
        if (currentState === initialEditState) {
            isValid = false;
            var me3 = document.getElementById('materialError');
            if (me3) {
                me3.textContent = 'Thông báo: Không có thông tin nào được thay đổi.';
                me3.className = 'alert alert-warning py-2 px-3 mb-3';
                me3.style.display = 'block';
                me3.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
        }
    }

    if (!isValid) e.preventDefault();
}

function validateEditPhoneField(showEmptyError) {
    var phoneRegex = /^(0|\+84)(3|5|7|8|9)[0-9]{8}$/;
    var phoneInp = document.getElementById('phone');
    var phoneErrEl = document.getElementById('phoneError');
    if (!phoneInp) return true;
    var phoneVal = phoneInp.value.trim();
    if (!phoneVal) {
        if (showEmptyError) {
            if (phoneErrEl) { phoneErrEl.textContent = 'Vui lòng điền số điện thoại.'; phoneErrEl.style.display = 'block'; }
        } else {
            if (phoneErrEl) { phoneErrEl.textContent = ''; phoneErrEl.style.display = 'none'; }
        }
        return false;
    } else if (!phoneRegex.test(phoneVal)) {
        if (phoneErrEl) { phoneErrEl.textContent = 'Số điện thoại không đúng định dạng Việt Nam (phải gồm 10 chữ số bắt đầu bằng 03, 05, 07, 08, 09 hoặc dạng +84).'; phoneErrEl.style.display = 'block'; }
        return false;
    } else {
        if (phoneErrEl) { phoneErrEl.textContent = ''; phoneErrEl.style.display = 'none'; }
        return true;
    }
}

// Khởi tạo khi DOM sẵn sàng
document.addEventListener('DOMContentLoaded', function () {
    // 1. Render các row vật tư hiện có
    if (typeof existingItems !== 'undefined' && existingItems.length > 0) {
        existingItems.forEach(function(item) {
            renderExistingRow(item);
        });
        if (typeof updateMaterialDropdowns === 'function') {
            updateMaterialDropdowns();
        }
    }

    // Capture trạng thái ban đầu sau khi đã render rows
    setTimeout(function() {
        initialEditState = captureCurrentEditState();
    }, 100);

    // 2. Bind validate
    var form = document.getElementById('editERForm');
    if (form) {
        form.addEventListener('submit', validateEditForm);
    }

    var phoneInput = document.getElementById('phone');
    if (phoneInput) {
        phoneInput.addEventListener('input', function () {
            var val = phoneInput.value.trim();
            var errEl = document.getElementById('phoneError');
            var isErrorShowing = errEl && errEl.style.display !== 'none' && errEl.textContent !== '';

            if (isErrorShowing) {
                validateEditPhoneField(val.length === 0);
            } else if (val.length > 0 && !val.startsWith('0') && !val.startsWith('+')) {
                validateEditPhoneField(false);
            } else if (val.length >= 10) {
                validateEditPhoneField(false);
            }
        });

        ['blur', 'change'].forEach(function(evtName) {
            phoneInput.addEventListener(evtName, function () {
                validateEditPhoneField(true);
            });
        });
    }
});
