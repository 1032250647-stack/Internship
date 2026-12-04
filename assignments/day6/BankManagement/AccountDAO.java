
import java.sql.*;

public class AccountDAO {

    // 1. Create a new account
    public void createAccount(String name, double initialBalance) {

        String sql = "INSERT INTO bank_accounts (holder_name, balance) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setDouble(2, initialBalance);

            pstmt.executeUpdate();

            System.out.println("Account created successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 2. Check account balance
    public void checkBalance(int accountId) {

        String sql = "SELECT * FROM bank_accounts WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("Account Holder: " + rs.getString("holder_name"));
                System.out.println("Current Balance: " + rs.getDouble("balance"));
            } else {
                System.out.println("Account not found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 3. Deposit money
    public void deposit(int accountId, double amount) {

        String sql = "UPDATE bank_accounts SET balance = balance + ? WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                PreparedStatement pstmt = conn.prepareStatement(sql);

                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accountId);

                int rows = pstmt.executeUpdate();

                if (rows == 0) {
                    throw new SQLException("Account not found!");
                }

                // Record deposit history
                String historySQL = "INSERT INTO bank_transactions (account_id, transaction_type, amount) VALUES (?, ?, ?)";

                PreparedStatement history = conn.prepareStatement(historySQL);

                history.setInt(1, accountId);
                history.setString(2, "DEPOSIT");
                history.setDouble(3, amount);

                history.executeUpdate();

                conn.commit();

                System.out.println("Amount deposited successfully!");

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 4. Withdraw money
    public void withdraw(int accountId, double amount) {

        String sql = "UPDATE bank_accounts SET balance = balance - ? WHERE account_id = ? AND balance >= ?";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                PreparedStatement pstmt = conn.prepareStatement(sql);

                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accountId);
                pstmt.setDouble(3, amount);

                int rows = pstmt.executeUpdate();

                if (rows == 0) {
                    throw new SQLException("Insufficient balance or account not found!");
                }

                // Record withdrawal history
                String historySQL = "INSERT INTO bank_transactions (account_id, transaction_type, amount) VALUES (?, ?, ?)";

                PreparedStatement history = conn.prepareStatement(historySQL);

                history.setInt(1, accountId);
                history.setString(2, "WITHDRAW");
                history.setDouble(3, amount);

                history.executeUpdate();

                conn.commit();

                System.out.println("Amount withdrawn successfully!");

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 5. Display transaction history
    public void showTransactionHistory(int accountId) {

        String sql = "SELECT * FROM bank_transactions WHERE account_id = ? ORDER BY transaction_date DESC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);

            ResultSet rs = pstmt.executeQuery();

            System.out.println("\nTransaction History:");

            while (rs.next()) {
                System.out.println(
                        rs.getString("transaction_type") + " | " +
                                rs.getDouble("amount") + " | " +
                                rs.getTimestamp("transaction_date"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
