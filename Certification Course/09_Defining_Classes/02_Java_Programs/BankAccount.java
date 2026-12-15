
import java.util.Scanner;
import java.util.HashMap;
import java.util.Locale;

public class BankAccount {

    private static final double DEFAULT_INTEREST = 0.15;

    private static double interestRate = DEFAULT_INTEREST;
    private static int bankAccountsCount = 0;

    private int id;
    private double balance;

    // Constructor
    public BankAccount() {
        bankAccountsCount++;
        this.id = bankAccountsCount;
        this.balance = 0;
    }

    // Get account ID
    public int getId() {
        return id;
    }

    // Change interest rate
    public static void setInterest(double rate) {
        interestRate = rate;
    }

    // Deposit money
    public void deposit(double amount) {
        balance += amount;
    }

    // Calculate interest
    public double calcInterest(int months) {
        return balance * interestRate * months / 12;
    }

    // Main method
    public static void main(String[] args) {

        Locale.setDefault(Locale.US);

        Scanner sc = new Scanner(System.in);

        HashMap<Integer, BankAccount> accounts = new HashMap<>();

        while (true) {

            String input = sc.nextLine();

            if (input.equals("end")) {
                System.out.println("Goodbye");
                break;
            }

            String[] data = input.split("\\s+");

            String command = data[0];

            switch (command) {

                case "create":

                    BankAccount account = new BankAccount();

                    accounts.put(account.getId(), account);

                    System.out.println(
                            "Account #" + account.getId() + " created");

                    break;

                case "deposit":

                    int depositId = Integer.parseInt(data[1]);
                    double amount = Double.parseDouble(data[2]);

                    if (accounts.containsKey(depositId)) {

                        accounts.get(depositId).deposit(amount);

                        System.out.printf(
                                "Deposited %.2f to account #%d%n",
                                amount, depositId);

                    } else {

                        System.out.println(
                                "Account #" + depositId + " not found");
                    }

                    break;

                case "set-interest":

                    double rate = Double.parseDouble(data[1]);

                    BankAccount.setInterest(rate);

                    System.out.printf(
                            "Interest rate changed: %.2f%n", rate);

                    break;

                case "calc-interest":

                    int accountId = Integer.parseInt(data[1]);
                    int months = Integer.parseInt(data[2]);

                    if (accounts.containsKey(accountId)) {

                        double interest = accounts.get(accountId)
                                .calcInterest(months);

                        System.out.printf(
                                "Interest: %.2f%n", interest);

                    } else {

                        System.out.println(
                                "Account #" + accountId + " not found");
                    }

                    break;
            }
        }

        sc.close();
    }
}
