package tests;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import banking.models.Account;
import banking.repository.BankRepository;
import banking.service.BankService;
import banking.service.BankServiceImpl;
import banking.exceptions.InsufficientFundsException;
import banking.exceptions.InvalidAccountException;
import banking.exceptions.NegativeOrZeroAmountException;

public class TestCase {
    public void run() {
        System.out.println("Running simple tests...");
    }

    // Unit tests using JUnit + Mockito
    private BankRepository repo;
    private BankService service;

    @Before
    public void setup() {
        repo = Mockito.mock(BankRepository.class);
        service = new BankServiceImpl(repo);
    }

    @Test(expected = InsufficientFundsException.class)
    public void withdraw_insufficientFunds_throws() throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {
        Account a = new Account("A1", 50.0, "SAVINGS");
        when(repo.findAccountById("A1")).thenReturn(a);

        service.withdraw("A1", 100.0);
    }

    @Test(expected = InsufficientFundsException.class)
    public void transfer_insufficientFunds_throws() throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {
        Account from = new Account("A1", 20.0, "SAVINGS");
        Account to = new Account("A2", 10.0, "CHECKING");
        when(repo.findAccountById("A1")).thenReturn(from);
        when(repo.findAccountById("A2")).thenReturn(to);

        service.transfer("A1", "A2", 50.0);
    }
}
