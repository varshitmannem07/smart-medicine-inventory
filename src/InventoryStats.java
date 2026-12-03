import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Summary numbers for the dashboard cards and the chart, calculated once for a given day.
 *
 * Keeping these calculations here (business logic) instead of in the GUI means they can
 * be tested without opening a window (see InventoryTest TC18).
 *
 * OOP concept: ENCAPSULATION. All fields are private and final (the object is immutable),
 * and are read through getters.
 */
public class InventoryStats {

    private final int total;
    private final int expired;
    private final int expiringSoon;
    private final int notNearExpiry;
    private final int lowStock;
    private final int totalUnits;
    private final BigDecimal totalValue;
    private final BigDecimal expiredValue;

    /**
     * @param medicines the batches to summarise
     * @param today     the date used to decide expiry status
     */
    public InventoryStats(List<Medicine> medicines, LocalDate today) {
        int exp = 0, soon = 0, ok = 0, low = 0, units = 0;
        BigDecimal value = BigDecimal.ZERO;
        BigDecimal lost = BigDecimal.ZERO;

        for (Medicine m : medicines) {
            String status = m.expiryStatus(today);
            if (status.equals(Medicine.STATUS_EXPIRED)) {
                exp++;
                lost = lost.add(m.getStockValue());
            } else if (status.equals(Medicine.STATUS_EXPIRING_SOON)) {
                soon++;
            } else {
                ok++;
            }
            if (m.lowStock()) {
                low++;
            }
            units += m.getQuantity();
            value = value.add(m.getStockValue());
        }

        this.total = medicines.size();
        this.expired = exp;
        this.expiringSoon = soon;
        this.notNearExpiry = ok;
        this.lowStock = low;
        this.totalUnits = units;
        this.totalValue = value;
        this.expiredValue = lost;
    }

    /** Number of batches. */
    public int getTotal() {
        return total;
    }

    public int getExpired() {
        return expired;
    }

    public int getExpiringSoon() {
        return expiringSoon;
    }

    public int getNotNearExpiry() {
        return notNearExpiry;
    }

    public int getLowStock() {
        return lowStock;
    }

    /** Units in stock across all batches. */
    public int getTotalUnits() {
        return totalUnits;
    }

    /** Sum of price x quantity for every batch. */
    public BigDecimal getTotalValue() {
        return totalValue;
    }

    /** Value of the stock that has already expired (money at risk). */
    public BigDecimal getExpiredValue() {
        return expiredValue;
    }
}
