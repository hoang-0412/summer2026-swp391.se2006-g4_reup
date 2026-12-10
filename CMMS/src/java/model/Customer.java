package model;

public class Customer {
    private int customerId;
    private String companyName;

    public Customer() {}

    public Customer(int customerId, String companyName) {
        this.customerId = customerId;
        this.companyName = companyName;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}
