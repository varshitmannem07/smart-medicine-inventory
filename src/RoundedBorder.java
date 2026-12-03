import javax.swing.border.AbstractBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/**
 * A thin border with rounded corners, used around text fields.
 * It turns blue while the field has keyboard focus.
 *
 * OOP concept: INHERITANCE + OVERRIDING. It extends Swing's AbstractBorder and
 * overrides paintBorder() and getBorderInsets().
 */
public class RoundedBorder extends AbstractBorder {

    private final int arc;
    private final Insets padding;

    /**
     * @param arc     corner roundness in pixels
     * @param padding space between the border and the text
     */
    public RoundedBorder(int arc, Insets padding) {
        this.arc = arc;
        this.padding = padding;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        boolean focused = c.isFocusOwner();
        g2.setColor(focused ? Theme.PRIMARY : new Color(0xCBD5E1));
        g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
        if (focused) {
            g2.setColor(new Color(37, 99, 235, 50));
            g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3, arc, arc);
        }
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(padding.top, padding.left, padding.bottom, padding.right);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(padding.top, padding.left, padding.bottom, padding.right);
        return insets;
    }
}
