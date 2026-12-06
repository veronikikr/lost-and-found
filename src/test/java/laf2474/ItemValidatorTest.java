package laf2474;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ItemValidatorTest {

    @Test
    void validInputHasNoErrors() {
        assertTrue(ItemValidator.validate("Μαύρο πορτοφόλι", "Μαρία", "Βιβλιοθήκη").isEmpty());
    }

    @Test
    void descriptionAndLocationAreOptional() {
        assertTrue(ItemValidator.validate("", "Μαρία", "").isEmpty());
        assertTrue(ItemValidator.validate(null, "Μαρία", null).isEmpty());
    }

    @Test
    void finderIsRequired() {
        assertEquals(1, ItemValidator.validate("κλειδιά", "", "είσοδος").size());
        assertEquals(1, ItemValidator.validate("κλειδιά", "   ", "είσοδος").size());
        assertEquals(1, ItemValidator.validate("κλειδιά", null, "είσοδος").size());
    }

    @Test
    void tooLongValuesAreRejected() {
        String longText = "α".repeat(ItemValidator.MAX_DESCRIPTION + 1);
        assertEquals(1, ItemValidator.validate(longText, "Μαρία", "").size());
        assertEquals(1, ItemValidator.validate("", longText, "").size());
        assertEquals(1, ItemValidator.validate("", "Μαρία", longText).size());
    }

    @Test
    void maxLengthIsAccepted() {
        assertTrue(ItemValidator.validate(
                "α".repeat(ItemValidator.MAX_DESCRIPTION),
                "β".repeat(ItemValidator.MAX_FINDER),
                "γ".repeat(ItemValidator.MAX_LOCATION)).isEmpty());
    }
}
