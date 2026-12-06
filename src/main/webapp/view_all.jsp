<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.*" %>
<!DOCTYPE html>
<html lang="el">
<head>
    <meta charset="UTF-8">
    <title>Εμφάνιση Αντικειμένων</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            text-align: center;
            margin: 50px;
        }
        h1 {
            color: #333;
        }
        table {
            margin: 20px auto;
            border-collapse: collapse;
            width: 80%;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 8px;
            text-align: center;
        }
        th {
            background-color: #f2f2f2;
            font-weight: bold;
        }
        tr:nth-child(even) {
            background-color: #f9f9f9;
        }
        tr:hover {
            background-color: #f1f1f1;
        }
        a {
            display: inline-block;
            margin-top: 20px;
            color: #0066cc;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
        button {
            background-color: #ff4d4d;
            color: white;
            border: none;
            padding: 5px 10px;
            cursor: pointer;
            border-radius: 4px;
        }
        button:hover {
            background-color: #e60000;
        }
        .error {
            color: red;
        }
        footer {
            margin-top: 50px;
            color: gray;
            font-size: 0.9em;
        }
    </style>
</head>
<body>
    <h1>Εμφάνιση Αντικειμένων</h1>

    <%
        // Ανάκτηση δυναμικής διαδρομής της βάσης δεδομένων
        String dbPath = application.getRealPath("/WEB-INF/laf.db");
        String dbURL = "jdbc:sqlite:" + dbPath;

        try {
            // Εγκατάσταση της σύνδεσης με τη βάση δεδομένων
            Class.forName("org.sqlite.JDBC");

            try (Connection connection = DriverManager.getConnection(dbURL)) {
                String query = "SELECT id, description, finder, location FROM LostAndFound"; // Χρησιμοποιούμε τον πίνακα LostAndFound
                try (Statement statement = connection.createStatement();
                     ResultSet resultSet = statement.executeQuery(query)) {
    %>
    <table>
        <thead>
            <tr>
                <th>ΚΩΔΙΚΟΣ</th>
                <th>ΠΕΡΙΓΡΑΦΗ</th>
                <th>ΕΥΡΩΝ</th>
                <th>ΤΟΠΟΘΕΣΙΑ</th>
                <th>ΔΙΑΓΡΑΦΗ</th>
            </tr>
        </thead>
        <tbody>
            <% while (resultSet.next()) { %>
            <tr>
                <td><%= resultSet.getInt("id") %></td>
                <td><%= resultSet.getString("description") %></td>
                <td><%= resultSet.getString("finder") %></td>
                <td><%= resultSet.getString("location") %></td>
                <td>
                    <form method="POST" action="Controller">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<%= resultSet.getInt("id") %>">
                        <button type="submit">Διαγραφή</button>
                    </form>
                </td>
            </tr>
            <% } %>
        </tbody>
    </table>
    <%
                }
            }
        } catch (Exception e) {
    %>
        <p class="error">Πρόβλημα με την ανάκτηση δεδομένων: <%= e.getMessage() %></p>
    <% } %>

    <a href="index.jsp">Επιστροφή στην αρχική σελίδα</a>
    <footer>Δημιουργήθηκε από Βερονίκη Κουρκούτα</footer>
</body>
</html>
