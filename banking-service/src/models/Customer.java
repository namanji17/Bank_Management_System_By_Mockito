package models;
 
public class Customer {
    private final String customerId;
    private final String name;
 
    public Customer(String customerId, String name) {
        if (customerId == null || name == null) {
            throw new IllegalArgumentException("Customer fields cannot be null");
        }
        this.customerId = customerId;
        this.name = name;
    }
 
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
}
 