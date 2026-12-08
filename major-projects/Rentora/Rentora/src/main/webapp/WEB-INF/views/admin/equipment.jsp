<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Equipment Moderation — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Equipment Approvals &amp; Listings</h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card" style="margin-bottom:1.25rem;">
    <h2 style="margin-top:0;">Pending Review (<c:out value="${pendingEquipment.size()}"/>)</h2>
    <c:choose>
        <c:when test="${empty pendingEquipment}">
            <p class="equip-meta">No listings pending approval.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead><tr><th>ID</th><th>Equipment</th><th>Category</th><th>Owner</th><th>Rate</th><th>Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="item" items="${pendingEquipment}">
                            <tr>
                                <td>#<c:out value="${item.equipment.equipmentId}"/></td>
                                <td><a href="${pageContext.request.contextPath}/equipment/detail?id=${item.equipment.equipmentId}"><c:out value="${item.equipment.equipmentName}"/></a></td>
                                <td><c:out value="${item.categoryName}"/></td>
                                <td><c:out value="${item.ownerName}"/></td>
                                <td>&#8377;<c:out value="${item.equipment.rentalPrice}"/> / <c:out value="${item.equipment.priceUnit}"/></td>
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

<div class="card">
    <h2 style="margin-top:0;">All Equipment (<c:out value="${allEquipment.size()}"/>)</h2>
    <div class="table-wrap">
        <table class="data-table">
            <thead><tr><th>ID</th><th>Equipment</th><th>Owner</th><th>Rate</th><th>Approval</th><th>Availability</th><th>Moderation</th></tr></thead>
            <tbody>
                <c:forEach var="item" items="${allEquipment}">
                    <tr>
                        <td>#<c:out value="${item.equipment.equipmentId}"/></td>
                        <td><a href="${pageContext.request.contextPath}/equipment/detail?id=${item.equipment.equipmentId}"><c:out value="${item.equipment.equipmentName}"/></a></td>
                        <td><c:out value="${item.ownerName}"/></td>
                        <td>&#8377;<c:out value="${item.equipment.rentalPrice}"/> / <c:out value="${item.equipment.priceUnit}"/></td>
                        <td><span class="badge ${item.equipment.approvalStatus == 'APPROVED' ? 'badge-success' : (item.equipment.approvalStatus == 'PENDING' ? 'badge-warning' : 'badge-danger')}"><c:out value="${item.equipment.approvalStatus}"/></span></td>
                        <td><span class="badge"><c:out value="${item.equipment.availabilityStatus}"/></span></td>
                        <td class="inline-actions">
                            <c:if test="${item.equipment.approvalStatus != 'APPROVED'}">
                                <form action="${pageContext.request.contextPath}/admin/equipment/approve" method="post">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">
                                    <button type="submit" class="btn btn-primary btn-sm">Approve</button>
                                </form>
                            </c:if>
                            <c:if test="${item.equipment.approvalStatus != 'REJECTED'}">
                                <form action="${pageContext.request.contextPath}/admin/equipment/reject" method="post">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">
                                    <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
