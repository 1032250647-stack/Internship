<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!DOCTYPE html>
        <html>

        <head>
            <title>Registration Result</title>
        </head>

        <body>

            <h2>Registration Successful!</h2>

            Name:
            <c:out value="${param.name}" />
            <br><br>

            Roll Number:
            <c:out value="${param.roll}" />
            <br><br>

            Department:
            <c:out value="${param.department}" />
            <br><br>

            <a href="register.jsp">Register Another Student</a>

        </body>

        </html>