package service;

import models.Account;
import models.Customer;
import models.Transaction;
import exceptions.InvalidAccountException;
import exceptions.InsufficientFundsException;
import exceptions.DuplicateCustomerAccountException;
import exceptions.NegativeOrZeroAmountException;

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
