package tests;

import models.Transaction;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import models.Account;
import models.Customer;
import repository.BankRepository;
import repository.BankRepositoryImpl;
import service.BankService;
import service.BankServiceImpl;
import util.ValidationUtil;
import exceptions.DuplicateCustomerAccountException;
import exceptions.InsufficientFundsException;
import exceptions.InvalidAccountException;
import exceptions.NegativeOrZeroAmountException;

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
	public void withdraw_insufficientFunds_throws()
			throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {
		Account a = new Account("A1", 50.0, "SAVINGS");
		when(repo.findAccountById("A1")).thenReturn(a);

		service.withdraw("A1", 100.0);
	}

	@Test(expected = InsufficientFundsException.class)
	public void transfer_insufficientFunds_throws()
			throws InvalidAccountException, InsufficientFundsException, NegativeOrZeroAmountException {
		Account from = new Account("A1", 20.0, "SAVINGS");
		Account to = new Account("A2", 10.0, "CHECKING");
		when(repo.findAccountById("A1")).thenReturn(from);
		when(repo.findAccountById("A2")).thenReturn(to);

		service.transfer("A1", "A2", 50.0);
	}

	@Test
	public void getValidAccountOrThrow_returnsAccount_whenValid() {
		BankRepository repo = mock(BankRepository.class);
		Account a = new Account("A1", 100.0, "SAVINGS");

		when(repo.findAccountById("A1")).thenReturn(a);

		Account result = ValidationUtil.getValidAccountOrThrow(repo, "A1");

		assert (result.getId().equals("A1"));
	}

	@Test
	public void getValidAccountOrThrow_throwsWhenAccountMissing() {
		BankRepository repo = mock(BankRepository.class);
		when(repo.findAccountById("X")).thenThrow(new InvalidAccountException("Account not found: X"));

		assertThrows(InvalidAccountException.class, () -> ValidationUtil.getValidAccountOrThrow(repo, "X"));
	}

	@Test
	public void requirePositive_allowsPositive() {
		ValidationUtil.requirePositive(10.0);
	}

	@Test
	public void requirePositive_zero_throws() {
		assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requirePositive(0));
	}

	@Test
	public void requirePositive_negative_throws() {
		assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requirePositive(-1));
	}

	@Test
	public void checkNoDuplicateCustomerAccount_allowsUnique() {
		Customer c1 = makeCustomer("C1", "A1");
		Customer c2 = makeCustomer("C2", "A2");

		ValidationUtil.checkNoDuplicateCustomerAccount(Arrays.asList(c1, c2));
	}

	@Test
	public void checkNoDuplicateCustomerAccount_throwsForDuplicate() {
		Customer c1 = makeCustomer("C1", "A1");
		Customer c2 = makeCustomer("C2", "A1");

		assertThrows(DuplicateCustomerAccountException.class,
				() -> ValidationUtil.checkNoDuplicateCustomerAccount(Arrays.asList(c1, c2)));
	}

	private Customer makeCustomer(String id, String... accountIds) {
		Customer c = new Customer();
		c.setId(id);
		c.setAccounts(Arrays.stream(accountIds).map(accId -> new Account(accId, 0.0, "SAVINGS")).toList());
		return c;
	}

    @Test
    public void saveCustomer_and_findAccountsByCustomerId() throws DuplicateCustomerAccountException {
        BankRepositoryImpl repoImpl = new BankRepositoryImpl();
        Customer c = new Customer("C1", "Alice");
        repoImpl.saveCustomer(c);
        List<Account> accounts = repoImpl.findAccountsByCustomerId("C1");
        assertTrue(accounts.isEmpty());
    }

    @Test(expected = DuplicateCustomerAccountException.class)
    public void saveCustomer_duplicate_throws() throws DuplicateCustomerAccountException {
        BankRepositoryImpl repoImpl = new BankRepositoryImpl();
        Customer c = new Customer("C2", "Bob");
        repoImpl.saveCustomer(c);
        repoImpl.saveCustomer(c); // Should throw
    }

    @Test
    public void saveAccount_and_findAccountById() throws DuplicateCustomerAccountException, InvalidAccountException {
        BankRepositoryImpl repoImpl = new BankRepositoryImpl();
        Customer c = new Customer("C3", "Charlie");
        repoImpl.saveCustomer(c);
        Account a = new Account("A1", 100.0, "SAVINGS");
        repoImpl.saveAccount("C3", a);
        Account found = repoImpl.findAccountById("A1");
        assertEquals(a, found);
    }

    @Test(expected = DuplicateCustomerAccountException.class)
    public void saveAccount_duplicate_throws() throws DuplicateCustomerAccountException {
        BankRepositoryImpl repoImpl = new BankRepositoryImpl();
        Customer c = new Customer("C4", "Dana");
        repoImpl.saveCustomer(c);
        Account a = new Account("A2", 200.0, "CHECKING");
        repoImpl.saveAccount("C4", a);
        repoImpl.saveAccount("C4", a); // Should throw
    }

    @Test(expected = InvalidAccountException.class)
    public void findAccountById_invalid_throws() throws InvalidAccountException {
        BankRepositoryImpl repoImpl = new BankRepositoryImpl();
        repoImpl.findAccountById("NON_EXISTENT");
    }



    @Test
    public void seedData_populatesCustomersAndAccounts() throws DuplicateCustomerAccountException, InvalidAccountException {
        BankRepositoryImpl repoImpl = new BankRepositoryImpl();
        Customer c1 = new Customer("C6", "Frank");
        Customer c2 = new Customer("C7", "Grace");
        Account a1 = new Account("A4", 400.0, "SAVINGS");
        Account a2 = new Account("A5", 500.0, "CHECKING");
        c1.getAccounts().add(a1);
        c2.getAccounts().add(a2);
        repoImpl.seedData(Arrays.asList(c1, c2));
        assertEquals(a1, repoImpl.findAccountById("A4"));
        assertEquals(a2, repoImpl.findAccountById("A5"));
    }

    // Simple repository tests for BankRepositoryImpl
    @Test
    public void testSaveCustomerAndRetrieve() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        Customer c = new Customer("C100", "TestUser");
        repo.saveCustomer(c);
        List<Account> accounts = repo.findAccountsByCustomerId("C100");
        assertNotNull(accounts);
        assertEquals(0, accounts.size());
    }

    @Test(expected = DuplicateCustomerAccountException.class)
    public void testSaveCustomerDuplicateThrows() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        Customer c = new Customer("C101", "TestUser");
        repo.saveCustomer(c);
        repo.saveCustomer(c); // Should throw
    }

    @Test
    public void testSaveAccountAndFindById() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        Customer c = new Customer("C102", "TestUser");
        repo.saveCustomer(c);
        Account a = new Account("A100", 500.0, "SAVINGS");
        repo.saveAccount("C102", a);
        Account found = repo.findAccountById("A100");
        assertEquals(a, found);
    }

    @Test(expected = DuplicateCustomerAccountException.class)
    public void testSaveAccountDuplicateThrows() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        Customer c = new Customer("C103", "TestUser");
        repo.saveCustomer(c);
        Account a = new Account("A101", 100.0, "SAVINGS");
        repo.saveAccount("C103", a);
        repo.saveAccount("C103", a); // Should throw
    }

    @Test(expected = InvalidAccountException.class)
    public void testFindAccountByIdInvalidThrows() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        repo.findAccountById("NON_EXISTENT");
    }

    @Test
    public void testFindAccountsByCustomerId() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        Customer c = new Customer("C104", "TestUser");
        repo.saveCustomer(c);
        Account a1 = new Account("A102", 200.0, "SAVINGS");
        Account a2 = new Account("A103", 300.0, "CHECKING");
        repo.saveAccount("C104", a1);
        repo.saveAccount("C104", a2);
        List<Account> accounts = repo.findAccountsByCustomerId("C104");
        assertEquals(2, accounts.size());
    }



    @Test
    public void testSeedDataPopulatesCustomersAndAccounts() throws Exception {
        BankRepositoryImpl repo = new BankRepositoryImpl();
        Customer c1 = new Customer("C106", "User1");
        Customer c2 = new Customer("C107", "User2");
        Account a1 = new Account("A105", 500.0, "SAVINGS");
        Account a2 = new Account("A106", 600.0, "CHECKING");
        c1.getAccounts().add(a1);
        c2.getAccounts().add(a2);
        repo.seedData(Arrays.asList(c1, c2));
        assertEquals(a1, repo.findAccountById("A105"));
        assertEquals(a2, repo.findAccountById("A106"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void transfer_selfTransfer_throws() throws Exception {
        Account a = new Account("A1", 100.0, "SAVINGS");
        when(repo.findAccountById("A1")).thenReturn(a);
        service.transfer("A1", "A1", 10.0);
    }

    @Test(expected = InvalidAccountException.class)
    public void transfer_invalidAccount_throws() throws Exception {
        Account from = new Account("A1", 100.0, "SAVINGS");
        when(repo.findAccountById("A1")).thenReturn(from);
        when(repo.findAccountById("A2")).thenThrow(new InvalidAccountException("Not found"));
        service.transfer("A1", "A2", 10.0);
    }

    @Test
    public void transfer_successful_updatesBalancesAndAppendsTransactions() throws Exception {
        Account from = new Account("A1", 100.0, "SAVINGS");
        Account to = new Account("A2", 50.0, "CHECKING");
        when(repo.findAccountById("A1")).thenReturn(from);
        when(repo.findAccountById("A2")).thenReturn(to);

        Transaction tx = service.transfer("A1", "A2", 30.0);

        // Balances updated
        assertEquals(70.0, from.getBalance(), 0.001);
        assertEquals(80.0, to.getBalance(), 0.001);
        // Transaction type and accounts
        assertEquals("A1", tx.getFromAccountId());
        assertEquals("A2", tx.getToAccountId());
        assertEquals(30.0, tx.getAmount(), 0.001);
        assertEquals("TRANSFER_OUT", tx.getType());
        // Both transactions appended
        verify(repo, times(1)).saveTransaction(argThat(t -> "TRANSFER_OUT".equals(t.getType())));
        verify(repo, times(1)).saveTransaction(argThat(t -> "TRANSFER_IN".equals(t.getType())));
    }



}
