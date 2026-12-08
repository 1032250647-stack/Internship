<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Booking #${bookingView.booking.bookingId} — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p><a href="${pageContext.request.contextPath}/customer/bookings">&larr; Back to Bookings</a></p>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card" style="margin-bottom:1.25rem;">
    <div class="section-header" style="margin-top:0;">
        <h1>Booking #<c:out value="${bookingView.booking.bookingId}"/> — <c:out value="${bookingView.equipmentName}"/></h1>
        <span class="badge badge-info"><c:out value="${bookingView.booking.bookingStatus}"/></span>
    </div>
    <p class="equip-meta">
        Owner: <strong><c:out value="${bookingView.ownerName}"/></strong> &bull;
        Period: <c:out value="${bookingView.startDatetime}"/> to <c:out value="${bookingView.endDatetime}"/> &bull;
        Rental Amount: <strong>&#8377;<c:out value="${bookingView.booking.finalAmount}"/></strong>
    </p>

    <c:if test="${bookingView.booking.bookingStatus == 'CONFIRMED'}">
        <form action="${pageContext.request.contextPath}/customer/booking/cancel" method="post"
              data-confirm="Cancel this confirmed booking?">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
            <button type="submit" class="btn btn-danger btn-sm">Cancel Booking</button>
        </form>
    </c:if>
</div>

<div class="grid-2" style="margin-bottom:1.25rem;">
    <div class="card">
        <h2 style="margin-top:0;">Simulated Payments (Demo Only)</h2>
        <div class="alert alert-info" style="font-size:0.84rem;">
            Demo payment module — no real money is transferred. Online demo methods auto-confirm on the server; Cash starts as PENDING for owner/admin confirmation.
        </div>

        <c:if test="${(bookingView.booking.bookingStatus == 'CONFIRMED' or bookingView.booking.bookingStatus == 'ONGOING') and not rentalPaid}">
            <form action="${pageContext.request.contextPath}/customer/payment/simulate" method="post" style="margin-bottom:1rem;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                <input type="hidden" name="paymentType" value="RENTAL">
                <div class="form-group">
                    <label for="rentalMethod">Pay Rental Fee (&#8377;<c:out value="${bookingView.booking.finalAmount}"/>)</label>
                    <select id="rentalMethod" name="paymentMethod" class="form-control">
                        <option value="UPI">UPI (Demo)</option>
                        <option value="CARD">Card (Demo)</option>
                        <option value="NET_BANKING">Net Banking (Demo)</option>
                        <option value="CASH">Cash on Pickup</option>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary btn-sm">Record Demo Rental Payment</button>
            </form>
        </c:if>

        <c:if test="${deposit != null and deposit.depositStatus == 'PENDING' and (bookingView.booking.bookingStatus == 'CONFIRMED' or bookingView.booking.bookingStatus == 'ONGOING')}">
            <form action="${pageContext.request.contextPath}/customer/payment/simulate" method="post" style="margin-bottom:1rem;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                <input type="hidden" name="paymentType" value="DEPOSIT">
                <div class="form-group">
                    <label for="depositMethod">Pay Security Deposit (&#8377;<c:out value="${deposit.depositAmount}"/>)</label>
                    <select id="depositMethod" name="paymentMethod" class="form-control">
                        <option value="UPI">UPI (Demo)</option>
                        <option value="CARD">Card (Demo)</option>
                        <option value="NET_BANKING">Net Banking (Demo)</option>
                        <option value="CASH">Cash on Pickup</option>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary btn-sm">Record Demo Deposit Payment</button>
            </form>
        </c:if>

        <c:if test="${not empty payments}">
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>Type</th><th>Method</th><th>Amount</th><th>Status</th><th>Ref</th></tr></thead>
                    <tbody>
                        <c:forEach var="p" items="${payments}">
                            <tr>
                                <td><c:out value="${p.paymentType}"/></td>
                                <td><c:out value="${p.paymentMethod}"/></td>
                                <td>&#8377;<c:out value="${p.amount}"/></td>
                                <td><span class="badge ${p.paymentStatus == 'SUCCESS' ? 'badge-success' : 'badge-warning'}"><c:out value="${p.paymentStatus}"/></span></td>
                                <td style="font-size:0.8rem;"><c:out value="${p.transactionReference}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:if>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Security Deposit &amp; Condition Record</h2>
        <c:choose>
            <c:when test="${deposit == null}">
                <p class="equip-meta">No security deposit required for this booking.</p>
            </c:when>
            <c:otherwise>
                <p>
                    Deposit: <strong>&#8377;<c:out value="${deposit.depositAmount}"/></strong> &bull;
                    Status: <span class="badge badge-info"><c:out value="${deposit.depositStatus}"/></span><br>
                    Deducted: &#8377;<c:out value="${deposit.deductedAmount}"/> &bull;
                    Refunded: &#8377;<c:out value="${deposit.refundedAmount}"/>
                </p>
            </c:otherwise>
        </c:choose>

        <hr style="border:none;border-top:1px solid var(--border);margin:1rem 0;">

        <c:choose>
            <c:when test="${returnRecord == null}">
                <p class="equip-meta">Pickup condition has not been recorded by the owner yet.</p>
            </c:when>
            <c:otherwise>
                <p><strong>Pickup Condition:</strong> <c:out value="${returnRecord.conditionAtPickup}"/></p>
                <p class="equip-meta"><c:out value="${returnRecord.pickupNotes}"/></p>
                <c:if test="${not empty returnRecord.pickupPhotos}">
                    <p><img src="${pageContext.request.contextPath}/media/${returnRecord.pickupPhotos}" alt="Pickup photo" style="max-width:180px;border-radius:8px;"></p>
                </c:if>

                <c:if test="${not empty returnRecord.conditionAtReturn}">
                    <p><strong>Return Condition:</strong> <c:out value="${returnRecord.conditionAtReturn}"/>
                        &bull; Inspection: <span class="badge"><c:out value="${returnRecord.inspectionStatus}"/></span></p>
                    <p class="equip-meta"><c:out value="${returnRecord.returnNotes}"/></p>
                    <c:if test="${not empty returnRecord.returnPhotos}">
                        <p><img src="${pageContext.request.contextPath}/media/${returnRecord.returnPhotos}" alt="Return photo" style="max-width:180px;border-radius:8px;"></p>
                    </c:if>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Review Equipment</h2>
        <c:choose>
            <c:when test="${existingReview != null}">
                <p><strong>Your Rating:</strong> <c:out value="${existingReview.rating}"/> / 5</p>
                <p><c:out value="${existingReview.reviewComment}"/></p>
            </c:when>
            <c:when test="${bookingView.booking.bookingStatus == 'COMPLETED'}">
                <form action="${pageContext.request.contextPath}/customer/review/create" method="post">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                    <div class="form-group">
                        <label for="rating">Rating (1–5)</label>
                        <select id="rating" name="rating" class="form-control" required>
                            <option value="5">5 — Excellent</option>
                            <option value="4">4 — Good</option>
                            <option value="3">3 — Average</option>
                            <option value="2">2 — Poor</option>
                            <option value="1">1 — Very Poor</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="reviewComment">Comment</label>
                        <textarea id="reviewComment" name="reviewComment" class="form-control" placeholder="Share how the equipment performed..."></textarea>
                    </div>
                    <button type="submit" class="btn btn-primary btn-sm">Submit Review</button>
                </form>
            </c:when>
            <c:otherwise>
                <p class="equip-meta">You can leave a review once this booking is COMPLETED.</p>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Disputes</h2>
        <c:if test="${not empty disputes}">
            <c:forEach var="d" items="${disputes}">
                <div style="border-bottom:1px solid var(--border);padding:0.5rem 0;">
                    <strong><c:out value="${d.disputeType}"/></strong>
                    <span class="badge badge-warning"><c:out value="${d.disputeStatus}"/></span>
                    <p style="margin:0.25rem 0;"><c:out value="${d.description}"/></p>
                    <c:if test="${not empty d.adminRemarks}">
                        <p class="equip-meta">Admin Remarks: <c:out value="${d.adminRemarks}"/></p>
                    </c:if>
                </div>
            </c:forEach>
        </c:if>
        <p style="margin-top:0.75rem;">
            Need to report an issue with this booking?
            <a href="${pageContext.request.contextPath}/customer/disputes" class="btn btn-outline btn-sm">Open Dispute Form</a>
        </p>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
