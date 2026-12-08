
package com.rentora.util;

import com.rentora.dao.DepositDAO;
import com.rentora.model.Deposit;

import java.math.BigDecimal;
import java.util.List;

public class TestDepositDAO {

    public static void main(String[] args) {

        DepositDAO depositDAO = new DepositDAO();

        // Change these IDs if your records have different IDs
        int bookingId = 1;
        int paymentId = 1;

        // 1. Create a security deposit
        Deposit deposit = new Deposit();

        deposit.setBookingId(bookingId);
        deposit.setPaymentId(paymentId);
        deposit.setDepositAmount(new BigDecimal("3000.00"));

        int depositId = depositDAO.createDeposit(deposit);

        System.out.println("1. Deposit creation: "
                + (depositId != -1
                        ? "Successful. ID: " + depositId
                        : "Failed"));

        if (depositId == -1) {
            return;
        }

        // 2. Retrieve deposit by ID
        Deposit retrieved = depositDAO.getDepositById(depositId);

        System.out.println("2. Retrieve deposit: "
                + (retrieved != null ? "Successful" : "Failed"));

        if (retrieved != null) {
            System.out.println("   Deposit amount: "
                    + retrieved.getDepositAmount());
        }

        // 3. Retrieve deposit by booking ID
        Deposit bookingDeposit = depositDAO.getDepositByBooking(bookingId);

        System.out.println("3. Retrieve by booking: "
                + (bookingDeposit != null ? "Successful" : "Failed"));

        // 4. Mark deposit as HELD
        boolean held = depositDAO.updateDepositStatus(depositId, "HELD");

        System.out.println("4. Deposit status update: "
                + (held ? "Successful" : "Failed"));

        // 5. Deduct damage amount and calculate refund
        boolean settled = depositDAO.settleDeposit(
                depositId, new BigDecimal("500.00"));

        System.out.println("5. Deposit settlement: "
                + (settled ? "Successful" : "Failed"));

        // 6. Verify final deposit details
        Deposit finalDeposit = depositDAO.getDepositById(depositId);

        if (finalDeposit != null) {
            System.out.println("6. Final deposit details:");
            System.out.println("   Deducted: "
                    + finalDeposit.getDeductedAmount());
            System.out.println("   Refunded: "
                    + finalDeposit.getRefundedAmount());
            System.out.println("   Status: "
                    + finalDeposit.getDepositStatus());
        }

        // 7. Get all deposits
        List<Deposit> allDeposits = depositDAO.getAllDeposits();

        System.out.println("7. Total deposit records: "
                + allDeposits.size());
    }
}
