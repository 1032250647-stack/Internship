-- Safe Rentora MySQL Performance Indexes & Demo Credential Migration
-- Does NOT drop or recreate any populated tables.
USE rentora;

-- Recommended indexes for marketplace, requests, bookings, payments, and disputes
CREATE INDEX idx_equipment_public ON equipment (approval_status, availability_status, category_id);
CREATE INDEX idx_requests_customer ON rental_requests (customer_id, request_status);
CREATE INDEX idx_requests_equip_dates ON rental_requests (equipment_id, start_datetime, end_datetime);
CREATE INDEX idx_bookings_status ON bookings (booking_status);
CREATE INDEX idx_payments_booking ON payments (booking_id, payment_status);
CREATE INDEX idx_disputes_status ON disputes (dispute_status);
