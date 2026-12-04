
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        int choice;

        do {
            System.out.println("\n===== BANK MANAGEMENT SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Check Balance");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Transfer Money");
            System.out.println("6. Transaction History");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    sc.nextLine();

                    System.out.print("Enter account holder name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter initial balance: ");
                    double balance = sc.nextDouble();

                    if (balance < 0) {
                        System.out.println("Balance cannot be negative!");
                        break;
                    }

                    accountDAO.createAccount(name, balance);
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
                        System.out.println("Enter a valid amount!");
                        break;
                    }

                    accountDAO.deposit(depositId, depositAmount);
                    break;

                case 4:
                    System.out.print("Enter account ID: ");
                    int withdrawId = sc.nextInt();

                    System.out.print("Enter amount: ");
                    double withdrawAmount = sc.nextDouble();

                    if (withdrawAmount <= 0) {
                        System.out.println("Enter a valid amount!");
                        break;
                    }

                    accountDAO.withdraw(withdrawId, withdrawAmount);
                    break;

                case 5:
                    System.out.print("Enter sender account ID: ");
                    int senderId = sc.nextInt();

                    System.out.print("Enter receiver account ID: ");
                    int receiverId = sc.nextInt();

                    System.out.print("Enter transfer amount: ");
                    double transferAmount = sc.nextDouble();

                    if (transferAmount <= 0 || senderId == receiverId) {
                        System.out.println("Invalid transfer details!");
                        break;
                    }

                    transactionDAO.transferMoney(
                            senderId, receiverId, transferAmount);
                    break;

                case 6:
                    System.out.print("Enter account ID: ");
                    int historyId = sc.nextInt();

                    accountDAO.showTransactionHistory(historyId);
                    break;

                case 7:
                    System.out.println("Thank you for using our banking system!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);

        sc.close();
    }
}
