import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * A flat button with rounded corners and a hover effect.
 *
 * OOP concepts:
 *  - INHERITANCE: extends Swing's JButton, so it keeps all button behaviour
 *    (clicks, ActionListeners, keyboard focus, enable/disable).
 *  - METHOD OVERRIDING / POLYMORPHISM: paintComponent() is overridden to draw a custom
 *    shape. Swing calls paintComponent() on every component, and Java runs this
 *    version for RoundedButton objects.
 */
public class RoundedButton extends JButton {

    /** Filled blue button for the main action on a screen. */
    public static RoundedButton primary(String text) {
        return new RoundedButton(text, Theme.PRIMARY, Color.WHITE, null);
    }

    /** White button with a grey outline for secondary actions. */
    public static RoundedButton secondary(String text) {
        return new RoundedButton(text, Theme.SURFACE, Theme.TEXT, Theme.BORDER);
    }

    /** White button with red text and outline for destructive actions (Delete). */
    public static RoundedButton danger(String text) {
        return new RoundedButton(text, Theme.SURFACE, Theme.DANGER, new Color(0xFCA5A5));
    }

    private final Color fill;
    private final Color outline;   // null = no outline

    /**
     * @param text    button label
     * @param fill    background colour
     * @param textCol label colour
     * @param outline border colour, or null for none
     */
    public RoundedButton(String text, Color fill, Color textCol, Color outline) {
        super(text);
        this.fill = fill;
        this.outline = outline;
        setForeground(textCol);
        setFont(Theme.font(Font.BOLD, 13));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setContentAreaFilled(false);   // we paint the background ourselves
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int w = getWidth();
        int h = getHeight();
        int arc = 12;

        Color bg = fill;
        if (!isEnabled()) {
            bg = new Color(0xF1F5F9);
        } else if (getModel().isPressed()) {
            bg = shade(fill, 0.85f);
        } else if (getModel().isRollover()) {
            bg = shade(fill, 0.93f);
        }
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

        if (outline != null) {
            g2.setColor(isEnabled() ? outline : Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
        if (isFocusOwner()) {   // keyboard focus ring
            g2.setColor(new Color(37, 99, 235, 90));
            g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        }
        g2.dispose();

        super.paintComponent(g);   // JButton draws the text on top
    }

    /** Disabled buttons use grey text. */
    @Override
    public Color getForeground() {
        return isEnabled() ? super.getForeground() : new Color(0x94A3B8);
    }

    /** Darkens a colour; for white buttons it gives a light grey hover. */
    private static Color shade(Color c, float factor) {
        return new Color(
                Math.round(c.getRed() * factor),
                Math.round(c.getGreen() * factor),
                Math.round(c.getBlue() * factor));
    }
}
