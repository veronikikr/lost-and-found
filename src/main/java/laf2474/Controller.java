package laf2474;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.sql.*;
import java.util.ArrayList;

@WebServlet("/Controller")
public class Controller extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private String dbURL;

    public Controller() {
        super();
    }

    @Override
    public void init() throws ServletException {
        // Ορισμός της σύνδεσης στη βάση δεδομένων
        String dbpath = getServletContext().getRealPath("/WEB-INF/laf.db");
        dbURL = "jdbc:sqlite:" + dbpath;
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new ServletException("Ο SQLite JDBC driver δεν βρέθηκε.", e);
        }
    }

    // Μέθοδος για διαγραφή στοιχείων από τη βάση δεδομένων
    private void deleteData(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbURL)) {
            String sql = "DELETE FROM LostAndFound WHERE id = ?"; // Χρησιμοποιούμε τον πίνακα LostAndFound
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
        }
    }

    // Μέθοδος για λήψη όλων των αντικειμένων από τη βάση
    private ArrayList<Item> getAllItems() throws SQLException {
        ArrayList<Item> items = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(dbURL)) {
            String sql = "SELECT id, description, finder, location FROM LostAndFound"; // Χρησιμοποιούμε τον πίνακα LostAndFound
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // Δημιουργούμε το αντικείμενο Item
                    Item item = new Item(rs.getInt("id"), rs.getString("description"),
                            rs.getString("finder"), rs.getString("location"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            try {
                deleteData(id);
                response.sendRedirect("Controller?action=view"); // Ανακατεύθυνση για να εμφανιστούν τα υπόλοιπα στοιχεία
            } catch (SQLException e) {
                String errmsg = "Error deleting data: " + e.getMessage();
                response.sendRedirect("view_all.jsp?errmsg=" + URLEncoder.encode(errmsg, "UTF-8"));
            }
        } else if ("view".equals(action)) {
            try {
                ArrayList<Item> items = getAllItems();
                request.setAttribute("items", items);
                request.getRequestDispatcher("/view_all.jsp").forward(request, response);
            } catch (SQLException e) {
                String errmsg = "Error retrieving data: " + e.getMessage();
                response.sendRedirect("view_all.jsp?errmsg=" + URLEncoder.encode(errmsg, "UTF-8"));
            }
        } else {
            response.getWriter().append("Invalid action.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            try {
                // Ανάκτηση του id από το request για να διαγράψουμε το αντίστοιχο αντικείμενο
                int id = Integer.parseInt(request.getParameter("id"));

                // Κλήση της μεθόδου διαγραφής για το συγκεκριμένο id
                deleteData(id);

                // Ανακατεύθυνση στην ίδια σελίδα με την παράμετρο για να φορτώσουμε τα υπόλοιπα αντικείμενα
                response.sendRedirect("Controller?action=view");
            } catch (SQLException e) {
                // Σφάλμα κατά τη διαγραφή
                String errmsg = "Σφάλμα κατά τη διαγραφή: " + e.getMessage();

                // Ανακατεύθυνση για να εμφανιστεί το μήνυμα λάθους
                response.sendRedirect("view_all.jsp?errmsg=" + URLEncoder.encode(errmsg, "UTF-8"));
            } catch (NumberFormatException e) {
                // Σφάλμα αν το id δεν είναι έγκυρο
                String errmsg = "Μη έγκυρο id.";

                // Ανακατεύθυνση για να εμφανιστεί το μήνυμα λάθους
                response.sendRedirect("view_all.jsp?errmsg=" + URLEncoder.encode(errmsg, "UTF-8"));
            }
        } else if ("view".equals(action)) {
            try {
                // Ανάκτηση των αντικειμένων για εμφάνιση
                ArrayList<Item> items = getAllItems();
                request.setAttribute("items", items);

                // Προώθηση του αιτήματος στην JSP για εμφάνιση όλων των αντικειμένων
                request.getRequestDispatcher("/view_all.jsp").forward(request, response);
            } catch (SQLException e) {
                String errmsg = "Σφάλμα κατά την ανάκτηση των δεδομένων: " + e.getMessage();
                response.sendRedirect("view_all.jsp?errmsg=" + URLEncoder.encode(errmsg, "UTF-8"));
            }
        } else {
            response.getWriter().append("Ακαθόριστη ενέργεια.");
        }
    }
}
