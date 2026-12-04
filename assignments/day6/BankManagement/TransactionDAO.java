
import java.sql.*;

public class TransactionDAO {

    public void transferMoney(int senderId, int receiverId, double amount) {

        String debit = "UPDATE bank_accounts SET balance = balance - ? WHERE account_id = ? AND balance >= ?";

        String credit = "UPDATE bank_accounts SET balance = balance + ? WHERE account_id = ?";

        String historySQL = "INSERT INTO bank_transactions (account_id, transaction_type, amount) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // 1. Deduct money from sender
                PreparedStatement pstmt1 = conn.prepareStatement(debit);

                pstmt1.setDouble(1, amount);
                pstmt1.setInt(2, senderId);
                pstmt1.setDouble(3, amount);

                int debitRows = pstmt1.executeUpdate();

                if (debitRows == 0) {
                    throw new SQLException("Sender not found or insufficient balance!");
                }

                // 2. Add money to receiver
                PreparedStatement pstmt2 = conn.prepareStatement(credit);

                pstmt2.setDouble(1, amount);
                pstmt2.setInt(2, receiverId);

                int creditRows = pstmt2.executeUpdate();

                if (creditRows == 0) {
                    throw new SQLException("Receiver account not found!");
                }

                // 3. Record sender transaction
                PreparedStatement history = conn.prepareStatement(historySQL);

                history.setInt(1, senderId);
                history.setString(2, "TRANSFER_OUT");
                history.setDouble(3, amount);
                history.executeUpdate();

                // 4. Record receiver transaction
                history.setInt(1, receiverId);
                history.setString(2, "TRANSFER_IN");
                history.setDouble(3, amount);
                history.executeUpdate();

                // 5. Save all changes
                conn.commit();

                System.out.println("Money transferred successfully!");

            } catch (SQLException e) {

                // Undo all changes if something fails
                conn.rollback();

                System.out.println("Transfer failed! Transaction rolled back.");
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
