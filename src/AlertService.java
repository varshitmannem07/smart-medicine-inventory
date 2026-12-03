import java.time.LocalDate;
import java.util.List;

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
