# Rentora — Equipment-Only Rental Marketplace

Rentora is a Java 21 / Jakarta EE 10 web marketplace where **equipment owners** list gear (cameras, audio, lighting, power tools, camping gear, sports kits, tech) and **customers** browse, check availability, submit rental requests, record simulated demo payments, and track pickup, return inspection, security deposits, reviews, and disputes.

---

## Tech Stack
- **Language & Build:** Java 21, Maven WAR (`Rentora.war`)
- **Web Layer:** Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0, jQuery 3.7.1, responsive CSS (`assets/css/rentora.css`)
- **Database:** MySQL 8 (`rentora` schema, 12 tables) via `mysql-connector-j` 9.4.0 (`PreparedStatement`)
- **Security:** BCrypt password hashing (`jbcrypt`), server-side session auth & role filters (`AuthFilter`, `RoleFilter`), CSRF token filter (`EncodingAndCsrfFilter`), session ID regeneration on login, secure image uploads outside web root (`UploadUtil` + `/media/*` servlet)
- **Server:** Apache Tomcat 10.1.x

---

## Architecture & Modules
- **`com.rentora.model`**: 12 domain models (`User`, `Category`, `Equipment`, `EquipmentImage`, `EquipmentAvailability`, `RentalRequest`, `Booking`, `Payment`, `Deposit`, `ReturnRecord`, `Review`, `Dispute`) + view DTOs (`EquipmentView`, `RentalRequestView`, `BookingView`, `DashboardStats`).
- **`com.rentora.dao`**: JDBC DAOs for all 12 entities using `DBConnection.openConnection()`.
- **`com.rentora.service`**:
  - `RentalService` — server-side price calculation, atomic request approval + booking/deposit creation, overlap checks (calendar blocks + active bookings), simulated payments, pickup/return handovers, inspection & deposit settlement with refund payment audit records, reviews, and disputes.
  - `AdminService` — platform moderation dashboard counts.
- **`com.rentora.filter`**: `EncodingAndCsrfFilter`, `AuthFilter`, `RoleFilter`.
- **`com.rentora.servlet`**: Public marketplace (`HomeServlet`, `CatalogueServlet`, `EquipmentDetailServlet`, `ImageServeServlet`), Auth (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ProfileServlet`), Customer (`CustomerDashboardServlet`, `CustomerRequestServlet`, `CustomerBookingServlet`, `CustomerPaymentServlet`, `CustomerReviewServlet`, `CustomerDisputeServlet`), Owner (`OwnerDashboardServlet`, `OwnerEquipmentServlet`, `OwnerImageServlet`, `OwnerAvailabilityServlet`, `OwnerRequestServlet`, `OwnerBookingServlet`), Admin (`AdminDashboardServlet`, `AdminUserServlet`, `AdminEquipmentServlet`, `AdminCategoryServlet`, `AdminOperationsServlet`).
- **`WEB-INF/views/`**: JSTL-escaped JSP views under `auth/`, `common/`, `equipment/`, `customer/`, `owner/`, `admin/`, `error/`.

---

## Configuration & Setup
1. **Database Configuration:**
   - Credentials are read from environment variables `RENTORA_DB_URL`, `RENTORA_DB_USER`, `RENTORA_DB_PASSWORD`, or from `src/main/resources/db.properties` (`db.url`, `db.username`, `db.password`).
   - Do not commit production credentials to Git.
   - Safe performance indexes are in `database/rentora_migration.sql` (does not drop or overwrite existing tables).
2. **Upload Storage:**
   - Uploaded equipment photos and evidence photos are stored outside the public web root (`RENTORA_UPLOAD_DIR`, or `${catalina.base}/rentora-uploads`, or `${user.home}/rentora-uploads`) and served via `/media/*`.
3. **Build WAR:**
   ```powershell
   mvn clean package
   ```
   Produces `target/Rentora.war`.
4. **Deploy to Tomcat 10.1:**
   Copy `target/Rentora.war` to `<tomcat>/webapps/Rentora.war`, start Tomcat, and open:
   - `http://localhost:8080/Rentora/`

---

## Demo Accounts (Local MySQL `rentora` DB)
- **Admin:** `admin@rentora.com` / `Admin@123`
- **Owner (Active):** `rahul@example.com` / `Rahul@123`
- **Customer (Active):** `priya@example.com` / `Priya@123`

---

## Known Limitations / Academic Scope
- Payments (`UPI`, `CARD`, `NET_BANKING`, `CASH`) are simulated demo records only; no live payment gateway is integrated.
- File uploads are stored on local disk rather than cloud object storage.
