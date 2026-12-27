<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<h1>Personnes</h1>
<form action="${pageContext.request.contextPath}/personnes" method="post">
    <input type="text" name="personne.nom" placeholder="Nom">
    <input type="text" name="personne.prenom" placeholder="Prenom">
    <button type="submit">Ajouter</button>
</form>
<p>${message}</p>
<%-- c:out : affiche le texte tel quel, meme s'il contient du HTML --%>
<ul>
    <c:forEach items="${personnes}" var="p">
        <li>${p.id} : <c:out value="${p.nom}"/> <c:out value="${p.prenom}"/></li>
    </c:forEach>
</ul>
