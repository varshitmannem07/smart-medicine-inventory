import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/**
 * A white "card" with rounded corners, a thin border and a soft shadow.
 * The table, the alerts list and the chart each sit on a card.
 *
 * OOP concepts:
 *  - INHERITANCE: CardPanel extends JPanel, and StatCard extends CardPanel
 *    (a three-level chain: JPanel -> CardPanel -> StatCard).
 *  - TEMPLATE METHOD: paintComponent() asks borderColor() which colour to use.
 *    StatCard overrides borderColor() to highlight itself, without rewriting
 *    the painting code.
 */
public class CardPanel extends JPanel {

    protected static final int ARC = 18;

    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);   // the rounded shape is painted in paintComponent
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    /** Card with a bold title above the given content. */
    public CardPanel(String title, JComponent content) {
        this(new BorderLayout(0, 12));
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.font(Font.BOLD, 15));
        heading.setForeground(Theme.TEXT);
        add(heading, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    /** Outline colour. Subclasses may override it (see StatCard). */
    protected Color borderColor() {
        return Theme.BORDER;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int w = getWidth();
        int h = getHeight();

        // soft shadow under the card
        g2.setColor(new Color(15, 23, 42, 10));
        g2.fillRoundRect(0, 3, w - 1, h - 3, ARC, ARC);
        g2.setColor(new Color(15, 23, 42, 8));
        g2.fillRoundRect(0, 2, w - 1, h - 2, ARC, ARC);

        // card
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(0, 0, w - 1, h - 3, ARC, ARC);
        g2.setColor(borderColor());
        g2.drawRoundRect(0, 0, w - 1, h - 3, ARC, ARC);
        g2.dispose();
    }
}
