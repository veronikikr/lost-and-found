package laf2474;

import java.util.ArrayList;
import java.util.List;

/** Έλεγχος των πεδίων της φόρμας πριν γραφτούν στη βάση. */
public final class ItemValidator {

    public static final int MAX_DESCRIPTION = 500;
    public static final int MAX_FINDER = 200;
    public static final int MAX_LOCATION = 200;

    private ItemValidator() {
    }

    /** @return λίστα μηνυμάτων λάθους (κενή αν όλα είναι έγκυρα) */
    public static List<String> validate(String description, String finder, String location) {
        List<String> errors = new ArrayList<>();
        if (finder == null || finder.isBlank()) {
            errors.add("Το πεδίο Ευρών είναι υποχρεωτικό.");
        } else if (finder.length() > MAX_FINDER) {
            errors.add("Το πεδίο Ευρών δεν μπορεί να ξεπερνά τους " + MAX_FINDER + " χαρακτήρες.");
        }
        if (description != null && description.length() > MAX_DESCRIPTION) {
            errors.add("Η Περιγραφή δεν μπορεί να ξεπερνά τους " + MAX_DESCRIPTION + " χαρακτήρες.");
        }
        if (location != null && location.length() > MAX_LOCATION) {
            errors.add("Η Τοποθεσία δεν μπορεί να ξεπερνά τους " + MAX_LOCATION + " χαρακτήρες.");
        }
        return errors;
    }
}
