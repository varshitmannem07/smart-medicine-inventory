/**
 * A custom (user-defined) exception for invalid medicine data, for example a
 * negative quantity, a negative price, an empty name or a duplicate ID.
 *
 * OOP concepts shown here:
 *  - INHERITANCE:        it extends IllegalArgumentException, so it IS-A
 *                        RuntimeException and does not have to be declared with "throws".
 *  - EXCEPTION HANDLING: the GUI catches it and shows the message in an error dialog
 *                        instead of saving bad data or crashing.
 */
public class InvalidMedicineException extends IllegalArgumentException {

    /**
     * @param message explanation shown to the user, e.g. "Negative quantity"
     */
    public InvalidMedicineException(String message) {
        super(message);
    }
}
