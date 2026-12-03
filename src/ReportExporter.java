import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Writes an inventory report as a CSV file that opens directly in Excel.
 * Each row is one batch, with its calculated stock value, days left and statuses,
 * so a store owner can print or share the current situation.
 *
 * Example row:
 *   M04,Amoxicillin 250mg,Antibiotic,B104,15,20.00,300.00,2026-11-01,-32,Expired,Sufficient
 *
 * Java concepts: FILE HANDLING with BufferedWriter and try-with-resources.
 */
public class ReportExporter {

    /** First line of the exported file. */
    public static final String HEADER = "ID,Name,Category,Batch,Quantity,Unit price,"
            + "Stock value,Expiry date,Days left,Expiry status,Stock status";

    /**
     * Writes the report, replacing the file if it already exists.
     *
     * @param medicines batches to include, in the order given
     * @param today     date used for "days left" and statuses
     * @param file      where to write the CSV
     * @throws IOException if the file cannot be written
     */
    public void export(List<Medicine> medicines, LocalDate today, Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(HEADER);
            writer.newLine();
            for (Medicine m : medicines) {
                writer.write(String.join(",",
                        m.getId(),
                        m.getName(),
                        m.getCategory(),
                        m.getBatchNumber(),
                        String.valueOf(m.getQuantity()),
                        m.getPrice().toPlainString(),
                        m.getStockValue().toPlainString(),
                        m.getExpiryDate().toString(),
                        String.valueOf(m.getDaysRemaining(today)),
                        m.expiryStatus(today),
                        m.stockStatus()));
                writer.newLine();
            }
        }
    }
}
