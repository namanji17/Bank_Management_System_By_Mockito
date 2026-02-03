package service;

import models.Account;
import models.Customer;
import models.Transaction;
import repository.BankRepository;
import repository.BankRepositoryImpl;
import exceptions.InvalidAccountException;
import exceptions.InsufficientFundsException;
import exceptions.DuplicateCustomerAccountException;
import exceptions.NegativeOrZeroAmountException;
import util.SampleDataUtil;
import util.ValidationUtil;

import java.util.List;
import java.util.UUID;

public class BankServiceImpl implements BankService {
    private final BankRepository repository;

    public BankServiceImpl() {
        this.repository = new BankRepositoryImpl();
    }

    public BankServiceImpl(BankRepository repository) {
        this.repository = repository;
    }

    @Override
    public void init() {
        List<Customer> customers = SampleDataUtil.createSampleCustomers(10);
        try {
            ValidationUtil.checkNoDuplicateCustomerAccount(customers);
            repository.seedData(customers);
        } catch (DuplicateCustomerAccountException e) {
            throw new RuntimeException("Failed to seed initial data: " + e.getMessage(), e);
        }
    }

    @Override
    public Customer createCustomer(Customer customer) throws DuplicateCustomerAccountException {
        return repository.saveCustomer(customer);
    }

    @Override
    public Account createAccount(String customerId, Account account) throws DuplicateCustomerAccountException {
        return repository.saveAccount(customerId, account);
    }

    @Override
    public Account getAccount(String accountId) throws InvalidAccountException {
        return repository.findAccountById(accountId);
    }

    @Override
    public List<Account> getAccountsForCustomer(String customerId) {
        return repository.findAccountsByCustomerId(customerId);
    }

    @Override
    public double getBalance(String accountId) throws InvalidAccountException {
        Account a = repository.findAccountById(accountId);
        return a.getBalance();
    }

    @Override
    public Transaction deposit(String accountId, double amount) throws InvalidAccountException, NegativeOrZeroAmountException {
        ValidationUtil.requirePositive(amount);
        Account a = repository.findAccountById(accountId);
        a.setBalance(a.getBalance() + amount);
        Transaction tx = new Transaction(UUID.randomUUID().toString(), null, accountId, amount, "DEPOSIT");
        repository.saveTransaction(tx);
        return tx;
    }

    @Override
    public Transaction withdraw(String accountId, double amount) throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {
        ValidationUtil.requirePositive(amount);
        Account a = repository.findAccountById(accountId);
        if (a.getBalance() < amount) {
            throw new InsufficientFundsException("Insufficient funds for account: " + accountId);
        }
        a.setBalance(a.getBalance() - amount);
        Transaction tx = new Transaction(UUID.randomUUID().toString(), accountId, null, amount, "WITHDRAW");
        repository.saveTransaction(tx);
        return tx;
    }

//    @Override
//    public Transaction transfer(String fromAccountId, String toAccountId, double amount) throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {
//        ValidationUtil.requirePositive(amount);
//        Account from = repository.findAccountById(fromAccountId);
//        Account to = repository.findAccountById(toAccountId);
//        if (from.getBalance() < amount) {
//            throw new InsufficientFundsException("Insufficient funds for transfer from account: " + fromAccountId);
//        }
//        from.setBalance(from.getBalance() - amount);
//        to.setBalance(to.getBalance() + amount);
//        Transaction tx = new Transaction(UUID.randomUUID().toString(), fromAccountId, toAccountId, amount, "TRANSFER");
//        repository.saveTransaction(tx);
//        return tx;
//    }

    @Override
    public Transaction transfer(String fromAccountId, String toAccountId, double amount)
            throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {

        ValidationUtil.requirePositive(amount);

        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account from = repository.findAccountById(fromAccountId);
        Account to = repository.findAccountById(toAccountId);

        if (from.getBalance() < amount) {
            throw new InsufficientFundsException(
                    "Insufficient funds for transfer from account: " + fromAccountId
            );
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        Transaction tx = new Transaction(
                UUID.randomUUID().toString(),
                fromAccountId,
                toAccountId,
                amount,
                "TRANSFER"
        );
        repository.saveTransaction(tx);
        return tx;
    }


    @Override
    public List<Transaction> getLastTransactions(String accountId, int limit) {
        return repository.getLastTransactions(accountId, limit);
    }
}