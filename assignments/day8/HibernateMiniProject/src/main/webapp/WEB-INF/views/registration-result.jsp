<%@ page contentType="text/html;charset=UTF-8" language="java" %>

    <!DOCTYPE html>
    <html>

    <head>
        <title>Registration Result</title>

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
                width: 400px;
                padding: 35px;
                border-radius: 12px;
                text-align: center;
                box-shadow: 0 3px 12px #ddd;
            }

            h1 {
                color: #333;
            }

            p {
                font-size: 17px;
                color: #555;
                margin: 25px 0;
            }

            a {
                display: inline-block;
                background: #5145cd;
                color: white;
                text-decoration: none;
                padding: 12px 20px;
                border-radius: 5px;
            }
        </style>
    </head>

    <body>

        <div class="container">

            <h1>Registration Result</h1>

            <p>${message}</p>

            <a href="${pageContext.request.contextPath}/courses">
                Back to Courses
            </a>

        </div>

    </body>

    </html>