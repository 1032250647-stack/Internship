<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <html>

        <body>

            <h2>Student List</h2>

            <c:forEach var="i" begin="1" end="5">
                <p>Student Number: ${i}</p>
            </c:forEach>

        </body>

        </html>