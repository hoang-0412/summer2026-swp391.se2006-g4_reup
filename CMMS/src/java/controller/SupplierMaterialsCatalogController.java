package controller;

import model.User;
import model.Material;
import model.ImageData;
import model.SupplierMaterial;
import model.UploadedFile;
import service.SupplierMaterialService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "SupplierMaterialsCatalogController", urlPatterns = {"/supplier-materials-catalog", "/supplier-materials-catalog-detail"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 10,      // 10MB
    maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class SupplierMaterialsCatalogController extends HttpServlet {

    private final SupplierMaterialService catalogService = new SupplierMaterialService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        if (!"SUPPLIER".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Handle success/error alerts
        String successMsg = (String) session.getAttribute("successMsg");
        if (successMsg != null) {
            request.setAttribute("successMsg", successMsg);
            session.removeAttribute("successMsg");
        }
        String errorMsg = (String) session.getAttribute("errorMsg");
        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            session.removeAttribute("errorMsg");
        }

        int supplierId = catalogService.getSupplierIdByUserId(currentUser.getUserId());
        if (supplierId == -1) {
            request.setAttribute("errorMsg", "Tài khoản của bạn chưa được liên kết với nhà cung cấp. Vui lòng liên hệ quản trị viên.");
            request.setAttribute("catalogList", new ArrayList<>());
            request.setAttribute("poolList", new ArrayList<>());
            request.getRequestDispatcher("/view/supplier-materials-catalog.jsp").forward(request, response);
            return;
        }

        String path = request.getServletPath();
        if ("/supplier-materials-catalog-detail".equals(path)) {
            String idStr = request.getParameter("id");
            if (idStr == null || idStr.trim().isEmpty()) {
                session.setAttribute("errorMsg", "Không tìm thấy thông tin vật tư.");
                response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                return;
            }
            try {
                int materialId = Integer.parseInt(idStr);
                SupplierMaterial detail = catalogService.getSupplierMaterialDetail(supplierId, materialId);
                if (detail == null) {
                    session.setAttribute("errorMsg", "Vật tư không tồn tại trong danh mục của bạn.");
                    response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                    return;
                }
                List<String> unitList = catalogService.getAllUnits();
                request.setAttribute("detail", detail);
                request.setAttribute("unitList", unitList);
                request.getRequestDispatcher("/view/supplier-materials-catalog-detail.jsp").forward(request, response);
            } catch (NumberFormatException e) {
                session.setAttribute("errorMsg", "Mã vật tư không hợp lệ.");
                response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
            }
            return;
        }

        // Default list view with pagination (max 9 items per page)
        String keyword = request.getParameter("keyword");
        if (keyword == null) {
            keyword = "";
        }
        String sort = request.getParameter("sort");
        if (sort == null) {
            sort = "";
        }

        int pageSize = 9;
        int page = 1;
        String pageStr = request.getParameter("page");
        if (pageStr != null && !pageStr.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageStr);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }
        if (page < 1) {
            page = 1;
        }

        List<SupplierMaterial> fullCatalogList = catalogService.getSupplierCatalog(supplierId, keyword, sort);
        int totalItems = fullCatalogList.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        if (totalPages < 1) {
            totalPages = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);
        List<SupplierMaterial> catalogList = (fromIndex <= toIndex && fromIndex < totalItems)
                ? fullCatalogList.subList(fromIndex, toIndex)
                : new ArrayList<>();

        List<Material> poolList = catalogService.getAvailableMaterialsPool(supplierId, keyword);
        List<String> unitList = catalogService.getAllUnits();

        request.setAttribute("catalogList", catalogList);
        request.setAttribute("poolList", poolList);
        request.setAttribute("unitList", unitList);
        request.setAttribute("keyword", keyword);
        request.setAttribute("sort", sort);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("fromItem", totalItems > 0 ? (fromIndex + 1) : 0);
        request.setAttribute("toItem", toIndex);

        request.getRequestDispatcher("/view/supplier-materials-catalog.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        if (!"SUPPLIER".equalsIgnoreCase(currentUser.getRoleName())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String path = request.getServletPath();
        boolean isDetail = "/supplier-materials-catalog-detail".equals(path);

        int supplierId = catalogService.getSupplierIdByUserId(currentUser.getUserId());
        if (supplierId == -1) {
            session.setAttribute("errorMsg", "Tài khoản chưa liên kết nhà cung cấp.");
            response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
            return;
        }

        try {
            if ("add".equalsIgnoreCase(action)) {
                String materialCode = request.getParameter("materialCode");
                String materialName = request.getParameter("materialName");
                String description = request.getParameter("description");
                String unit = request.getParameter("unit");
                String weightStr = request.getParameter("weight");
                BigDecimal weight = (weightStr != null && !weightStr.trim().isEmpty()) ? new BigDecimal(weightStr.trim()) : BigDecimal.ZERO;
                BigDecimal price = new BigDecimal(request.getParameter("price"));
                int leadTimeDays = Integer.parseInt(request.getParameter("leadTimeDays"));
                // Handle uploaded files
                List<UploadedFile> imageFiles = handleFileUploads(request);

                boolean success = catalogService.addNewMaterialToCatalog(supplierId, materialCode, materialName, unit, weight, description, price, leadTimeDays, imageFiles);
                if (success) {
                    session.setAttribute("successMsg", "Đã thêm vật tư mới vào danh mục thành công!");
                } else {
                    session.setAttribute("errorMsg", "Thêm vật tư thất bại. Vui lòng kiểm tra lại thông tin.");
                }
                response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                return;

            } else if ("update".equalsIgnoreCase(action)) {
                int materialId = Integer.parseInt(request.getParameter("materialId"));
                BigDecimal price = new BigDecimal(request.getParameter("price"));
                int leadTimeDays = Integer.parseInt(request.getParameter("leadTimeDays"));
                String weightStr = request.getParameter("weight");
                BigDecimal weight = (weightStr != null && !weightStr.trim().isEmpty()) ? new BigDecimal(weightStr.trim()) : BigDecimal.ZERO;

                String materialCode = request.getParameter("materialCode");
                String materialName = request.getParameter("materialName");
                String description = request.getParameter("description");
                String unit = request.getParameter("unit");
                
                // Handle existing images that user chose to keep
                String[] existingImagesArray = request.getParameterValues("existingImageId");
                List<Integer> keepImageIds = null;
                if (existingImagesArray != null) {
                    keepImageIds = new ArrayList<>();
                    for (String idVal : existingImagesArray) {
                        try {
                            keepImageIds.add(Integer.parseInt(idVal));
                        } catch (NumberFormatException e) {
                            // ignore
                        }
                    }
                }
                // Handle newly uploaded files
                List<UploadedFile> newImageFiles = handleFileUploads(request);

                // Fetch current details from DB to check if anything changed
                SupplierMaterial currentDetail = catalogService.getSupplierMaterialDetail(supplierId, materialId);
                if (currentDetail != null) {
                    boolean codeSame = (materialCode == null || materialCode.trim().isEmpty()) ? (currentDetail.getMaterial().getMaterialCode() == null) : materialCode.trim().equals(currentDetail.getMaterial().getMaterialCode());
                    boolean nameSame = (materialName == null || materialName.trim().isEmpty()) ? (currentDetail.getMaterial().getName() == null) : materialName.trim().equals(currentDetail.getMaterial().getName());
                    boolean descSame = (description == null || description.trim().isEmpty()) ? (currentDetail.getMaterial().getDescription() == null || currentDetail.getMaterial().getDescription().trim().isEmpty()) : description.trim().equals(currentDetail.getMaterial().getDescription());
                    boolean unitSame = (unit == null || unit.trim().isEmpty()) ? (currentDetail.getUnit() == null) : unit.trim().equalsIgnoreCase(currentDetail.getUnit());
                    boolean weightSame = (weight == null && currentDetail.getWeight() == null) || (weight != null && currentDetail.getWeight() != null && weight.compareTo(currentDetail.getWeight()) == 0) || (weight != null && weight.compareTo(BigDecimal.ZERO) == 0 && (currentDetail.getWeight() == null || currentDetail.getWeight().compareTo(BigDecimal.ZERO) == 0));
                    boolean priceSame = (price != null && currentDetail.getSupplierPrice() != null && price.compareTo(currentDetail.getSupplierPrice()) == 0);
                    boolean leadTimeSame = (leadTimeDays == currentDetail.getLeadTimeDays());
                    boolean noNewImages = (newImageFiles == null || newImageFiles.isEmpty());

                    boolean imagesSame = noNewImages;
                    if (imagesSame && keepImageIds != null && currentDetail.getImageIds() != null) {
                        imagesSame = (keepImageIds.size() == currentDetail.getImageIds().size() && keepImageIds.containsAll(currentDetail.getImageIds()));
                    }

                    if (codeSame && nameSame && descSame && unitSame && weightSame && priceSame && leadTimeSame && imagesSame) {
                        session.setAttribute("errorMsg", "Thông tin vật tư không có gì thay đổi");
                        if (isDetail) {
                            response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog-detail?id=" + materialId);
                        } else {
                            response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                        }
                        return;
                    }
                }

                boolean success;
                if (isDetail) {
                    success = catalogService.updateCatalogItemFull(supplierId, materialId, materialCode, materialName, unit, weight, description, price, leadTimeDays, keepImageIds, newImageFiles);
                } else {
                    success = catalogService.updateCatalogItem(supplierId, materialId, price, leadTimeDays, keepImageIds, newImageFiles);
                }

                if (success) {
                    session.setAttribute("successMsg", "Cập nhật thông tin vật tư thành công!");
                } else {
                    session.setAttribute("errorMsg", "Cập nhật vật tư thất bại.");
                }

                if (isDetail) {
                    response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog-detail?id=" + materialId);
                } else {
                    response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                }
                return;

            } else if ("delete".equalsIgnoreCase(action)) {
                int materialId = Integer.parseInt(request.getParameter("materialId"));

                boolean success = catalogService.removeMaterialFromCatalog(supplierId, materialId);
                if (success) {
                    session.setAttribute("successMsg", "Đã xóa vật tư khỏi danh mục.");
                    response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                } else {
                    session.setAttribute("errorMsg", "Xóa vật tư thất bại.");
                    if (isDetail) {
                        response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog-detail?id=" + materialId);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
                    }
                }
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("errorMsg", "Lỗi xử lý dữ liệu: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/supplier-materials-catalog");
    }

    private List<UploadedFile> handleFileUploads(HttpServletRequest request) {
        List<UploadedFile> files = new ArrayList<>();
        try {
            for (Part part : request.getParts()) {
                if ("imageFile".equals(part.getName()) && part.getSize() > 0) {
                    byte[] fileData = part.getInputStream().readAllBytes();
                    String contentType = part.getContentType();
                    if (contentType == null) {
                        contentType = "image/jpeg";
                    }
                    files.add(new UploadedFile(fileData, contentType));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return files;
    }
}
