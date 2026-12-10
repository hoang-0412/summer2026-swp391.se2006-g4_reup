package service;

import dao.QuotationDAO;
import model.ImportRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuotationService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private final QuotationDAO quotationDAO;

    public QuotationService() {
        quotationDAO = new QuotationDAO();
    }

    public List<Map<String, Object>> getQuotationList(String keyword, String status, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safePageSize = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;
        String normalizedStatus = normalizeStatus(status);

        List<Map<String, Object>> list = quotationDAO.findQuotationList(
                normalize(keyword), normalizedStatus, safePage, safePageSize);

        if (list != null) {
            for (Map<String, Object> item : list) {
                item.put("statusLabel", getStatusLabel(normalizedStatus));
                item.put("statusClass", normalizedStatus.toLowerCase());
                item.put("isFullyOrdered", "APPROVED".equalsIgnoreCase(normalizedStatus));
            }
        }
        return list;
    }

    public int getTotalRecords(String keyword, String status) {
        return quotationDAO.countQuotationList(normalize(keyword), normalizeStatus(status));
    }

    public int getPageSize() {
        return DEFAULT_PAGE_SIZE;
    }

    public int getRequestIdByRfqId(int rfqId) {
        return quotationDAO.getRequestIdByRfqId(rfqId);
    }

    public int getTotalPages(int totalRecords) {
        if (totalRecords <= 0) {
            return 1;
        }
        return (int) Math.ceil((double) totalRecords / DEFAULT_PAGE_SIZE);
    }

    public List<String> getSupportedStatuses() {
        return Arrays.asList("PENDING", "APPROVED", "REJECTED", "ABANDON");
    }

    public String getStatusLabel(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "Chưa rõ";
        }
        switch (status.trim().toUpperCase()) {
            case "PENDING":
                return "Chờ duyệt";
            case "APPROVED":
                return "Đã duyệt";
            case "REJECTED":
                return "Từ chối";
            case "ABANDON":
                return "Hủy bỏ";
            default:
                return status;
        }
    }

    public ImportRequest getImportRequestById(int requestId) {
        return quotationDAO.getImportRequestById(requestId);
    }

    /**
     * Màn 1: danh sách báo giá theo nhà cung cấp cho một đơn IR.
     */
    public List<Map<String, Object>> getQuotationListByRequest(int requestId) {
        List<Map<String, Object>> list = quotationDAO.getQuotationListByRequest(requestId);
        if (list == null) {
            return new ArrayList<>();
        }

        for (Map<String, Object> item : list) {
            boolean hasQuotation = item.get("quotationId") != null;
            if (hasQuotation) {
                item.put("rowStatus", "RECEIVED");
                item.put("rowStatusLabel", "Đã nhận giá");
                item.put("rowStatusClass", "received");
            } else {
                item.put("rowStatus", "NOT_QUOTED");
                item.put("rowStatusLabel", "CHƯA BÁO GIÁ");
                item.put("rowStatusClass", "not-quoted");
            }
        }
        return list;
    }

    /**
     * Màn 2: gom dữ liệu so sánh theo từng vật liệu.
     */
    public List<Map<String, Object>> getComparisonData(int requestId) {
        List<Map<String, Object>> rows = quotationDAO.getComparisonRows(requestId);
        Map<Integer, Map<String, Object>> materialMap = new LinkedHashMap<>();
        Map<Integer, BigDecimal> orderedQtyMap = quotationDAO.getOrderedQuantities(requestId);

        for (Map<String, Object> row : rows) {
            int itemId = (int) row.get("importRequestItemId");
            int materialId = (int) row.get("materialId");
            BigDecimal requestedQty = (BigDecimal) row.get("quantity");
            BigDecimal orderedQty = orderedQtyMap.getOrDefault(materialId, BigDecimal.ZERO);
            boolean fullyOrdered = orderedQty.compareTo(requestedQty) >= 0;

            Map<String, Object> material = materialMap.computeIfAbsent(itemId, id -> {
                Map<String, Object> m = new HashMap<>();
                m.put("importRequestItemId", id);
                m.put("materialName", row.get("materialName"));
                m.put("quantity", requestedQty);
                m.put("unit", row.get("unit"));
                m.put("offers", new ArrayList<Map<String, Object>>());
                m.put("pendingSuppliers", new ArrayList<String>());
                m.put("fullyOrdered", fullyOrdered);
                return m;
            });

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> offers = (List<Map<String, Object>>) material.get("offers");
            @SuppressWarnings("unchecked")
            List<String> pendingSuppliers = (List<String>) material.get("pendingSuppliers");

            if (row.get("quotationItemId") != null) {
                Map<String, Object> offer = new HashMap<>();
                offer.put("quotationItemId", row.get("quotationItemId"));
                offer.put("rfqItemId", row.get("rfqItemId"));
                offer.put("supplierName", row.get("supplierName"));
                offer.put("unitPrice", row.get("unitPrice"));
                
                String deliveryTerms = (String) row.get("deliveryTerms");
                java.sql.Timestamp createdAt = (java.sql.Timestamp) row.get("createdAt");
                String displayDelivery = "Đang cập nhật";
                if (deliveryTerms != null && !deliveryTerms.isBlank()) {
                    try {
                        int days = Integer.parseInt(deliveryTerms.trim());
                        if (createdAt != null) {
                            java.util.Calendar cal = java.util.Calendar.getInstance();
                            cal.setTime(createdAt);
                            cal.add(java.util.Calendar.DATE, days);
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
                            displayDelivery = sdf.format(cal.getTime());
                        } else {
                            displayDelivery = days + " ngày";
                        }
                    } catch (NumberFormatException e) {
                        displayDelivery = deliveryTerms;
                    }
                }
                offer.put("deliveryTerms", displayDelivery);
                offer.put("priceLabel", "");
                offer.put("selected", row.get("isSelected"));
                offers.add(offer);
            } else {
                String supplierName = (String) row.get("supplierName");
                if (supplierName != null && !pendingSuppliers.contains(supplierName)) {
                    pendingSuppliers.add(supplierName);
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        int index = 1;
        for (Map<String, Object> material : materialMap.values()) {
            material.put("itemIndex", index++);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> offers = (List<Map<String, Object>>) material.get("offers");
            markBestLabels(offers);

            result.add(material);
        }
        return result;
    }

    public int confirmSelection(int requestId, Map<Integer, Integer> selections, int userId) {
        return quotationDAO.saveSelectionsAndCreatePO(requestId, selections, userId);
    }

    public int getLastPoIdForRequest(int requestId) {
        return quotationDAO.getLastPoIdForRequest(requestId);
    }

    private void markBestLabels(List<Map<String, Object>> offers) {
        if (offers.isEmpty()) {
            return;
        }

        BigDecimal minPrice = null;

        for (Map<String, Object> offer : offers) {
            BigDecimal price = (BigDecimal) offer.get("unitPrice");
            if (price != null && (minPrice == null || price.compareTo(minPrice) < 0)) {
                minPrice = price;
            }
        }

        for (Map<String, Object> offer : offers) {
            BigDecimal price = (BigDecimal) offer.get("unitPrice");
            if (minPrice != null && price != null && price.compareTo(minPrice) == 0) {
                offer.put("priceLabel", "Rẻ nhất");
            }
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "PENDING";
        }
        return status.trim().toUpperCase();
    }

    public boolean hasPurchaseOrder(int requestId) {
        return quotationDAO.hasPurchaseOrderForRequest(requestId);
    }
}
