
package com.rentora.dao;

import com.rentora.model.Payment;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    // 1. Add a payment
    public int addPayment(Payment payment) {

        String sql = "INSERT INTO payments " +
                "(booking_id, payment_type, amount, payment_method, " +
                "payment_status, transaction_reference) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, payment.getBookingId());
            statement.setString(2, payment.getPaymentType());
            statement.setBigDecimal(3, payment.getAmount());
            statement.setString(4, payment.getPaymentMethod());
            statement.setString(5, payment.getPaymentStatus());
            statement.setString(6, payment.getTransactionReference());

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

    // 2. Get payment by ID
    public Payment getPaymentById(int paymentId) {

        String sql = "SELECT * FROM payments WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, paymentId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapPayment(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 3. Get all payments for a booking
    public List<Payment> getPaymentsByBooking(int bookingId) {

        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments " +
                "WHERE booking_id = ? ORDER BY payment_date DESC";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    payments.add(mapPayment(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return payments;
    }

    // 4. Update payment status
    public boolean updatePaymentStatus(int paymentId, String status) {

        if (!"PENDING".equals(status) &&
                !"SUCCESS".equals(status) &&
                !"FAILED".equals(status)) {
            return false;
        }

        String sql = "UPDATE payments SET payment_status = ? " +
                "WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, paymentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 5. Get all payments
    public List<Payment> getAllPayments() {

        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments ORDER BY payment_date DESC";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                payments.add(mapPayment(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return payments;
    }

    // 6. Convert ResultSet into Payment object
    private Payment mapPayment(ResultSet rs) throws SQLException {

        Payment payment = new Payment();

        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setBookingId(rs.getInt("booking_id"));
        payment.setPaymentType(rs.getString("payment_type"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        payment.setTransactionReference(
                rs.getString("transaction_reference"));
        payment.setPaymentDate(rs.getTimestamp("payment_date"));

        return payment;
    }
}
