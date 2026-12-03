<html>

<body>

    <h2>Student Login</h2>

    <form method="post">

        Username:
        <input type="text" name="username" required>
        <br><br>

        Password:
        <input type="password" name="password" required>
        <br><br>

        <input type="submit" value="Login">

    </form>

    <% String username=request.getParameter("username"); if (username !=null) { %>

        <h2>Welcome ${param.username}!</h2>
        <p>You have successfully logged in.</p>

        <% } %>

</body>

</html>