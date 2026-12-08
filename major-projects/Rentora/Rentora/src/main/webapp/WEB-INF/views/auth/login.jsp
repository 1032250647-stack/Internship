<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Login — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box">
    <h1 style="margin-top:0;">Sign in to Rentora</h1>
    <p class="equip-meta">Rent equipment or manage your listings and bookings.</p>

    <c:if test="${param.registered == '1'}">
        <div class="alert alert-success">Account created! You can now sign in.</div>
    </c:if>
    <c:if test="${param.registeredOwner == '1'}">
        <div class="alert alert-info">Owner account registered! You can sign in once an admin approves your account (currently PENDING).</div>
    </c:if>
    <c:if test="${param.loggedOut == '1'}">
        <div class="alert alert-info">You have been signed out.</div>
    </c:if>
    <c:if test="${param.authRequired == '1'}">
        <div class="alert alert-warning">Please sign in to continue.</div>
    </c:if>
    <c:if test="${param.blocked == '1'}">
        <div class="alert alert-danger">Your account is blocked. Contact an administrator.</div>
    </c:if>
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <div class="form-group">
            <label for="email">Email Address</label>
            <input id="email" name="email" type="email" class="form-control"
                   value="<c:out value='${emailValue}'/>" required autofocus>
        </div>
        <div class="form-group">
            <label for="password">Password</label>
            <input id="password" name="password" type="password" class="form-control" required>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%;">Sign In</button>
    </form>

    <p style="margin-top:1rem;font-size:0.9rem;text-align:center;">
        New to Rentora? <a href="${pageContext.request.contextPath}/register">Create an account</a>
    </p>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
