package controller;

import model.User;
import model.PackingChecklist;
import model.PackingChecklistDetail;
import service.PackingChecklistService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "StaffExportPackingChecklistDetailController", urlPatterns = {"/staff-export-packing-checklist-detail"})
public class StaffExportPackingChecklistDetailController extends HttpServlet {

    private final PackingChecklistService service = new PackingChecklistService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser == null) {
            response.sendRedirect("login");
            return;
        }

        if (currentUser.getRoleId() != 3 && currentUser.getRoleId() != 2) {
            response.sendRedirect("dashboard");
            return;
        }

        String exportIdParam = request.getParameter("exportId");
        if (exportIdParam == null || exportIdParam.trim().isEmpty()) {
            response.sendRedirect("staff-export-packing-checklist");
            return;
        }

        try {
            int exportId = Integer.parseInt(exportIdParam.trim());
            PackingChecklist pc = service.getOrStartChecklist(exportId, currentUser.getUserId());
            
            if (pc == null) {
                request.getSession().setAttribute("toastMessage", "Không thể tạo hoặc tải Packing Checklist cho yêu cầu xuất này.");
                request.getSession().setAttribute("toastType", "danger");
                response.sendRedirect("staff-export-packing-checklist");
                return;
            }

            List<PackingChecklistDetail> details = service.getChecklistDetails(pc.getPackingChecklistId());
            request.setAttribute("checklist", pc);
            request.setAttribute("details", details);
            
            request.getRequestDispatcher("/view/staff-export-packing-checklist-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect("staff-export-packing-checklist");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        if (currentUser == null) {
            response.sendRedirect("login");
            return;
        }

        if (currentUser.getRoleId() != 3 && currentUser.getRoleId() != 2) {
            response.sendRedirect("dashboard");
            return;
        }

        String action = request.getParameter("action");
        String checklistIdParam = request.getParameter("checklistId");
        String exportIdParam = request.getParameter("exportId");
        String notes = request.getParameter("notes");

        if (checklistIdParam == null || exportIdParam == null) {
            response.sendRedirect("staff-export-packing-checklist");
            return;
        }

        try {
            int checklistId = Integer.parseInt(checklistIdParam.trim());
            int exportId = Integer.parseInt(exportIdParam.trim());

            String[] detailIdStrings = request.getParameterValues("detailId");
            List<PackingChecklistDetail> updatedDetails = new ArrayList<>();
            
            if (detailIdStrings != null) {
                for (String detailIdStr : detailIdStrings) {
                    int detailId = Integer.parseInt(detailIdStr);
                    int actualQty = 0;
                    String qtyStr = request.getParameter("actualPackedQuantity_" + detailId);
                    if (qtyStr != null && !qtyStr.trim().isEmpty()) {
                        actualQty = Integer.parseInt(qtyStr.trim());
                    }
                    
                    boolean isChecked = request.getParameter("isChecked_" + detailId) != null;
                    String remarks = request.getParameter("remarks_" + detailId);
                    if (remarks == null) remarks = "";

                    PackingChecklistDetail detail = new PackingChecklistDetail();
                    detail.setDetailId(detailId);
                    detail.setActualPackedQuantity(actualQty);
                    detail.setChecked(isChecked);
                    detail.setRemarks(remarks);

                    updatedDetails.add(detail);
                }
            }

            if ("complete".equals(action)) {
                boolean success = service.completeChecklist(checklistId, exportId, updatedDetails, notes);
                if (success) {
                    request.getSession().setAttribute("toastMessage", "Hoàn thành Packing Checklist thành công!");
                    request.getSession().setAttribute("toastType", "success");
                    response.sendRedirect("staff-export-packing-checklist");
                } else {
                    request.setAttribute("errorMessage", "Không thể hoàn thành. Vui lòng tick chọn tất cả vật tư và khớp số lượng!");
                    
                    PackingChecklist pc = service.getChecklistById(checklistId);
                    List<PackingChecklistDetail> details = service.getChecklistDetails(checklistId);
                    request.setAttribute("checklist", pc);
                    request.setAttribute("details", details);
                    request.getRequestDispatcher("/view/staff-export-packing-checklist-detail.jsp").forward(request, response);
                }
            } else {
                // Draft saving
                service.saveDraft(checklistId, updatedDetails, notes);
                request.getSession().setAttribute("toastMessage", "Lưu nháp thành công!");
                request.getSession().setAttribute("toastType", "info");
                response.sendRedirect("staff-export-packing-checklist-detail?exportId=" + exportId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("staff-export-packing-checklist");
        }
    }
}
