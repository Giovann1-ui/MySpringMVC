<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1>Login</h1>
<form action="${pageContext.request.contextPath}/login" method="post">
    <input type="text" name="name" placeholder="Nom">
    <button type="submit">Se connecter</button>
</form>
<p>${message}</p>
