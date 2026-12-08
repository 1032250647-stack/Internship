<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Owner Account Pending — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box" style="text-align:center;">
    <span class="badge badge-warning">ACCOUNT STATUS: <c:out value="${sessionScope.currentUser.accountStatus}"/></span>
    <h1 style="margin-top:0.75rem;">Owner Account Pending Approval</h1>
    <p class="equip-meta">
        Thank you for registering as an equipment owner on Rentora, <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong>.
        An administrator must approve your account before you can add equipment or manage rentals.
    </p>
    <div style="margin-top:1rem;">
        <a href="${pageContext.request.contextPath}/equipment" class="btn btn-outline">Browse Equipment Catalogue</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
