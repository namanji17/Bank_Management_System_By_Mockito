package presentation;

import java.util.List;
import java.util.Scanner; // NEW

import models.Account; // NEW
import repository.BankRepositoryImpl;
import service.BankService;
import service.BankServiceImpl;

public class BankingApp {

    public static void main(String[] args) {

        BankRepositoryImpl repo = new BankRepositoryImpl();
        BankService service = new BankServiceImpl(repo);

        service.init();

        Scanner sc = new Scanner(System.in);

        System.out.println("\n==== BANKING APPLICATION ====\n");

        while (true) {
            System.out.println("1. Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Last 10 Transactions");
            System.out.println("6. List all accounts"); // NEW
            System.out.println("7. Exit"); // moved
            System.out.print("Choose: ");

            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    System.out.print("Enter accountId (numeric): ");
                    String acc = sc.next();
                    if (!isNumeric(acc)) {
                        System.out.println("Invalid account ID: must be numeric");
                        break;
                    }
                    try {
                        System.out.println("Balance = " + service.getBalance(acc));
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 2:
                    System.out.print("Enter accountId (numeric): ");
                    String accD = sc.next();
                    if (!isNumeric(accD)) {
                        System.out.println("Invalid account ID: must be numeric");
                        break;
                    }
                    System.out.print("Amount: ");
                    try {
                        double amtD = sc.nextDouble();
                        System.out.println("Updated balance: " + service.deposit(accD, amtD));
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 3:
                    System.out.print("Enter accountId (numeric): ");
                    String accW = sc.next();
                    if (!isNumeric(accW)) {
                        System.out.println("Invalid account ID: must be numeric");
                        break;
                    }
                    System.out.print("Amount: ");
                    try {
                        double amtW = sc.nextDouble();
                        System.out.println("Updated balance: " + service.withdraw(accW, amtW));
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 4:
                    System.out.print("From account (numeric): ");
                    String f = sc.next();
                    System.out.print("To account (numeric): ");
                    String t = sc.next();

                    if (!isNumeric(f) || !isNumeric(t)) {
                        System.out.println("Invalid account ID: must be numeric");
                        break;
                    }
                    if (f.equals(t)) {
                        System.out.println("Source and target accounts cannot be the same");
                        break;
                    }

                    System.out.print("Amount: ");
                    try {
                        double amt = sc.nextDouble();
                        service.transfer(f, t, amt);
                        System.out.println("Transfer successful");
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 5:
                    System.out.print("Enter accountId (numeric): ");
                    String accT = sc.next();
                    if (!isNumeric(accT)) {
                        System.out.println("Invalid account ID: must be numeric");
                        break;
                    }
                    try {
                        service.getLast10Transactions(accT)
                                .forEach(tx -> System.out.println(tx.getType() + " - " + tx.getAmount()));
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 6: // NEW: List all accounts
                    try {
                        List<Account> accounts = service.getAllAccounts();
                        if (accounts.isEmpty()) {
                            System.out.println("No accounts found.");
                        } else {
                            System.out.println("Accounts:");
                            accounts.forEach(a -> System.out.println(
                                    "ID: " + a.getAccountId()
                                            + " | Customer: " + a.getCustomer().getName()
                                            + " | Balance: " + a.getBalance()));
                        }
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 7:
                    System.out.println("Bye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private static boolean isNumeric(String s) {
        return s != null && s.matches("\\d+");
    }
}
