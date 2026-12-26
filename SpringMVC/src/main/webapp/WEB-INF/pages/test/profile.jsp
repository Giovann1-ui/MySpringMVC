<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1>Profil</h1>
<%-- user et visites sont lus directement dans la session, le controller ne les envoie pas --%>
<p>Utilisateur : ${sessionScope.user}</p>
<p>Visites : ${sessionScope.visites}</p>
<p>Session : ${sessionId}</p>
<a href="${pageContext.request.contextPath}/profile">Recharger</a>
<a href="${pageContext.request.contextPath}/logout">Se deconnecter</a>
