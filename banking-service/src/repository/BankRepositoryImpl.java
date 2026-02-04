package repository;
 
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
 
import models.Account;
import models.Transaction;
 
public class BankRepositoryImpl implements BankRepository {
 
    private final Map<String, Account> accountMap = new HashMap<>();
 
    @Override
    public void seedAccounts(List<Account> accounts) {
        for (Account acc : accounts) {
            accountMap.put(acc.getAccountId(), acc);
        }
    }
 
    @Override
    public Account getAccountById(String accountId) {
        return accountMap.get(accountId);
    }
 
    @Override
    public List<Account> getAllAccounts() {
        return new ArrayList<>(accountMap.values());
    }
 
    @Override
    public void appendTransaction(String accountId, Transaction txn) {
        Account account = accountMap.get(accountId);
        if (account != null) {
            account.addTransaction(txn);
        }
    }
 
    @Override
    public List<Transaction> getTransactions(String accountId) {
        Account acc = accountMap.get(accountId);
        return acc != null ? acc.getLast10Transactions() : Collections.emptyList();
    }
}