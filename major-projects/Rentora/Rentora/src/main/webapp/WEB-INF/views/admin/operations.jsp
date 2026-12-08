<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Platform Operations — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Bookings, Payments, Deposits &amp; Returns</h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card" style="margin-bottom:1.25rem;">
    <h2 style="margin-top:0;">All Bookings</h2>
    <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>Booking</th><th>Equipment</th><th>Customer</th><th>Owner</th><th>Dates</th><th>Amount</th><th>Status</th></tr></thead>
            <tbody>
                <c:forEach var="b" items="${bookings}">
                    <tr>
                        <td>#<c:out value="${b.booking.bookingId}"/></td>
                        <td><c:out value="${b.equipmentName}"/></td>
                        <td><c:out value="${b.customerName}"/></td>
                        <td><c:out value="${b.ownerName}"/></td>
                        <td><c:out value="${b.startDatetime}"/> &rarr; <c:out value="${b.endDatetime}"/></td>
                        <td>&#8377;<c:out value="${b.booking.finalAmount}"/></td>
                        <td><span class="badge badge-info"><c:out value="${b.booking.bookingStatus}"/></span></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="grid-2" style="margin-bottom:1.25rem;">
    <div class="card">
        <h2 style="margin-top:0;">Payments</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>ID</th><th>Booking</th><th>Type</th><th>Method</th><th>Amount</th><th>Status</th><th></th></tr></thead>
                <tbody>
                    <c:forEach var="p" items="${payments}">
                        <tr>
                            <td>#<c:out value="${p.paymentId}"/></td>
                            <td>#<c:out value="${p.bookingId}"/></td>
                            <td><c:out value="${p.paymentType}"/></td>
                            <td><c:out value="${p.paymentMethod}"/></td>
                            <td>&#8377;<c:out value="${p.amount}"/></td>
                            <td><span class="badge ${p.paymentStatus == 'SUCCESS' ? 'badge-success' : 'badge-warning'}"><c:out value="${p.paymentStatus}"/></span></td>
                            <td>
                                <c:if test="${p.paymentStatus == 'PENDING'}">
                                    <form action="${pageContext.request.contextPath}/admin/payment/confirm" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="paymentId" value="${p.paymentId}">
                                        <button type="submit" class="btn btn-primary btn-sm">Confirm</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Security Deposits</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>ID</th><th>Booking</th><th>Amount</th><th>Deducted</th><th>Refunded</th><th>Status</th></tr></thead>
                <tbody>
                    <c:forEach var="d" items="${deposits}">
                        <tr>
                            <td>#<c:out value="${d.depositId}"/></td>
                            <td>#<c:out value="${d.bookingId}"/></td>
                            <td>&#8377;<c:out value="${d.depositAmount}"/></td>
                            <td>&#8377;<c:out value="${d.deductedAmount}"/></td>
                            <td>&#8377;<c:out value="${d.refundedAmount}"/></td>
                            <td><span class="badge badge-info"><c:out value="${d.depositStatus}"/></span></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<div class="card">
    <h2 style="margin-top:0;">Return Records &amp; Inspections</h2>
    <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>ID</th><th>Booking</th><th>Pickup</th><th>Return</th><th>Damage</th><th>Inspection</th><th>Admin Settle</th></tr></thead>
            <tbody>
                <c:forEach var="rr" items="${returnRecords}">
                    <tr>
                        <td>#<c:out value="${rr.returnId}"/></td>
                        <td>#<c:out value="${rr.bookingId}"/></td>
                        <td><c:out value="${rr.conditionAtPickup}"/></td>
                        <td><c:out value="${rr.conditionAtReturn != null ? rr.conditionAtReturn : 'Awaiting return'}"/></td>
                        <td><c:out value="${rr.damageReported}"/></td>
                        <td><span class="badge"><c:out value="${rr.inspectionStatus}"/></span></td>
                        <td>
                            <c:if test="${not empty rr.conditionAtReturn and rr.inspectionStatus == 'PENDING'}">
                                <form action="${pageContext.request.contextPath}/admin/booking/inspect" method="post" class="inline-actions">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="bookingId" value="${rr.bookingId}">
                                    <select name="inspectionStatus" class="form-control" style="width:auto;padding:0.25rem;font-size:0.82rem;">
                                        <option value="ACCEPTED">ACCEPTED</option>
                                        <option value="DAMAGE_REPORTED">DAMAGE_REPORTED</option>
                                    </select>
                                    <input type="number" name="deductedAmount" step="0.01" min="0" value="0.00" class="form-control" style="width:90px;padding:0.25rem;font-size:0.82rem;">
                                    <button type="submit" class="btn btn-primary btn-sm">Complete</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
