<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Admin Moderation Dashboard</h1>
</div>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-4" style="margin-bottom:1.5rem;">
    <div class="stat-card">
        <div class="stat-label">Total Users / Pending Owners</div>
        <div class="stat-value"><c:out value="${stats.totalUsers}"/> / <c:out value="${stats.pendingOwners}"/></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Equipment / Pending Approval</div>
        <div class="stat-value"><c:out value="${stats.totalEquipment}"/> / <c:out value="${stats.pendingEquipment}"/></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Bookings / Active</div>
        <div class="stat-value"><c:out value="${stats.totalBookings}"/> / <c:out value="${stats.activeBookings}"/></div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Open Disputes / Categories</div>
        <div class="stat-value"><c:out value="${stats.openDisputes}"/> / <c:out value="${stats.activeCategories}"/></div>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="section-header" style="margin-top:0;">
            <h2>Pending Owner Approvals</h2>
            <a href="${pageContext.request.contextPath}/admin/users">All Users</a>
        </div>
        <c:choose>
            <c:when test="${empty pendingOwners}">
                <p class="equip-meta">No pending owner accounts.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Name</th><th>Email</th><th>Action</th></tr></thead>
                        <tbody>
                            <c:forEach var="u" items="${pendingOwners}">
                                <tr>
                                    <td><c:out value="${u.fullName}"/></td>
                                    <td><c:out value="${u.email}"/></td>
                                    <td class="inline-actions">
                                        <form action="${pageContext.request.contextPath}/admin/owner/approve" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <button type="submit" class="btn btn-primary btn-sm">Approve</button>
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
        <div class="section-header" style="margin-top:0;">
            <h2>Pending Equipment Approvals</h2>
            <a href="${pageContext.request.contextPath}/admin/equipment">All Equipment</a>
        </div>
        <c:choose>
            <c:when test="${empty pendingEquipment}">
                <p class="equip-meta">No equipment pending review.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead><tr><th>Listing</th><th>Owner</th><th>Action</th></tr></thead>
                        <tbody>
                            <c:forEach var="item" items="${pendingEquipment}">
                                <tr>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/equipment/detail?id=${item.equipment.equipmentId}">
                                            <c:out value="${item.equipment.equipmentName}"/>
                                        </a>
                                    </td>
                                    <td><c:out value="${item.ownerName}"/></td>
                                    <td class="inline-actions">
                                        <form action="${pageContext.request.contextPath}/admin/equipment/approve" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">
                                            <button type="submit" class="btn btn-primary btn-sm">Approve</button>
                                        </form>
                                        <form action="${pageContext.request.contextPath}/admin/equipment/reject" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">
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
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
