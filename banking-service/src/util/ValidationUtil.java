package banking.util;

import banking.models.Customer;
import banking.exceptions.DuplicateCustomerAccountException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ValidationUtil {
    public static void requirePositive(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
    }

    public static void checkNoDuplicateCustomerAccount(List<Customer> customers) throws DuplicateCustomerAccountException {
        Set<String> accountIds = new HashSet<>();
        for (Customer c : customers) {
            if (c.getAccounts() != null) {
                for (var a : c.getAccounts()) {
                    if (!accountIds.add(a.getId())) {
                        throw new DuplicateCustomerAccountException("Duplicate account id found: " + a.getId());
                    }
                }
            }
        }
    }
}
