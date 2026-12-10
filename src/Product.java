/*
 * The data model's base class and its custom exception:
 *   Product                  abstract base class (name, quantity)
 *   InvalidMedicineException thrown for invalid medicine data
 */

/**
 * Product is the abstract parent class for any item that a store keeps in stock.
 *
 * OOP concepts shown here:
 *  - ABSTRACTION:   the class is abstract, so nobody can create a plain "Product".
 *                   It declares getDetails() but leaves the body to each subclass.
 *  - ENCAPSULATION: the fields are private. Other classes must use the getters and
 *                   setQuantity(), and setQuantity() refuses a negative value.
 */
public abstract class Product {

    /** Name of the product, e.g. "Paracetamol". Final, so it cannot change after creation. */
    private final String name;

    /** Number of units currently in stock. Never negative. */
    private int quantity;

    /**
     * Constructor used by subclasses (it is protected, not public).
     *
     * @param name     product name
     * @param quantity units in stock; must be 0 or more
     * @throws InvalidMedicineException if the quantity is negative
     */
    protected Product(String name, int quantity) {
        this.name = name;
        setQuantity(quantity);   // reuse the validation in the setter
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * Changes the stock quantity. This is the only way to change it, so a negative
     * stock value can never be stored.
     *
     * @throws InvalidMedicineException if quantity is negative
     */
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new InvalidMedicineException("Negative quantity");
        }
        this.quantity = quantity;
    }

    /**
     * Returns a short, human-readable description of the product.
     * Abstract: every concrete subclass must decide what its details look like.
     */
    public abstract String getDetails();
}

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
class InvalidMedicineException extends IllegalArgumentException {

    /**
     * @param message explanation shown to the user, e.g. "Negative quantity"
     */
    public InvalidMedicineException(String message) {
        super(message);
    }
}
