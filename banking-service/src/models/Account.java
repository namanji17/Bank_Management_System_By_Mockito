package models;
 
import java.util.LinkedList;
import java.util.List;
 
public class Account {
 
    private final String accountId;
    private final Customer customer;
    private double balance;
    private final LinkedList<Transaction> transactions = new LinkedList<>();
 
    public Account(String accountId, Customer customer, double balance) {
        if (accountId == null || customer == null) {
            throw new IllegalArgumentException("Account fields cannot be null");
        }
        if (!accountId.matches("\\d+")) {
            throw new IllegalArgumentException("Account ID must be numeric");
        }
        this.accountId = accountId;
        this.customer = customer;
        this.balance = balance;
    }
 
    public String getAccountId() {
        return accountId;
    }
 
    public Customer getCustomer() {
        return customer;
    }
 
    public double getBalance() {
        return balance;
    }
 
    public void setBalance(double balance) {
        this.balance = balance;
    }
 
    public void addTransaction(Transaction txn) {
        transactions.addFirst(txn);
        // Keep only last 10
        if (transactions.size() > 10) {
            transactions.removeLast();
        }
    }
 
    public List<Transaction> getLast10Transactions() {
        return transactions;
    }
}