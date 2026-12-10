package service;

import dao.InventoryAuditReportDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.ImportReceiptItems;
import model.ImportReceipts;

public class InventoryAuditReportService {

    private static final DateTimeFormatter AUDIT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final InventoryAuditReportDAO dao;

    public InventoryAuditReportService() {
        dao = new InventoryAuditReportDAO();
    }

    public ImportReceipts getAuditReportDetail(int receiptId) {
        if (receiptId <= 0) {
            return null;
        }

        ImportReceipts receipt = dao.findByReceiptId(receiptId);
        if (receipt == null) {
            return null;
        }

        List<ImportReceiptItems> items = dao.findItemsByReceiptId(receiptId);
        for (ImportReceiptItems item : items) {
            enrichItemCalculations(item);
        }

        receipt.setItems(items);
        receipt.setTotalItems(items.size());
        return receipt;
    }

    public boolean processAuditReport(String receiptIdRaw, String note, String action,
                                      String[] itemIds, String[] quantities,
                                      String[] qualityStatuses, String[] qualityNotes,
                                      int userId) {
        if (receiptIdRaw == null || receiptIdRaw.trim().isEmpty()) {
            return false;
        }

        try {
            int receiptId = Integer.parseInt(receiptIdRaw.trim());
            List<ImportReceiptItems> items = new ArrayList<>();

            if (itemIds != null) {
                for (int i = 0; i < itemIds.length; i++) {
                    ImportReceiptItems item = new ImportReceiptItems();
                    item.setReceipt_item_id(Integer.parseInt(itemIds[i].trim()));

                    int qty = 0;
                    if (quantities != null && i < quantities.length && !quantities[i].trim().isEmpty()) {
                        qty = Integer.parseInt(quantities[i].trim());
                    }
                    item.setQuantity_received(qty);

                    String qStatus = "GOOD";
                    if (qualityStatuses != null && i < qualityStatuses.length) {
                        qStatus = qualityStatuses[i].trim();
                    }
                    item.setQuality_status(qStatus);

                    String qNote = "";
                    if (qualityNotes != null && i < qualityNotes.length) {
                        qNote = qualityNotes[i].trim();
                    }
                    item.setQuality_note(qNote);

                    items.add(item);
                }
            }

            if ("confirm".equalsIgnoreCase(action)) {
                return confirmCompletion(receiptId, note, items, userId);
            } else {
                return saveDraft(receiptId, note, items, userId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveDraft(int receiptId, String note, List<ImportReceiptItems> items, int userId) {
        if (receiptId <= 0) {
            return false;
        }

        boolean updatedHeader = dao.updateReceiptNoteAndStatus(
                receiptId,
                trimToNull(note),
                InventoryAuditReportDAO.STATUS_PENDING,
                userId
        );

        if (!updatedHeader) {
            return false;
        }

        return updateReceiptItems(items);
    }

    public boolean confirmCompletion(int receiptId, String note, List<ImportReceiptItems> items, int userId) {
        if (receiptId <= 0) {
            return false;
        }

        if (items == null || items.isEmpty()) {
            return false;
        }

        for (ImportReceiptItems item : items) {
            if (!isValidQualityStatus(item.getQuality_status())) {
                return false;
            }
        }
        boolean updatedHeader = dao.updateReceiptNoteAndStatus(
                receiptId,
                trimToNull(note),
                InventoryAuditReportDAO.STATUS_APPROVED,
                userId
        );

        if (!updatedHeader) {
            return false;
        }

        boolean itemsUpdated = updateReceiptItems(items);
        if (!itemsUpdated) {
            return false;
        }

        // Tự động cộng số lượng tồn kho (Inventory) và cập nhật đơn PO thành COMPLETED!
        ImportReceipts receipt = dao.findByReceiptId(receiptId);
        if (receipt != null) {
            List<ImportReceiptItems> fullItems = dao.findItemsByReceiptId(receiptId);
            if (fullItems != null) {
                for (ImportReceiptItems item : fullItems) {
                    int qtyReceived = item.getQuantity_received();
                    if (qtyReceived > 0) {
                        dao.updateInventoryQuantity(item.getMaterial_id(), qtyReceived);
                    }
                }
            }
            dao.updatePoStatus(receipt.getPo_id(), "COMPLETED");
        }

        return true;
    }

    public String formatAuditDate(Timestamp auditDate) {
        if (auditDate == null) {
            return "";
        }
        return auditDate.toLocalDateTime().format(AUDIT_DATE_FORMAT);
    }

    public String getStatusLabel(String status) {
        if (status == null) {
            return "Không xác định";
        }

        return switch (status.toUpperCase()) {
            case InventoryAuditReportDAO.STATUS_PENDING -> "Chưa báo cáo";
            case InventoryAuditReportDAO.STATUS_APPROVED -> "Đã báo cáo";
            case InventoryAuditReportDAO.STATUS_REJECTED -> "Đã từ chối";
            default -> status;
        };
    }

    public String getQualityLabel(String qualityStatus) {
        if (qualityStatus == null) {
            return "";
        }

        return switch (qualityStatus.toUpperCase()) {
            case InventoryAuditReportDAO.QUALITY_GOOD -> "Tốt";
            case InventoryAuditReportDAO.QUALITY_POOR -> "Kém";
            case InventoryAuditReportDAO.QUALITY_DAMAGED -> "Không thể sử dụng";
            default -> qualityStatus;
        };
    }

    public List<String> getSupportedQualityStatuses() {
        return List.of(
                InventoryAuditReportDAO.QUALITY_GOOD,
                InventoryAuditReportDAO.QUALITY_POOR,
                InventoryAuditReportDAO.QUALITY_DAMAGED
        );
    }

    private void enrichItemCalculations(ImportReceiptItems item) {
        BigDecimal unitPrice = defaultZero(item.getUnit_price());
        BigDecimal poQuantity = defaultZero(item.getPo_quantity());
        BigDecimal receivedQuantity = BigDecimal.valueOf(item.getQuantity_received());

        BigDecimal poAmount = calculateAmount(poQuantity, unitPrice);
        BigDecimal receivedAmount = calculateAmount(receivedQuantity, unitPrice);

        item.setUnit_price(unitPrice);
        item.setPo_amount(poAmount);
        item.setReceived_amount(receivedAmount);

        BigDecimal diffQuantity = receivedQuantity.subtract(poQuantity);
        BigDecimal diffAmount = receivedAmount.subtract(poAmount);

        if (diffQuantity.compareTo(BigDecimal.ZERO) > 0) {
            item.setSurplus_quantity(diffQuantity);
            item.setSurplus_amount(diffAmount.abs());
            item.setDeficit_quantity(BigDecimal.ZERO);
            item.setDeficit_amount(BigDecimal.ZERO);
        } else if (diffQuantity.compareTo(BigDecimal.ZERO) < 0) {
            item.setSurplus_quantity(BigDecimal.ZERO);
            item.setSurplus_amount(BigDecimal.ZERO);
            item.setDeficit_quantity(diffQuantity.abs());
            item.setDeficit_amount(diffAmount.abs());
        } else {
            item.setSurplus_quantity(BigDecimal.ZERO);
            item.setSurplus_amount(BigDecimal.ZERO);
            item.setDeficit_quantity(BigDecimal.ZERO);
            item.setDeficit_amount(BigDecimal.ZERO);
        }
    }

    private boolean updateReceiptItems(List<ImportReceiptItems> items) {
        if (items == null || items.isEmpty()) {
            return true;
        }

        for (ImportReceiptItems item : items) {
            if (item.getReceipt_item_id() <= 0) {
                return false;
            }
            if (!dao.updateReceiptItem(item)) {
                return false;
            }
        }

        return true;
    }

    private BigDecimal calculateAmount(BigDecimal quantity, BigDecimal unitPrice) {
        return defaultZero(quantity)
                .multiply(defaultZero(unitPrice))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean isValidQualityStatus(String qualityStatus) {
        if (qualityStatus == null || qualityStatus.isBlank()) {
            return false;
        }

        String normalized = qualityStatus.trim().toUpperCase();
        return normalized.equals(InventoryAuditReportDAO.QUALITY_GOOD)
                || normalized.equals(InventoryAuditReportDAO.QUALITY_POOR)
                || normalized.equals(InventoryAuditReportDAO.QUALITY_DAMAGED);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    public ImportReceipts getAuditReportByPoId(int poId) {
        if (poId <= 0) {
            return null;
        }
        int receiptId = dao.getReceiptIdByPoId(poId);
        if (receiptId <= 0) {
            return null;
        }
        return getAuditReportDetail(receiptId);
    }
}
