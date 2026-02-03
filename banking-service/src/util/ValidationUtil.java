package util;

import exceptions.DuplicateCustomerAccountException;
import exceptions.InvalidAccountException;
import exceptions.NegativeOrZeroAmountException;
import models.Account;
import models.Customer;
import repository.BankRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ValidationUtil {
    private ValidationUtil() {}

    /** NEW (Day-1): used by services. */
    public static Account getValidAccountOrThrow(BankRepository repo, String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new InvalidAccountException("Account not found: " + accountId);
        }
        // Repo contract: it should throw InvalidAccountException if account does not exist.
        // Some tests might stub null; handle both paths for robustness.
        Account a = repo.findAccountById(accountId);
        if (a == null) {
            throw new InvalidAccountException("Account not found: " + accountId);
        }
        return a;
    }

    /** NEW (Day-1): throws NegativeOrZeroAmountException with standardized message. */
    public static void checkPositiveAmount(double amount) {
        if (Double.isNaN(amount) || amount <= 0.0) {
            throw new NegativeOrZeroAmountException("Amount must be > 0. Provided: " + amount);
        }
    }

    /**
     * UPDATED (Day-1): Enforce ONE customer -> ONE account (your chosen rule).
     * Also ensures NO duplicate account IDs across customers (useful with current SampleDataUtil & TestCase).
     */
    public static void checkNoDuplicateCustomerAccount(List<Customer> customers) {
        if (customers == null) return;

        // 1) Strict one-customer->one-account
        for (Customer c : customers) {
            if (c == null) continue;
            if (c.getAccounts() != null && c.getAccounts().size() > 1) {
                // Use standardized validation message
                throw new DuplicateCustomerAccountException(c.getId());
            }
        }

        // 2) Also ensure unique account IDs globally (matches repository semantics & your existing TestCase)
        Set<String> accountIds = new HashSet<>();
        for (Customer c : customers) {
            if (c == null || c.getAccounts() == null) continue;
            for (var a : c.getAccounts()) {
                if (a == null) continue;
                if (!accountIds.add(a.getId())) {
                    // match repository-style message for duplicate account IDs
                    throw new DuplicateCustomerAccountException("Account with id already exists: " + a.getId(), true);
                }
            }
        }
    }

    /** LEGACY: keep for your current TestCase which expects IllegalArgumentException. */
    public static void requirePositive(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
    }
}