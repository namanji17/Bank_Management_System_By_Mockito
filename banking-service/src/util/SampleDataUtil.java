package banking.util;

import banking.models.Account;
import banking.models.Customer;

import java.util.ArrayList;
import java.util.List;

public class SampleDataUtil {
    public static List<Customer> createSampleCustomers(int count) {
        List<Customer> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Customer c = new Customer("C" + i, "Customer " + i);
            c.getAccounts().add(new Account("A" + i + "-1", 1000.0 * i, "SAVINGS"));
            c.getAccounts().add(new Account("A" + i + "-2", 500.0 * i, "CHECKING"));
            list.add(c);
        }
        return list;
    }
}
