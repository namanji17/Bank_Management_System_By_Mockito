package banking.repository;

import banking.models.Account;
import banking.models.Customer;
import banking.models.Transaction;
import banking.exceptions.InvalidAccountException;
import banking.exceptions.DuplicateCustomerAccountException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BankRepositoryImpl implements BankRepository {
    private final Map<String, Customer> customers = new ConcurrentHashMap<>();
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final List<Transaction> transactions = Collections.synchronizedList(new ArrayList<>());

    @Override
    public Customer saveCustomer(Customer customer) throws DuplicateCustomerAccountException {
        if (customers.containsKey(customer.getId())) {
            throw new DuplicateCustomerAccountException("Customer with id already exists: " + customer.getId());
        }
        customers.put(customer.getId(), customer);
        // also index accounts if present
        if (customer.getAccounts() != null) {
            for (Account a : customer.getAccounts()) {
                accounts.put(a.getId(), a);
            }
        }
        return customer;
    }

    @Override
    public Account saveAccount(String customerId, Account account) throws DuplicateCustomerAccountException {
        if (accounts.containsKey(account.getId())) {
            throw new DuplicateCustomerAccountException("Account with id already exists: " + account.getId());
        }
        Customer c = customers.get(customerId);
        if (c == null) {
            c = new Customer(customerId, "Customer-" + customerId);
            customers.put(customerId, c);
        }
        accounts.put(account.getId(), account);
        c.getAccounts().add(account);
        return account;
    }

    @Override
    public Account findAccountById(String accountId) throws InvalidAccountException {
        Account a = accounts.get(accountId);
        if (a == null) throw new InvalidAccountException("Account not found: " + accountId);
        return a;
    }

    @Override
    public List<Account> findAccountsByCustomerId(String customerId) {
        Customer c = customers.get(customerId);
        if (c == null) return Collections.emptyList();
        return new ArrayList<>(c.getAccounts());
    }

    @Override
    public void saveTransaction(Transaction tx) {
        transactions.add(tx);
    }

    @Override
    public void seedData(List<Customer> customers) throws DuplicateCustomerAccountException {
        for (Customer c : customers) {
            saveCustomer(c);
        }
    }

    @Override
    public List<Transaction> getLastTransactions(String accountId, int limit) {
        return transactions.stream()
                .filter(t -> accountId.equals(t.getFromAccountId()) || accountId.equals(t.getToAccountId()))
                .sorted(Comparator.comparing(t -> t.getTimestamp(), Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
