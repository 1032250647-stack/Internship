<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page Not Found — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card auth-box" style="text-align:center;">
    <h1>404 — Page Not Found</h1>
    <p class="equip-meta">The equipment listing or page you requested could not be found.</p>
    <div style="margin-top:1rem;">
        <a href="${pageContext.request.contextPath}/equipment" class="btn btn-primary">Browse Equipment</a>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
