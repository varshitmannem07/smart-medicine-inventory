import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
public class StockAlertService implements AlertService {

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
