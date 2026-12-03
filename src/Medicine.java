import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Medicine is one batch of a medicine in the store, for example
 * "Paracetamol, batch B101, 120 units, expires 2027-06-20".
 *
 * OOP concepts shown here:
 *  - INHERITANCE:   Medicine extends Product, so it reuses name, quantity,
 *                   getQuantity() and setQuantity() without rewriting them.
 *  - ABSTRACTION:   it gives the body for Product's abstract getDetails() method.
 *  - ENCAPSULATION: every field is private; values are checked in the constructor.
 *
 * Business rules (kept in one place so the whole program uses the same rules):
 *  - Expired:          the expiry date is before today            (days remaining < 0)
 *  - Expiring soon:    0 to 30 days remaining, both ends included (today counts as "soon")
 *  - Not near expiry:  more than 30 days remaining
 *  - Low stock:        fewer than 10 units (checked separately from expiry)
 */
public class Medicine extends Product {

    // ---- Rule settings -------------------------------------------------------
    /** A batch with this many days or fewer left is "Expiring soon". */
    public static final int EXPIRY_WARNING_DAYS = 30;
    /** A batch with fewer units than this is "Low stock". */
    public static final int LOW_STOCK_THRESHOLD = 10;

    // ---- Status labels (shown in the table and used by the filter) ----------
    public static final String STATUS_EXPIRED = "Expired";
    public static final String STATUS_EXPIRING_SOON = "Expiring soon";
    public static final String STATUS_NOT_NEAR_EXPIRY = "Not near expiry";
    public static final String STOCK_LOW = "Low stock";
    public static final String STOCK_SUFFICIENT = "Sufficient";

    // ---- Medicine-specific fields (name and quantity live in Product) ------
    private final String id;            // unique record ID, e.g. "M01"
    private final String category;      // e.g. "Analgesic"
    private final String batchNumber;   // e.g. "B101"
    private final BigDecimal price;     // unit price; BigDecimal avoids rounding errors of double
    private final LocalDate expiryDate; // e.g. 2027-06-20

    /**
     * Creates a medicine batch after checking every value.
     *
     * @throws InvalidMedicineException if any text is empty or contains a comma,
     *         quote or line break, or if the quantity or price is negative
     */
    public Medicine(String id, String name, String category, String batch,
                    int quantity, BigDecimal price, LocalDate expiry) {
        super(clean(name, "Name"), quantity);           // Product checks the quantity
        this.id = clean(id, "ID");
        this.category = clean(category, "Category");
        this.batchNumber = clean(batch, "Batch");

        Objects.requireNonNull(price, "Price is required");
        if (price.signum() < 0) {
            throw new InvalidMedicineException("Negative price");
        }
        this.price = price;
        this.expiryDate = Objects.requireNonNull(expiry, "Expiry date is required");
    }

    /**
     * Validates one text field and removes spaces at both ends.
     * Commas, quotes and line breaks are rejected because the record is stored
     * as one CSV line, and those characters would break the simple CSV format.
     */
    private static String clean(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidMedicineException(fieldName + " must not be empty");
        }
        if (value.matches("(?s).*[\\r\\n,\"].*")) {
            throw new InvalidMedicineException(
                    fieldName + " must not contain commas, quotes or line breaks");
        }
        return value.trim();
    }

    // ---- Getters (no setters except quantity: a batch's details are fixed) ---
    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    // ---- Expiry and stock logic ---------------------------------------------

    /**
     * Number of calendar days from today until the expiry date.
     * Negative when the medicine has already expired, 0 when it expires today.
     * "today" is a parameter so tests can use a fixed date.
     */
    public long getDaysRemaining(LocalDate today) {
        return ChronoUnit.DAYS.between(today, expiryDate);
    }

    /** True when the expiry date is before today. */
    public boolean isExpired(LocalDate today) {
        return getDaysRemaining(today) < 0;
    }

    /**
     * Expiry status for the given day: "Expired", "Expiring soon" or "Not near expiry".
     */
    public String expiryStatus(LocalDate today) {
        long d = getDaysRemaining(today);
        if (d < 0) {
            return STATUS_EXPIRED;
        } else if (d <= EXPIRY_WARNING_DAYS) {
            return STATUS_EXPIRING_SOON;
        } else {
            return STATUS_NOT_NEAR_EXPIRY;
        }
    }

    /** True when fewer than 10 units are left. Independent of the expiry status. */
    public boolean lowStock() {
        return getQuantity() < LOW_STOCK_THRESHOLD;
    }

    /** "Low stock" or "Sufficient". */
    public String stockStatus() {
        return lowStock() ? STOCK_LOW : STOCK_SUFFICIENT;
    }

    /** Total value of this batch: unit price x quantity. */
    public BigDecimal getStockValue() {
        return price.multiply(BigDecimal.valueOf(getQuantity()));
    }

    /**
     * Returns a copy of this batch with a different quantity.
     * A copy is used (instead of calling setQuantity on this object) so that
     * InventoryManager can save the change first and only then replace the record.
     */
    public Medicine withQuantity(int newQuantity) {
        return new Medicine(id, getName(), category, batchNumber, newQuantity, price, expiryDate);
    }

    /** Implementation of Product's abstract method, e.g. "Paracetamol (B101)". */
    @Override
    public String getDetails() {
        return getName() + " (" + batchNumber + ")";
    }

    /**
     * Converts this batch to one CSV line in the column order
     * id,name,category,batch,quantity,price,expiry.
     */
    public String toCsv() {
        return String.join(",",
                id,
                getName(),
                category,
                batchNumber,
                String.valueOf(getQuantity()),
                price.toPlainString(),
                expiryDate.toString());   // ISO format: YYYY-MM-DD
    }
}
