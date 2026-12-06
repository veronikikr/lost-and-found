package laf2474;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Ο μοναδικός Controller της εφαρμογής.
 *
 * GET  /items                     λίστα (προαιρετικά ?q=όρος αναζήτησης)
 * GET  /items?action=new          φόρμα νέου αντικειμένου
 * GET  /items?action=edit&id=N    φόρμα επεξεργασίας
 * POST /items  action=insert      καταχώρηση
 * POST /items  action=update      ενημέρωση
 * POST /items  action=delete      διαγραφή
 *
 * Μετά από κάθε POST γίνεται redirect (Post/Redirect/Get), ώστε το refresh
 * της σελίδας να μην ξαναστέλνει τη φόρμα.
 */
@WebServlet("/items")
public class Controller extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String VIEW_LIST = "/WEB-INF/views/list.jsp";
    private static final String VIEW_FORM = "/WEB-INF/views/form.jsp";

    private transient ItemDao dao;

    @Override
    public void init() throws ServletException {
        // Η διαδρομή της βάσης μπορεί να οριστεί με τη μεταβλητή περιβάλλοντος LAF_DB_PATH.
        // Αλλιώς χρησιμοποιείται το WEB-INF/laf.db (δημιουργείται αυτόματα).
        String dbPath = System.getenv("LAF_DB_PATH");
        if (dbPath == null || dbPath.isBlank()) {
            dbPath = getServletContext().getRealPath("/WEB-INF/laf.db");
        }
        if (dbPath == null) {
            throw new ServletException(
                    "Δεν βρέθηκε διαδρομή για τη βάση. Όρισε τη μεταβλητή περιβάλλοντος LAF_DB_PATH.");
        }
        try {
            dao = new ItemDao(dbPath);
            dao.createSchemaIfMissing();
        } catch (SQLException | IllegalStateException e) {
            throw new ServletException("Αδυναμία αρχικοποίησης της βάσης δεδομένων.", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            switch (param(request, "action")) {
                case "new" -> showForm(request, response, new Item(0, "", "", ""), List.of());
                case "edit" -> showEdit(request, response);
                default -> showList(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Σφάλμα βάσης δεδομένων.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8"); // ώστε τα ελληνικά να διαβάζονται σωστά
        try {
            switch (param(request, "action")) {
                case "insert" -> doInsert(request, response);
                case "update" -> doUpdate(request, response);
                case "delete" -> doDelete(request, response);
                default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Άγνωστη ενέργεια.");
            }
        } catch (SQLException e) {
            throw new ServletException("Σφάλμα βάσης δεδομένων.", e);
        }
    }

    // ---- GET ----

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String q = param(request, "q");
        moveFlashToRequest(request, "flash");
        moveFlashToRequest(request, "flashError");
        request.setAttribute("items", dao.findAll(q));
        request.setAttribute("q", q);
        request.getRequestDispatcher(VIEW_LIST).forward(request, response);
    }

    private void showEdit(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = parseId(request.getParameter("id"));
        Optional<Item> item = id == null ? Optional.empty() : dao.findById(id);
        if (item.isEmpty()) {
            flash(request, "flashError", "Το αντικείμενο δεν βρέθηκε.");
            redirectToList(request, response);
            return;
        }
        showForm(request, response, item.get(), List.of());
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          Item item, List<String> errors) throws ServletException, IOException {
        request.setAttribute("item", item);
        request.setAttribute("errors", errors);
        request.getRequestDispatcher(VIEW_FORM).forward(request, response);
    }

    // ---- POST ----

    private void doInsert(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String description = param(request, "description");
        String finder = param(request, "finder");
        String location = param(request, "location");

        List<String> errors = ItemValidator.validate(description, finder, location);
        if (!errors.isEmpty()) {
            showForm(request, response, new Item(0, description, finder, location), errors);
            return;
        }
        dao.insert(description, finder, location);
        flash(request, "flash", "Το αντικείμενο καταχωρήθηκε.");
        redirectToList(request, response);
    }

    private void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = parseId(request.getParameter("id"));
        if (id == null) {
            flash(request, "flashError", "Μη έγκυρο id.");
            redirectToList(request, response);
            return;
        }
        String description = param(request, "description");
        String finder = param(request, "finder");
        String location = param(request, "location");

        List<String> errors = ItemValidator.validate(description, finder, location);
        if (!errors.isEmpty()) {
            showForm(request, response, new Item(id, description, finder, location), errors);
            return;
        }
        if (dao.update(id, description, finder, location)) {
            flash(request, "flash", "Το αντικείμενο ενημερώθηκε.");
        } else {
            flash(request, "flashError", "Το αντικείμενο δεν βρέθηκε.");
        }
        redirectToList(request, response);
    }

    private void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Integer id = parseId(request.getParameter("id"));
        if (id == null) {
            flash(request, "flashError", "Μη έγκυρο id.");
        } else if (dao.delete(id)) {
            flash(request, "flash", "Το αντικείμενο διαγράφηκε.");
        } else {
            flash(request, "flashError", "Το αντικείμενο δεν βρέθηκε.");
        }
        redirectToList(request, response);
    }

    // ---- βοηθητικά ----

    /** Η τιμή της παραμέτρου χωρίς κενά στις άκρες ("" αν λείπει). */
    private static String param(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        return v == null ? "" : v.trim();
    }

    /** @return το id ή null αν δεν είναι έγκυρος ακέραιος */
    private static Integer parseId(String s) {
        try {
            return Integer.valueOf(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Μήνυμα που θα εμφανιστεί μία φορά, μετά το redirect. */
    private static void flash(HttpServletRequest request, String key, String message) {
        request.getSession().setAttribute(key, message);
    }

    private static void moveFlashToRequest(HttpServletRequest request, String key) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object value = session.getAttribute(key);
            if (value != null) {
                request.setAttribute(key, value);
                session.removeAttribute(key);
            }
        }
    }

    private static void redirectToList(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/items");
    }
}
