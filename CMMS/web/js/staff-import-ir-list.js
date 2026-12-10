function filterAndSort(status, sortOrder) {
    var currentStatus = document.getElementById('statusFilter').value;
    var currentSort = document.getElementById('dateSort').value;

    var targetStatus = status !== null ? status : currentStatus;
    var targetSort = sortOrder !== null ? sortOrder : currentSort;

    window.location.href = 'staff-import?action=list&page=1&status=' + targetStatus + '&sort=' + targetSort;
}
