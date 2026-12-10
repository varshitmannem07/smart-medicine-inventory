import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/*
 * How the table, the alert list and the chart are drawn:
 *   CellRenderer        table cell formats      (extends DefaultTableCellRenderer)
 *   StatusPillRenderer  coloured status badges  (extends CellRenderer)
 *   AlertCellRenderer   one item in the alert list (extends JPanel, implements ListCellRenderer)
 *   StatusChart         donut chart of expiry status (extends JPanel)
 */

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
class CellRenderer extends DefaultTableCellRenderer {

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

/**
 * Draws a status ("Expired", "Expiring soon", "Low stock" ...) as a coloured
 * rounded badge, e.g. red text on a light-red pill for "Expired".
 *
 * OOP concepts:
 *  - INHERITANCE CHAIN: DefaultTableCellRenderer -> CellRenderer -> StatusPillRenderer.
 *    It reuses CellRenderer's striping and selection colours.
 *  - OVERRIDING: getTableCellRendererComponent() picks the colours, and
 *    paintComponent() draws the pill instead of plain text.
 */
class StatusPillRenderer extends CellRenderer {

    private Color pillText = Theme.TEXT;
    private Color pillFill = Theme.BACKGROUND;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String status = value == null ? "" : value.toString();
        pillText = Theme.statusColor(status);
        pillFill = Theme.statusBackground(status);
        setFont(Theme.font(Font.BOLD, 12));
        setToolTipText(status);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);

        // row background (striped / selected), set by CellRenderer
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        // the pill
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        int pillH = 22;
        int pillW = fm.stringWidth(text) + 22;
        int x = 10;
        int y = (getHeight() - pillH) / 2;
        g2.setColor(pillFill);
        g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);

        // small dot + label
        g2.setColor(pillText);
        g2.fillOval(x + 8, y + pillH / 2 - 3, 6, 6);
        int textY = y + (pillH + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(text, x + 18, textY);
        g2.dispose();
    }

    /** The pill needs a few extra pixels of width for the dot. */
    @Override
    protected String format(Object value) {
        return super.format(value) + "  ";
    }
}

/**
 * Draws one alert in the Alerts list as a coloured dot, the medicine name
 * and batch in bold, and the alert type plus a detail underneath:
 *
 *   (o)  Amoxicillin 250mg (B104)
 *        Expired - 32 days ago
 *
 * Alerts arrive as text from the AlertService classes, e.g.
 * "Amoxicillin 250mg (B104): Expired". This renderer splits that text at ": ".
 *
 * OOP concepts:
 *  - INTERFACE IMPLEMENTATION: implements Swing's ListCellRenderer<String>.
 *  - INHERITANCE: extends JPanel to lay out two labels.
 *  - Function<String, String> (a functional interface): the GUI passes in a lambda
 *    that supplies the extra detail, so this class does not need InventoryManager.
 */
class AlertCellRenderer extends JPanel implements ListCellRenderer<String> {

    private final JLabel title = new JLabel();
    private final JLabel detail = new JLabel();
    private final Function<String, String> detailProvider;
    private Color dot = Theme.MUTED;

    /**
     * @param detailProvider given an alert's text, returns extra detail such as
     *                       "12 days left" (may return an empty string)
     */
    public AlertCellRenderer(Function<String, String> detailProvider) {
        super(new BorderLayout());
        this.detailProvider = detailProvider;
        setBorder(BorderFactory.createEmptyBorder(8, 28, 8, 8));

        title.setFont(Theme.font(Font.BOLD, 13));
        title.setForeground(Theme.TEXT);
        detail.setFont(Theme.font(Font.PLAIN, 12));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 1));
        text.setOpaque(false);
        text.add(title);
        text.add(detail);
        add(text, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends String> list, String value,
                                                  int index, boolean isSelected,
                                                  boolean cellHasFocus) {
        String text = value == null ? "" : value;
        int split = text.lastIndexOf(": ");
        String who = split >= 0 ? text.substring(0, split) : text;
        String type = split >= 0 ? text.substring(split + 2) : "";

        dot = Theme.statusColor(type);
        title.setText(who);
        String extra = detailProvider.apply(text);
        detail.setText(extra.isEmpty() ? type : type + "  \u00B7  " + extra);
        detail.setForeground(dot);
        setBackground(isSelected ? Theme.SELECTION : Theme.SURFACE);
        setToolTipText("Click to show this batch in the table");
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // background colour
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.setColor(dot);
        g2.fillOval(9, getHeight() / 2 - 5, 10, 10);
        g2.setColor(Theme.BORDER);
        g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);   // separator
        g2.dispose();
    }
}

/**
 * A donut chart of expiry status (Expired / Expiring soon / Not near expiry),
 * drawn with Java 2D graphics, with the total in the middle and a legend
 * with counts and percentages.
 *
 * OOP concepts: INHERITANCE (extends JPanel) and OVERRIDING (paintComponent,
 * getPreferredSize). No chart library is used.
 */
class StatusChart extends JPanel {

    private static final String[] LABELS = {
            Medicine.STATUS_EXPIRED, Medicine.STATUS_EXPIRING_SOON, Medicine.STATUS_NOT_NEAR_EXPIRY};
    private static final Color[] COLORS = {Theme.DANGER, Theme.WARNING, Theme.SUCCESS};

    private final int[] counts = new int[3];

    /** Smaller version for short windows, leaving more room for the alerts list. */
    private boolean compact;

    public StatusChart() {
        setOpaque(false);
    }

    public void setCompact(boolean compact) {
        if (this.compact != compact) {
            this.compact = compact;
            revalidate();
            repaint();
        }
    }

    /** Updates the numbers and redraws the chart. */
    public void setCounts(int expired, int expiringSoon, int notNearExpiry) {
        counts[0] = expired;
        counts[1] = expiringSoon;
        counts[2] = notNearExpiry;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, compact ? 104 : 150);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);

        int total = counts[0] + counts[1] + counts[2];
        int size = Math.min(getHeight() - 6, 130);
        int thickness = compact ? 16 : 20;
        int x = 4 + thickness / 2;
        int y = (getHeight() - size) / 2 + thickness / 2;
        int d = size - thickness;

        // 1. ring
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        if (total == 0) {
            g2.setColor(Theme.BORDER);
            g2.drawOval(x, y, d, d);
        } else {
            double start = 90;                       // start at 12 o'clock
            for (int i = 0; i < counts.length; i++) {
                if (counts[i] == 0) {
                    continue;
                }
                double sweep = -360.0 * counts[i] / total;   // negative = clockwise
                g2.setColor(COLORS[i]);
                g2.drawArc(x, y, d, d, (int) Math.round(start), (int) Math.round(sweep));
                start += sweep;
            }
        }

        // 2. total in the centre
        int cx = x + d / 2;
        int cy = y + d / 2;
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, 24));
        FontMetrics big = g2.getFontMetrics();
        String totalText = String.valueOf(total);
        g2.drawString(totalText, cx - big.stringWidth(totalText) / 2, cy + 4);
        g2.setFont(Theme.font(Font.PLAIN, 11));
        g2.setColor(Theme.MUTED);
        FontMetrics small = g2.getFontMetrics();
        g2.drawString("batches", cx - small.stringWidth("batches") / 2, cy + 20);

        // 3. legend: two lines per status normally, one line in compact mode
        int gap = compact ? 24 : 36;                 // vertical space per legend row
        int block = 2 * gap + (compact ? 10 : 25);   // height of the whole legend
        int lx = x + d + thickness / 2 + 18;
        int ly = (getHeight() - block) / 2 + 10;
        Font labelFont = Theme.font(Font.PLAIN, 12);
        Font countFont = Theme.font(Font.BOLD, 12);
        for (int i = 0; i < LABELS.length; i++) {
            int rowY = ly + i * gap;
            String pct = total == 0 ? "0%"
                    : String.format(Locale.ENGLISH, "%d%%", Math.round(100.0 * counts[i] / total));
            String count = counts[i] + "  (" + pct + ")";

            g2.setColor(COLORS[i]);
            g2.fillRoundRect(lx, rowY - 9, 10, 10, 4, 4);
            g2.setColor(Theme.TEXT);
            g2.setFont(labelFont);
            g2.drawString(LABELS[i], lx + 16, rowY);

            g2.setFont(countFont);
            g2.setColor(Theme.MUTED);
            if (compact) {                           // narrow: number only, on the same line
                int labelWidth = g2.getFontMetrics(labelFont).stringWidth(LABELS[i]);
                g2.drawString(String.valueOf(counts[i]), lx + 16 + labelWidth + 8, rowY);
            } else {
                g2.drawString(count, lx + 16, rowY + 16);
            }
        }
        g2.dispose();
    }
}
