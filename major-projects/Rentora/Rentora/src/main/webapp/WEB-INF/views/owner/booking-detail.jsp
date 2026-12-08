<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Booking #${bookingView.booking.bookingId} — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p><a href="${pageContext.request.contextPath}/owner/bookings">&larr; Back to Bookings</a></p>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card" style="margin-bottom:1.25rem;">
    <div class="section-header" style="margin-top:0;">
        <h1>Booking #<c:out value="${bookingView.booking.bookingId}"/> — <c:out value="${bookingView.equipmentName}"/></h1>
        <span class="badge badge-info"><c:out value="${bookingView.booking.bookingStatus}"/></span>
    </div>
    <p class="equip-meta">
        Customer: <strong><c:out value="${bookingView.customerName}"/></strong> (<c:out value="${bookingView.customerEmail}"/>) &bull;
        Dates: <c:out value="${bookingView.startDatetime}"/> to <c:out value="${bookingView.endDatetime}"/> &bull;
        Amount: <strong>&#8377;<c:out value="${bookingView.booking.finalAmount}"/></strong>
    </p>
    <c:if test="${bookingView.booking.bookingStatus == 'CONFIRMED'}">
        <form action="${pageContext.request.contextPath}/owner/booking/cancel" method="post"
              data-confirm="Cancel this confirmed booking?">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
            <button type="submit" class="btn btn-danger btn-sm">Cancel Booking</button>
        </form>
    </c:if>
</div>

<div class="grid-2" style="margin-bottom:1.25rem;">
    <div class="card">
        <h2 style="margin-top:0;">1. Pickup Handover</h2>
        <c:choose>
            <c:when test="${returnRecord == null and bookingView.booking.bookingStatus == 'CONFIRMED'}">
                <form action="${pageContext.request.contextPath}/owner/booking/pickup" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                    <div class="form-group">
                        <label for="conditionAtPickup">Condition at Pickup</label>
                        <select id="conditionAtPickup" name="conditionAtPickup" class="form-control" required>
                            <option value="NEW">NEW</option>
                            <option value="LIKE_NEW">LIKE_NEW</option>
                            <option value="GOOD">GOOD</option>
                            <option value="FAIR">FAIR</option>
                            <option value="DAMAGED">DAMAGED</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="pickupNotes">Handover Notes</label>
                        <textarea id="pickupNotes" name="pickupNotes" class="form-control" placeholder="Accessories verified, battery charged..."></textarea>
                    </div>
                    <div class="form-group">
                        <label for="pickupPhoto">Pickup Evidence Photo (optional)</label>
                        <input id="pickupPhoto" name="pickupPhoto" type="file" accept=".jpg,.jpeg,.png,.webp" class="form-control">
                    </div>
                    <button type="submit" class="btn btn-primary">Record Pickup &amp; Start Rental (ONGOING)</button>
                </form>
            </c:when>
            <c:when test="${returnRecord != null}">
                <p><strong>Condition at Pickup:</strong> <c:out value="${returnRecord.conditionAtPickup}"/></p>
                <p class="equip-meta"><c:out value="${returnRecord.pickupNotes}"/></p>
                <c:if test="${not empty returnRecord.pickupPhotos}">
                    <img src="${pageContext.request.contextPath}/media/${returnRecord.pickupPhotos}" alt="Pickup photo" style="max-width:200px;border-radius:8px;">
                </c:if>
            </c:when>
            <c:otherwise>
                <p class="equip-meta">Pickup not applicable for current status (<c:out value="${bookingView.booking.bookingStatus}"/>).</p>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">2. Return &amp; Inspection</h2>
        <c:choose>
            <c:when test="${returnRecord != null and empty returnRecord.conditionAtReturn and bookingView.booking.bookingStatus == 'ONGOING'}">
                <form action="${pageContext.request.contextPath}/owner/booking/return" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                    <div class="form-group">
                        <label for="conditionAtReturn">Condition at Return</label>
                        <select id="conditionAtReturn" name="conditionAtReturn" class="form-control" required>
                            <option value="LIKE_NEW">LIKE_NEW</option>
                            <option value="GOOD">GOOD</option>
                            <option value="FAIR">FAIR</option>
                            <option value="DAMAGED">DAMAGED</option>
                            <option value="NEW">NEW</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="returnNotes">Return Notes</label>
                        <textarea id="returnNotes" name="returnNotes" class="form-control" placeholder="Note any scratches, missing parts, or clean return..."></textarea>
                    </div>
                    <div class="form-group" style="flex-direction:row;align-items:center;gap:0.5rem;">
                        <input id="damageReported" name="damageReported" type="checkbox">
                        <label for="damageReported" style="margin:0;">Damage Reported</label>
                    </div>
                    <div class="form-group">
                        <label for="returnPhoto">Return Evidence Photo (optional)</label>
                        <input id="returnPhoto" name="returnPhoto" type="file" accept=".jpg,.jpeg,.png,.webp" class="form-control">
                    </div>
                    <button type="submit" class="btn btn-primary">Record Equipment Return</button>
                </form>
            </c:when>
            <c:when test="${returnRecord != null and not empty returnRecord.conditionAtReturn}">
                <p><strong>Return Condition:</strong> <c:out value="${returnRecord.conditionAtReturn}"/>
                    &bull; Damage: <strong><c:out value="${returnRecord.damageReported}"/></strong>
                    &bull; Inspection: <span class="badge"><c:out value="${returnRecord.inspectionStatus}"/></span></p>
                <p class="equip-meta"><c:out value="${returnRecord.returnNotes}"/></p>
                <c:if test="${not empty returnRecord.returnPhotos}">
                    <p><img src="${pageContext.request.contextPath}/media/${returnRecord.returnPhotos}" alt="Return photo" style="max-width:200px;border-radius:8px;"></p>
                </c:if>

                <c:if test="${bookingView.booking.bookingStatus == 'ONGOING'}">
                    <hr style="border:none;border-top:1px solid var(--border);margin:1rem 0;">
                    <h3>Complete Inspection &amp; Settle Deposit</h3>
                    <form action="${pageContext.request.contextPath}/owner/booking/inspect" method="post">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                        <div class="form-group">
                            <label for="inspectionStatus">Inspection Decision</label>
                            <select id="inspectionStatus" name="inspectionStatus" class="form-control" required>
                                <option value="ACCEPTED">ACCEPTED (Return OK)</option>
                                <option value="DAMAGE_REPORTED">DAMAGE_REPORTED</option>
                            </select>
                        </div>
                        <c:if test="${deposit != null and deposit.depositStatus == 'HELD'}">
                            <div class="form-group">
                                <label for="deductedAmount">Damage Deduction from Held Deposit (Max &#8377;<c:out value="${deposit.depositAmount}"/>)</label>
                                <input id="deductedAmount" name="deductedAmount" type="number" step="0.01" min="0" max="${deposit.depositAmount}" value="0.00" class="form-control">
                            </div>
                        </c:if>
                        <button type="submit" class="btn btn-primary">Finalize &amp; Mark Booking COMPLETED</button>
                    </form>
                </c:if>
            </c:when>
            <c:otherwise>
                <p class="equip-meta">Record pickup first before recording return.</p>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Payments</h2>
        <c:choose>
            <c:when test="${empty payments}">
                <p class="equip-meta">No payments recorded yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Type</th><th>Method</th><th>Amount</th><th>Status</th><th>Action</th></tr></thead>
                        <tbody>
                            <c:forEach var="p" items="${payments}">
                                <tr>
                                    <td><c:out value="${p.paymentType}"/></td>
                                    <td><c:out value="${p.paymentMethod}"/></td>
                                    <td>&#8377;<c:out value="${p.amount}"/></td>
                                    <td><span class="badge ${p.paymentStatus == 'SUCCESS' ? 'badge-success' : 'badge-warning'}"><c:out value="${p.paymentStatus}"/></span></td>
                                    <td>
                                        <c:if test="${p.paymentStatus == 'PENDING' and p.paymentMethod == 'CASH'}">
                                            <form action="${pageContext.request.contextPath}/owner/booking/confirm-cash" method="post">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="bookingId" value="${bookingView.booking.bookingId}">
                                                <input type="hidden" name="paymentId" value="${p.paymentId}">
                                                <button type="submit" class="btn btn-primary btn-sm">Confirm Cash</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Deposit Status</h2>
        <c:choose>
            <c:when test="${deposit == null}">
                <p class="equip-meta">No security deposit for this booking.</p>
            </c:when>
            <c:otherwise>
                <p>
                    Amount: <strong>&#8377;<c:out value="${deposit.depositAmount}"/></strong><br>
                    Status: <span class="badge badge-info"><c:out value="${deposit.depositStatus}"/></span><br>
                    Deducted: &#8377;<c:out value="${deposit.deductedAmount}"/> &bull;
                    Refunded: &#8377;<c:out value="${deposit.refundedAmount}"/>
                </p>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
