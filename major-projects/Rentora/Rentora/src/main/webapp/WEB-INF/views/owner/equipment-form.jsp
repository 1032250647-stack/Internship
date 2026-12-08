<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${mode == 'edit' ? 'Edit Equipment' : 'Add Equipment'} — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p><a href="${pageContext.request.contextPath}/owner/equipment">&larr; Back to My Listings</a></p>

<div class="card" style="max-width:760px;margin:0 auto;">
    <h1 style="margin-top:0;"><c:out value="${mode == 'edit' ? 'Edit Equipment Listing' : 'Add New Equipment'}"/></h1>
    <c:if test="${mode == 'edit'}">
        <div class="alert alert-info" style="font-size:0.86rem;">
            Editing a listing resets its approval status to PENDING for admin review.
        </div>
    </c:if>
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <form action="${pageContext.request.contextPath}/owner/equipment/${mode == 'edit' ? 'edit' : 'add'}" method="post">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <c:if test="${mode == 'edit'}">
            <input type="hidden" name="equipmentId" value="${equipment.equipmentId}">
        </c:if>

        <div class="form-grid">
            <div class="form-group">
                <label for="equipmentName">Equipment Name</label>
                <input id="equipmentName" name="equipmentName" type="text" class="form-control"
                       value="<c:out value='${equipment.equipmentName}'/>" required minlength="3">
            </div>
            <div class="form-group">
                <label for="categoryId">Category</label>
                <select id="categoryId" name="categoryId" class="form-control" required>
                    <option value="">Select Category</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.categoryId}" ${equipment.categoryId == cat.categoryId ? 'selected' : ''}>
                            <c:out value="${cat.categoryName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="brand">Brand</label>
                <input id="brand" name="brand" type="text" class="form-control" value="<c:out value='${equipment.brand}'/>">
            </div>
            <div class="form-group">
                <label for="model">Model</label>
                <input id="model" name="model" type="text" class="form-control" value="<c:out value='${equipment.model}'/>">
            </div>
            <div class="form-group">
                <label for="conditionStatus">Condition</label>
                <select id="conditionStatus" name="conditionStatus" class="form-control" required>
                    <option value="NEW" ${equipment.conditionStatus == 'NEW' ? 'selected' : ''}>NEW</option>
                    <option value="LIKE_NEW" ${equipment.conditionStatus == 'LIKE_NEW' ? 'selected' : ''}>LIKE_NEW</option>
                    <option value="GOOD" ${equipment.conditionStatus == 'GOOD' ? 'selected' : ''}>GOOD</option>
                    <option value="FAIR" ${equipment.conditionStatus == 'FAIR' ? 'selected' : ''}>FAIR</option>
                </select>
            </div>
            <div class="form-group">
                <label for="priceUnit">Rate Unit</label>
                <select id="priceUnit" name="priceUnit" class="form-control" required>
                    <option value="DAY" ${equipment.priceUnit == 'DAY' ? 'selected' : ''}>DAY</option>
                    <option value="HOUR" ${equipment.priceUnit == 'HOUR' ? 'selected' : ''}>HOUR</option>
                    <option value="WEEK" ${equipment.priceUnit == 'WEEK' ? 'selected' : ''}>WEEK</option>
                </select>
            </div>
            <div class="form-group">
                <label for="rentalPrice">Rental Price (&#8377;)</label>
                <input id="rentalPrice" name="rentalPrice" type="number" step="0.01" min="1" class="form-control"
                       value="<c:out value='${equipment.rentalPrice}'/>" required>
            </div>
            <div class="form-group">
                <label for="securityDeposit">Security Deposit (&#8377;)</label>
                <input id="securityDeposit" name="securityDeposit" type="number" step="0.01" min="0" class="form-control"
                       value="<c:out value='${equipment.securityDeposit != null ? equipment.securityDeposit : 0}'/>" required>
            </div>
        </div>

        <div class="form-group">
            <label for="description">Description &amp; Included Accessories</label>
            <textarea id="description" name="description" class="form-control"><c:out value="${equipment.description}"/></textarea>
        </div>

        <button type="submit" class="btn btn-primary"><c:out value="${mode == 'edit' ? 'Save Changes' : 'Create Listing'}"/></button>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
