<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Equipment Listings — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>My Equipment Listings</h1>
    <a href="${pageContext.request.contextPath}/owner/equipment/add" class="btn btn-primary btn-sm">+ Add New Equipment</a>
</div>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="card">
    <c:choose>
        <c:when test="${empty equipmentList}">
            <div class="empty-state">
                <p>You haven't listed any equipment yet.</p>
                <a href="${pageContext.request.contextPath}/owner/equipment/add" class="btn btn-primary btn-sm">Add First Listing</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Equipment</th>
                            <th>Rate &amp; Deposit</th>
                            <th>Approval</th>
                            <th>Availability</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${equipmentList}">
                            <tr>
                                <td>
                                    <strong><c:out value="${item.equipment.equipmentName}"/></strong><br>
                                    <span class="equip-meta"><c:out value="${item.categoryName}"/> &bull; <c:out value="${item.equipment.brand}"/> <c:out value="${item.equipment.model}"/></span>
                                </td>
                                <td>
                                    &#8377;<c:out value="${item.equipment.rentalPrice}"/> / <c:out value="${item.equipment.priceUnit}"/><br>
                                    <span class="equip-meta">Deposit: &#8377;<c:out value="${item.equipment.securityDeposit}"/></span>
                                </td>
                                <td>
                                    <span class="badge ${item.equipment.approvalStatus == 'APPROVED' ? 'badge-success' : (item.equipment.approvalStatus == 'PENDING' ? 'badge-warning' : 'badge-danger')}">
                                        <c:out value="${item.equipment.approvalStatus}"/>
                                    </span>
                                </td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/owner/equipment/status" method="post" class="inline-actions">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">
                                        <select name="availabilityStatus" class="form-control" style="width:auto;padding:0.25rem 0.5rem;font-size:0.82rem;">
                                            <option value="AVAILABLE" ${item.equipment.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                                            <option value="MAINTENANCE" ${item.equipment.availabilityStatus == 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
                                            <option value="INACTIVE" ${item.equipment.availabilityStatus == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                        </select>
                                        <button type="submit" class="btn btn-outline btn-sm">Save</button>
                                    </form>
                                </td>
                                <td>
                                    <div class="inline-actions">
                                        <a href="${pageContext.request.contextPath}/owner/equipment/edit?id=${item.equipment.equipmentId}" class="btn btn-outline btn-sm">Edit</a>
                                        <a href="${pageContext.request.contextPath}/owner/equipment/images?id=${item.equipment.equipmentId}" class="btn btn-outline btn-sm">Photos</a>
                                        <a href="${pageContext.request.contextPath}/owner/equipment/availability?id=${item.equipment.equipmentId}" class="btn btn-outline btn-sm">Calendar</a>
                                        <form action="${pageContext.request.contextPath}/owner/equipment/delete" method="post"
                                              data-confirm="Delete this equipment listing?">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">
                                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                        </form>
                                    </div>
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
