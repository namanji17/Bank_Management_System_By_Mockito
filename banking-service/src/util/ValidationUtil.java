package util;
 
import exceptions.InsufficientFundsException;
import exceptions.InvalidAccountException;
import exceptions.NegativeOrZeroAmountException;
import models.Account;
import repository.BankRepository;
 
public class ValidationUtil {
 
    public static Account getValidAccountOrThrow(BankRepository repo, String accountId) {
        if (accountId == null || !accountId.matches("\\d+")) {
            throw new InvalidAccountException("Invalid account ID: " + accountId + " (must be numeric)");
        }
        Account acc = repo.getAccountById(accountId);
        if (acc == null) {
            throw new InvalidAccountException("Invalid account ID: " + accountId);
        }
        return acc;
    }
 
    public static void checkPositiveAmount(double amount) {
        if (amount <= 0) {
            throw new NegativeOrZeroAmountException("Amount must be positive");
        }
    }
 
    public static void checkSufficientFunds(double balance, double amount) {
        if (balance < amount) {
            throw new InsufficientFundsException("Insufficient balance");
        }
    }
}
 