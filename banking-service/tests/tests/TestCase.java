package tests;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.*;

import java.util.Arrays;

import models.Account;
import models.Customer;
import repository.BankRepository;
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

}
