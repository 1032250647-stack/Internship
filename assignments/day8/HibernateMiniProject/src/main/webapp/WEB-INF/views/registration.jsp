<%@ page contentType="text/html;charset=UTF-8" language="java" %>

    <!DOCTYPE html>
    <html>

    <head>
        <title>Student Registration</title>

        <style>
            body {
                font-family: Arial, sans-serif;
                background: #f4f6fb;
                display: flex;
                justify-content: center;
                align-items: center;
                min-height: 100vh;
            }

            .container {
                background: white;
                width: 350px;
                padding: 30px;
                border-radius: 12px;
                box-shadow: 0 3px 12px #ddd;
            }

            h1 {
                text-align: center;
                color: #333;
            }

            label {
                display: block;
                margin-top: 20px;
            }

            input {
                width: 100%;
                padding: 10px;
                margin-top: 8px;
                box-sizing: border-box;
                border: 1px solid #ccc;
                border-radius: 5px;
            }

            button {
                width: 100%;
                margin-top: 25px;
                padding: 12px;
                background: #5145cd;
                color: white;
                border: none;
                border-radius: 5px;
                cursor: pointer;
            }
        </style>
    </head>

    <body>

        <div class="container">

            <h1>Course Registration</h1>

            <form action="${pageContext.request.contextPath}/register" method="post">

                <label>Student ID</label>

                <input type="number" name="studentId" placeholder="Enter your student ID" required min="1">

                <input type="hidden" name="courseId" value="${courseId}">

                <button type="submit">
                    Submit Registration
                </button>

            </form>

        </div>

    </body>

    </html>