package service;

import dao.PackingChecklistDAO;
import model.PackingChecklist;
import model.PackingChecklistDetail;
import model.ExportRequestItem;

import java.util.List;

public class PackingChecklistService {

    private final PackingChecklistDAO dao;

    public PackingChecklistService() {
        this.dao = new PackingChecklistDAO();
    }

    public List<PackingChecklist> getPackingChecklists(String keyword, String status, int page, int pageSize) {
        String cleanKeyword = (keyword == null) ? "" : keyword.trim();
        String cleanStatus = (status == null || status.trim().isEmpty()) ? "ALL" : status.trim().toUpperCase();
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        return dao.getPackingChecklistList(cleanKeyword, cleanStatus, page, pageSize);
    }

    public int getTotalPages(String keyword, String status, int pageSize) {
        String cleanKeyword = (keyword == null) ? "" : keyword.trim();
        String cleanStatus = (status == null || status.trim().isEmpty()) ? "ALL" : status.trim().toUpperCase();
        if (pageSize < 1) pageSize = 10;
        int total = dao.countPackingChecklists(cleanKeyword, cleanStatus);
        if (total == 0) return 0;
        return (int) Math.ceil((double) total / pageSize);
    }

    public PackingChecklist getOrStartChecklist(int exportId, int staffId) {
        // Try to get existing checklist
        PackingChecklist pc = dao.getPackingChecklistByExportId(exportId);
        if (pc == null) {
            // Need to initialize a new checklist
            pc = new PackingChecklist();
            pc.setExportId(exportId);
            pc.setCheckedBy(staffId);
            pc.setStatus("IN_PROGRESS");
            pc.setNotes("");

            int checklistId = dao.insertChecklist(pc);
            if (checklistId > 0) {
                // Initialize details
                List<ExportRequestItem> items = dao.getExportRequestItems(exportId);
                for (ExportRequestItem item : items) {
                    PackingChecklistDetail detail = new PackingChecklistDetail();
                    detail.setPackingChecklistId(checklistId);
                    detail.setExportItemId(item.getExportItemId());
                    detail.setActualPackedQuantity(0);
                    detail.setChecked(false);
                    detail.setRemarks("");
                    dao.insertChecklistDetail(detail);
                }
                return dao.getPackingChecklistById(checklistId);
            } else {
                return null;
            }
        }
        return pc;
    }

    public PackingChecklist getChecklistById(int checklistId) {
        return dao.getPackingChecklistById(checklistId);
    }

    public List<PackingChecklistDetail> getChecklistDetails(int checklistId) {
        return dao.getChecklistDetails(checklistId);
    }

    public void saveDraft(int checklistId, List<PackingChecklistDetail> updatedDetails, String notes) {
        // Save details
        for (PackingChecklistDetail detail : updatedDetails) {
            dao.updateChecklistDetail(detail);
        }
        // Save header status/notes
        dao.updateChecklistStatus(checklistId, "IN_PROGRESS", notes);
    }

    public boolean completeChecklist(int checklistId, int exportId, List<PackingChecklistDetail> updatedDetails, String notes) {
        // Save current updates first
        saveDraft(checklistId, updatedDetails, notes);

        // Fetch saved details to validate
        List<PackingChecklistDetail> details = dao.getChecklistDetails(checklistId);
        for (PackingChecklistDetail d : details) {
            if (!d.isChecked()) {
                return false; // All items must be checked/ticked
            }
            if (d.getActualPackedQuantity() != d.getRequestedQuantity()) {
                return false; // Quantities must match
            }
        }

        // Set status to COMPLETED
        dao.updateChecklistStatus(checklistId, "COMPLETED", notes);
        
        // Transition Export Request status to COMPLETED
        dao.updateExportRequestStatus(exportId, "COMPLETED");
        return true;
    }
}
