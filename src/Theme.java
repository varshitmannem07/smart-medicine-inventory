import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Colours, fonts and small drawing helpers shared by every screen, so the whole
 * application has one consistent look. Changing a colour here changes it everywhere.
 *
 * Utility class: "final" with a private constructor, so it cannot be extended or created;
 * everything is static.
 */
public final class Theme {

    private Theme() {
    }

    // ---- Base colours ----------------------------------------------------
    public static final Color BACKGROUND = new Color(0xF3F5F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color ZEBRA = new Color(0xF8FAFC);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color SELECTION = new Color(0xDBEAFE);

    public static final Color HEADER_TOP = new Color(0x0B1F3A);
    public static final Color HEADER_BOTTOM = new Color(0x123A6B);

    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color STOCK = new Color(0x7C3AED);
    public static final Color TEAL = new Color(0x0D9488);

    // ---- Light tints used behind status badges ----------------------------
    public static final Color DANGER_BG = new Color(0xFEE2E2);
    public static final Color WARNING_BG = new Color(0xFEF3C7);
    public static final Color SUCCESS_BG = new Color(0xDCFCE7);
    public static final Color STOCK_BG = new Color(0xEDE9FE);

    // ---- Fonts ------------------------------------------------------------
    /** Windows' UI font. Java substitutes a similar font on other systems. */
    public static final String FONT_NAME = "Segoe UI";

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    // ---- Status colours ---------------------------------------------------

    /** Text colour for a status label such as "Expired" or "Low stock". */
    public static Color statusColor(String status) {
        if (Medicine.STATUS_EXPIRED.equals(status)) {
            return DANGER;
        } else if (Medicine.STATUS_EXPIRING_SOON.equals(status)) {
            return WARNING;
        } else if (Medicine.STOCK_LOW.equals(status)) {
            return STOCK;
        } else {
            return SUCCESS;          // "Not near expiry" and "Sufficient"
        }
    }

    /** Background tint for a status badge. */
    public static Color statusBackground(String status) {
        if (Medicine.STATUS_EXPIRED.equals(status)) {
            return DANGER_BG;
        } else if (Medicine.STATUS_EXPIRING_SOON.equals(status)) {
            return WARNING_BG;
        } else if (Medicine.STOCK_LOW.equals(status)) {
            return STOCK_BG;
        } else {
            return SUCCESS_BG;
        }
    }

    /** Turns on smooth (anti-aliased) edges for shapes and text. */
    public static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /**
     * Draws the application icon (a rounded blue square with a white medical cross).
     * It is drawn in code, so no image file is needed.
     *
     * @param size width and height in pixels
     */
    public static Image appIcon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        smooth(g2);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x3B82F6), size, size, new Color(0x1D4ED8)));
        int arc = size / 3;
        g2.fillRoundRect(0, 0, size, size, arc, arc);

        g2.setColor(Color.WHITE);
        int bar = Math.max(2, size / 5);
        int len = size * 3 / 5;
        int off = (size - len) / 2;
        int mid = (size - bar) / 2;
        g2.fillRoundRect(mid, off, bar, len, bar / 2, bar / 2);
        g2.fillRoundRect(off, mid, len, bar, bar / 2, bar / 2);

        g2.setStroke(new BasicStroke(Math.max(1f, size / 32f)));
        g2.setColor(new Color(255, 255, 255, 60));
        g2.drawRoundRect(1, 1, size - 3, size - 3, arc, arc);
        g2.dispose();
        return img;
    }
}
