<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Owner Bookings — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Equipment Bookings</h1>
</div>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card">
    <c:choose>
        <c:when test="${empty bookings}">
            <div class="empty-state">No bookings created yet.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>Booking</th><th>Equipment</th><th>Customer</th><th>Period</th><th>Amount</th><th>Status</th><th></th></tr></thead>
                    <tbody>
                        <c:forEach var="b" items="${bookings}">
                            <tr>
                                <td>#<c:out value="${b.booking.bookingId}"/></td>
                                <td><c:out value="${b.equipmentName}"/></td>
                                <td><c:out value="${b.customerName}"/></td>
                                <td><c:out value="${b.startDatetime}"/><br><span class="equip-meta">to <c:out value="${b.endDatetime}"/></span></td>
                                <td>&#8377;<c:out value="${b.booking.finalAmount}"/></td>
                                <td><span class="badge badge-info"><c:out value="${b.booking.bookingStatus}"/></span></td>
                                <td><a href="${pageContext.request.contextPath}/owner/booking/detail?id=${b.booking.bookingId}" class="btn btn-primary btn-sm">Manage</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
