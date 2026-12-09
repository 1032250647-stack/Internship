<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <!DOCTYPE html>
        <html>

        <head>
            <title>Available Courses</title>

            <style>
                body {
                    font-family: Arial, sans-serif;
                    background: #f4f6fb;
                    padding: 30px;
                }

                h1 {
                    text-align: center;
                    color: #333;
                }

                .container {
                    max-width: 800px;
                    margin: auto;
                }

                .course {
                    background: white;
                    padding: 20px;
                    margin: 15px 0;
                    border-radius: 10px;
                    box-shadow: 0 2px 8px #ddd;
                }

                button {
                    background: #5145cd;
                    color: white;
                    border: none;
                    padding: 10px 18px;
                    border-radius: 5px;
                    cursor: pointer;
                }

                button:hover {
                    background: #372ca5;
                }
            </style>
        </head>

        <body>

            <div class="container">

                <h1>Available Courses</h1>

                <c:choose>
                    <c:when test="${not empty courses}">

                        <c:forEach var="course" items="${courses}">

                            <div class="course">

                                <h2>${course.name}</h2>

                                <p>
                                    Available Seats:
                                    ${course.availableSeats}
                                </p>

                                <form action="${pageContext.request.contextPath}/register" method="get">

                                    <input type="hidden" name="courseId" value="${course.id}">

                                    <button type="submit">
                                        Register
                                    </button>

                                </form>

                            </div>

                        </c:forEach>

                    </c:when>

                    <c:otherwise>
                        <p>No courses are currently available.</p>
                    </c:otherwise>
                </c:choose>

            </div>

        </body>

        </html>