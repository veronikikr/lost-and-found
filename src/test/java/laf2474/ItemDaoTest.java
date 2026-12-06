package laf2474;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ItemDaoTest {

    @TempDir
    Path tempDir;

    ItemDao dao;

    @BeforeEach
    void setUp() throws SQLException {
        // Αρχείο και όχι ":memory:", γιατί το DAO ανοίγει νέα σύνδεση σε κάθε κλήση.
        dao = new ItemDao(tempDir.resolve("test.db").toString());
        dao.createSchemaIfMissing();
    }

    @Test
    void startsEmpty() throws SQLException {
        assertTrue(dao.findAll("").isEmpty());
    }

    @Test
    void createSchemaTwiceIsHarmless() throws SQLException {
        dao.insert("κλειδιά", "Μαρία", "είσοδος");
        dao.createSchemaIfMissing();
        assertEquals(1, dao.findAll(null).size());
    }

    @Test
    void insertThenFindById() throws SQLException {
        dao.insert("Μαύρο πορτοφόλι", "Γιώργος", "Βιβλιοθήκη");
        List<Item> all = dao.findAll(null);
        assertEquals(1, all.size());

        Item stored = all.get(0);
        Optional<Item> found = dao.findById(stored.getId());
        assertTrue(found.isPresent());
        assertEquals("Μαύρο πορτοφόλι", found.get().getDescription());
        assertEquals("Γιώργος", found.get().getFinder());
        assertEquals("Βιβλιοθήκη", found.get().getLocation());
    }

    @Test
    void findByMissingIdIsEmpty() throws SQLException {
        assertTrue(dao.findById(999).isEmpty());
    }

    @Test
    void newestItemsComeFirst() throws SQLException {
        dao.insert("πρώτο", "Α", "");
        dao.insert("δεύτερο", "Β", "");
        List<Item> all = dao.findAll(null);
        assertEquals("δεύτερο", all.get(0).getDescription());
        assertEquals("πρώτο", all.get(1).getDescription());
    }

    @Test
    void updateChangesTheRow() throws SQLException {
        dao.insert("παλιά", "Α", "χώρος 1");
        int id = dao.findAll(null).get(0).getId();

        assertTrue(dao.update(id, "νέα", "Β", "χώρος 2"));

        Item updated = dao.findById(id).orElseThrow();
        assertEquals("νέα", updated.getDescription());
        assertEquals("Β", updated.getFinder());
        assertEquals("χώρος 2", updated.getLocation());
    }

    @Test
    void updateOfMissingIdReturnsFalse() throws SQLException {
        assertFalse(dao.update(999, "x", "y", "z"));
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        dao.insert("κλειδιά", "Μαρία", "");
        int id = dao.findAll(null).get(0).getId();

        assertTrue(dao.delete(id));
        assertTrue(dao.findAll(null).isEmpty());
        assertFalse(dao.delete(id));
    }

    @Test
    void searchMatchesAnyColumn() throws SQLException {
        dao.insert("κόκκινο ομπρέλα", "Νίκος", "Αμφιθέατρο");
        dao.insert("κλειδιά", "Μαρία", "Γραμματεία");

        assertEquals(1, dao.findAll("ομπρέλα").size());   // description
        assertEquals(1, dao.findAll("Μαρία").size());     // finder
        assertEquals(1, dao.findAll("Γραμματεία").size()); // location
        assertEquals(0, dao.findAll("κανένα").size());
        assertEquals(2, dao.findAll("  ").size());         // κενός όρος = όλα
    }

    @Test
    void searchTreatsWildcardsAsPlainCharacters() throws SQLException {
        dao.insert("έκπτωση 50% σε όλα", "Α", "");
        dao.insert("κανονικό αντικείμενο", "Β", "");

        assertEquals(1, dao.findAll("50%").size());
        assertEquals(0, dao.findAll("%%%").size());
        assertEquals(0, dao.findAll("_").size());
    }

    @Test
    void sqlInjectionAttemptIsStoredAsPlainText() throws SQLException {
        String evil = "'); DROP TABLE LostAndFound; --";
        dao.insert(evil, "Hacker", evil);

        List<Item> all = dao.findAll(null);
        assertEquals(1, all.size());
        assertEquals(evil, all.get(0).getDescription());

        // και η αναζήτηση με τέτοιο όρο δεν σπάει τίποτα
        assertEquals(1, dao.findAll("DROP TABLE").size());
        assertEquals(1, dao.findAll(null).size());
    }

    @Test
    void escapeLikeEscapesSpecialCharacters() {
        assertEquals("50\\%", ItemDao.escapeLike("50%"));
        assertEquals("a\\_b", ItemDao.escapeLike("a_b"));
        assertEquals("a\\\\b", ItemDao.escapeLike("a\\b"));
    }
}
