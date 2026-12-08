
package com.rentora.util;

import com.rentora.dao.PaymentDAO;
import com.rentora.model.Payment;

import java.math.BigDecimal;
import java.util.List;

public class TestPaymentDAO {

    public static void main(String[] args) {

        PaymentDAO paymentDAO = new PaymentDAO();

        // Change this if your booking ID is different
        int bookingId = 1;

        // 1. Create a rental payment
        Payment payment = new Payment();

        payment.setBookingId(bookingId);
        payment.setPaymentType("RENTAL");
        payment.setAmount(new BigDecimal("1500.00"));
        payment.setPaymentMethod("UPI");
        payment.setPaymentStatus("PENDING");
        payment.setTransactionReference("RENTORA-TEST-001");

        int paymentId = paymentDAO.addPayment(payment);

        System.out.println("1. Payment creation: "
                + (paymentId != -1
                        ? "Successful. ID: " + paymentId
                        : "Failed"));

        if (paymentId == -1) {
            return;
        }

        // 2. Retrieve payment by ID
        Payment retrieved = paymentDAO.getPaymentById(paymentId);

        System.out.println("2. Retrieve payment: "
                + (retrieved != null ? "Successful" : "Failed"));

        if (retrieved != null) {
            System.out.println("   Amount: " + retrieved.getAmount());
            System.out.println("   Type: " + retrieved.getPaymentType());
        }

        // 3. Get payments by booking
        List<Payment> bookingPayments = paymentDAO.getPaymentsByBooking(bookingId);

        System.out.println("3. Booking payment count: "
                + bookingPayments.size());

        // 4. Update payment status
        boolean updated = paymentDAO.updatePaymentStatus(paymentId, "SUCCESS");

        System.out.println("4. Payment status update: "
                + (updated ? "Successful" : "Failed"));

        // 5. Get all payments
        List<Payment> allPayments = paymentDAO.getAllPayments();

        System.out.println("5. Total payment records: "
                + allPayments.size());

    }
}
