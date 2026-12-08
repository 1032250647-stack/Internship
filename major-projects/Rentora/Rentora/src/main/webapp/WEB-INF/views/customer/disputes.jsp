<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Disputes — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Disputes &amp; Resolution</h1>
</div>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Raise a Dispute</h2>
        <c:choose>
            <c:when test="${empty bookings}">
                <p class="equip-meta">You need at least one booking before raising a dispute.</p>
            </c:when>
            <c:otherwise>
                <form action="${pageContext.request.contextPath}/customer/dispute/create" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <div class="form-group">
                        <label for="bookingId">Booking</label>
                        <select id="bookingId" name="bookingId" class="form-control" required>
                            <c:forEach var="b" items="${bookings}">
                                <option value="${b.booking.bookingId}">
                                    Booking #<c:out value="${b.booking.bookingId}"/> — <c:out value="${b.equipmentName}"/> (<c:out value="${b.booking.bookingStatus}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="disputeType">Dispute Type</label>
                        <select id="disputeType" name="disputeType" class="form-control" required>
                            <option value="EQUIPMENT_DAMAGE">Equipment Damage / Defect</option>
                            <option value="DEPOSIT_ISSUE">Security Deposit Issue</option>
                            <option value="LATE_RETURN">Late Return</option>
                            <option value="MISSING_EQUIPMENT">Missing Equipment / Accessories</option>
                            <option value="OTHER">Other</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" class="form-control" required placeholder="Describe the issue clearly..."></textarea>
                    </div>
                    <div class="form-group">
                        <label for="evidencePhoto">Evidence Photo (optional, JPG/PNG/WEBP, max 5 MB)</label>
                        <input id="evidencePhoto" name="evidencePhoto" type="file" accept=".jpg,.jpeg,.png,.webp" class="form-control">
                    </div>
                    <button type="submit" class="btn btn-primary">Submit Dispute</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">My Submitted Disputes</h2>
        <c:choose>
            <c:when test="${empty disputes}">
                <p class="equip-meta">No disputes submitted.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>#</th><th>Booking</th><th>Type</th><th>Status</th><th>Details</th></tr></thead>
                        <tbody>
                            <c:forEach var="d" items="${disputes}">
                                <tr>
                                    <td>#<c:out value="${d.disputeId}"/></td>
                                    <td>#<c:out value="${d.bookingId}"/></td>
                                    <td><c:out value="${d.disputeType}"/></td>
                                    <td><span class="badge badge-warning"><c:out value="${d.disputeStatus}"/></span></td>
                                    <td>
                                        <c:out value="${d.description}"/>
                                        <c:if test="${not empty d.adminRemarks}">
                                            <div class="equip-meta">Admin: <c:out value="${d.adminRemarks}"/></div>
                                        </c:if>
                                        <c:if test="${not empty d.evidencePhotos}">
                                            <div><a href="${pageContext.request.contextPath}/media/${d.evidencePhotos}" target="_blank">View Evidence</a></div>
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
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
