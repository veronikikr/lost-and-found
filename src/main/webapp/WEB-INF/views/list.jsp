<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="el">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Εμφάνιση Αντικειμένων</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<main>
    <h1>Εμφάνιση Αντικειμένων</h1>

    <c:if test="${not empty flash}">
        <p class="message"><c:out value="${flash}"/></p>
    </c:if>
    <c:if test="${not empty flashError}">
        <p class="error"><c:out value="${flashError}"/></p>
    </c:if>

    <div class="toolbar">
        <form class="search" method="get" action="${pageContext.request.contextPath}/items">
            <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Αναζήτηση...">
            <button type="submit">Αναζήτηση</button>
            <c:if test="${not empty q}">
                <a href="${pageContext.request.contextPath}/items">Καθαρισμός</a>
            </c:if>
        </form>
        <a class="button" href="${pageContext.request.contextPath}/items?action=new">Νέο αντικείμενο</a>
    </div>

    <c:choose>
        <c:when test="${empty items}">
            <p class="empty">
                <c:choose>
                    <c:when test="${not empty q}">Δεν βρέθηκαν αντικείμενα για «<c:out value="${q}"/>».</c:when>
                    <c:otherwise>Δεν υπάρχουν καταχωρημένα αντικείμενα.</c:otherwise>
                </c:choose>
            </p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>ΚΩΔΙΚΟΣ</th>
                    <th>ΠΕΡΙΓΡΑΦΗ</th>
                    <th>ΕΥΡΩΝ</th>
                    <th>ΤΟΠΟΘΕΣΙΑ</th>
                    <th>ΕΝΕΡΓΕΙΕΣ</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr>
                        <td><c:out value="${item.id}"/></td>
                        <td><c:out value="${item.description}"/></td>
                        <td><c:out value="${item.finder}"/></td>
                        <td><c:out value="${item.location}"/></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/items?action=edit&amp;id=${item.id}">Επεξεργασία</a>
                            <form class="inline" method="post" action="${pageContext.request.contextPath}/items"
                                  onsubmit="return confirm('Να διαγραφεί το αντικείμενο;');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${item.id}">
                                <button type="submit" class="danger">Διαγραφή</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <p><a href="${pageContext.request.contextPath}/index.jsp">Επιστροφή στην αρχική σελίδα</a></p>
    <footer>Δημιουργήθηκε από Βερονίκη Κουρκούτα</footer>
</main>
</body>
</html>
