package banking.repository;

import banking.models.Account;
import banking.models.Customer;
import banking.models.Transaction;
import banking.exceptions.InvalidAccountException;
import banking.exceptions.DuplicateCustomerAccountException;

import java.util.List;

public interface BankRepository {
    Customer saveCustomer(Customer customer) throws DuplicateCustomerAccountException;
    Account saveAccount(String customerId, Account account) throws DuplicateCustomerAccountException;
    Account findAccountById(String accountId) throws InvalidAccountException;
    List<Account> findAccountsByCustomerId(String customerId);
    void saveTransaction(Transaction tx);

    // seed data and transaction lookup
    void seedData(List<Customer> customers) throws DuplicateCustomerAccountException;
    List<Transaction> getLastTransactions(String accountId, int limit);
}
