<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <html>

        <body>

            <h2>Student Result</h2>

            <c:set var="marks" value="75" />

            <h3>Marks: ${marks}</h3>

            <c:if test="${marks >= 40}">
                <h3>Result: PASS</h3>
            </c:if>

            <c:choose>
                <c:when test="${marks >= 75}">
                    <h3>Grade: Distinction</h3>
                </c:when>

                <c:when test="${marks >= 40}">
                    <h3>Grade: Pass</h3>
                </c:when>

                <c:otherwise>
                    <h3>Grade: Fail</h3>
                </c:otherwise>
            </c:choose>

        </body>

        </html>