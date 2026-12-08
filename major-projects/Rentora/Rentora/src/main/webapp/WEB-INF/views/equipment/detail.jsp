<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${item.equipment.equipmentName} — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<p><a href="${pageContext.request.contextPath}/equipment">&larr; Back to Catalogue</a></p>

<div class="detail-layout">
    <div>
        <div class="card" style="margin-bottom:1.25rem;">
            <div class="equip-thumb" style="border-radius:8px;margin-bottom:0.85rem;">
                <c:choose>
                    <c:when test="${not empty item.primaryImagePath}">
                        <img id="mainEquipImage"
                             src="${pageContext.request.contextPath}/media/${item.primaryImagePath}"
                             alt="<c:out value='${item.equipment.equipmentName}'/>">
                    </c:when>
                    <c:otherwise>
                        <span class="equip-placeholder">No photo uploaded yet &bull; <c:out value="${item.categoryName}"/></span>
                    </c:otherwise>
                </c:choose>
            </div>
            <c:if test="${not empty images}">
                <div class="inline-actions" style="margin-bottom:0.85rem;">
                    <c:forEach var="img" items="${images}">
                        <button type="button" class="btn btn-outline btn-sm thumb-btn"
                                data-src="${pageContext.request.contextPath}/media/${img.imagePath}"
                                style="padding:2px;">
                            <img src="${pageContext.request.contextPath}/media/${img.imagePath}"
                                 alt="Thumbnail" style="width:64px;height:44px;object-fit:cover;border-radius:6px;display:block;">
                        </button>
                    </c:forEach>
                </div>
            </c:if>

            <div>
                <span class="badge badge-info"><c:out value="${item.categoryName}"/></span>
                <span class="badge"><c:out value="${item.equipment.conditionStatus}"/></span>
                <span class="badge ${item.equipment.availabilityStatus == 'AVAILABLE' ? 'badge-success' : 'badge-warning'}">
                    <c:out value="${item.equipment.availabilityStatus}"/>
                </span>
                <c:if test="${item.equipment.approvalStatus != 'APPROVED'}">
                    <span class="badge badge-warning">Approval: <c:out value="${item.equipment.approvalStatus}"/></span>
                </c:if>
            </div>

            <h1 style="margin:0.6rem 0 0.35rem;"><c:out value="${item.equipment.equipmentName}"/></h1>
            <p class="equip-meta">
                Brand: <strong><c:out value="${item.equipment.brand}"/></strong> &bull;
                Model: <strong><c:out value="${item.equipment.model}"/></strong> &bull;
                Owner: <strong><c:out value="${item.ownerName}"/></strong>
                <c:if test="${item.reviewCount > 0}">
                    &bull; Rating: <strong><fmt:formatNumber value="${item.averageRating}" maxFractionDigits="1"/> / 5</strong> (<c:out value="${item.reviewCount}"/> reviews)
                </c:if>
            </p>
            <p><c:out value="${item.equipment.description}"/></p>
        </div>

        <div class="card" style="margin-bottom:1.25rem;">
            <h2 style="margin-top:0;">Availability Calendar Notices</h2>
            <c:choose>
                <c:when test="${empty availabilityPeriods}">
                    <p class="equip-meta">No owner maintenance or manual block periods listed. (Active bookings are also checked automatically.)</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr><th>Status</th><th>From</th><th>To</th><th>Reason</th></tr>
                            </thead>
                            <tbody>
                                <c:forEach var="p" items="${availabilityPeriods}">
                                    <tr>
                                        <td><span class="badge ${p.availabilityStatus == 'AVAILABLE' ? 'badge-success' : 'badge-warning'}"><c:out value="${p.availabilityStatus}"/></span></td>
                                        <td><c:out value="${p.startDatetime}"/></td>
                                        <td><c:out value="${p.endDatetime}"/></td>
                                        <td><c:out value="${p.reason}"/></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="card">
            <h2 style="margin-top:0;">Customer Reviews</h2>
            <c:choose>
                <c:when test="${empty reviews}">
                    <p class="equip-meta">No reviews yet for this equipment.</p>
                </c:when>
                <c:otherwise>
                    <c:forEach var="rev" items="${reviews}">
                        <div style="border-bottom:1px solid var(--border);padding:0.65rem 0;">
                            <div>
                                <strong>Rating: <c:out value="${rev.rating}"/> / 5</strong>
                                <span class="equip-meta">&bull; <c:out value="${rev.reviewDate}"/></span>
                            </div>
                            <p style="margin:0.35rem 0 0;"><c:out value="${rev.reviewComment}"/></p>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <aside class="card" id="rentalEstimator"
           data-unit-price="${item.equipment.rentalPrice}"
           data-price-unit="${item.equipment.priceUnit}"
           data-deposit="${item.equipment.securityDeposit}">
        <div class="price-tag" style="font-size:1.5rem;">
            &#8377;<c:out value="${item.equipment.rentalPrice}"/> / <c:out value="${item.equipment.priceUnit}"/>
        </div>
        <p class="equip-meta" style="margin-top:0.25rem;">
            Security Deposit: <strong>&#8377;<c:out value="${item.equipment.securityDeposit}"/></strong>
        </p>

        <hr style="border:none;border-top:1px solid var(--border);margin:1rem 0;">

        <c:choose>
            <c:when test="${sessionScope.currentUser == null}">
                <p>Sign in with a <strong>Customer</strong> account to submit a rental request.</p>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary" style="width:100%;">Login to Request</a>
            </c:when>
            <c:when test="${sessionScope.currentUser.role == 'CUSTOMER'}">
                <h2 style="margin-top:0;font-size:1.1rem;">Request Rental Dates</h2>
                <form action="${pageContext.request.contextPath}/customer/request/create" method="post">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="equipmentId" value="${item.equipment.equipmentId}">

                    <div class="form-group">
                        <label for="startDatetime">Start Date &amp; Time</label>
                        <input id="startDatetime" name="startDatetime" type="datetime-local" class="form-control" required>
                    </div>
                    <div class="form-group">
                        <label for="endDatetime">End Date &amp; Time</label>
                        <input id="endDatetime" name="endDatetime" type="datetime-local" class="form-control" required>
                    </div>

                    <div id="estimateOutput" class="alert alert-info" style="font-size:0.86rem;">
                        Select start and end date/time to preview estimated rental total. Final total is computed server-side.
                    </div>

                    <button type="submit" class="btn btn-primary" style="width:100%;">Submit Rental Request</button>
                </form>
            </c:when>
            <c:otherwise>
                <div class="alert alert-info">
                    Signed in as <strong><c:out value="${sessionScope.currentUser.role}"/></strong>. Switch to a Customer account to rent equipment.
                </div>
            </c:otherwise>
        </c:choose>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
