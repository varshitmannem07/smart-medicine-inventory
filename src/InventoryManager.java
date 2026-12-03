import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * InventoryManager is the business logic layer (the "controller").
 * The GUI never touches the list or the file directly; it asks this class instead.
 *
 * Responsibilities:
 *  - keep all medicines in an ArrayList in memory
 *  - add, update, delete and search records (CRUD), and receive/dispense stock
 *  - reject duplicate IDs
 *  - save every successful change to the CSV file through FileManager
 *  - collect alerts from all AlertService implementations
 *
 * Java/OOP concepts shown here:
 *  - COLLECTIONS:   ArrayList<Medicine> for the records, HashSet<String> for the duplicate check
 *  - POLYMORPHISM:  List<AlertService> holding two different alert classes
 *  - COMPOSITION:   the manager HAS-A FileManager and HAS alert services
 *  - ENCAPSULATION: the list is private; all() returns a read-only copy
 *
 * Safe-change rule: every change is made on a COPY of the list ("candidate list").
 * The copy is checked and saved first. Only if saving succeeds does the copy replace
 * the real list, so a failed save never shows up as a successful edit.
 */
public class InventoryManager {

    /** All medicine records currently loaded. */
    private final ArrayList<Medicine> medicines = new ArrayList<>();

    /** Used to load and save the CSV file. */
    private final FileManager files;

    /** Every alert type. Polymorphism: each element is a different class. */
    private final List<AlertService> services = List.of(
            new ExpiryAlertService(),
            new StockAlertService());

    /**
     * Loads the saved records from the file.
     *
     * @throws IOException if the file exists but cannot be read
     * @throws InvalidMedicineException if the file contains two records with the same ID
     */
    public InventoryManager(FileManager files) throws IOException {
        this.files = files;
        medicines.addAll(files.loadRecords());
        validate(medicines);
    }

    /** Checks that no two records share an ID ("M01" and "m01" count as the same). */
    private void validate(List<Medicine> list) {
        Set<String> ids = new HashSet<>();
        for (Medicine m : list) {
            // Set.add returns false when the value is already present
            if (!ids.add(m.getId().toLowerCase(Locale.ROOT))) {
                throw new InvalidMedicineException("Duplicate ID: " + m.getId());
            }
        }
    }

    /** Validates, saves, and only then replaces the in-memory list (see class comment). */
    private void commit(ArrayList<Medicine> next) throws IOException {
        validate(next);
        files.saveRecords(next);
        medicines.clear();
        medicines.addAll(next);
    }

    /** Returns a read-only copy so callers cannot change the list behind the manager's back. */
    public List<Medicine> all() {
        return List.copyOf(medicines);
    }

    /** Adds a new medicine and saves the file. */
    public void addMedicine(Medicine m) throws IOException {
        ArrayList<Medicine> next = new ArrayList<>(medicines);
        next.add(m);
        commit(next);
    }

    /** Position of the record with this ID in the list. */
    private int index(String id) {
        for (int i = 0; i < medicines.size(); i++) {
            if (medicines.get(i).getId().equals(id)) {
                return i;
            }
        }
        throw new InvalidMedicineException("Record not found: " + id);
    }

    /** Replaces the record that has the given ID with a new version, then saves. */
    public void updateMedicine(String id, Medicine m) throws IOException {
        ArrayList<Medicine> next = new ArrayList<>(medicines);
        next.set(index(id), m);
        commit(next);
    }

    /** Removes the record with the given ID, then saves. */
    public void deleteMedicine(String id) throws IOException {
        ArrayList<Medicine> next = new ArrayList<>(medicines);
        next.remove(index(id));
        commit(next);
    }

    /** Returns the record with this ID, or throws InvalidMedicineException if there is none. */
    public Medicine find(String id) {
        return medicines.get(index(id));
    }

    /**
     * Receives (positive change) or dispenses (negative change) stock for one batch.
     *
     * @throws InvalidMedicineException if more units are removed than are in stock
     */
    public void adjustStock(String id, int change) throws IOException {
        Medicine current = find(id);
        int newQuantity = current.getQuantity() + change;
        if (newQuantity < 0) {
            throw new InvalidMedicineException("Cannot remove " + (-change) + " units: only "
                    + current.getQuantity() + " in stock");
        }
        updateMedicine(id, current.withQuantity(newQuantity));
    }

    /**
     * Suggests the next free ID: one more than the highest "M" number in use,
     * e.g. M15 -> "M16". Used to pre-fill the Add form.
     */
    public String nextId() {
        int max = 0;
        for (Medicine m : medicines) {
            String id = m.getId();
            if (id.matches("[Mm]\\d+")) {
                max = Math.max(max, Integer.parseInt(id.substring(1)));
            }
        }
        return String.format("M%02d", max + 1);
    }

    /** All categories in use, sorted A-Z without duplicates (for the form's drop-down). */
    public List<String> categories() {
        Set<String> sorted = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Medicine m : medicines) {
            sorted.add(m.getCategory());
        }
        return new ArrayList<>(sorted);
    }

    /** Location of the CSV file (shown in the status bar). */
    public Path getDataFile() {
        return files.getPath();
    }

    /**
     * Searches by ID, name, category or batch (case-insensitive, partial match),
     * then applies the status filter. Linear search, O(n), which is fine for a
     * small store's inventory.
     *
     * @param query  text to look for; empty text matches everything
     * @param filter "All", "Expired", "Expiring soon", "Not near expiry" or "Low stock"
     * @param today  the date used to calculate expiry status
     */
    public List<Medicine> searchMedicine(String query, String filter, LocalDate today) {
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        String f = filter == null ? "All" : filter;

        List<Medicine> out = new ArrayList<>();
        for (Medicine m : medicines) {
            String text = String.join(" ",
                    m.getId(), m.getName(), m.getCategory(), m.getBatchNumber())
                    .toLowerCase(Locale.ROOT);

            boolean matchesText = text.contains(q);
            boolean matchesFilter = f.equals("All")
                    || f.equals(m.expiryStatus(today))
                    || (f.equals(Medicine.STOCK_LOW) && m.lowStock());

            if (matchesText && matchesFilter) {
                out.add(m);
            }
        }
        return out;
    }

    /**
     * Collects the alerts from every alert service.
     * POLYMORPHISM: the same call service.generateAlerts(...) runs
     * ExpiryAlertService's code for one element and StockAlertService's for the other.
     */
    public List<String> alerts(LocalDate today) {
        List<String> result = new ArrayList<>();
        for (AlertService service : services) {
            result.addAll(service.generateAlerts(all(), today));
        }
        return result;
    }
}
