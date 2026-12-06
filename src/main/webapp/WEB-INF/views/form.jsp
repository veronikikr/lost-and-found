<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isNew" value="${item.id == 0}"/>
<!DOCTYPE html>
<html lang="el">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${isNew ? 'Εισαγωγή Αντικειμένου' : 'Επεξεργασία Αντικειμένου'}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<main>
    <h1><c:out value="${isNew ? 'Εισαγωγή Αντικειμένου' : 'Επεξεργασία Αντικειμένου'}"/></h1>

    <c:if test="${not empty errors}">
        <ul class="error">
            <c:forEach var="e" items="${errors}">
                <li><c:out value="${e}"/></li>
            </c:forEach>
        </ul>
    </c:if>

    <form class="stacked" method="post" action="${pageContext.request.contextPath}/items">
        <input type="hidden" name="action" value="${isNew ? 'insert' : 'update'}">
        <c:if test="${not isNew}">
            <input type="hidden" name="id" value="${item.id}">
        </c:if>

        <label for="description">Περιγραφή</label>
        <textarea id="description" name="description" rows="3" maxlength="500"><c:out value="${item.description}"/></textarea>

        <label for="finder">Ευρών *</label>
        <input type="text" id="finder" name="finder" maxlength="200" required value="<c:out value='${item.finder}'/>">

        <label for="location">Τοποθεσία</label>
        <input type="text" id="location" name="location" maxlength="200" value="<c:out value='${item.location}'/>">

        <div class="actions">
            <button type="submit"><c:out value="${isNew ? 'Εισαγωγή' : 'Αποθήκευση'}"/></button>
            <a class="button secondary" href="${pageContext.request.contextPath}/items">Ακύρωση</a>
        </div>
    </form>

    <footer>Δημιουργήθηκε από Βερονίκη Κουρκούτα</footer>
</main>
</body>
</html>
