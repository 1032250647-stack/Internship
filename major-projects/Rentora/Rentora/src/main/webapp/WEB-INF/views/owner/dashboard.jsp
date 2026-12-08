<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Owner Dashboard — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Owner Dashboard</h1>
    <a href="${pageContext.request.contextPath}/owner/equipment/add" class="btn btn-primary btn-sm">+ Add Equipment</a>
</div>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-4" style="margin-bottom:1.5rem;">
    <div class="stat-card">
        <div class="stat-label">My Equipment</div>
        <div class="stat-value"><c:out value="${equipmentCount}"/></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Pending Requests</div>
        <div class="stat-value"><c:out value="${pendingRequests}"/></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Active Bookings</div>
        <div class="stat-value"><c:out value="${activeBookings}"/></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Reviews / Disputes</div>
        <div class="stat-value"><c:out value="${reviews.size()}"/> / <c:out value="${disputes.size()}"/></div>
    </div>
</div>

<div class="grid-2" style="margin-bottom:1.25rem;">
    <div class="card">
        <div class="section-header" style="margin-top:0;">
            <h2>Incoming Requests</h2>
            <a href="${pageContext.request.contextPath}/owner/requests">Manage All</a>
        </div>
        <c:choose>
            <c:when test="${empty recentRequests}">
                <p class="equip-meta">No rental requests received yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Equipment</th><th>Customer</th><th>Total</th><th>Status</th></tr></thead>
                        <tbody>
                            <c:forEach var="r" items="${recentRequests}">
                                <tr>
                                    <td><c:out value="${r.equipmentName}"/></td>
                                    <td><c:out value="${r.customerName}"/></td>
                                    <td>&#8377;<c:out value="${r.request.totalAmount}"/></td>
                                    <td><span class="badge"><c:out value="${r.request.requestStatus}"/></span></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <div class="section-header" style="margin-top:0;">
            <h2>Recent Bookings</h2>
            <a href="${pageContext.request.contextPath}/owner/bookings">Manage All</a>
        </div>
        <c:choose>
            <c:when test="${empty recentBookings}">
                <p class="equip-meta">No bookings yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Equipment</th><th>Customer</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                            <c:forEach var="b" items="${recentBookings}">
                                <tr>
                                    <td><c:out value="${b.equipmentName}"/></td>
                                    <td><c:out value="${b.customerName}"/></td>
                                    <td><span class="badge badge-info"><c:out value="${b.booking.bookingStatus}"/></span></td>
                                    <td><a href="${pageContext.request.contextPath}/owner/booking/detail?id=${b.booking.bookingId}" class="btn btn-outline btn-sm">Open</a></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Recent Reviews on Your Equipment</h2>
        <c:choose>
            <c:when test="${empty reviews}">
                <p class="equip-meta">No reviews yet.</p>
            </c:when>
            <c:otherwise>
                <c:forEach var="rev" items="${reviews}">
                    <div style="border-bottom:1px solid var(--border);padding:0.5rem 0;">
                        <strong>Equipment #<c:out value="${rev.equipmentId}"/> — <c:out value="${rev.rating}"/> / 5</strong>
                        <p style="margin:0.25rem 0 0;"><c:out value="${rev.reviewComment}"/></p>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Disputes Involving Your Bookings</h2>
        <c:choose>
            <c:when test="${empty disputes}">
                <p class="equip-meta">No disputes reported.</p>
            </c:when>
            <c:otherwise>
                <c:forEach var="d" items="${disputes}">
                    <div style="border-bottom:1px solid var(--border);padding:0.5rem 0;">
                        <strong>Booking #<c:out value="${d.bookingId}"/> — <c:out value="${d.disputeType}"/></strong>
                        <span class="badge badge-warning"><c:out value="${d.disputeStatus}"/></span>
                        <p style="margin:0.25rem 0;"><c:out value="${d.description}"/></p>
                        <c:if test="${not empty d.adminRemarks}">
                            <p class="equip-meta">Admin: <c:out value="${d.adminRemarks}"/></p>
                        </c:if>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
