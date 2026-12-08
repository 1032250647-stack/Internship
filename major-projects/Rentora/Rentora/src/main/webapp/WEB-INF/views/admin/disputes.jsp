<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Dispute Resolution — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Dispute Moderation</h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card">
    <c:choose>
        <c:when test="${empty disputes}">
            <div class="empty-state">No disputes reported.</div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>ID</th><th>Booking</th><th>Reporter</th><th>Type &amp; Details</th><th>Status</th><th>Admin Resolution</th></tr></thead>
                    <tbody>
                        <c:forEach var="d" items="${disputes}">
                            <tr>
                                <td>#<c:out value="${d.disputeId}"/></td>
                                <td>#<c:out value="${d.bookingId}"/></td>
                                <td>User #<c:out value="${d.reportedBy}"/></td>
                                <td>
                                    <strong><c:out value="${d.disputeType}"/></strong><br>
                                    <c:out value="${d.description}"/>
                                    <c:if test="${not empty d.evidencePhotos}">
                                        <div><a href="${pageContext.request.contextPath}/media/${d.evidencePhotos}" target="_blank">View Evidence Photo</a></div>
                                    </c:if>
                                </td>
                                <td><span class="badge badge-warning"><c:out value="${d.disputeStatus}"/></span></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${d.disputeStatus == 'OPEN' or d.disputeStatus == 'UNDER_REVIEW'}">
                                            <form action="${pageContext.request.contextPath}/admin/dispute/update" method="post">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="disputeId" value="${d.disputeId}">
                                                <select name="disputeStatus" class="form-control" style="margin-bottom:0.35rem;font-size:0.83rem;">
                                                    <option value="UNDER_REVIEW" ${d.disputeStatus == 'UNDER_REVIEW' ? 'selected' : ''}>UNDER_REVIEW</option>
                                                    <option value="RESOLVED">RESOLVED</option>
                                                    <option value="REJECTED">REJECTED</option>
                                                </select>
                                                <input type="text" name="adminRemarks" value="<c:out value='${d.adminRemarks}'/>" class="form-control" style="margin-bottom:0.35rem;font-size:0.83rem;" placeholder="Admin remarks" required>
                                                <button type="submit" class="btn btn-primary btn-sm">Update</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="equip-meta"><c:out value="${d.adminRemarks}"/></span>
                                        </c:otherwise>
                                    </c:choose>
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
