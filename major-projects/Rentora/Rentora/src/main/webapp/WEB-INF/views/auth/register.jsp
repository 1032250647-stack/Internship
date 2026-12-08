<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box">
    <h1 style="margin-top:0;">Create your Rentora account</h1>
    <p class="equip-meta">Choose Customer to rent equipment, or Owner to list your equipment for rent.</p>

    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <form action="${pageContext.request.contextPath}/register" method="post">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

        <div class="form-group">
            <label for="fullName">Full Name</label>
            <input id="fullName" name="fullName" type="text" class="form-control"
                   value="<c:out value='${fullNameValue}'/>" required minlength="2">
        </div>

        <div class="form-group">
            <label for="email">Email Address</label>
            <input id="email" name="email" type="email" class="form-control"
                   value="<c:out value='${emailValue}'/>" required>
        </div>

        <div class="form-group">
            <label for="phone">Phone Number</label>
            <input id="phone" name="phone" type="tel" class="form-control"
                   value="<c:out value='${phoneValue}'/>" placeholder="e.g. 9876543210">
        </div>

        <div class="form-group">
            <label for="role">Account Type</label>
            <select id="role" name="role" class="form-control" required>
                <option value="CUSTOMER" ${roleValue == 'CUSTOMER' ? 'selected' : ''}>Customer (Rent Equipment)</option>
                <option value="OWNER" ${roleValue == 'OWNER' ? 'selected' : ''}>Owner / Rental Business (List Equipment — requires Admin approval)</option>
            </select>
        </div>

        <div class="form-grid">
            <div class="form-group">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" class="form-control" required minlength="6">
            </div>
            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <input id="confirmPassword" name="confirmPassword" type="password" class="form-control" required minlength="6">
            </div>
        </div>

        <button type="submit" class="btn btn-primary" style="width:100%;">Register</button>
    </form>

    <p style="margin-top:1rem;font-size:0.9rem;text-align:center;">
        Already registered? <a href="${pageContext.request.contextPath}/login">Sign in</a>
    </p>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
