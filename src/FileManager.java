import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * File handling:
 *   FileManager     loads and saves data/medicines.csv
 *   ReportExporter  writes the CSV report for Excel
 */

/**
 * FileManager is the data storage layer. It reads and writes medicine records
 * in a CSV (comma-separated values) file, so data survives when the app closes.
 *
 * File format (first line is the header):
 *   id,name,category,batch,quantity,price,expiry
 *   M01,Paracetamol,Analgesic,B101,120,8.50,2027-06-20
 *
 * Java concepts shown here:
 *  - FILE HANDLING with BufferedReader and BufferedWriter
 *  - TRY-WITH-RESOURCES, which closes the file automatically, even after an error
 *  - EXCEPTION HANDLING: a bad row raises an IOException that names the row number,
 *    instead of silently skipping data
 *  - SAFE SAVING: data is first written to a temporary file, then moved over the real
 *    file. If writing fails half-way, the original file is not damaged.
 */
public class FileManager {

    /** The exact header line expected at the top of the CSV file. */
    public static final String HEADER = "id,name,category,batch,quantity,price,expiry";

    /** Number of columns in each data row. */
    private static final int COLUMN_COUNT = 7;

    /** Location of the CSV file, e.g. data/medicines.csv. */
    private final Path path;

    public FileManager(Path path) {
        this.path = path.toAbsolutePath();
    }

    public Path getPath() {
        return path;
    }

    /**
     * Reads all medicines from the CSV file.
     * If the file does not exist yet (first run), an empty list is returned.
     *
     * @throws IOException if the header is wrong or a row cannot be read
     */
    public List<Medicine> loadRecords() throws IOException {
        List<Medicine> result = new ArrayList<>();
        if (!Files.exists(path)) {
            return result;                     // first run: start with an empty inventory
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            // 1. Check the header. Remove an invisible "BOM" character that some editors add.
            String header = reader.readLine();
            if (header != null && header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (!HEADER.equals(header)) {
                throw new IOException("Invalid CSV header in " + path
                        + " (expected: " + HEADER + ")");
            }

            // 2. Convert each remaining line into a Medicine object.
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;                  // ignore blank lines, e.g. at the end of the file
                }
                try {
                    result.add(parseRow(line));
                } catch (RuntimeException e) {
                    throw new IOException("Invalid CSV row " + lineNumber + ": " + line, e);
                }
            }
        }
        return result;
    }

    /** Turns one CSV line into a Medicine. Throws a RuntimeException if a value is invalid. */
    private Medicine parseRow(String line) {
        String[] v = line.split(",", -1);      // -1 keeps empty trailing fields
        if (v.length != COLUMN_COUNT) {
            throw new IllegalArgumentException(
                    "Expected " + COLUMN_COUNT + " columns but found " + v.length);
        }
        return new Medicine(
                v[0],                          // id
                v[1],                          // name
                v[2],                          // category
                v[3],                          // batch
                Integer.parseInt(v[4].trim()), // quantity
                new BigDecimal(v[5].trim()),   // price
                LocalDate.parse(v[6].trim())); // expiry, format YYYY-MM-DD
    }

    /**
     * Writes all medicines to the CSV file, replacing its old contents.
     *
     * @throws IOException if the file cannot be written
     */
    public void saveRecords(List<Medicine> medicines) throws IOException {
        Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(path.getParent(), "inventory-", ".tmp");
        try {
            // 1. Write everything to the temporary file.
            try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
                writer.write(HEADER);
                writer.newLine();
                for (Medicine m : medicines) {
                    writer.write(m.toCsv());
                    writer.newLine();
                }
            }
            // 2. Replace the real file in one step where the operating system supports it.
            try {
                Files.move(temp, path,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);        // clean up if something went wrong
        }
    }
}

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
class ReportExporter {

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
