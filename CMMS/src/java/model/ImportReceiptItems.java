package model;

import java.math.BigDecimal;

public class ImportReceiptItems {

    private int receipt_item_id;
    private int receipt_id;
    private int material_id;
    private int quantity_received;
    private BigDecimal unit_price;
    private String quality_status;
    private String quality_note;

    private String material_name;
    private String material_code;
    private String unit;

    private int line_number;
    private BigDecimal po_quantity;
    private BigDecimal po_amount;
    private BigDecimal received_amount;
    private BigDecimal surplus_quantity;
    private BigDecimal surplus_amount;
    private BigDecimal deficit_quantity;
    private BigDecimal deficit_amount;

    public ImportReceiptItems() {
    }

    public int getReceipt_item_id() {
        return receipt_item_id;
    }

    public int getReceipt_id() {
        return receipt_id;
    }

    public int getMaterial_id() {
        return material_id;
    }

    public int getQuantity_received() {
        return quantity_received;
    }

    public BigDecimal getUnit_price() {
        return unit_price;
    }

    public String getQuality_status() {
        return quality_status;
    }

    public String getQuality_note() {
        return quality_note;
    }

    public String getMaterial_name() {
        return material_name;
    }

    public String getMaterial_code() {
        return material_code;
    }

    public String getUnit() {
        return unit;
    }

    public int getLine_number() {
        return line_number;
    }

    public BigDecimal getPo_quantity() {
        return po_quantity;
    }

    public BigDecimal getPo_amount() {
        return po_amount;
    }

    public BigDecimal getReceived_amount() {
        return received_amount;
    }

    public BigDecimal getSurplus_quantity() {
        return surplus_quantity;
    }

    public BigDecimal getSurplus_amount() {
        return surplus_amount;
    }

    public BigDecimal getDeficit_quantity() {
        return deficit_quantity;
    }

    public BigDecimal getDeficit_amount() {
        return deficit_amount;
    }

    public void setReceipt_item_id(int receipt_item_id) {
        this.receipt_item_id = receipt_item_id;
    }

    public void setReceipt_id(int receipt_id) {
        this.receipt_id = receipt_id;
    }

    public void setMaterial_id(int material_id) {
        this.material_id = material_id;
    }

    public void setQuantity_received(int quantity_received) {
        this.quantity_received = quantity_received;
    }

    public void setUnit_price(BigDecimal unit_price) {
        this.unit_price = unit_price;
    }

    public void setQuality_status(String quality_status) {
        this.quality_status = quality_status;
    }

    public void setQuality_note(String quality_note) {
        this.quality_note = quality_note;
    }

    public void setMaterial_name(String material_name) {
        this.material_name = material_name;
    }

    public void setMaterial_code(String material_code) {
        this.material_code = material_code;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setLine_number(int line_number) {
        this.line_number = line_number;
    }

    public void setPo_quantity(BigDecimal po_quantity) {
        this.po_quantity = po_quantity;
    }

    public void setPo_amount(BigDecimal po_amount) {
        this.po_amount = po_amount;
    }

    public void setReceived_amount(BigDecimal received_amount) {
        this.received_amount = received_amount;
    }

    public void setSurplus_quantity(BigDecimal surplus_quantity) {
        this.surplus_quantity = surplus_quantity;
    }

    public void setSurplus_amount(BigDecimal surplus_amount) {
        this.surplus_amount = surplus_amount;
    }

    public void setDeficit_quantity(BigDecimal deficit_quantity) {
        this.deficit_quantity = deficit_quantity;
    }

    public void setDeficit_amount(BigDecimal deficit_amount) {
        this.deficit_amount = deficit_amount;
    }
}
