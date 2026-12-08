<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Incoming Rental Requests — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Incoming Rental Requests</h1>
</div>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card">
    <c:choose>
        <c:when test="${empty requests}">
            <div class="empty-state">No rental requests received yet.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr><th>#</th><th>Equipment</th><th>Customer</th><th>Period</th><th>Total</th><th>Status</th><th>Action</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${requests}">
                            <tr>
                                <td>#<c:out value="${r.request.requestId}"/></td>
                                <td><c:out value="${r.equipmentName}"/></td>
                                <td><c:out value="${r.customerName}"/><br><span class="equip-meta"><c:out value="${r.customerEmail}"/></span></td>
                                <td><c:out value="${r.request.startDatetime}"/><br><span class="equip-meta">to <c:out value="${r.request.endDatetime}"/></span></td>
                                <td>&#8377;<c:out value="${r.request.totalAmount}"/></td>
                                <td><span class="badge ${r.request.requestStatus == 'APPROVED' ? 'badge-success' : (r.request.requestStatus == 'PENDING' ? 'badge-warning' : 'badge-danger')}"><c:out value="${r.request.requestStatus}"/></span></td>
                                <td>
                                    <c:if test="${r.request.requestStatus == 'PENDING'}">
                                        <div class="inline-actions">
                                            <form action="${pageContext.request.contextPath}/owner/request/approve" method="post">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="requestId" value="${r.request.requestId}">
                                                <button type="submit" class="btn btn-primary btn-sm">Approve</button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/owner/request/reject" method="post"
                                                  data-confirm="Reject this rental request?">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="requestId" value="${r.request.requestId}">
                                                <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                            </form>
                                        </div>
                                    </c:if>
                                    <c:if test="${r.bookingId != null}">
                                        <a href="${pageContext.request.contextPath}/owner/booking/detail?id=${r.bookingId}" class="btn btn-outline btn-sm">Open Booking</a>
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

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
