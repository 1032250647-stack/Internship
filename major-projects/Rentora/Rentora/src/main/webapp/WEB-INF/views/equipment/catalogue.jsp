<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Equipment Catalogue — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="section-header">
    <h1>Equipment Catalogue</h1>
    <span class="equip-meta"><c:out value="${equipmentList.size()}"/> approved listings available</span>
</div>

<div class="card" style="margin-bottom:1.25rem;">
    <form action="${pageContext.request.contextPath}/equipment" method="get">
        <div class="form-grid" style="grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));">
            <div class="form-group">
                <label for="q">Keyword</label>
                <input id="q" name="q" type="text" class="form-control" value="<c:out value='${q}'/>" placeholder="Name, brand, model...">
            </div>
            <div class="form-group">
                <label for="categoryId">Category</label>
                <select id="categoryId" name="categoryId" class="form-control">
                    <option value="">All Categories</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.categoryId}" ${selectedCategoryId == cat.categoryId ? 'selected' : ''}>
                            <c:out value="${cat.categoryName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="condition">Condition</label>
                <select id="condition" name="condition" class="form-control">
                    <option value="">Any Condition</option>
                    <option value="NEW" ${selectedCondition == 'NEW' ? 'selected' : ''}>NEW</option>
                    <option value="LIKE_NEW" ${selectedCondition == 'LIKE_NEW' ? 'selected' : ''}>LIKE_NEW</option>
                    <option value="GOOD" ${selectedCondition == 'GOOD' ? 'selected' : ''}>GOOD</option>
                    <option value="FAIR" ${selectedCondition == 'FAIR' ? 'selected' : ''}>FAIR</option>
                </select>
            </div>
            <div class="form-group">
                <label for="priceUnit">Rate Unit</label>
                <select id="priceUnit" name="priceUnit" class="form-control">
                    <option value="">Any Unit</option>
                    <option value="HOUR" ${selectedPriceUnit == 'HOUR' ? 'selected' : ''}>HOUR</option>
                    <option value="DAY" ${selectedPriceUnit == 'DAY' ? 'selected' : ''}>DAY</option>
                    <option value="WEEK" ${selectedPriceUnit == 'WEEK' ? 'selected' : ''}>WEEK</option>
                </select>
            </div>
            <div class="form-group">
                <label for="maxPrice">Max Price (&#8377;)</label>
                <input id="maxPrice" name="maxPrice" type="number" step="0.01" min="0" class="form-control"
                       value="<c:out value='${maxPrice}'/>" placeholder="e.g. 1500">
            </div>
            <div class="form-group">
                <label for="sortBy">Sort By</label>
                <select id="sortBy" name="sortBy" class="form-control">
                    <option value="">Newest</option>
                    <option value="price_asc" ${sortBy == 'price_asc' ? 'selected' : ''}>Price: Low to High</option>
                    <option value="price_desc" ${sortBy == 'price_desc' ? 'selected' : ''}>Price: High to Low</option>
                    <option value="rating" ${sortBy == 'rating' ? 'selected' : ''}>Highest Rated</option>
                </select>
            </div>
        </div>
        <div class="inline-actions">
            <button type="submit" class="btn btn-primary btn-sm">Apply Filters</button>
            <a href="${pageContext.request.contextPath}/equipment" class="btn btn-outline btn-sm">Reset</a>
        </div>
    </form>
</div>

<c:choose>
    <c:when test="${empty equipmentList}">
        <div class="empty-state">
            <p>No equipment matched your filters.</p>
            <a href="${pageContext.request.contextPath}/equipment" class="btn btn-outline btn-sm">Clear Filters</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="grid-4">
            <c:forEach var="item" items="${equipmentList}">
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
                            <c:if test="${item.reviewCount > 0}">
                                &bull; &#9733; <fmt:formatNumber value="${item.averageRating}" maxFractionDigits="1"/> (<c:out value="${item.reviewCount}"/>)
                            </c:if>
                        </div>
                        <div class="equip-meta">Deposit: &#8377;<c:out value="${item.equipment.securityDeposit}"/></div>
                        <div class="equip-price">
                            <span class="price-tag">&#8377;<c:out value="${item.equipment.rentalPrice}"/> / <c:out value="${item.equipment.priceUnit}"/></span>
                            <a href="${pageContext.request.contextPath}/equipment/detail?id=${item.equipment.equipmentId}" class="btn btn-primary btn-sm">Rent</a>
                        </div>
                    </div>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
