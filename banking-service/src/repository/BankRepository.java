package repository;
 
import java.util.List;
 
import models.Account;
import models.Transaction;
 
public interface BankRepository {
 
    Account getAccountById(String accountId);
 
    List<Account> getAllAccounts();
 
    void appendTransaction(String accountId, Transaction txn);
 
    List<Transaction> getTransactions(String accountId);
 
    void seedAccounts(List<Account> accounts);
}