<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Availability Calendar — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p><a href="${pageContext.request.contextPath}/owner/equipment">&larr; Back to My Listings</a></p>
<h1>Availability &amp; Maintenance Calendar: <c:out value="${equipment.equipmentName}"/></h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Add Block / Maintenance Window</h2>
        <form action="${pageContext.request.contextPath}/owner/equipment/availability" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="equipmentId" value="${equipment.equipmentId}">
            <div class="form-group">
                <label for="startDatetime">Start Date &amp; Time</label>
                <input id="startDatetime" name="startDatetime" type="datetime-local" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="endDatetime">End Date &amp; Time</label>
                <input id="endDatetime" name="endDatetime" type="datetime-local" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="availabilityStatus">Status</label>
                <select id="availabilityStatus" name="availabilityStatus" class="form-control" required>
                    <option value="BLOCKED">BLOCKED (Owner Reserved)</option>
                    <option value="MAINTENANCE">MAINTENANCE</option>
                    <option value="AVAILABLE">AVAILABLE</option>
                </select>
            </div>
            <div class="form-group">
                <label for="reason">Reason / Note</label>
                <input id="reason" name="reason" type="text" class="form-control" placeholder="e.g. Sensor cleaning / Personal event">
            </div>
            <button type="submit" class="btn btn-primary">Save Calendar Window</button>
        </form>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Scheduled Periods</h2>
        <c:choose>
            <c:when test="${empty periods}">
                <p class="equip-meta">No calendar blocks configured.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Status</th><th>From</th><th>To</th><th>Reason</th><th></th></tr></thead>
                        <tbody>
                            <c:forEach var="p" items="${periods}">
                                <tr>
                                    <td><span class="badge ${p.availabilityStatus == 'AVAILABLE' ? 'badge-success' : 'badge-warning'}"><c:out value="${p.availabilityStatus}"/></span></td>
                                    <td><c:out value="${p.startDatetime}"/></td>
                                    <td><c:out value="${p.endDatetime}"/></td>
                                    <td><c:out value="${p.reason}"/></td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/owner/equipment/availability" method="post"
                                              data-confirm="Remove this calendar entry?">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="equipmentId" value="${equipment.equipmentId}">
                                            <input type="hidden" name="availabilityId" value="${p.availabilityId}">
                                            <input type="hidden" name="action" value="delete">
                                            <button type="submit" class="btn btn-danger btn-sm">Remove</button>
                                        </form>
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
