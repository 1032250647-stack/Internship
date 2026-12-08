
package com.rentora.dao;

import com.rentora.model.Deposit;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DepositDAO {

    // 1. Create a security deposit record
    public int createDeposit(Deposit deposit) {

        String sql = "INSERT INTO deposits " +
                "(booking_id, payment_id, deposit_amount, " +
                "deducted_amount, refunded_amount, deposit_status) " +
                "VALUES (?, ?, ?, 0, 0, 'PENDING')";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, deposit.getBookingId());

            if (deposit.getPaymentId() > 0) {
                statement.setInt(2, deposit.getPaymentId());
            } else {
                statement.setNull(2, java.sql.Types.INTEGER);
            }

            statement.setBigDecimal(3, deposit.getDepositAmount());

            int rows = statement.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // 2. Get deposit by ID
    public Deposit getDepositById(int depositId) {

        String sql = "SELECT * FROM deposits WHERE deposit_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, depositId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapDeposit(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 3. Get deposit by booking ID
    public Deposit getDepositByBooking(int bookingId) {

        String sql = "SELECT * FROM deposits WHERE booking_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapDeposit(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 4. Update deposit payment status
    public boolean updateDepositStatus(int depositId, String status) {

        if (!"PENDING".equals(status) && !"HELD".equals(status)) {
            return false;
        }

        String sql = "UPDATE deposits SET deposit_status = ? " +
                "WHERE deposit_id = ? AND deposit_status = 'PENDING'";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, depositId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 5. Record damage deduction and refund
    public boolean settleDeposit(int depositId,
            BigDecimal deductedAmount) {

        if (deductedAmount == null ||
                deductedAmount.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        String sql = "UPDATE deposits SET " +
                "deducted_amount = ?, " +
                "refunded_amount = deposit_amount - ?, " +
                "deposit_status = CASE " +
                "WHEN ? = deposit_amount THEN 'FORFEITED' " +
                "WHEN ? > 0 THEN 'PARTIALLY_REFUNDED' " +
                "ELSE 'REFUNDED' END " +
                "WHERE deposit_id = ? " +
                "AND deposit_status = 'HELD' " +
                "AND ? <= deposit_amount";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, deductedAmount);
            statement.setBigDecimal(2, deductedAmount);
            statement.setBigDecimal(3, deductedAmount);
            statement.setBigDecimal(4, deductedAmount);
            statement.setInt(5, depositId);
            statement.setBigDecimal(6, deductedAmount);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 6. Get all deposits
    public List<Deposit> getAllDeposits() {

        List<Deposit> deposits = new ArrayList<>();

        String sql = "SELECT * FROM deposits ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                deposits.add(mapDeposit(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return deposits;
    }

    // 7. Convert ResultSet into Deposit object
    private Deposit mapDeposit(ResultSet rs) throws SQLException {

        Deposit deposit = new Deposit();

        deposit.setDepositId(rs.getInt("deposit_id"));
        deposit.setBookingId(rs.getInt("booking_id"));

        int paymentId = rs.getInt("payment_id");

        if (!rs.wasNull()) {
            deposit.setPaymentId(paymentId);
        }

        deposit.setDepositAmount(rs.getBigDecimal("deposit_amount"));
        deposit.setDeductedAmount(rs.getBigDecimal("deducted_amount"));
        deposit.setRefundedAmount(rs.getBigDecimal("refunded_amount"));
        deposit.setDepositStatus(rs.getString("deposit_status"));

        deposit.setCreatedAt(rs.getTimestamp("created_at"));
        deposit.setUpdatedAt(rs.getTimestamp("updated_at"));

        return deposit;
    }
}
