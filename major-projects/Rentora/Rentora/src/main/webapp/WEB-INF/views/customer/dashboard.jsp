<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Customer Dashboard — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Welcome, <c:out value="${sessionScope.currentUser.fullName}"/></h1>
    <a href="${pageContext.request.contextPath}/equipment" class="btn btn-primary btn-sm">Browse Equipment</a>
</div>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-4" style="margin-bottom:1.5rem;">
    <div class="stat-card">
        <div class="stat-label">Total Requests</div>
        <div class="stat-value"><c:out value="${totalRequests}"/></div>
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
        <div class="stat-value"><c:out value="${reviewCount}"/> / <c:out value="${disputeCount}"/></div>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="section-header" style="margin-top:0;">
            <h2>Recent Rental Requests</h2>
            <a href="${pageContext.request.contextPath}/customer/requests">All Requests</a>
        </div>
        <c:choose>
            <c:when test="${empty requests}">
                <p class="equip-meta">No rental requests yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Equipment</th><th>Amount</th><th>Status</th></tr></thead>
                        <tbody>
                            <c:forEach var="r" items="${requests}">
                                <tr>
                                    <td><c:out value="${r.equipmentName}"/></td>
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
            <a href="${pageContext.request.contextPath}/customer/bookings">All Bookings</a>
        </div>
        <c:choose>
            <c:when test="${empty bookings}">
                <p class="equip-meta">No bookings yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Equipment</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                            <c:forEach var="b" items="${bookings}">
                                <tr>
                                    <td><c:out value="${b.equipmentName}"/></td>
                                    <td><span class="badge badge-info"><c:out value="${b.booking.bookingStatus}"/></span></td>
                                    <td><a href="${pageContext.request.contextPath}/customer/booking/detail?id=${b.booking.bookingId}" class="btn btn-outline btn-sm">Details</a></td>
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
