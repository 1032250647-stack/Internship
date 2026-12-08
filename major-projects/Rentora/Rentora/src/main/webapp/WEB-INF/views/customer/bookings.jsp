<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Bookings — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>My Bookings</h1>
</div>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card">
    <c:choose>
        <c:when test="${empty bookings}">
            <div class="empty-state">No bookings yet. Submit a rental request and wait for owner approval.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Booking</th>
                            <th>Equipment</th>
                            <th>Owner</th>
                            <th>Scheduled Dates</th>
                            <th>Final Amount</th>
                            <th>Status</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="b" items="${bookings}">
                            <tr>
                                <td>#<c:out value="${b.booking.bookingId}"/></td>
                                <td><c:out value="${b.equipmentName}"/></td>
                                <td><c:out value="${b.ownerName}"/></td>
                                <td>
                                    <c:out value="${b.startDatetime}"/><br>
                                    <span class="equip-meta">to <c:out value="${b.endDatetime}"/></span>
                                </td>
                                <td>&#8377;<c:out value="${b.booking.finalAmount}"/></td>
                                <td>
                                    <span class="badge ${b.booking.bookingStatus == 'COMPLETED' ? 'badge-success' : (b.booking.bookingStatus == 'CANCELLED' ? 'badge-danger' : 'badge-info')}">
                                        <c:out value="${b.booking.bookingStatus}"/>
                                    </span>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/customer/booking/detail?id=${b.booking.bookingId}" class="btn btn-primary btn-sm">Manage</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
