import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * A text field with a magnifying-glass icon and grey hint text ("Search ...")
 * that is shown while the field is empty.
 *
 * OOP concept: INHERITANCE + OVERRIDING. It extends JTextField and overrides
 * paintComponent() to draw the icon and hint on top of the normal field.
 */
public class SearchField extends JTextField {

    private final String placeholder;

    public SearchField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setFont(Theme.font(Font.PLAIN, 14));
        setForeground(Theme.TEXT);
        setBackground(Theme.SURFACE);
        setBorder(new RoundedBorder(12, new Insets(7, 32, 7, 10)));
        // Repaint the border when focus changes, so it turns blue / grey.
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);

        // Magnifying-glass icon
        int cy = getHeight() / 2;
        g2.setColor(Theme.MUTED);
        g2.setStroke(new BasicStroke(1.7f));
        g2.drawOval(11, cy - 7, 11, 11);
        g2.drawLine(20, cy + 3, 24, cy + 7);

        // Hint text while empty
        if (getText().isEmpty()) {
            g2.setFont(getFont());
            g2.setColor(new java.awt.Color(0x94A3B8));
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(placeholder, getInsets().left, y);
        }
        g2.dispose();
    }
}
