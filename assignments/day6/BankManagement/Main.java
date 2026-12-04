
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        while (true) {
            System.out.println("\n===== BANK MANAGEMENT SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Check Balance");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Transfer Money");
            System.out.println("6. Transaction History");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    sc.nextLine();
                    System.out.print("Enter account holder name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter initial balance: ");
                    double initialBalance = sc.nextDouble();

                    if (initialBalance < 0) {
                        System.out.println("Balance cannot be negative!");
                    } else {
                        accountDAO.createAccount(name, initialBalance);
                    }
                    break;

                case 2:
                    System.out.print("Enter account ID: ");
                    int checkId = sc.nextInt();
                    accountDAO.checkBalance(checkId);
                    break;

                case 3:
                    System.out.print("Enter account ID: ");
                    int depositId = sc.nextInt();

                    System.out.print("Enter amount: ");
                    double depositAmount = sc.nextDouble();

                    if (depositAmount <= 0) {
                        System.out.println("Amount must be greater than zero!");
                    } else {
                        accountDAO.deposit(depositId, depositAmount);
                    }
                    break;

                case 4:
                    System.out.print("Enter account ID: ");
                    int withdrawId = sc.nextInt();

                    System.out.print("Enter amount: ");
                    double withdrawAmount = sc.nextDouble();

                    if (withdrawAmount <= 0) {
                        System.out.println("Amount must be greater than zero!");
                    } else {
                        accountDAO.withdraw(withdrawId, withdrawAmount);
                    }
                    break;

                case 5:
                    System.out.print("Enter sender account ID: ");
                    int senderId = sc.nextInt();

                    System.out.print("Enter receiver account ID: ");
                    int receiverId = sc.nextInt();

                    System.out.print("Enter transfer amount: ");
                    double transferAmount = sc.nextDouble();

                    if (transferAmount <= 0) {
                        System.out.println("Amount must be greater than zero!");
                    } else if (senderId == receiverId) {
                        System.out.println("Sender and receiver cannot be the same!");
                    } else {
                        transactionDAO.transferMoney(
                                senderId, receiverId, transferAmount);
                    }
                    break;

                case 6:
                    System.out.print("Enter account ID: ");
                    int historyId = sc.nextInt();
                    accountDAO.showTransactionHistory(historyId);
                    break;

                case 7:
                    System.out.println("Thank you for using our Bank Management System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
