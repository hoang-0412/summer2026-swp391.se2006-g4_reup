// ============================================================================
// Permission Management UI
// - Chọn tất cả / Bỏ chọn
// - Mở tất cả / Thu gọn module
// - Tìm kiếm quyền
// - Cập nhật số lượng quyền đã chọn theo module
// ============================================================================

document.addEventListener('DOMContentLoaded', function () {
    initToggleAllButtons();
    initExpandButtons();
    initSearchInputs();
    initPermissionCounters();
    initCheckboxChangeCounters();
});

// Chọn tất cả / bỏ chọn tất cả checkbox trong form
function initToggleAllButtons() {
    var buttons = document.querySelectorAll('.perm-mini-btn[data-toggle-all][data-target-form]');

    buttons.forEach(function (btn) {
        btn.addEventListener('click', function () {
            var formId = btn.getAttribute('data-target-form');
            var state = btn.getAttribute('data-toggle-all') === 'true';
            permToggleAll(formId, state);
            updateAllModuleCounters(formId);
        });
    });
}

function permToggleAll(formId, state) {
    var form = document.getElementById(formId);
    if (!form) return;

    var boxes = form.querySelectorAll('input[type="checkbox"]');

    boxes.forEach(function (box) {
        // Chỉ tick/bỏ tick những item đang hiển thị khi search
        var item = box.closest('.perm-item');
        if (item && !item.classList.contains('is-hidden')) {
            box.checked = state;
        }
    });
}

// Mở tất cả / thu gọn tất cả module
function initExpandButtons() {
    var buttons = document.querySelectorAll('.perm-mini-btn[data-expand-all][data-target-form]');

    buttons.forEach(function (btn) {
        btn.addEventListener('click', function () {
            var formId = btn.getAttribute('data-target-form');
            var expand = btn.getAttribute('data-expand-all') === 'true';
            toggleAllModules(formId, expand);
        });
    });
}

function toggleAllModules(formId, expand) {
    var form = document.getElementById(formId);
    if (!form) return;

    var modules = form.querySelectorAll('.perm-module');

    modules.forEach(function (module) {
        if (!module.classList.contains('is-hidden')) {
            module.open = expand;
        }
    });
}

// Tìm kiếm quyền theo label, code, module
function initSearchInputs() {
    var inputs = document.querySelectorAll('.perm-search-input[data-target-form]');

    inputs.forEach(function (input) {
        input.addEventListener('input', function () {
            var formId = input.getAttribute('data-target-form');
            var keyword = normalizeText(input.value);
            filterPermissions(formId, keyword);
        });
    });
}

function filterPermissions(formId, keyword) {
    var form = document.getElementById(formId);
    if (!form) return;

    var modules = form.querySelectorAll('.perm-module');

    modules.forEach(function (module) {
        var items = module.querySelectorAll('.perm-item');
        var hasVisibleItem = false;

        items.forEach(function (item) {
            var label = item.getAttribute('data-label') || '';
            var code = item.getAttribute('data-code') || '';
            var moduleName = item.getAttribute('data-module') || '';

            var searchableText = normalizeText(label + ' ' + code + ' ' + moduleName);
            var matched = keyword === '' || searchableText.indexOf(keyword) !== -1;

            item.classList.toggle('is-hidden', !matched);

            if (matched) {
                hasVisibleItem = true;
            }
        });

        module.classList.toggle('is-hidden', !hasVisibleItem);

        // Khi đang search thì mở module có kết quả
        if (keyword !== '' && hasVisibleItem) {
            module.open = true;
        }
    });
}

// Cập nhật số lượng checkbox đã chọn trong từng module
function initPermissionCounters() {
    var forms = document.querySelectorAll('form[id]');

    forms.forEach(function (form) {
        updateAllModuleCounters(form.id);
    });
}

function initCheckboxChangeCounters() {
    document.addEventListener('change', function (event) {
        if (event.target.matches('.perm-item input[type="checkbox"]')) {
            var form = event.target.closest('form');
            if (form) {
                updateAllModuleCounters(form.id);
            }
        }
    });
}

function updateAllModuleCounters(formId) {
    var form = document.getElementById(formId);
    if (!form) return;

    var modules = form.querySelectorAll('.perm-module');

    modules.forEach(function (module) {
        updateModuleCounter(module);
    });
}

function updateModuleCounter(module) {
    var boxes = module.querySelectorAll('.perm-item input[type="checkbox"]');
    var checkedBoxes = module.querySelectorAll('.perm-item input[type="checkbox"]:checked');

    var checkedCountEl = module.querySelector('.checked-count');
    var totalCountEl = module.querySelector('.total-count');

    if (checkedCountEl) {
        checkedCountEl.textContent = checkedBoxes.length;
    }

    if (totalCountEl) {
        totalCountEl.textContent = boxes.length;
    }
}

// Chuẩn hóa text để search dễ hơn
function normalizeText(text) {
    return String(text || '')
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .trim();
}