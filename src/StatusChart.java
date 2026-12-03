import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Locale;

/**
 * A donut chart of expiry status (Expired / Expiring soon / Not near expiry),
 * drawn with Java 2D graphics, with the total in the middle and a legend
 * with counts and percentages.
 *
 * OOP concepts: INHERITANCE (extends JPanel) and OVERRIDING (paintComponent,
 * getPreferredSize). No chart library is used.
 */
public class StatusChart extends JPanel {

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
