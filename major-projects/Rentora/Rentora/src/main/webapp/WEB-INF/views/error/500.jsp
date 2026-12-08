<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Unexpected Error — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box" style="text-align:center;">
    <h1>Something went wrong</h1>
    <p class="equip-meta">We encountered an unexpected server error while processing your request. Please try again.</p>
    <div style="margin-top:1rem;">
        <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Back to Home</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
