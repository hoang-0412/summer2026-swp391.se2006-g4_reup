package model;

public class StaffCategoryChart {
    private final String label;
    private final int value;

    public StaffCategoryChart(String label, int value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() { return label; }
    public int getValue()    { return value; }
}
