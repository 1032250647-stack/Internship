<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Profile — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box">
    <h1 style="margin-top:0;">Account Profile</h1>
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <p>
        <strong>Role:</strong> <span class="badge badge-info"><c:out value="${sessionScope.currentUser.role}"/></span>
        &nbsp;
        <strong>Status:</strong>
        <span class="badge ${sessionScope.currentUser.accountStatus == 'ACTIVE' ? 'badge-success' : 'badge-warning'}">
            <c:out value="${sessionScope.currentUser.accountStatus}"/>
        </span>
    </p>

    <form action="${pageContext.request.contextPath}/profile" method="post">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <div class="form-group">
            <label>Email</label>
            <input type="email" class="form-control" value="<c:out value='${sessionScope.currentUser.email}'/>" disabled>
        </div>
        <div class="form-group">
            <label for="fullName">Full Name</label>
            <input id="fullName" name="fullName" type="text" class="form-control"
                   value="<c:out value='${sessionScope.currentUser.fullName}'/>" required minlength="2">
        </div>
        <div class="form-group">
            <label for="phone">Phone</label>
            <input id="phone" name="phone" type="tel" class="form-control"
                   value="<c:out value='${sessionScope.currentUser.phone}'/>">
        </div>
        <button type="submit" class="btn btn-primary">Save Changes</button>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
