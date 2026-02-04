package util;
 
import java.util.ArrayList;
import java.util.List;
 
import models.Account;
import models.Customer;
 
public class SampleDataUtil {
 
    public static List<Account> generateSampleAccounts() {
 
        List<Account> list = new ArrayList<>();
 
        for (int i = 1; i <= 10; i++) {
            Customer c = new Customer("CUST" + i, "Customer " + i);
            Account a = new Account(Integer.toString(1000 + i), c, 1000.0);
            list.add(a);
        }
 
        return list;
    }
}
