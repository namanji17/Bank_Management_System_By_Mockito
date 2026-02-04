package service;

import java.util.List;

import models.Account;
import models.Transaction; 

public interface BankService {

    /** Initialize repo with sample accounts */
    void init();

    /** Returns balance of an account */
    double getBalance(String accountId);

    /** Deposit into account, returns updated balance */
    double deposit(String accountId, double amount);

    /** Withdraw from account, returns updated balance */
    double withdraw(String accountId, double amount);

    /** Transfer money between accounts */
    void transfer(String fromAccountId, String toAccountId, double amount);

    /** Retrieve last 10 transactions of an account */
    List<Transaction> getLast10Transactions(String accountId);

    /** Retrieve all accounts */
    List<Account> getAllAccounts(); // NEW
}