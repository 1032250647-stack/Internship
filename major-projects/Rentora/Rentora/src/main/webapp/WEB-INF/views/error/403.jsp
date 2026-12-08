<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Access Denied — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box" style="text-align:center;">
    <h1>403 — Access Denied</h1>
    <p class="equip-meta">You do not have permission to access this page with your current role.</p>
    <div style="margin-top:1rem;">
        <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Return Home</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
