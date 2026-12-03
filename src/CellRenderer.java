import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Draws ordinary table cells: striped rows, padding, number alignment and
 * friendly formats:
 *   LocalDate  2027-06-20  ->  "20 Jun 2027"
 *   BigDecimal 1020        ->  "1,020.00"
 *   Long (days left) -5    ->  "5 days ago" (red),  0 -> "Today",  12 -> "12 days"
 *
 * OOP concepts: INHERITANCE (extends DefaultTableCellRenderer) and OVERRIDING
 * (getTableCellRendererComponent). StatusPillRenderer extends this class in turn.
 */
public class CellRenderer extends DefaultTableCellRenderer {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, format(value), isSelected, false, row, column);

        setFont(Theme.font(Font.PLAIN, 13));
        setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        setBackground(isSelected ? Theme.SELECTION : (row % 2 == 0 ? Theme.SURFACE : Theme.ZEBRA));
        setForeground(Theme.TEXT);
        setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);

        // Show the full text as a tooltip when the column is too narrow for it.
        String text = getText();
        int needed = getFontMetrics(getFont()).stringWidth(text) + 24;
        int available = table.getColumnModel().getColumn(column).getWidth();
        setToolTipText(needed > available ? text : null);

        if (value instanceof Long) {                     // "Days left" column
            long days = (Long) value;
            if (days < 0) {
                setForeground(Theme.DANGER);
            } else if (days <= Medicine.EXPIRY_WARNING_DAYS) {
                setForeground(Theme.WARNING);
            }
            setFont(Theme.font(Font.BOLD, 13));
        } else if (value instanceof Integer && (Integer) value < Medicine.LOW_STOCK_THRESHOLD) {
            setForeground(Theme.STOCK);                  // low quantity in purple
            setFont(Theme.font(Font.BOLD, 13));
        }
        return this;
    }

    /** Converts a cell value to the text shown on screen. */
    protected String format(Object value) {
        if (value instanceof LocalDate) {
            return DATE.format((LocalDate) value);
        }
        if (value instanceof BigDecimal) {
            return String.format(Locale.ENGLISH, "%,.2f", (BigDecimal) value);
        }
        if (value instanceof Long) {
            long d = (Long) value;
            if (d < 0) {
                return (-d) + (d == -1 ? " day ago" : " days ago");
            }
            if (d == 0) {
                return "Today";
            }
            return d + (d == 1 ? " day" : " days");
        }
        return value == null ? "" : value.toString();
    }
}
