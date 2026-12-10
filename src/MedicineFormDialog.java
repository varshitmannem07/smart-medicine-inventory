import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * The Add / Edit medicine form.
 *
 * Features:
 *  - a suggested next ID when adding (e.g. "M16")
 *  - a category drop-down listing the categories in use (you can also type a new one)
 *  - quick date buttons: +1 month, +6 months, +1 year
 *  - a live preview while typing, e.g. "Expires in 12 days -> Expiring soon - Low stock"
 *  - errors appear in red inside the form, which stays open so mistakes are easy to fix
 *
 * OOP concepts:
 *  - INHERITANCE: extends JDialog (a modal window).
 *  - NESTED FUNCTIONAL INTERFACE: SaveAction says what "Save" does. The same form is used
 *    for Add (manager::addMedicine) and Edit (m -> manager.updateMedicine(id, m)).
 *  - EXCEPTION HANDLING: invalid input throws InvalidMedicineException, which is caught
 *    and shown in the form.
 */
public class MedicineFormDialog extends JDialog {

    /** What happens when the user presses Save with valid data. */
    @FunctionalInterface
    public interface SaveAction {
        void save(Medicine medicine) throws Exception;
    }

    private final JTextField idField = field();
    private final JTextField nameField = field();
    private final JComboBox<String> categoryBox;
    private final JTextField batchField = field();
    private final JTextField quantityField = field();
    private final JTextField priceField = field();
    private final JTextField expiryField = field();
    private final JLabel preview = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private final SaveAction action;

    /** The saved medicine, or null if the user cancelled. */
    private Medicine result;

    /**
     * @param owner       the main window
     * @param title       "Add medicine" or "Edit medicine"
     * @param existing    the medicine being edited, or null when adding
     * @param suggestedId ID to pre-fill when adding (ignored when editing)
     * @param categories  categories for the drop-down
     * @param action      what to do with the valid medicine
     */
    public MedicineFormDialog(Frame owner, String title, Medicine existing, String suggestedId,
                              List<String> categories, SaveAction action) {
        super(owner, title, true);   // true = modal: blocks the main window until closed
        this.action = action;

        categoryBox = new JComboBox<>(categories.toArray(new String[0]));
        categoryBox.setEditable(true);
        categoryBox.setFont(Theme.font(Font.PLAIN, 14));
        categoryBox.setPreferredSize(new Dimension(200, 36));

        if (existing == null) {
            idField.setText(suggestedId);
            categoryBox.setSelectedItem("");
        } else {
            idField.setText(existing.getId());
            nameField.setText(existing.getName());
            categoryBox.setSelectedItem(existing.getCategory());
            batchField.setText(existing.getBatchNumber());
            quantityField.setText(String.valueOf(existing.getQuantity()));
            priceField.setText(existing.getPrice().toPlainString());
            expiryField.setText(existing.getExpiryDate().toString());
        }

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        content.add(buildHeader(title, existing == null), BorderLayout.NORTH);
        content.add(buildForm(), BorderLayout.CENTER);
        content.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(content);

        // Live preview whenever the expiry date or quantity changes
        DocumentListener live = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreview();
            }
        };
        expiryField.getDocument().addDocumentListener(live);
        quantityField.getDocument().addDocumentListener(live);
        updatePreview();

        // Esc closes the form without saving
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Put the cursor in the Name field when the form opens
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                nameField.requestFocusInWindow();
            }
        });

        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    /** The saved medicine, or null if the form was cancelled. */
    public Medicine getResult() {
        return result;
    }

    // =========================================================================
    // Layout
    // =========================================================================

    private JPanel buildHeader(String title, boolean adding) {
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(Font.BOLD, 20));
        heading.setForeground(Theme.TEXT);
        JLabel sub = new JLabel(adding
                ? "Enter the details of the new batch. All fields are required."
                : "Change the details of this batch, then press Save.");
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.MUTED);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        header.add(heading);
        header.add(sub);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        addField(form, "Medicine ID", idField, 0, 0, 1);
        addField(form, "Batch number", batchField, 1, 0, 1);
        addField(form, "Medicine name", nameField, 0, 2, 2);
        addField(form, "Category", categoryBox, 0, 4, 1);
        addField(form, "Quantity (units)", quantityField, 1, 4, 1);
        addField(form, "Unit price", priceField, 0, 6, 1);
        addField(form, "Expiry date (YYYY-MM-DD)", expiryField, 1, 6, 1);

        // Quick date buttons under the expiry field
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quick.setOpaque(false);
        quick.add(quickDate("+1 month", 1));
        quick.add(quickDate("+6 months", 6));
        quick.add(quickDate("+1 year", 12));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 8;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 0, 0, 0);
        form.add(quick, c);

        // Live status preview
        preview.setFont(Theme.font(Font.BOLD, 13));
        preview.setOpaque(true);
        preview.setBackground(Theme.ZEBRA);
        preview.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 9;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(16, 0, 0, 0);
        form.add(preview, c);
        return form;
    }

    /** Adds a small grey label with the input underneath it. */
    private void addField(JPanel form, String label, JComponent input, int col, int row, int span) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.MUTED);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = col;
        c.gridy = row;
        c.gridwidth = span;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(row == 0 ? 0 : 12, col == 0 ? 0 : 14, 5, 0);
        form.add(l, c);

        c = new GridBagConstraints();
        c.gridx = col;
        c.gridy = row + 1;
        c.gridwidth = span;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, col == 0 ? 0 : 14, 0, 0);
        form.add(input, c);
    }

    private JPanel buildFooter() {
        errorLabel.setFont(Theme.font(Font.BOLD, 13));
        errorLabel.setForeground(Theme.DANGER);

        RoundedButton cancel = RoundedButton.secondary("Cancel");
        cancel.addActionListener(e -> dispose());
        RoundedButton save = RoundedButton.primary("Save");
        save.addActionListener(e -> save());
        getRootPane().setDefaultButton(save);   // Enter = Save

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(save);

        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);
        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);
        return footer;
    }

    private RoundedButton quickDate(String text, int months) {
        RoundedButton b = RoundedButton.secondary(text);
        b.setFont(Theme.font(Font.PLAIN, 12));
        b.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        b.setFocusable(false);
        b.addActionListener(e -> expiryField.setText(LocalDate.now().plusMonths(months).toString()));
        return b;
    }

    /** A styled text field with a rounded border that turns blue when focused. */
    private static JTextField field() {
        JTextField f = new JTextField(16);
        f.setFont(Theme.font(Font.PLAIN, 14));
        f.setForeground(Theme.TEXT);
        f.setBorder(new RoundedBorder(10, new Insets(7, 10, 7, 10)));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.repaint();
            }
        });
        return f;
    }

    // =========================================================================
    // Behaviour
    // =========================================================================

    /** Shows what status the batch will have, using the same rules as Medicine. */
    private void updatePreview() {
        LocalDate today = LocalDate.now();
        LocalDate expiry;
        try {
            expiry = LocalDate.parse(expiryField.getText().trim());
        } catch (DateTimeParseException e) {
            preview.setForeground(Theme.MUTED);
            preview.setText("Status preview: type the expiry date as YYYY-MM-DD or use a quick button");
            return;
        }

        // A temporary Medicine reuses the real business rule (expiryStatus)
        // instead of copying the 30-day logic here.
        Medicine probe = new Medicine("X", "X", "X", "X", 0, BigDecimal.ZERO, expiry);
        long days = probe.getDaysRemaining(today);
        String status = probe.expiryStatus(today);

        String when;
        if (days < 0) {
            when = "Expired " + (-days) + (days == -1 ? " day ago" : " days ago");
        } else if (days == 0) {
            when = "Expires today";
        } else {
            when = "Expires in " + days + (days == 1 ? " day" : " days");
        }

        String stock = "";
        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            if (qty >= 0 && qty < Medicine.LOW_STOCK_THRESHOLD) {
                stock = "   \u00B7   " + Medicine.STOCK_LOW;
            }
        } catch (NumberFormatException ignored) {
            // quantity not typed yet: no stock preview
        }

        preview.setForeground(Theme.statusColor(status));
        preview.setText("Status preview:  " + when + "  \u2192  " + status + stock);
    }

    /** Validates the form, runs the SaveAction, and closes the form if it succeeds. */
    private void save() {
        try {
            Medicine m = readForm();
            action.save(m);          // add or update; may throw (e.g. duplicate ID)
            result = m;
            dispose();
        } catch (IOException e) {
            showError("Could not save the data file: " + e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        pack();   // make room if the message is long
    }

    /** Converts the fields into a Medicine, with clear messages for bad input. */
    private Medicine readForm() {
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            quantityField.requestFocusInWindow();
            throw new InvalidMedicineException("Quantity must be a whole number, e.g. 25");
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceField.getText().trim());
        } catch (NumberFormatException e) {
            priceField.requestFocusInWindow();
            throw new InvalidMedicineException("Unit price must be a number, e.g. 12.50");
        }

        LocalDate expiry;
        try {
            expiry = LocalDate.parse(expiryField.getText().trim());
        } catch (DateTimeParseException e) {
            expiryField.requestFocusInWindow();
            throw new InvalidMedicineException(
                    "Expiry must be a real date in YYYY-MM-DD format, e.g. 2027-06-20");
        }

        Object category = categoryBox.getEditor().getItem();
        return new Medicine(idField.getText(), nameField.getText(),
                category == null ? "" : category.toString(), batchField.getText(),
                quantity, price, expiry);
    }
}
