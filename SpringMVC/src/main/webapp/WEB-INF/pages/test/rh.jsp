<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1>Page RH</h1>
<p>${sessionScope.user} (${sessionScope.role})</p>
<a href="${pageContext.request.contextPath}/logout">Se deconnecter</a>
