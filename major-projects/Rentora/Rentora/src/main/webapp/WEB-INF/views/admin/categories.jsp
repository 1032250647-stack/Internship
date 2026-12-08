<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Categories — Rentora" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Category Management</h1>
<%@ include file="/WEB-INF/views/common/alerts.jspf" %>

<div class="grid-2">
    <div class="card">
        <h2 style="margin-top:0;">Add Category</h2>
        <form action="${pageContext.request.contextPath}/admin/category/add" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <div class="form-group">
                <label for="categoryName">Category Name</label>
                <input id="categoryName" name="categoryName" type="text" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="description">Description</label>
                <textarea id="description" name="description" class="form-control"></textarea>
            </div>
            <button type="submit" class="btn btn-primary">Add Category</button>
        </form>
    </div>

    <div class="card">
        <h2 style="margin-top:0;">Existing Categories</h2>
        <div class="table-wrap">
            <table class="data-table">
                <thead><tr><th>ID</th><th>Category</th><th>Status</th><th>Actions</th></tr></thead>
                <tbody>
                    <c:forEach var="cat" items="${categories}">
                        <tr>
                            <td>#<c:out value="${cat.categoryId}"/></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/admin/category/edit" method="post">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="categoryId" value="${cat.categoryId}">
                                    <input type="text" name="categoryName" value="<c:out value='${cat.categoryName}'/>" class="form-control" style="margin-bottom:0.35rem;font-size:0.85rem;" required>
                                    <input type="text" name="description" value="<c:out value='${cat.description}'/>" class="form-control" style="margin-bottom:0.35rem;font-size:0.82rem;" placeholder="Description">
                                    <button type="submit" class="btn btn-outline btn-sm">Update</button>
                                </form>
                            </td>
                            <td>
                                <span class="badge ${cat.status == 'ACTIVE' ? 'badge-success' : 'badge-warning'}"><c:out value="${cat.status}"/></span>
                            </td>
                            <td>
                                <div class="inline-actions">
                                    <form action="${pageContext.request.contextPath}/admin/category/status" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="categoryId" value="${cat.categoryId}">
                                        <input type="hidden" name="status" value="${cat.status == 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}">
                                        <button type="submit" class="btn btn-outline btn-sm">
                                            <c:out value="${cat.status == 'ACTIVE' ? 'Deactivate' : 'Activate'}"/>
                                        </button>
                                    </form>
                                    <form action="${pageContext.request.contextPath}/admin/category/delete" method="post"
                                          data-confirm="Delete this category?">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="categoryId" value="${cat.categoryId}">
                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
