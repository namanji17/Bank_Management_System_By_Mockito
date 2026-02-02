package banking.service;

import banking.models.Account;
import banking.models.Customer;
import banking.models.Transaction;
import banking.exceptions.InvalidAccountException;
import banking.exceptions.InsufficientFundsException;
import banking.exceptions.DuplicateCustomerAccountException;
import banking.exceptions.NegativeOrZeroAmountException;

import java.util.List;

public interface BankService {
    void init();

    Customer createCustomer(Customer customer) throws DuplicateCustomerAccountException;
    Account createAccount(String customerId, Account account) throws DuplicateCustomerAccountException;
    Account getAccount(String accountId) throws InvalidAccountException;
    List<Account> getAccountsForCustomer(String customerId);
    double getBalance(String accountId) throws InvalidAccountException;

    Transaction deposit(String accountId, double amount) throws InvalidAccountException, NegativeOrZeroAmountException;
    Transaction withdraw(String accountId, double amount) throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException;
    Transaction transfer(String fromAccountId, String toAccountId, double amount) throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException;

    List<Transaction> getLastTransactions(String accountId, int limit);
}
