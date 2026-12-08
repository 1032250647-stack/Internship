package com.rentora.service;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DepositDAO;
import com.rentora.dao.EquipmentAvailabilityDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.dao.PaymentDAO;
import com.rentora.dao.RentalRequestDAO;
import com.rentora.dao.ReturnRecordDAO;
import com.rentora.dao.ReviewDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.dao.UserDAO;
import com.rentora.model.BookingView;
import com.rentora.model.Deposit;
import com.rentora.model.Dispute;
import com.rentora.model.Equipment;
import com.rentora.model.Payment;
import com.rentora.model.RentalRequest;
import com.rentora.model.ReturnRecord;
import com.rentora.model.Review;
import com.rentora.model.User;
import com.rentora.util.DBConnection;
import com.rentora.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public class RentalService {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final UserDAO userDAO = new UserDAO();
    private final EquipmentAvailabilityDAO availabilityDAO = new EquipmentAvailabilityDAO();
    private final RentalRequestDAO requestDAO = new RentalRequestDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DepositDAO depositDAO = new DepositDAO();
    private final ReturnRecordDAO returnRecordDAO = new ReturnRecordDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();

    public int submitRentalRequest(int customerId, int equipmentId, Timestamp start, Timestamp end)
            throws SQLException {
        if (start == null || end == null || !end.after(start)) {
            throw new IllegalArgumentException("End date/time must be after start date/time.");
        }
        Equipment eq = equipmentDAO.getEquipmentById(equipmentId);
        if (eq == null) {
            throw new IllegalArgumentException("Equipment listing not found.");
        }
        if (!"APPROVED".equals(eq.getApprovalStatus()) || !"AVAILABLE".equals(eq.getAvailabilityStatus())) {
            throw new IllegalStateException("This equipment is currently not available for rent.");
        }
        if (eq.getOwnerId() == customerId) {
            throw new IllegalArgumentException("You cannot rent your own equipment.");
        }
        User owner = userDAO.getUserById(eq.getOwnerId());
        if (owner == null || !"ACTIVE".equals(owner.getAccountStatus())) {
            throw new IllegalStateException("The owner account for this listing is not active.");
        }
        if (!availabilityDAO.isEquipmentAvailable(equipmentId, start, end)) {
            throw new IllegalStateException("Selected dates overlap an existing booking or maintenance/blocked period.");
        }

        BigDecimal totalAmount = ValidationUtil.calculateRentalTotal(
                eq.getRentalPrice(), eq.getPriceUnit(), start, end);
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unable to calculate a valid rental total for the selected period.");
        }

        RentalRequest req = new RentalRequest();
        req.setCustomerId(customerId);
        req.setEquipmentId(equipmentId);
        req.setStartDatetime(start);
        req.setEndDatetime(end);
        req.setTotalAmount(totalAmount);

        int requestId = requestDAO.createRentalRequest(req);
        if (requestId <= 0) {
            throw new SQLException("Failed to create rental request.");
        }
        return requestId;
    }

    /**
     * Atomically approves a pending request (re-checking calendar + active bookings under lock),
     * creates the Booking, and creates a pending Deposit record if security_deposit > 0.
     */
    public int approveRequestAndCreateBooking(int requestId, int ownerId) throws SQLException {
        String lockSql = "SELECT rr.request_id, rr.equipment_id, rr.start_datetime, rr.end_datetime, " +
                "rr.total_amount, rr.request_status, e.owner_id, e.security_deposit, e.approval_status " +
                "FROM rental_requests rr " +
                "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
                "WHERE rr.request_id = ? FOR UPDATE";

        String approveReqSql = "UPDATE rental_requests SET request_status = 'APPROVED' " +
                "WHERE request_id = ? AND request_status = 'PENDING'";

        String insertBookingSql = "INSERT INTO bookings (request_id, booking_status, final_amount) " +
                "VALUES (?, 'CONFIRMED', ?)";

        String insertDepositSql = "INSERT INTO deposits " +
                "(booking_id, payment_id, deposit_amount, deducted_amount, refunded_amount, deposit_status) " +
                "VALUES (?, NULL, ?, 0, 0, 'PENDING')";

        try (Connection conn = DBConnection.openConnection()) {
            conn.setAutoCommit(false);
            try {
                int equipmentId;
                Timestamp start;
                Timestamp end;
                BigDecimal totalAmount;
                BigDecimal securityDeposit;

                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setInt(1, requestId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Rental request not found.");
                        }
                        if (rs.getInt("owner_id") != ownerId) {
                            throw new SecurityException("You are not authorized to approve this request.");
                        }
                        if (!"PENDING".equals(rs.getString("request_status"))) {
                            throw new IllegalStateException("Only PENDING requests can be approved.");
                        }
                        if (!"APPROVED".equals(rs.getString("approval_status"))) {
                            throw new IllegalStateException("Equipment listing is not approved.");
                        }
                        equipmentId = rs.getInt("equipment_id");
                        start = rs.getTimestamp("start_datetime");
                        end = rs.getTimestamp("end_datetime");
                        totalAmount = rs.getBigDecimal("total_amount");
                        securityDeposit = rs.getBigDecimal("security_deposit");
                    }
                }

                if (!availabilityDAO.isEquipmentAvailable(conn, equipmentId, start, end)) {
                    throw new IllegalStateException("Equipment is no longer available for these dates (overlap detected).");
                }

                try (PreparedStatement ps = conn.prepareStatement(approveReqSql)) {
                    ps.setInt(1, requestId);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Request could not be updated.");
                    }
                }

                int bookingId;
                try (PreparedStatement ps = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, requestId);
                    ps.setBigDecimal(2, totalAmount);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated booking ID.");
                        }
                        bookingId = keys.getInt(1);
                    }
                }

                if (securityDeposit != null && securityDeposit.compareTo(BigDecimal.ZERO) > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(insertDepositSql)) {
                        ps.setInt(1, bookingId);
                        ps.setBigDecimal(2, securityDeposit);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return bookingId;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException se) throw se;
                if (e instanceof RuntimeException re) throw re;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Records a clearly labeled demo/simulated payment. Amount and status are determined server-side;
     * customer cannot submit arbitrary amounts or directly force SUCCESS on cash payments.
     */
    public int recordSimulatedPayment(int bookingId, int customerId, String paymentType, String paymentMethod)
            throws SQLException {
        if (!"RENTAL".equals(paymentType) && !"DEPOSIT".equals(paymentType)) {
            throw new IllegalArgumentException("Invalid payment type.");
        }
        if (!"UPI".equals(paymentMethod) && !"CARD".equals(paymentMethod)
                && !"NET_BANKING".equals(paymentMethod) && !"CASH".equals(paymentMethod)) {
            throw new IllegalArgumentException("Invalid payment method.");
        }

        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getCustomerId() != customerId) {
            throw new SecurityException("Booking not found for this customer.");
        }
        String bStatus = bv.getBooking().getBookingStatus();
        if (!"CONFIRMED".equals(bStatus) && !"ONGOING".equals(bStatus)) {
            throw new IllegalStateException("Payments can only be recorded for CONFIRMED or ONGOING bookings.");
        }

        List<Payment> existing = paymentDAO.getPaymentsByBooking(bookingId);
        for (Payment p : existing) {
            if (paymentType.equals(p.getPaymentType()) && "SUCCESS".equals(p.getPaymentStatus())) {
                throw new IllegalStateException(paymentType + " payment has already been completed for this booking.");
            }
        }

        BigDecimal amount;
        Deposit deposit = null;
        if ("RENTAL".equals(paymentType)) {
            amount = bv.getBooking().getFinalAmount();
        } else {
            deposit = depositDAO.getDepositByBooking(bookingId);
            if (deposit == null || !"PENDING".equals(deposit.getDepositStatus())) {
                throw new IllegalStateException("No pending security deposit exists for this booking.");
            }
            amount = deposit.getDepositAmount();
        }

        // Server-side simulated gateway decision: CASH starts PENDING (requires owner/admin confirmation),
        // simulated online methods (UPI/CARD/NET_BANKING) record a demo confirmation reference.
        String serverStatus = "CASH".equals(paymentMethod) ? "PENDING" : "SUCCESS";
        String txnRef = "DEMO-" + paymentType + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String insertPaySql = "INSERT INTO payments " +
                "(booking_id, payment_type, amount, payment_method, payment_status, transaction_reference) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        String holdDepositSql = "UPDATE deposits SET payment_id = ?, deposit_status = 'HELD' " +
                "WHERE deposit_id = ? AND deposit_status = 'PENDING'";

        try (Connection conn = DBConnection.openConnection()) {
            conn.setAutoCommit(false);
            try {
                int paymentId;
                try (PreparedStatement ps = conn.prepareStatement(insertPaySql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, bookingId);
                    ps.setString(2, paymentType);
                    ps.setBigDecimal(3, amount);
                    ps.setString(4, paymentMethod);
                    ps.setString(5, serverStatus);
                    ps.setString(6, txnRef);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Failed to save payment.");
                        }
                        paymentId = rs.getInt(1);
                    }
                }

                if ("DEPOSIT".equals(paymentType) && "SUCCESS".equals(serverStatus) && deposit != null) {
                    try (PreparedStatement ps = conn.prepareStatement(holdDepositSql)) {
                        ps.setInt(1, paymentId);
                        ps.setInt(2, deposit.getDepositId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                return paymentId;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException se) throw se;
                if (e instanceof RuntimeException re) throw re;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean confirmCashPayment(int paymentId) throws SQLException {
        Payment p = paymentDAO.getPaymentById(paymentId);
        if (p == null || !"PENDING".equals(p.getPaymentStatus())) {
            return false;
        }
        try (Connection conn = DBConnection.openConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE payments SET payment_status = 'SUCCESS' WHERE payment_id = ? AND payment_status = 'PENDING'")) {
                    ps.setInt(1, paymentId);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }
                if ("DEPOSIT".equals(p.getPaymentType())) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE deposits SET payment_id = ?, deposit_status = 'HELD' WHERE booking_id = ? AND deposit_status = 'PENDING'")) {
                        ps.setInt(1, paymentId);
                        ps.setInt(2, p.getBookingId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void recordPickup(int bookingId, int ownerId, String conditionAtPickup, String notes, String photoPath)
            throws SQLException {
        if (!"NEW".equals(conditionAtPickup) && !"LIKE_NEW".equals(conditionAtPickup)
                && !"GOOD".equals(conditionAtPickup) && !"FAIR".equals(conditionAtPickup)
                && !"DAMAGED".equals(conditionAtPickup)) {
            throw new IllegalArgumentException("Invalid pickup condition.");
        }
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getOwnerId() != ownerId) {
            throw new SecurityException("Unauthorized booking access.");
        }
        if (!"CONFIRMED".equals(bv.getBooking().getBookingStatus())) {
            throw new IllegalStateException("Pickup can only be recorded for CONFIRMED bookings.");
        }
        if (returnRecordDAO.getReturnRecordByBooking(bookingId) != null) {
            throw new IllegalStateException("Pickup record already exists for this booking.");
        }

        try (Connection conn = DBConnection.openConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO return_records (booking_id, condition_at_pickup, pickup_notes, pickup_photos, inspection_status) " +
                                "VALUES (?, ?, ?, ?, 'PENDING')")) {
                    ps.setInt(1, bookingId);
                    ps.setString(2, conditionAtPickup);
                    ps.setString(3, notes);
                    ps.setString(4, photoPath);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET booking_status = 'ONGOING', actual_pickup_datetime = ? " +
                                "WHERE booking_id = ? AND booking_status = 'CONFIRMED'")) {
                    ps.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
                    ps.setInt(2, bookingId);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Could not transition booking to ONGOING.");
                    }
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException se) throw se;
                if (e instanceof RuntimeException re) throw re;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void recordReturn(int bookingId, int ownerId, String conditionAtReturn, String returnNotes,
                             String returnPhotoPath, boolean damageReported) throws SQLException {
        if (!"NEW".equals(conditionAtReturn) && !"LIKE_NEW".equals(conditionAtReturn)
                && !"GOOD".equals(conditionAtReturn) && !"FAIR".equals(conditionAtReturn)
                && !"DAMAGED".equals(conditionAtReturn)) {
            throw new IllegalArgumentException("Invalid return condition.");
        }
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getOwnerId() != ownerId) {
            throw new SecurityException("Unauthorized booking access.");
        }
        if (!"ONGOING".equals(bv.getBooking().getBookingStatus())) {
            throw new IllegalStateException("Return can only be recorded for ONGOING bookings.");
        }
        ReturnRecord existing = returnRecordDAO.getReturnRecordByBooking(bookingId);
        if (existing == null || existing.getConditionAtReturn() != null) {
            throw new IllegalStateException("Return condition was already recorded or pickup is missing.");
        }

        String inspectionStatus = damageReported ? "DAMAGE_REPORTED" : "PENDING";
        Timestamp now = new Timestamp(System.currentTimeMillis());

        try (Connection conn = DBConnection.openConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE return_records SET condition_at_return = ?, return_notes = ?, " +
                                "return_photos = ?, damage_reported = ?, returned_at = ?, inspection_status = ? " +
                                "WHERE booking_id = ? AND condition_at_return IS NULL")) {
                    ps.setString(1, conditionAtReturn);
                    ps.setString(2, returnNotes);
                    ps.setString(3, returnPhotoPath);
                    ps.setBoolean(4, damageReported);
                    ps.setTimestamp(5, now);
                    ps.setString(6, inspectionStatus);
                    ps.setInt(7, bookingId);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Could not record return condition.");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET actual_return_datetime = ? WHERE booking_id = ?")) {
                    ps.setTimestamp(1, now);
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException se) throw se;
                if (e instanceof RuntimeException re) throw re;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Completes return inspection, settles any HELD security deposit, creates an auditable REFUND
     * payment record when refunded > 0, and transitions booking ONGOING -> COMPLETED.
     */
    public void completeInspectionAndSettle(int bookingId, int actorUserId, boolean isAdmin,
                                            String inspectionStatus, BigDecimal deductedAmount) throws SQLException {
        if (!"ACCEPTED".equals(inspectionStatus) && !"DAMAGE_REPORTED".equals(inspectionStatus)) {
            throw new IllegalArgumentException("Invalid inspection status.");
        }
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || (!isAdmin && bv.getOwnerId() != actorUserId)) {
            throw new SecurityException("Not authorized to inspect this booking.");
        }
        if (!"ONGOING".equals(bv.getBooking().getBookingStatus())) {
            throw new IllegalStateException("Only ONGOING bookings can be completed.");
        }
        ReturnRecord record = returnRecordDAO.getReturnRecordByBooking(bookingId);
        if (record == null || record.getConditionAtReturn() == null) {
            throw new IllegalStateException("Return condition must be recorded before completing inspection.");
        }

        BigDecimal safeDeduction = deductedAmount == null ? BigDecimal.ZERO : deductedAmount;
        if (safeDeduction.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Deducted amount cannot be negative.");
        }

        try (Connection conn = DBConnection.openConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE return_records SET inspection_status = ? WHERE booking_id = ?")) {
                    ps.setString(1, inspectionStatus);
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }

                Deposit deposit = depositDAO.getDepositByBooking(bookingId);
                if (deposit != null && "HELD".equals(deposit.getDepositStatus())) {
                    if (safeDeduction.compareTo(deposit.getDepositAmount()) > 0) {
                        throw new IllegalArgumentException("Deducted amount cannot exceed deposit amount.");
                    }
                    BigDecimal refunded = deposit.getDepositAmount().subtract(safeDeduction);
                    String newDepositStatus = safeDeduction.compareTo(deposit.getDepositAmount()) == 0
                            ? "FORFEITED"
                            : (safeDeduction.compareTo(BigDecimal.ZERO) > 0 ? "PARTIALLY_REFUNDED" : "REFUNDED");

                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE deposits SET deducted_amount = ?, refunded_amount = ?, deposit_status = ?, updated_at = NOW() " +
                                    "WHERE deposit_id = ? AND deposit_status = 'HELD'")) {
                        ps.setBigDecimal(1, safeDeduction);
                        ps.setBigDecimal(2, refunded);
                        ps.setString(3, newDepositStatus);
                        ps.setInt(4, deposit.getDepositId());
                        ps.executeUpdate();
                    }

                    if (refunded.compareTo(BigDecimal.ZERO) > 0) {
                        String ref = "DEMO-REFUND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                        try (PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO payments (booking_id, payment_type, amount, payment_method, payment_status, transaction_reference) " +
                                        "VALUES (?, 'REFUND', ?, 'UPI', 'SUCCESS', ?)")) {
                            ps.setInt(1, bookingId);
                            ps.setBigDecimal(2, refunded);
                            ps.setString(3, ref);
                            ps.executeUpdate();
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE bookings SET booking_status = 'COMPLETED' WHERE booking_id = ? AND booking_status = 'ONGOING'")) {
                    ps.setInt(1, bookingId);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Booking could not be marked COMPLETED.");
                    }
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException se) throw se;
                if (e instanceof RuntimeException re) throw re;
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean cancelConfirmedBooking(int bookingId, int actorUserId, boolean isAdmin) throws SQLException {
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null) {
            throw new IllegalArgumentException("Booking not found.");
        }
        if (!isAdmin && bv.getCustomerId() != actorUserId && bv.getOwnerId() != actorUserId) {
            throw new SecurityException("Unauthorized to cancel this booking.");
        }
        if (!"CONFIRMED".equals(bv.getBooking().getBookingStatus())) {
            throw new IllegalStateException("Only CONFIRMED bookings (before pickup) can be cancelled.");
        }
        return bookingDAO.updateBookingStatus(bookingId, "CANCELLED");
    }

    public int submitReview(int bookingId, int customerId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getCustomerId() != customerId) {
            throw new SecurityException("Only the customer of this booking can review it.");
        }
        if (!"COMPLETED".equals(bv.getBooking().getBookingStatus())) {
            throw new IllegalStateException("Reviews can only be submitted for COMPLETED bookings.");
        }
        if (reviewDAO.getReviewByBooking(bookingId) != null) {
            throw new IllegalStateException("You have already reviewed this booking.");
        }

        Review review = new Review();
        review.setBookingId(bookingId);
        review.setCustomerId(customerId);
        review.setEquipmentId(bv.getEquipmentId());
        review.setRating(rating);
        review.setReviewComment(comment);

        int id = reviewDAO.addReview(review);
        if (id <= 0) {
            throw new IllegalStateException("Failed to save review.");
        }
        return id;
    }

    public int submitDispute(int bookingId, int reporterUserId, String disputeType,
                             String description, String evidencePhotoPath) {
        if (!"EQUIPMENT_DAMAGE".equals(disputeType) && !"LATE_RETURN".equals(disputeType)
                && !"MISSING_EQUIPMENT".equals(disputeType) && !"DEPOSIT_ISSUE".equals(disputeType)
                && !"OTHER".equals(disputeType)) {
            throw new IllegalArgumentException("Invalid dispute type.");
        }
        if (ValidationUtil.isBlank(description)) {
            throw new IllegalArgumentException("Dispute description is required.");
        }
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || (bv.getCustomerId() != reporterUserId && bv.getOwnerId() != reporterUserId)) {
            throw new SecurityException("Only booking participants can raise a dispute.");
        }

        Dispute dispute = new Dispute();
        dispute.setBookingId(bookingId);
        dispute.setReportedBy(reporterUserId);
        dispute.setDisputeType(disputeType);
        dispute.setDescription(description.trim());
        dispute.setEvidencePhotos(evidencePhotoPath);

        int id = disputeDAO.createDispute(dispute);
        if (id <= 0) {
            throw new IllegalStateException("Failed to submit dispute.");
        }
        return id;
    }
}
