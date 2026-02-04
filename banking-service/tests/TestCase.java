import java.util.List;

import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import exceptions.InsufficientFundsException;
import exceptions.InvalidAccountException;
import exceptions.NegativeOrZeroAmountException;
import models.Account;
import models.Customer;
import models.Transaction.TransactionType;
import repository.BankRepository;
import repository.BankRepositoryImpl;
import service.BankService;
import service.BankServiceImpl;
// import java.util.ArrayList;

public class TestCase {

    private BankService service;

    @Before
    public void setup() {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        service = new BankServiceImpl(repo);
        service.init();
    }

    // 1) getBalance uses repo and returns balance
    @Test
    public void testGetBalanceWithMockedRepo() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account acc = new Account("1001", new Customer("C1", "Alice"), 500.0);
        when(mockRepo.getAccountById("1001")).thenReturn(acc);

        BankService svc = new BankServiceImpl(mockRepo);
        assertEquals(500.0, svc.getBalance("1001"), 0.0001);

        verify(mockRepo).getAccountById("1001");
    }

    // 2) deposit updates balance and repo.appendTransaction is called
    @Test
    public void testDeposit_appendsTransactionAndUpdatesBalance() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account acc = new Account("1001", new Customer("C1", "Alice"), 1000.0);
        when(mockRepo.getAccountById("1001")).thenReturn(acc);

        BankService svc = new BankServiceImpl(mockRepo);
        double newBal = svc.deposit("1001", 200.0);
        assertEquals(1200.0, newBal, 0.0001);

        ArgumentCaptor<models.Transaction> captor = ArgumentCaptor.forClass(models.Transaction.class);
        verify(mockRepo).appendTransaction(eq("1001"), captor.capture());
        assertEquals(TransactionType.DEPOSIT, captor.getValue().getType());
        assertEquals(200.0, captor.getValue().getAmount(), 0.0001);
        assertEquals(1200.0, captor.getValue().getBalanceAfter(), 0.0001);
    }

    // 3) deposit with negative amount throws and does not call appendTransaction
    @Test(expected = exceptions.NegativeOrZeroAmountException.class)
    public void testDeposit_negativeAmount_throwsAndNoAppend() {
        BankRepository mockRepo = mock(BankRepository.class);
        when(mockRepo.getAccountById(anyString())).thenReturn(new Account("1001", new Customer("C1", "Alice"), 1000.0));

        BankService svc = new BankServiceImpl(mockRepo);
        try {
            svc.deposit("1001", -10.0);
        } finally {
            verify(mockRepo, never()).appendTransaction(anyString(), any());
        }
    }

    // 4) withdraw with sufficient funds updates and appends transaction
    @Test
    public void testWithdraw_withSufficientFunds_updatesAndAppends() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account acc = new Account("1001", new Customer("C1", "Alice"), 500.0);
        when(mockRepo.getAccountById("1001")).thenReturn(acc);

        BankService svc = new BankServiceImpl(mockRepo);
        double newBal = svc.withdraw("1001", 200.0);
        assertEquals(300.0, newBal, 0.0001);

        ArgumentCaptor<models.Transaction> captor = ArgumentCaptor.forClass(models.Transaction.class);
        verify(mockRepo).appendTransaction(eq("1001"), captor.capture());
        assertEquals(TransactionType.WITHDRAWAL, captor.getValue().getType());
        assertEquals(200.0, captor.getValue().getAmount(), 0.0001);
        assertEquals(300.0, captor.getValue().getBalanceAfter(), 0.0001);
    }

    // 5) withdraw with insufficient funds throws and does not append
    @Test(expected = exceptions.InsufficientFundsException.class)
    public void testWithdraw_insufficientFunds_throwsAndNoAppend() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account acc = new Account("1001", new Customer("C1", "Alice"), 50.0);
        when(mockRepo.getAccountById("1001")).thenReturn(acc);

        BankService svc = new BankServiceImpl(mockRepo);
        try {
            svc.withdraw("1001", 200.0);
        } finally {
            verify(mockRepo, never()).appendTransaction(anyString(), any());
        }
    }

    // 6) transfer valid: updates both accounts and appends two transactions
    @Test
    public void testTransfer_valid_callsAppendTransactionTwiceAndUpdatesBalances() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account src = new Account("1001", new Customer("C1", "Alice"), 1000.0);
        Account dst = new Account("1002", new Customer("C2", "Bob"), 500.0);

        when(mockRepo.getAccountById("1001")).thenReturn(src);
        when(mockRepo.getAccountById("1002")).thenReturn(dst);

        BankService svc = new BankServiceImpl(mockRepo);
        svc.transfer("1001", "1002", 200.0);

        assertEquals(800.0, src.getBalance(), 0.0001);
        assertEquals(700.0, dst.getBalance(), 0.0001);

        verify(mockRepo, times(2)).appendTransaction(anyString(), any());
    }

    // 7) transfer same account throws InvalidAccountException and no transactions
    // appended
    @Test(expected = exceptions.InvalidAccountException.class)
    public void testTransfer_sameAccount_throwsAndNoAppend() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account acc = new Account("1001", new Customer("C1", "Alice"), 1000.0);
        when(mockRepo.getAccountById("1001")).thenReturn(acc);

        BankService svc = new BankServiceImpl(mockRepo);
        try {
            svc.transfer("1001", "1001", 10.0);
        } finally {
            verify(mockRepo, never()).appendTransaction(anyString(), any());
        }
    }

    // 8) init calls seedAccounts with 10 sample accounts
    @Test
    public void testInit_callsSeedAccountsWithTenAccounts() {
        BankRepository mockRepo = mock(BankRepository.class);
        BankService svc = new BankServiceImpl(mockRepo);

        svc.init();

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        verify(mockRepo).seedAccounts(captor.capture());
        assertEquals(10, captor.getValue().size());
    }

    // 9) getLast10Transactions returns list from account
    @Test
    public void testGetLast10Transactions_returnsListFromAccount() {
        BankRepository mockRepo = mock(BankRepository.class);
        Account acc = new Account("1001", new Customer("C1", "Alice"), 1000.0);
        acc.addTransaction(new models.Transaction(TransactionType.DEPOSIT, 100, null, "1001", 1100));
        acc.addTransaction(new models.Transaction(TransactionType.WITHDRAWAL, 50, "1001", null, 1050));

        when(mockRepo.getAccountById("1001")).thenReturn(acc);

        BankService svc = new BankServiceImpl(mockRepo);
        List<models.Transaction> txns = svc.getLast10Transactions("1001");
        assertEquals(2, txns.size());
    }

    // 10) getBalance with missing account (repo returns null) throws
    // InvalidAccountException
    @Test(expected = exceptions.InvalidAccountException.class)
    public void testGetBalance_invalidAccount_throws() {
        BankRepository mockRepo = mock(BankRepository.class);
        when(mockRepo.getAccountById("1001")).thenReturn(null);

        BankService svc = new BankServiceImpl(mockRepo);
        svc.getBalance("1001");
    }

    // ---------------- BALANCE TESTS ----------------

    @Test
    public void testInitialBalance() {
        assertEquals(1000, service.getBalance("1001"), 0.01);
    }

    @Test(expected = InvalidAccountException.class)
    public void testBalanceInvalidAccount() {
        service.getBalance("XYZ");
    }

    // ---------------- DEPOSIT TESTS ----------------

    @Test
    public void testDeposit() {
        double newBal = service.deposit("1001", 500);
        assertEquals(1500, newBal, 0.01);
    }

    @Test(expected = NegativeOrZeroAmountException.class)
    public void testDepositNegativeAmount() {
        service.deposit("1001", -100);
    }

    @Test(expected = NegativeOrZeroAmountException.class)
    public void testDepositZeroAmount() {
        service.deposit("1001", 0);
    }

    // ---------------- WITHDRAW TESTS ----------------

    @Test
    public void testWithdraw() {
        double newBal = service.withdraw("1001", 300);
        assertEquals(700, newBal, 0.01);
    }

    @Test(expected = InsufficientFundsException.class)
    public void testWithdrawMoreThanBalance() {
        service.withdraw("1001", 2000);
    }

    @Test(expected = NegativeOrZeroAmountException.class)
    public void testWithdrawZero() {
        service.withdraw("1001", 0);
    }

    @Test(expected = InvalidAccountException.class)
    public void testWithdrawInvalidAccount() {
        service.withdraw("INVALID", 50);
    }

    // ---------------- TRANSFER TESTS ----------------

    @Test
    public void testTransfer() {
        service.transfer("1001", "1002", 100);
        assertEquals(900, service.getBalance("1001"), 0.01);
        assertEquals(1100, service.getBalance("1002"), 0.01);
    }

    @Test(expected = InvalidAccountException.class)
    public void testTransferInvalidSource() {
        service.transfer("XXX", "1002", 100);
    }

    @Test(expected = InvalidAccountException.class)
    public void testTransferInvalidTarget() {
        service.transfer("1001", "ZZZ", 50);
    }

    @Test(expected = InsufficientFundsException.class)
    public void testTransferInsufficientFunds() {
        service.transfer("1001", "1002", 5000);
    }

    @Test(expected = InvalidAccountException.class)
    public void testTransferToSameAccount() {
        service.transfer("1001", "1001", 50);
    }

    // ---------------- TRANSACTION HISTORY TESTS ----------------

    @Test
    public void testLast10TransactionsLimit() {
        // Perform 15 deposits to exceed transaction limit
        for (int i = 0; i < 15; i++) {
            service.deposit("1001", 10);
        }

        // Only last 10 should remain
        assertEquals(10, service.getLast10Transactions("1001").size());
    }

    @Test
    public void testLast10TransactionsContent() {
        service.deposit("1001", 100);
        service.withdraw("1001", 50);
        service.deposit("1001", 200);

        assertEquals(3, service.getLast10Transactions("1001").size());
    }

    @Test(expected = InvalidAccountException.class)
    public void testLast10TransactionsInvalidAccount() {
        service.getLast10Transactions("BAD_ACCOUNT");
    }

    // ---------------- INTEGRATION STYLE TESTS ----------------

    @Test
    public void testDepositThenWithdrawThenBalance() {
        service.deposit("1001", 200);
        service.withdraw("1001", 100);
        assertEquals(1100, service.getBalance("1001"), 0.01);
    }

    @Test
    public void testTransferThenCheckTransactionHistory() {
        service.transfer("1001", "1002", 100);

        assertEquals(1, service.getLast10Transactions("1001").size());
        assertEquals(1, service.getLast10Transactions("1002").size());
    }

    // ---------------- ADDITIONAL POSITIVE/NEGATIVE TESTS ----------------

    @Test(expected = InvalidAccountException.class)
    public void testDepositInvalidAccount() {
        service.deposit("NO_SUCH_ACC", 100);
    }

    @Test(expected = NegativeOrZeroAmountException.class)
    public void testWithdrawNegativeAmount() {
        service.withdraw("1001", -50);
    }

    @Test(expected = NegativeOrZeroAmountException.class)
    public void testTransferNegativeAmount() {
        service.transfer("1001", "1002", -10);
    }

    @Test(expected = NegativeOrZeroAmountException.class)
    public void testTransferZeroAmount() {
        service.transfer("1001", "1002", 0);
    }

    @Test
    public void testWithdrawExactBalance() {
        double newBal = service.withdraw("1001", 1000);
        assertEquals(0, newBal, 0.01);
        assertEquals(0, service.getBalance("1001"), 0.01);
    }

    @Test(expected = InsufficientFundsException.class)
    public void testMultipleWithdrawsLeadingToInsufficientFunds() {
        service.withdraw("1001", 500);
        service.withdraw("1001", 500);
        // Balance is 0 now; next withdraw should throw
        service.withdraw("1001", 1);
    }

    @Test
    public void testFractionalDepositAndWithdraw() {
        service.deposit("1001", 123.45);
        service.withdraw("1001", 23.45);
        // 1000 + 123.45 - 23.45 = 1100.0
        assertEquals(1100.0, service.getBalance("1001"), 0.0001);
    }

    @Test
    public void testMultipleTransfersAndHistories() {
        for (int i = 0; i < 3; i++) {
            service.transfer("1001", "1002", 100);
        }
        assertEquals(700, service.getBalance("1001"), 0.01);
        assertEquals(1300, service.getBalance("1002"), 0.01);
        assertEquals(3, service.getLast10Transactions("1001").size());
        assertEquals(3, service.getLast10Transactions("1002").size());
    }

    @Test
    public void testLast10TransactionsLimitOnACC2() {
        // Perform 12 small deposits to exceed transaction limit on ACC2
        for (int i = 0; i < 12; i++) {
            service.deposit("1002", 1);
        }
        // Only last 10 should remain
        assertEquals(10, service.getLast10Transactions("1002").size());
    }

    @Test(expected = InvalidAccountException.class)
    public void testGetBalanceEmptyAccountString() {
        service.getBalance("");
    }

    @Test
    public void testGetAllAccounts() {
        assertEquals(10, service.getAllAccounts().size());
    }
}