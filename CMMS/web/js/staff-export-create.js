function selectOption(item, value, unit, qty) {
    var dropdown = item.closest('.dropdown');
    var row = item.closest('tr');

    // Kiểm tra trùng lặp vật tư với các dòng khác
    if (value && value !== "") {
        var allSelects = document.querySelectorAll('#materialBody select.select-real-value');
        var isDuplicate = false;
        allSelects.forEach(function (select) {
            var r = select.closest('tr');
            if (r !== row && String(select.value) === String(value)) {
                isDuplicate = true;
            }
        });

        if (isDuplicate) {
            var matName = item.textContent ? item.textContent.trim() : 'này';
            showError('materialError', 'Vật tư "' + matName + '" đã được chọn ở dòng khác. Vui lòng không chọn lặp vật tư!');
            if (dropdown && dropdown.querySelector('select')) {
                dropdown.querySelector('select').value = "";
                dropdown.querySelector('.dropdown-toggle').textContent = "-- Chọn vật liệu --";
            }
            if (row) {
                var stockCell = row.querySelector('.material-stock');
                if (stockCell) stockCell.textContent = '-';
            }
            updateMaterialDropdowns();
            return;
        }
    }

    clearError('materialError');
    dropdown.querySelector('select').value = value;
    dropdown.querySelector('.dropdown-toggle').textContent = item.textContent;

    if (row) {
        var unitSelect = row.querySelector('.material-unit-select');
        if (unitSelect && unit && typeof setSelectUnitValue === 'function') {
            setSelectUnitValue(unitSelect, unit);
        }
        var stockCell = row.querySelector('.material-stock');
        if (stockCell) {
            stockCell.textContent = value ? qty : '-';
        }
        // Gọi check lại tồn kho sau khi đổi vật liệu
        var qtyInput = row.querySelector("input[name='quantities[]']");
        if (qtyInput) {
            checkStock(qtyInput);
        }
    }

    updateMaterialDropdowns();
}

function setSelectUnitValue(selectEl, unit) {
    if (!selectEl || !unit) return;
    unit = unit.trim();
    if (unit === '' || unit === '-') return;
    var exists = false;
    for (var i = 0; i < selectEl.options.length; i++) {
        if (selectEl.options[i].value === unit) {
            exists = true;
            break;
        }
    }
    if (!exists) {
        var opt = document.createElement('option');
        opt.value = unit;
        opt.textContent = unit;
        selectEl.appendChild(opt);
    }
    selectEl.value = unit;
}

function updateMaterialDropdowns() {
    var allSelects = document.querySelectorAll('#materialBody select.select-real-value');
    var selectedValues = [];

    allSelects.forEach(function (select) {
        if (select.value && select.value.trim() !== '') {
            selectedValues.push(String(select.value).trim());
        }
    });

    allSelects.forEach(function (select) {
        var currentRow = select.closest('tr');
        if (!currentRow) return;
        var dropdown = currentRow.querySelector('.dropdown');
        if (!dropdown) return;

        var currentValue = String(select.value).trim();
        var items = dropdown.querySelectorAll('.dropdown-menu button.dropdown-item');

        items.forEach(function (btn) {
            var onclickAttr = btn.getAttribute('onclick') || '';
            var match = onclickAttr.match(/selectOption\(this,\s*'([^']*)'/);
            if (match) {
                var val = match[1].trim();
                if (val !== '' && val !== currentValue && selectedValues.indexOf(val) !== -1) {
                    btn.classList.add('disabled', 'd-none');
                    btn.setAttribute('disabled', 'disabled');
                    btn.style.setProperty('display', 'none', 'important');
                } else {
                    btn.classList.remove('disabled', 'd-none');
                    btn.removeAttribute('disabled');
                    btn.style.removeProperty('display');
                }
            }
        });
    });
}

function checkStock(input) {
    var row = input.closest('tr');
    var stockCell = row.querySelector('.material-stock');
    var errorDiv = row.querySelector('.stock-error-msg');
    
    if (!stockCell || !errorDiv) return;

    var qty = parseInt(input.value, 10);
    var stock = parseInt(stockCell.textContent, 10);

    if (isNaN(stock)) {
        errorDiv.style.display = 'none';
        input.classList.remove('is-invalid');
        return;
    }

    if (!isNaN(qty) && qty > stock) {
        errorDiv.textContent = 'Vượt quá tồn kho (Còn: ' + stock + ')';
        errorDiv.style.display = 'block';
        input.classList.add('is-invalid');
    } else {
        errorDiv.style.display = 'none';
        input.classList.remove('is-invalid');
    }
}

function filterOptions(input) {
    var query = removeAccents(input.value.toLowerCase());
    var items = input.closest('.dropdown-menu').querySelectorAll('.dropdown-item');
    for (var i = 0; i < items.length; i++) {
        var text = removeAccents(items[i].textContent.toLowerCase());
        if (items[i].classList.contains('disabled') && items[i].style.display === 'none') {
            continue;
        }
        items[i].style.display = text.indexOf(query) !== -1 ? 'block' : 'none';
    }
}

function removeAccents(str) {
    return str.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D');
}

document.addEventListener('shown.bs.dropdown', function (e) {
    updateMaterialDropdowns();
    var dropdown = e.target.closest('.dropdown');
    if (dropdown) {
        var searchInput = dropdown.querySelector('.form-control');
        if (searchInput) {
            searchInput.value = '';
            searchInput.focus();
            filterOptions(searchInput);
        }
    }
});

function addRow() {
    var tbody = document.getElementById("materialBody");
    var row = document.createElement("tr");
    var selectHtml = document.getElementById("materialOptionsTemplate").innerHTML;

    var template = document.getElementById("materialOptionsTemplate");
    var dropdownItems = '';
    for (var i = 0; i < template.options.length; i++) {
        var opt = template.options[i];
        var unit = opt.getAttribute('data-unit') || '';
        var qty = opt.getAttribute('data-qty') || '0';
        var cssClass = opt.value === "" ? "dropdown-item text-muted" : "dropdown-item";
        dropdownItems += '<button type="button" class="' + cssClass + '" onclick="selectOption(this, \'' + opt.value + '\', \'' + unit + '\', ' + qty + ')">' + opt.text + '</button>';
    }

    row.innerHTML = '<td>' +
        '    <div class="dropdown">' +
        '        <select name="materialIds[]" class="select-real-value" required>' +
        selectHtml +
        '        </select>' +
        '        <button class="form-select text-start dropdown-toggle" type="button" data-bs-toggle="dropdown">' +
        '            -- Chọn vật liệu --' +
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
        '<td class="text-center material-stock" style="font-weight:600;color:#0d2a4d;">-</td>' +
        '<td>' +
        '    <input type="number" name="quantities[]" class="form-control qty-input" required min="1" placeholder="SL" oninput="checkStock(this)">' +
        '    <div class="text-danger small stock-error-msg" style="display:none;font-size:11px;margin-top:2px;line-height:1.2;"></div>' +
        '</td>' +
        '<td class="text-center">' +
        '    <button type="button" class="btn btn-outline-danger btn-sm" onclick="removeRow(this)"><i class="fa-solid fa-trash"></i></button>' +
        '</td>';
    tbody.appendChild(row);
    updateMaterialDropdowns();
}

function removeRow(btn) {
    var tbody = document.getElementById("materialBody");
    if (tbody.querySelectorAll('tr').length > 1) {
        btn.closest('tr').remove();
        updateMaterialDropdowns();
    } else {
        alert("Phải có ít nhất 1 vật tư trong yêu cầu.");
    }
}

var vietnamPhoneRegex = /^(0|\+84)(3|5|7|8|9)[0-9]{8}$/;

function validatePhoneField(showEmptyError) {
    var phoneInput = document.getElementById('phone');
    if (!phoneInput) return true;
    var phoneVal = phoneInput.value.trim();
    if (!phoneVal) {
        if (showEmptyError) {
            showError('phoneError', 'Vui lòng nhập số điện thoại.');
        } else {
            clearError('phoneError');
        }
        return false;
    } else if (!vietnamPhoneRegex.test(phoneVal)) {
        showError('phoneError', 'Số điện thoại không đúng định dạng Việt Nam (phải gồm 10 chữ số bắt đầu bằng 03, 05, 07, 08, 09 hoặc dạng +84).');
        return false;
    } else {
        clearError('phoneError');
        return true;
    }
}

// ===== VALIDATION FORM =====
function showError(elementId, message) {
    var el = document.getElementById(elementId);
    if (el) {
        el.textContent = message;
        el.classList.remove('d-none');
        el.style.display = 'block';
    }
}

function clearError(elementId) {
    var el = document.getElementById(elementId);
    if (el) {
        el.textContent = '';
        el.classList.add('d-none');
        el.style.display = 'none';
    }
}

function validateRequestDateField() {
    var dateInput = document.getElementById('requestDate');
    if (!dateInput) return true;

    var dateVal = dateInput.value;
    if (!dateVal || dateVal.trim() === '') {
        showError('dateError', 'Vui lòng nhập ngày yêu cầu.');
        return false;
    }

    var today = new Date();
    today.setHours(0, 0, 0, 0);

    var parts = dateVal.trim().split('-');
    if (parts.length === 3) {
        var selectedDate = new Date(parseInt(parts[0], 10), parseInt(parts[1], 10) - 1, parseInt(parts[2], 10));
        selectedDate.setHours(0, 0, 0, 0);

        if (selectedDate < today) {
            showError('dateError', 'Ngày yêu cầu không được ở trong quá khứ, vui lòng chọn từ ngày hôm nay trở đi.');
            return false;
        }
    }

    clearError('dateError');
    return true;
}

function validateForm(e) {
    var isValid = true;

    clearError('companyNameError');
    clearError('contactPersonError');
    clearError('phoneError');
    clearError('addressError');
    clearError('purposeError');
    clearError('materialError');

    // Kiểm tra ngày yêu cầu
    if (!validateRequestDateField()) {
        isValid = false;
    }

    // Kiểm tra Tên khách hàng / Công ty
    var companyNameInput = document.getElementById('companyName');
    if (!companyNameInput || !companyNameInput.value || companyNameInput.value.trim() === '') {
        showError('companyNameError', 'Vui lòng nhập tên khách hàng/công ty.');
        isValid = false;
    }

    // Kiểm tra Người liên hệ
    var contactPersonInput = document.getElementById('contactPerson');
    if (!contactPersonInput || !contactPersonInput.value || contactPersonInput.value.trim() === '') {
        showError('contactPersonError', 'Vui lòng nhập tên người liên hệ.');
        isValid = false;
    }

    // Kiểm tra Số điện thoại
    if (!validatePhoneField(true)) {
        isValid = false;
    }

    // Kiểm tra Địa chỉ giao hàng
    var addressInput = document.getElementById('address');
    if (!addressInput || !addressInput.value || addressInput.value.trim() === '') {
        showError('addressError', 'Vui lòng nhập địa chỉ giao hàng.');
        isValid = false;
    }

    // Kiểm tra mục đích xuất
    var purposeInput = document.getElementById('purpose');
    if (!purposeInput || !purposeInput.value || purposeInput.value.trim() === '') {
        showError('purposeError', 'Vui lòng nhập mục đích xuất kho.');
        isValid = false;
    }

    // Kiểm tra danh sách vật tư
    var rows = document.querySelectorAll('#materialBody tr');
    if (rows.length === 0) {
        showError('materialError', 'Vui lòng thêm ít nhất một vật tư.');
        isValid = false;
    } else {
        var emptyMaterialRow = -1;
        var invalidQtyRow = -1;
        var stockOverRow = -1;
        var selectedMaterialsMap = {};
        var duplicateFound = false;

        rows.forEach(function (row, index) {
            var select = row.querySelector('select.select-real-value');
            var qtyInput = row.querySelector("input[name='quantities[]']");
            var stockCell = row.querySelector('.material-stock');

            if (select && (!select.value || select.value.trim() === '')) {
                if (emptyMaterialRow === -1) emptyMaterialRow = index + 1;
            } else if (select && select.value) {
                var val = String(select.value).trim();
                if (selectedMaterialsMap[val]) {
                    duplicateFound = true;
                } else {
                    selectedMaterialsMap[val] = true;
                }
            }

            if (qtyInput) {
                var qty = parseInt(qtyInput.value, 10);
                if (isNaN(qty) || qty <= 0) {
                    if (invalidQtyRow === -1) invalidQtyRow = index + 1;
                } else if (stockCell) {
                    var stock = parseInt(stockCell.textContent, 10);
                    if (!isNaN(stock) && qty > stock) {
                        if (stockOverRow === -1) stockOverRow = index + 1;
                    }
                }
            }
        });

        if (emptyMaterialRow !== -1) {
            showError('materialError', 'Vui lòng chọn vật tư.');
            isValid = false;
        } else if (duplicateFound) {
            showError('materialError', 'Không được chọn lặp vật tư trong danh sách. Vui lòng kiểm tra lại!');
            isValid = false;
        } else if (invalidQtyRow !== -1) {
            showError('materialError', 'Số lượng không hợp lệ, vui lòng nhập lại.');
            isValid = false;
        } else if (stockOverRow !== -1) {
            showError('materialError', 'Có vật tư có số lượng yêu cầu vượt quá số lượng tồn kho. Vui lòng kiểm tra lại!');
            isValid = false;
        }
    }

    if (!isValid) {
        e.preventDefault();
    }
}

document.addEventListener('DOMContentLoaded', function () {
    var form = document.getElementById('createERForm');
    if (form) {
        form.addEventListener('submit', validateForm);
    }

    var phoneInput = document.getElementById('phone');
    if (phoneInput) {
        phoneInput.addEventListener('input', function () {
            var val = phoneInput.value.trim();
            var errEl = document.getElementById('phoneError');
            var isErrorShowing = errEl && errEl.style.display !== 'none' && errEl.textContent !== '';

            if (isErrorShowing) {
                validatePhoneField(val.length === 0);
            } else if (val.length > 0 && !val.startsWith('0') && !val.startsWith('+')) {
                validatePhoneField(false);
            } else if (val.length >= 10) {
                validatePhoneField(false);
            }
        });

        ['blur', 'change'].forEach(function(evtName) {
            phoneInput.addEventListener(evtName, function () {
                validatePhoneField(true);
            });
        });
    }

    var dateInput = document.getElementById('requestDate');
    if (dateInput) {
        var today = new Date();
        var yyyy = today.getFullYear();
        var mm = String(today.getMonth() + 1).padStart(2, '0');
        var dd = String(today.getDate()).padStart(2, '0');
        var todayStr = yyyy + '-' + mm + '-' + dd;
        dateInput.setAttribute('min', todayStr);

        if (!dateInput.value) {
            dateInput.value = todayStr;
        }

        ['change', 'input', 'blur'].forEach(function (evtName) {
            dateInput.addEventListener(evtName, validateRequestDateField);
        });

        if (dateInput.value) {
            validateRequestDateField();
        }
    }
});
