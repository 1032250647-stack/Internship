<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Equipment Photos — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<p><a href="${pageContext.request.contextPath}/owner/equipment">&larr; Back to My Listings</a></p>
<h1>Photos for <c:out value="${equipment.equipmentName}"/></h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Upload Photo</h2>
        <p class="equip-meta">Accepted formats: JPG, PNG, WEBP (max 5 MB). Stored securely outside the public web root.</p>
        <form action="${pageContext.request.contextPath}/owner/equipment/images" method="post" enctype="multipart/form-data">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="equipmentId" value="${equipment.equipmentId}">
            <div class="form-group">
                <label for="imageFile">Choose Image</label>
                <input id="imageFile" name="imageFile" type="file" accept=".jpg,.jpeg,.png,.webp" class="form-control" required>
            </div>
            <div class="form-group" style="flex-direction:row;align-items:center;gap:0.5rem;">
                <input id="isPrimary" name="isPrimary" type="checkbox" value="true">
                <label for="isPrimary" style="margin:0;">Set as primary listing image</label>
            </div>
            <button type="submit" class="btn btn-primary">Upload Photo</button>
        </form>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Uploaded Photos (<c:out value="${images.size()}"/>)</h2>
        <c:choose>
            <c:when test="${empty images}">
                <p class="equip-meta">No photos uploaded yet.</p>
            </c:when>
            <c:otherwise>
                <div class="grid-2">
                    <c:forEach var="img" items="${images}">
                        <div class="card" style="padding:0.6rem;">
                            <img src="${pageContext.request.contextPath}/media/${img.imagePath}"
                                 alt="Equipment photo" style="width:100%;height:140px;object-fit:cover;border-radius:6px;">
                            <div class="inline-actions" style="margin-top:0.5rem;justify-content:space-between;">
                                <c:choose>
                                    <c:when test="${img.primary}">
                                        <span class="badge badge-success">Primary</span>
                                    </c:when>
                                    <c:otherwise>
                                        <form action="${pageContext.request.contextPath}/owner/equipment/images" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="equipmentId" value="${equipment.equipmentId}">
                                            <input type="hidden" name="imageId" value="${img.imageId}">
                                            <input type="hidden" name="action" value="setPrimary">
                                            <button type="submit" class="btn btn-outline btn-sm">Make Primary</button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                                <form action="${pageContext.request.contextPath}/owner/equipment/images" method="post"
                                      data-confirm="Delete this photo?">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="equipmentId" value="${equipment.equipmentId}">
                                    <input type="hidden" name="imageId" value="${img.imageId}">
                                    <input type="hidden" name="action" value="delete">
                                    <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
