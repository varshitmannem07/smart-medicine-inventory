import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * The alert interface and its two implementations:
 *   AlertService        interface: generateAlerts(medicines, today)
 *   ExpiryAlertService  expired / expiring-soon alerts
 *   StockAlertService   low-stock alerts
 */

/**
 * AlertService is the common contract for every kind of alert in the system.
 *
 * OOP concepts shown here:
 *  - INTERFACE:     it only says WHAT an alert service must do (generateAlerts),
 *                   not HOW. ExpiryAlertService and StockAlertService provide the "how".
 *  - POLYMORPHISM:  InventoryManager keeps a List<AlertService> and calls
 *                   generateAlerts() on each one. Java picks the correct
 *                   implementation at runtime (dynamic method dispatch).
 *  - EXTENSIBILITY: a new alert type (e.g. "price changed") can be added by writing
 *                   a new class that implements this interface. No other code changes.
 */
public interface AlertService {

    /**
     * Checks the medicines and returns one message per problem found.
     *
     * @param medicines the medicines to check
     * @param today     the date to compare expiry dates against
     * @return a list of alert messages; empty if there is nothing to report
     */
    List<String> generateAlerts(List<Medicine> medicines, LocalDate today);
}

/**
 * Creates alerts for medicines that are expired or will expire within 30 days.
 *
 * OOP concept: implements the AlertService interface (interface implementation,
 * used polymorphically by InventoryManager).
 *
 * Example messages:
 *   "Amoxicillin (B104): Expired"
 *   "Cetirizine (B102): Expiring soon"
 */
class ExpiryAlertService implements AlertService {

    @Override
    public List<String> generateAlerts(List<Medicine> medicines, LocalDate today) {
        List<String> alerts = new ArrayList<>();
        for (Medicine m : medicines) {
            // 30 days or fewer covers both "Expired" (negative) and "Expiring soon" (0 to 30)
            if (m.getDaysRemaining(today) <= Medicine.EXPIRY_WARNING_DAYS) {
                alerts.add(m.getDetails() + ": " + m.expiryStatus(today));
            }
        }
        return alerts;
    }
}

/**
 * Creates alerts for medicines with fewer than 10 units left.
 *
 * OOP concept: a second implementation of the AlertService interface. Because both
 * services share the same method signature, InventoryManager can treat them the
 * same way (polymorphism).
 *
 * Example message:
 *   "Vitamin C (B103): Low stock"
 */
class StockAlertService implements AlertService {

    @Override
    public List<String> generateAlerts(List<Medicine> medicines, LocalDate today) {
        // "today" is not needed for a stock check, but the interface requires the parameter.
        List<String> alerts = new ArrayList<>();
        for (Medicine m : medicines) {
            if (m.lowStock()) {
                alerts.add(m.getDetails() + ": " + Medicine.STOCK_LOW);
            }
        }
        return alerts;
    }
}
