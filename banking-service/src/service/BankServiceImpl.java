package service;

import java.util.ArrayList;
import java.util.List;

import exceptions.InvalidAccountException;
import models.Account;
import models.Transaction;
import models.Transaction.TransactionType;
import repository.BankRepository;
import util.SampleDataUtil;
import util.ValidationUtil;

public class BankServiceImpl implements BankService {

    private final BankRepository repo;

    public BankServiceImpl(BankRepository repo) {
        this.repo = repo;
    }
     /** Retrieve all accounts */
    @Override
    public List<Account> getAllAccounts() {
        // Return a defensive copy to avoid callers mutating internal repo list
        return new ArrayList<>(repo.getAllAccounts());
    }
    /** Load 10 sample accounts into repository */
    @Override
    public void init() {
    repo.seedAccounts(SampleDataUtil.generateSampleAccounts());
    }

    /** Return balance of valid account */
    @Override
    public double getBalance(String accountId) {
        Account acc = ValidationUtil.getValidAccountOrThrow(repo, accountId);
        return acc.getBalance();
    }

    /** Deposit money and return updated balance */
    @Override
    public double deposit(String accountId, double amount) {
        ValidationUtil.checkPositiveAmount(amount);

        Account acc = ValidationUtil.getValidAccountOrThrow(repo, accountId);
        double newBalance = acc.getBalance() + amount;
        acc.setBalance(newBalance);

        repo.appendTransaction(
                accountId,
                new Transaction(
                        TransactionType.DEPOSIT,
                        amount,
                        null,
                        accountId,
                        newBalance
                )
        );

        return newBalance;
    }

    /** Withdraw money safely and return updated balance */
    @Override
    public double withdraw(String accountId, double amount) {
        ValidationUtil.checkPositiveAmount(amount);

        Account acc = ValidationUtil.getValidAccountOrThrow(repo, accountId);
        ValidationUtil.checkSufficientFunds(acc.getBalance(), amount);

        double newBalance = acc.getBalance() - amount;
        acc.setBalance(newBalance);

        repo.appendTransaction(
                accountId,
                new Transaction(
                        TransactionType.WITHDRAWAL,
                        amount,
                        accountId,
                        null,
                        newBalance
                )
        );

        return newBalance;
    }

    /** Perform safe atomic transfer between accounts */
    @Override
    public void transfer(String fromAccountId, String toAccountId, double amount) {

        if (fromAccountId.equals(toAccountId)) {
            throw new InvalidAccountException("Source and target accounts cannot be the same");
        }

        ValidationUtil.checkPositiveAmount(amount);

        Account src = ValidationUtil.getValidAccountOrThrow(repo, fromAccountId);
        Account dst = ValidationUtil.getValidAccountOrThrow(repo, toAccountId);

        ValidationUtil.checkSufficientFunds(src.getBalance(), amount);

        // update balances
        src.setBalance(src.getBalance() - amount);
        dst.setBalance(dst.getBalance() + amount);

        // transaction OUT for source
        repo.appendTransaction(
                fromAccountId,
                new Transaction(
                        TransactionType.TRANSFER_OUT,
                        amount,
                        fromAccountId,
                        toAccountId,
                        src.getBalance()
                )
        );

        // transaction IN for target
        repo.appendTransaction(
                toAccountId,
                new Transaction(
                        TransactionType.TRANSFER_IN,
                        amount,
                        fromAccountId,
                        toAccountId,
                        dst.getBalance()
                )
        );
    }

    /** Return last 10 transactions of an account */
    @Override
    public List<Transaction> getLast10Transactions(String accountId) {
        Account acc = ValidationUtil.getValidAccountOrThrow(repo, accountId);

        // Return a defensive copy (prevents modification bugs)
        return new ArrayList<>(acc.getLast10Transactions());
    }
}