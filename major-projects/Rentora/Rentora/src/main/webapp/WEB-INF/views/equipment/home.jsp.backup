<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Rentora — Equipment Rental Marketplace" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="marketplace-banner">
    <h1>Rent verified gear &amp; tools when you need them</h1>
    <p>Cameras, lighting, audio mixers, power tools, camping gear, and tech equipment — with clear pricing, availability calendars, condition logs, and deposit tracking.</p>
    <div class="inline-actions">
        <a href="${pageContext.request.contextPath}/equipment" class="btn btn-outline" style="background:#fff;color:#0f766e;">Browse Full Catalogue</a>
        <c:if test="${sessionScope.currentUser == null}">
            <a href="${pageContext.request.contextPath}/register" class="btn btn-primary" style="border-color:#99f6e4;">List Your Equipment</a>
        </c:if>
    </div>
</section>

<div class="section-header">
    <h2>Browse by Category</h2>
</div>
<div class="category-pills">
    <a class="pill active" href="${pageContext.request.contextPath}/equipment">All Equipment</a>
    <c:forEach var="cat" items="${categories}">
        <a class="pill" href="${pageContext.request.contextPath}/equipment?categoryId=${cat.categoryId}">
            <c:out value="${cat.categoryName}"/>
        </a>
    </c:forEach>
</div>

<div class="section-header">
    <h2>Featured Available Equipment</h2>
    <a href="${pageContext.request.contextPath}/equipment">View all &rarr;</a>
</div>

<c:choose>
    <c:when test="${empty featuredEquipment}">
        <div class="empty-state">No approved equipment listings are available right now.</div>
    </c:when>
    <c:otherwise>
        <div class="grid-4">
            <c:forEach var="item" items="${featuredEquipment}">
                <article class="equip-card">
                    <div class="equip-thumb">
                        <c:choose>
                            <c:when test="${not empty item.primaryImagePath}">
                                <img src="${pageContext.request.contextPath}/media/${item.primaryImagePath}"
                                     alt="<c:out value='${item.equipment.equipmentName}'/>">
                            </c:when>
                            <c:otherwise>
                                <span class="equip-placeholder"><c:out value="${item.categoryName}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="equip-body">
                        <div>
                            <span class="badge badge-info"><c:out value="${item.categoryName}"/></span>
                            <span class="badge"><c:out value="${item.equipment.conditionStatus}"/></span>
                        </div>
                        <h3 class="equip-title">
                            <a href="${pageContext.request.contextPath}/equipment/detail?id=${item.equipment.equipmentId}">
                                <c:out value="${item.equipment.equipmentName}"/>
                            </a>
                        </h3>
                        <div class="equip-meta">
                            <c:out value="${item.equipment.brand}"/> <c:out value="${item.equipment.model}"/>
                            &bull; Owner: <c:out value="${item.ownerName}"/>
                        </div>
                        <div class="equip-price">
                            <span class="price-tag">
                                &#8377;<c:out value="${item.equipment.rentalPrice}"/> / <c:out value="${item.equipment.priceUnit}"/>
                            </span>
                            <a href="${pageContext.request.contextPath}/equipment/detail?id=${item.equipment.equipmentId}" class="btn btn-primary btn-sm">View</a>
                        </div>
                    </div>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
