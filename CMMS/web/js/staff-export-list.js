/**
 * Staff Export Request List page JavaScript logic
 */
function filterAndSort(status, sortOrder) {
    const statusSelect = document.getElementById('statusFilter');
    const sortSelect = document.getElementById('dateSort');
    const currentStatus = statusSelect ? statusSelect.value : 'All';
    const currentSort = sortSelect ? sortSelect.value : 'newest';
    const targetStatus = status !== null ? status : currentStatus;
    const targetSort = sortOrder !== null ? sortOrder : currentSort;
    window.location.href = 'staff-export?action=list&page=1&status=' + encodeURIComponent(targetStatus) + '&sort=' + encodeURIComponent(targetSort);
}
