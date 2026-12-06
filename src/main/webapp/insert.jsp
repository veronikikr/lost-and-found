<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.*" %>
<%
    String message = null;
    String errorMessage = null;
    String description = request.getParameter("description") != null ? request.getParameter("description") : "";
    String finder = request.getParameter("finder") != null ? request.getParameter("finder") : "";
    String location = request.getParameter("location") != null ? request.getParameter("location") : "";

    if (request.getMethod().equalsIgnoreCase("POST")) {
        try {
            if (finder.trim().isEmpty()) {
                throw new Exception("Το πεδίο Ευρών είναι υποχρεωτικό.");
            }

            // Παίρνεις το πραγματικό path του αρχείου laf.db στο WEB-INF
            String path = getServletContext().getRealPath("/WEB-INF/laf.db");

            // Δημιουργία σύνδεσης με την SQLite βάση δεδομένων
            String dbURL = "jdbc:sqlite:" + path;
            Class.forName("org.sqlite.JDBC");

            try (Connection connection = DriverManager.getConnection(dbURL)) {
                String query = "INSERT INTO LostAndFound (description, finder, location) VALUES (?, ?, ?)";
                PreparedStatement statement = connection.prepareStatement(query);
                statement.setString(1, description);
                statement.setString(2, finder);
                statement.setString(3, location);
                statement.executeUpdate();

                message = "Η Εισαγωγή ολοκληρώθηκε.";
                description = "";
                finder = "";
                location = "";
            }
        } catch (Exception e) {
            errorMessage = "Πρόβλημα με την εισαγωγή: " + e.getMessage();
        }
    }
%>
<!DOCTYPE html>
<html lang="el">
<head>
    <meta charset="UTF-8">
    <title>Εισαγωγή Αντικειμένων</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            text-align: center;
            margin: 50px;
        }
        h1 {
            color: #333;
        }
        form {
            display: inline-block;
            text-align: left;
            margin-top: 20px;
        }
        label {
            font-weight: bold;
            display: block;
            margin-bottom: 5px;
        }
        input[type="text"] {
            width: 300px;
            padding: 8px;
            margin-bottom: 15px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }
        button {
            background-color: #4CAF50;
            color: white;
            border: none;
            padding: 10px 20px;
            cursor: pointer;
            border-radius: 4px;
        }
        button:hover {
            background-color: #45a049;
        }
        a {
            display: block;
            margin-top: 20px;
            color: #0066cc;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
        .message {
            color: green;
            margin-top: 15px;
        }
        .error {
            color: red;
            margin-top: 15px;
        }
        footer {
            margin-top: 50px;
            color: gray;
            font-size: 0.9em;
        }
    </style>
</head>
<body>
    <h1>Εισαγωγή Αντικειμένων</h1>
    <p>Παρακαλώ δώστε τα ακόλουθα στοιχεία:</p>

    <% if (message != null) { %>
        <div class="message"><%= message %></div>
    <% } %>

    <% if (errorMessage != null) { %>
        <div class="error"><%= errorMessage %></div>
    <% } %>

    <form method="post" action="insert.jsp">
        <label for="description">Περιγραφή:</label>
        <input type="text" id="description" name="description" value="<%= description %>">

        <label for="finder">Ευρών:</label>
        <input type="text" id="finder" name="finder" value="<%= finder %>">

        <label for="location">Τοποθεσία:</label>
        <input type="text" id="location" name="location" value="<%= location %>">

        <button type="submit">Εισαγωγή</button>
    </form>

    <a href="index.jsp">Επιστροφή στην αρχική σελίδα</a>
    <footer>Δημιουργήθηκε από Βερονίκη Κουρκούτα</footer>
</body>
</html>
