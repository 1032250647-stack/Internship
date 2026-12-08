package com.rentora.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{7,15}$");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    public static final String CSRF_SESSION_KEY = "csrfToken";

    private ValidationUtil() {
    }

    public static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }

    public static String trimOrNull(String val) {
        if (val == null) {
            return null;
        }
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static Integer parsePositiveInt(String val) {
        if (isBlank(val)) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(val.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal parseNonNegativeDecimal(String val) {
        if (isBlank(val)) {
            return null;
        }
        try {
            BigDecimal bd = new BigDecimal(val.trim()).setScale(2, RoundingMode.HALF_UP);
            return bd.compareTo(BigDecimal.ZERO) >= 0 ? bd : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal parsePositiveDecimal(String val) {
        BigDecimal bd = parseNonNegativeDecimal(val);
        return (bd != null && bd.compareTo(BigDecimal.ZERO) > 0) ? bd : null;
    }

    /**
     * Parses HTML5 datetime-local ("yyyy-MM-dd'T'HH:mm" or with seconds) or JDBC timestamp string.
     */
    public static Timestamp parseDateTimeLocal(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        String trimmed = raw.trim();
        DateTimeFormatter[] formatters = new DateTimeFormatter[]{
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        };
        for (DateTimeFormatter fmt : formatters) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(trimmed, fmt);
                return Timestamp.valueOf(ldt);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    /**
     * Server-side rental price calculation based on equipment price, unit (HOUR/DAY/WEEK), and duration.
     */
    public static BigDecimal calculateRentalTotal(BigDecimal unitPrice, String priceUnit,
                                                  Timestamp start, Timestamp end) {
        if (unitPrice == null || start == null || end == null || !end.after(start)) {
            return null;
        }
        long minutes = Duration.between(start.toInstant(), end.toInstant()).toMinutes();
        if (minutes <= 0) {
            return null;
        }
        long units;
        String unit = priceUnit == null ? "DAY" : priceUnit.trim().toUpperCase();
        switch (unit) {
            case "HOUR":
                units = (minutes + 59) / 60;
                break;
            case "WEEK":
                long weekMinutes = 7L * 24L * 60L;
                units = (minutes + weekMinutes - 1) / weekMinutes;
                break;
            case "DAY":
            default:
                long dayMinutes = 24L * 60L;
                units = (minutes + dayMinutes - 1) / dayMinutes;
                break;
        }
        if (units < 1) {
            units = 1;
        }
        return unitPrice.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
    }

    public static String ensureCsrfToken(HttpSession session) {
        Object existing = session.getAttribute(CSRF_SESSION_KEY);
        if (existing instanceof String s && !s.isEmpty()) {
            return s;
        }
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(CSRF_SESSION_KEY, token);
        return token;
    }

    public static boolean isValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expected = session.getAttribute(CSRF_SESSION_KEY);
        String actual = request.getParameter("csrfToken");
        return expected instanceof String s && !s.isEmpty() && s.equals(actual);
    }
}
