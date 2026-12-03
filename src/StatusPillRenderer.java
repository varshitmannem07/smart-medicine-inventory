import javax.swing.JTable;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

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
public class StatusPillRenderer extends CellRenderer {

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
