
<!DOCTYPE html>
<html>
<head>
    <title>Login Page</title>
</head>
<body>
    <h2>User Login</h2>
<%
    String error = (String) request.getAttribute("error");
    if (error != null) {
        out.println("<p style='color:red'>" + error + "</p>");
    }
%>
    <form action="login" method="post">
        Username: <input type="text" name="username" required>
        <br><br>

        Password: <input type="password" name="password" required>
        <br><br>

        <button type="submit">Login</button>
    </form>

</body>
</html>

