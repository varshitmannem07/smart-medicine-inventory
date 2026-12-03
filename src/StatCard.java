import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * One summary card on the dashboard, e.g. "EXPIRED  3  Value at risk: 640.00".
 * It has a coloured stripe on the left. Clicking it filters the table
 * (e.g. clicking "Expired" shows only expired batches).
 *
 * OOP concepts:
 *  - INHERITANCE: StatCard extends CardPanel, which extends JPanel.
 *  - OVERRIDING: borderColor() and paintComponent() change how the card is drawn.
 *  - ANONYMOUS INNER CLASS: the MouseAdapter that handles hover and click.
 */
public class StatCard extends CardPanel {

    private final Color accent;
    private final JLabel valueLabel = new JLabel("0");
    private final JLabel captionLabel = new JLabel(" ");
    private boolean hover;
    private boolean selected;

    /**
     * @param title   small heading, e.g. "Expired"
     * @param accent  stripe and number colour
     * @param onClick action when clicked, or null if the card is not clickable
     */
    public StatCard(String title, Color accent, Runnable onClick) {
        super(new BorderLayout());
        this.accent = accent;
        setBorder(BorderFactory.createEmptyBorder(14, 22, 16, 16));

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(Theme.font(Font.BOLD, 11));
        titleLabel.setForeground(Theme.MUTED);

        valueLabel.setFont(Theme.font(Font.BOLD, 30));
        valueLabel.setForeground(accent);

        captionLabel.setFont(Theme.font(Font.PLAIN, 12));
        captionLabel.setForeground(Theme.MUTED);

        // BoxLayout stacks the three labels using each one's own height (compact card).
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(2));
        text.add(valueLabel);
        text.add(captionLabel);
        add(text, BorderLayout.CENTER);

        if (onClick != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Click to show only these batches");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }
            });
        }
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setCaption(String caption) {
        captionLabel.setText(caption);
    }

    /** Highlights the card whose filter is currently active. */
    public void setSelected(boolean selected) {
        if (this.selected != selected) {
            this.selected = selected;
            repaint();
        }
    }

    @Override
    protected Color borderColor() {
        if (selected) {
            return accent;
        }
        return hover ? new Color(0xCBD5E1) : super.borderColor();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // white card, shadow and border from CardPanel

        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        Shape card = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 3, ARC, ARC);
        g2.clip(card);
        g2.setColor(accent);
        g2.fillRect(0, 0, 6, getHeight());          // coloured stripe on the left
        if (selected) {                              // light tint when selected
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
            g2.fill(card);
        }
        g2.dispose();
    }
}
