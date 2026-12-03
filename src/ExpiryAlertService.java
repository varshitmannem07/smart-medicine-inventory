import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
public class ExpiryAlertService implements AlertService {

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
