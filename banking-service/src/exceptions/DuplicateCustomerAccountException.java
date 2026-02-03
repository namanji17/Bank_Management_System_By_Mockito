package exceptions;

public class DuplicateCustomerAccountException extends RuntimeException {
    // Used by validation: "Customer <id> already has an account."
    public DuplicateCustomerAccountException(String customerId) {
        super("Customer " + customerId + " already has an account.");
    }

    // Optional: allows repository to throw custom messages it already uses
    public DuplicateCustomerAccountException(String message, boolean raw) {
        super(message);
    }
}