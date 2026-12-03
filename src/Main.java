import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import java.awt.Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point of the Smart Medicine Inventory & Expiry Alert System.
 *
 * How the three layers are connected:
 *   FileManager      (data layer)      reads/writes data/medicines.csv
 *   InventoryManager (business logic)  uses the FileManager
 *   InventoryGUI     (presentation)    uses the InventoryManager
 *
 * Ways to start it:
 *   java -cp out Main                  (from the project folder)
 *   java -jar MedicineInventory.jar    (or double-click the .jar)
 *   MedicineInventory.exe              (Windows app with Java bundled)
 */
public class Main {

    /** CSV file location relative to a base folder. */
    private static final Path RELATIVE_DATA_FILE = Paths.get("data", "medicines.csv");

    public static void main(String[] args) {
        Path dataFile = dataFile();

        // Swing components must be created on the Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> {
            useSystemLookAndFeel();
            try {
                FileManager files = new FileManager(dataFile);
                InventoryManager manager = new InventoryManager(files);
                new InventoryGUI(manager).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Cannot load inventory from " + dataFile.toAbsolutePath()
                                + "\n\n" + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Uses the operating system's native look for standard controls
     * (drop-downs, scroll bars, file dialogs). If that fails, Java's default look is kept.
     */
    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // keep the default look and feel
        }
        UIManager.put("ToolTip.font", Theme.font(Font.PLAIN, 12));
        UIManager.put("OptionPane.messageFont", Theme.font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", Theme.font(Font.PLAIN, 13));
        ToolTipManager.sharedInstance().setInitialDelay(400);
    }

    /**
     * Decides which CSV file to use:
     *  1. data/medicines.csv in the current folder, if it exists
     *     (normal case: "java -cp out Main" run from the project folder);
     *  2. otherwise data/medicines.csv next to the program itself, i.e. next to
     *     the "out" folder or the .jar file. This is what a double-clicked .jar or
     *     .exe needs, because Windows may start it in a different folder.
     */
    static Path dataFile() {
        if (Files.exists(RELATIVE_DATA_FILE)) {
            return RELATIVE_DATA_FILE;
        }
        try {
            // Folder or .jar file that Main.class was loaded from
            Path code = Paths.get(Main.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            Path base = code.getParent();          // project folder, or the .jar's folder
            if (base != null) {
                return base.resolve(RELATIVE_DATA_FILE);
            }
        } catch (Exception e) {
            // Location unknown: fall back to the current folder below
        }
        return RELATIVE_DATA_FILE;
    }
}
