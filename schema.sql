-- Σχήμα της βάσης δεδομένων SQLite (αρχείο laf.db)
CREATE TABLE IF NOT EXISTS LostAndFound (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    description TEXT,
    finder      TEXT NOT NULL,
    location    TEXT
);
