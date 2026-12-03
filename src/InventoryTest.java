import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Automated tests for the business logic and file storage (no GUI needed).
 *
 * - Uses a TEMPORARY CSV file, so data/medicines.csv is never changed.
 * - Uses a FIXED date (29 November 2026), so the expiry results are the same
 *   whenever the tests are run.
 * - Prints "PASS | name" for each check and stops with an AssertionError at the
 *   first failure.
 *
 * Run:  java -cp out InventoryTest
 * TC01-TC16 match the table in Section 9 of the report.
 * TC17-TC22 cover the version 2 features (stock value, dashboard statistics,
 * receive/dispense stock, next ID, report export).
 */
public class InventoryTest {

    private static int passed = 0;

    /** Records one check. Throws AssertionError if the condition is false. */
    static void check(String name, boolean ok) {
        if (!ok) {
            throw new AssertionError("FAIL | " + name);
        }
        passed++;
        System.out.printf("PASS | TC%02d %s%n", passed, name);
    }

    /** Helper that builds a test medicine with the given ID, quantity and expiry date. */
    static Medicine med(String id, int qty, LocalDate expiry) {
        return new Medicine(id, "Test medicine", "Test", "B1", qty,
                new BigDecimal("2.50"), expiry);
    }

    public static void main(String[] args) throws Exception {
        LocalDate today = LocalDate.of(2026, 11, 29);
        Path dir = Files.createTempDirectory("med-test");
        Path csv = dir.resolve("test.csv");

        try {
            // TC01: no file yet, so the manager starts empty
            InventoryManager m = new InventoryManager(new FileManager(csv));
            check("Missing file initializes empty", m.all().isEmpty());

            // TC02-TC04: add a batch that expired yesterday and has 9 units
            m.addMedicine(med("A", 9, today.minusDays(1)));
            check("Add record", m.all().size() == 1);
            check("Past expiry", m.all().get(0).isExpired(today));
            check("Low stock at 9", m.all().get(0).lowStock());

            // TC05-TC07: expiry boundaries (day 0 and day 30 are "soon", day 31 is not)
            check("Expiry today",
                    med("B", 10, today).expiryStatus(today).equals("Expiring soon"));
            check("30 day boundary",
                    med("B", 10, today.plusDays(30)).expiryStatus(today).equals("Expiring soon"));
            check("31 day boundary",
                    med("B", 10, today.plusDays(31)).expiryStatus(today).equals("Not near expiry"));

            // TC08: exactly 10 units is NOT low stock
            check("Stock boundary 10", !med("B", 10, today).lowStock());

            // TC09: a negative quantity throws InvalidMedicineException
            boolean rejected = false;
            try {
                med("C", -1, today);
            } catch (InvalidMedicineException e) {
                rejected = true;
            }
            check("Negative quantity rejected", rejected);

            // TC10: "a" clashes with the existing "A" (IDs are compared ignoring case)
            rejected = false;
            try {
                m.addMedicine(med("a", 10, today));
            } catch (InvalidMedicineException e) {
                rejected = true;
            }
            check("Duplicate ID rejected", rejected);

            // TC11: search ignores case
            check("Search by name", m.searchMedicine("TEST", "All", today).size() == 1);

            // TC12: the batch is expired AND low on stock, so both services report it
            check("Both alert types", m.alerts(today).size() == 2);

            // TC13: update the record
            m.updateMedicine("A", med("A", 20, today.plusDays(45)));
            check("Update record", m.all().get(0).getQuantity() == 20);

            // TC14: a new manager reads the file again and sees the update
            InventoryManager reload = new InventoryManager(new FileManager(csv));
            check("Reload saved record", reload.all().get(0).getQuantity() == 20);

            // TC15: delete, then reload once more to confirm the file changed
            reload.deleteMedicine("A");
            check("Delete persists", new InventoryManager(new FileManager(csv)).all().isEmpty());

            // TC16: 30 February does not exist, so parsing must fail
            rejected = false;
            try {
                LocalDate.parse("2026-02-30");
            } catch (DateTimeParseException e) {
                rejected = true;
            }
            check("Invalid calendar date rejected", rejected);

            // ---- Tests for the features added in version 2 ----------------------

            // TC17: stock value = unit price x quantity (2.50 x 8 = 20.00)
            check("Stock value calculation",
                    med("V", 8, today).getStockValue().compareTo(new BigDecimal("20.00")) == 0);

            // TC18: dashboard statistics for a small mixed inventory
            List<Medicine> sample = List.of(
                    med("S1", 5, today.minusDays(3)),     // expired + low stock
                    med("S2", 50, today.plusDays(10)),    // expiring soon
                    med("S3", 20, today.plusDays(200)));  // not near expiry
            InventoryStats stats = new InventoryStats(sample, today);
            check("Dashboard statistics",
                    stats.getTotal() == 3 && stats.getExpired() == 1
                            && stats.getExpiringSoon() == 1 && stats.getNotNearExpiry() == 1
                            && stats.getLowStock() == 1 && stats.getTotalUnits() == 75
                            && stats.getExpiredValue().compareTo(new BigDecimal("12.50")) == 0);

            // TC19: receiving stock is saved to the file
            InventoryManager s = new InventoryManager(new FileManager(csv));
            s.addMedicine(med("M07", 5, today.plusDays(90)));
            s.adjustStock("M07", 20);
            check("Receive stock persists",
                    new InventoryManager(new FileManager(csv)).find("M07").getQuantity() == 25);

            // TC20: cannot dispense more units than are in stock; quantity unchanged
            rejected = false;
            try {
                s.adjustStock("M07", -26);
            } catch (InvalidMedicineException e) {
                rejected = true;
            }
            check("Over-dispensing rejected", rejected && s.find("M07").getQuantity() == 25);

            // TC21: next suggested ID follows the highest existing number
            check("Next ID suggestion", s.nextId().equals("M08"));

            // TC22: report export writes the header and one row per batch
            Path report = dir.resolve("report.csv");
            new ReportExporter().export(s.all(), today, report);
            List<String> lines = Files.readAllLines(report);
            Files.deleteIfExists(report);
            check("Report export",
                    lines.size() == 2 && lines.get(0).equals(ReportExporter.HEADER)
                            && lines.get(1).startsWith("M07,") && lines.get(1).endsWith(",Not near expiry,Sufficient"));

            System.out.println("TOTAL: " + passed + " passed");
        } finally {
            Files.deleteIfExists(csv);
            Files.deleteIfExists(dir);
        }
    }
}
