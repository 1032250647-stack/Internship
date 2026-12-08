<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="User Moderation — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Users &amp; Owner Approvals</h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card" style="margin-bottom:1.25rem;">
    <h2 style="margin-top:0;">Pending Owner Requests (<c:out value="${pendingOwners.size()}"/>)</h2>
    <c:choose>
        <c:when test="${empty pendingOwners}">
            <p class="equip-meta">No pending owner approvals.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="u" items="${pendingOwners}">
                            <tr>
                                <td>#<c:out value="${u.userId}"/></td>
                                <td><c:out value="${u.fullName}"/></td>
                                <td><c:out value="${u.email}"/></td>
                                <td><c:out value="${u.phone}"/></td>
                                <td class="inline-actions">
                                    <form action="${pageContext.request.contextPath}/admin/owner/approve" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="userId" value="${u.userId}">
                                        <button type="submit" class="btn btn-primary btn-sm">Approve Owner</button>
                                    </form>
                                    <form action="${pageContext.request.contextPath}/admin/owner/reject" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="userId" value="${u.userId}">
                                        <button type="submit" class="btn btn-danger btn-sm">Reject</button>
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

<div class="card">
    <h2 style="margin-top:0;">All Accounts</h2>
    <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>
                <c:forEach var="u" items="${users}">
                    <tr>
                        <td>#<c:out value="${u.userId}"/></td>
                        <td><c:out value="${u.fullName}"/></td>
                        <td><c:out value="${u.email}"/></td>
                        <td><span class="badge badge-info"><c:out value="${u.role}"/></span></td>
                        <td>
                            <span class="badge ${u.accountStatus == 'ACTIVE' ? 'badge-success' : (u.accountStatus == 'PENDING' ? 'badge-warning' : 'badge-danger')}">
                                <c:out value="${u.accountStatus}"/>
                            </span>
                        </td>
                        <td>
                            <c:if test="${u.role != 'ADMIN'}">
                                <c:choose>
                                    <c:when test="${u.accountStatus == 'ACTIVE'}">
                                        <form action="${pageContext.request.contextPath}/admin/user/status" method="post"
                                              data-confirm="Block this user account?">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <input type="hidden" name="accountStatus" value="BLOCKED">
                                            <button type="submit" class="btn btn-danger btn-sm">Block</button>
                                        </form>
                                    </c:when>
                                    <c:when test="${u.accountStatus == 'BLOCKED'}">
                                        <form action="${pageContext.request.contextPath}/admin/user/status" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <input type="hidden" name="accountStatus" value="ACTIVE">
                                            <button type="submit" class="btn btn-outline btn-sm">Unblock</button>
                                        </form>
                                    </c:when>
                                </c:choose>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
