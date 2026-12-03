import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.function.Function;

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
public class AlertCellRenderer extends JPanel implements ListCellRenderer<String> {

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
