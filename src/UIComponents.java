import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;

/*
 * Reusable Swing components that give the app its look.
 * Each extends a Swing class and overrides how it is painted:
 *   Theme          colours, fonts and the app icon (utility class)
 *   CardPanel      rounded white card            (extends JPanel)
 *   StatCard       dashboard summary card        (extends CardPanel)
 *   RoundedButton  flat rounded button           (extends JButton)
 *   RoundedBorder  rounded text-field border     (extends AbstractBorder)
 *   SearchField    search box with icon and hint (extends JTextField)
 */

/**
 * Colours, fonts and small drawing helpers shared by every screen, so the whole
 * application has one consistent look. Changing a colour here changes it everywhere.
 *
 * Utility class: "final" with a private constructor, so it cannot be extended or created;
 * everything is static.
 */
final class Theme {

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
class CardPanel extends JPanel {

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
class StatCard extends CardPanel {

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
class RoundedButton extends JButton {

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

/**
 * A thin border with rounded corners, used around text fields.
 * It turns blue while the field has keyboard focus.
 *
 * OOP concept: INHERITANCE + OVERRIDING. It extends Swing's AbstractBorder and
 * overrides paintBorder() and getBorderInsets().
 */
class RoundedBorder extends AbstractBorder {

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

/**
 * A text field with a magnifying-glass icon and grey hint text ("Search ...")
 * that is shown while the field is empty.
 *
 * OOP concept: INHERITANCE + OVERRIDING. It extends JTextField and overrides
 * paintComponent() to draw the icon and hint on top of the normal field.
 */
class SearchField extends JTextField {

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
