import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * InventoryGUI is the presentation layer: the main Java Swing window.
 *
 * Window layout:
 *   HEADER     app name, today's date, "Export report" and "+ Add medicine" buttons
 *   CARDS      Total batches | Expired | Expiring soon | Low stock | Stock value
 *              (clicking a card filters the table)
 *   CENTRE     search box, status filter, Edit / Adjust stock / Delete buttons,
 *              and a sortable, colour-coded table of medicines
 *   SIDEBAR    alerts list (worst first; click one to find it in the table)
 *              and a donut chart of expiry status
 *   STATUS BAR confirmation of the last save, plus keyboard shortcuts
 *
 * Java/OOP concepts shown here:
 *  - INHERITANCE:        InventoryGUI extends JFrame; the header is an anonymous JPanel subclass
 *  - COMPOSITION:        the window is built from reusable components (StatCard, CardPanel,
 *                        SearchField, RoundedButton, StatusChart, renderers)
 *  - EVENT HANDLING:     ActionListeners, DocumentListener (live search), MouseListener
 *                        (double-click), ListSelectionListener, key bindings, Swing Timers
 *  - EXCEPTION HANDLING: every user action runs through safe(), which turns exceptions
 *                        into error dialogs
 *  - SEPARATION OF CONCERNS: rules and data live in InventoryManager / Medicine /
 *                        InventoryStats; this class only displays them
 */
public class InventoryGUI extends JFrame {

    // ---- Table columns -------------------------------------------------------
    private static final String[] COLUMNS = {"ID", "Name", "Category", "Batch", "Qty",
            "Price", "Expiry", "Days left", "Expiry status", "Stock"};
    private static final Class<?>[] COLUMN_TYPES = {String.class, String.class, String.class,
            String.class, Integer.class, BigDecimal.class, LocalDate.class, Long.class,
            String.class, String.class};
    /** Preferred widths; columns with a minimum width keep it, Name and Category share the rest. */
    private static final int[] COLUMN_WIDTHS = {52, 190, 130, 62, 52, 72, 104, 110, 140, 116};
    private static final int[] COLUMN_MIN_WIDTHS = {52, 110, 90, 62, 52, 72, 104, 110, 140, 116};
    private static final int COL_ID = 0;
    private static final int COL_DAYS = 7;
    private static final int COL_EXPIRY_STATUS = 8;
    private static final int COL_STOCK = 9;

    private static final String FILTER_ALL = "All";
    private static final String[] FILTERS = {FILTER_ALL, Medicine.STATUS_EXPIRED,
            Medicine.STATUS_EXPIRING_SOON, Medicine.STATUS_NOT_NEAR_EXPIRY, Medicine.STOCK_LOW};

    private static final DateTimeFormatter LONG_DATE =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** Alerts and statuses depend on the date, so everything is recalculated every minute. */
    private static final int AUTO_REFRESH_MS = 60_000;

    /** An action that may throw; used with safe(). */
    @FunctionalInterface
    private interface Task {
        void run() throws Exception;
    }

    private final InventoryManager manager;
    private final ReportExporter exporter = new ReportExporter();

    // ---- Components -------------------------------------------------------------
    private final SearchField search =
            new SearchField("Search name, ID, category or batch", 20);
    private final JComboBox<String> filter = new JComboBox<>(FILTERS);

    /** Table data. Anonymous subclass: read-only cells and real column types for sorting. */
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return COLUMN_TYPES[column];
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    private final StatCard totalCard =
            new StatCard("Total batches", Theme.PRIMARY, () -> setFilter(FILTER_ALL));
    private final StatCard expiredCard =
            new StatCard("Expired", Theme.DANGER, () -> setFilter(Medicine.STATUS_EXPIRED));
    private final StatCard soonCard =
            new StatCard("Expiring soon", Theme.WARNING, () -> setFilter(Medicine.STATUS_EXPIRING_SOON));
    private final StatCard lowCard =
            new StatCard("Low stock", Theme.STOCK, () -> setFilter(Medicine.STOCK_LOW));
    private final StatCard valueCard = new StatCard("Stock value", Theme.TEAL, null);

    private final StatusChart chart = new StatusChart();
    private final DefaultListModel<String> alertModel = new DefaultListModel<>();
    private final JList<String> alertList = new JList<>(alertModel);
    private final JLabel alertCount = new JLabel();
    private final CardLayout alertCards = new CardLayout();
    private final JPanel alertHolder = new JPanel(alertCards);

    private final JLabel tableInfo = new JLabel();
    private final JLabel statusMessage = new JLabel(" ");
    private final JLabel dateLabel = new JLabel();
    private final RoundedButton editButton = RoundedButton.secondary("Edit");
    private final RoundedButton stockButton = RoundedButton.secondary("Adjust stock");
    private final RoundedButton deleteButton = RoundedButton.danger("Delete");

    /** Clears the status-bar message a few seconds after it appears. */
    private final Timer messageTimer = new Timer(7000, e -> statusMessage.setText(" "));

    /** True while refresh() rebuilds the lists, so selection events are ignored. */
    private boolean refreshing;

    /** Right-hand column (alerts + chart); its width adapts to the window size. */
    private JPanel sidebar;

    /**
     * Builds the window and shows the current inventory.
     *
     * @param manager the business-logic object that holds the medicines
     */
    public InventoryGUI(InventoryManager manager) {
        super("Smart Medicine Inventory & Expiry Alert System");
        this.manager = manager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImages(List.of(Theme.appIcon(16), Theme.appIcon(32), Theme.appIcon(64)));
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1440, screen.width - 40), Math.min(880, screen.height - 60));
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        configureTable();
        bindShortcuts();

        // Responsive layout: adapt the sidebar and chart to the window size.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyResponsiveLayout();
            }
        });
        applyResponsiveLayout();

        // Live search: the table updates on every key press.
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        filter.addActionListener(e -> refresh());

        messageTimer.setRepeats(false);
        new Timer(AUTO_REFRESH_MS, e -> refresh()).start();

        refresh();
        showMessage("Loaded " + manager.all().size() + " batches from "
                + manager.getDataFile().getFileName(), Theme.MUTED);
    }

    // =========================================================================
    // Building the window
    // =========================================================================

    private JPanel buildHeader() {
        // Anonymous subclass of JPanel that paints a dark blue gradient.
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.HEADER_TOP, getWidth(), 0, Theme.HEADER_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel icon = new JLabel(new ImageIcon(Theme.appIcon(44)));
        JLabel title = new JLabel("Smart Medicine Inventory");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Expiry & stock alert system  \u00B7  Java OOP mini project (CS F213)");
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(new Color(0xBFD3F2));

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);
        left.add(icon);
        left.add(titles);

        dateLabel.setFont(Theme.font(Font.PLAIN, 13));
        dateLabel.setForeground(new Color(0xDBE7FA));

        RoundedButton export = new RoundedButton("Export report",
                new Color(0x1E4F8F), Color.WHITE, new Color(0x3D6FAE));
        export.setToolTipText("Save all batches with their status to a CSV file (opens in Excel)");
        export.addActionListener(e -> safe(this::exportReport));

        RoundedButton add = new RoundedButton("+  Add medicine", Color.WHITE, Theme.PRIMARY, null);
        add.setToolTipText("Add a new batch (Ctrl+N)");
        add.addActionListener(e -> safe(this::addMedicine));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(dateLabel);
        actions.add(export);
        actions.add(add);
        JPanel right = new JPanel(new GridBagLayout());   // centres the row vertically
        right.setOpaque(false);
        right.add(actions);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel cards = new JPanel(new GridLayout(1, 5, 16, 0));
        cards.setOpaque(false);
        cards.add(totalCard);
        cards.add(expiredCard);
        cards.add(soonCard);
        cards.add(lowCard);
        cards.add(valueCard);

        JPanel main = new JPanel(new BorderLayout(18, 0));
        main.setOpaque(false);
        main.add(buildTableCard(), BorderLayout.CENTER);
        main.add(buildSidebar(), BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 14, 24));
        body.add(cards, BorderLayout.NORTH);
        body.add(main, BorderLayout.CENTER);
        return body;
    }

    private CardPanel buildTableCard() {
        filter.setFont(Theme.font(Font.PLAIN, 13));
        filter.setPreferredSize(new Dimension(165, search.getPreferredSize().height));
        filter.setToolTipText("Show only batches with this status");

        editButton.setToolTipText("Edit the selected batch (Enter or double-click)");
        stockButton.setToolTipText("Receive or dispense units of the selected batch");
        deleteButton.setToolTipText("Delete the selected batch (Delete key)");
        editButton.addActionListener(e -> safe(this::editSelected));
        stockButton.addActionListener(e -> safe(this::adjustStock));
        deleteButton.addActionListener(e -> safe(this::deleteSelected));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(search);
        left.add(filter);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(editButton);
        right.add(stockButton);
        right.add(deleteButton);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);
        // On narrow windows, keep column widths and scroll sideways instead of squashing them.
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int needed = 0;
                for (int w : COLUMN_MIN_WIDTHS) {
                    needed += w;
                }
                table.setAutoResizeMode(scroll.getViewport().getWidth() < needed
                        ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
            }
        });

        tableInfo.setFont(Theme.font(Font.PLAIN, 12));
        tableInfo.setForeground(Theme.MUTED);
        JLabel hint = new JLabel("Double-click a row to edit  \u00B7  click a column title to sort");
        hint.setFont(Theme.font(Font.PLAIN, 12));
        hint.setForeground(Theme.MUTED);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(tableInfo, BorderLayout.WEST);
        footer.add(hint, BorderLayout.EAST);

        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.add(toolbar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSidebar() {
        // Alerts card
        alertList.setCellRenderer(new AlertCellRenderer(this::alertDetail));
        alertList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        alertList.setBackground(Theme.SURFACE);
        alertList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refreshing) {
                safe(() -> showAlertInTable(alertList.getSelectedValue()));
            }
        });
        JScrollPane alertScroll = new JScrollPane(alertList);
        alertScroll.setBorder(BorderFactory.createEmptyBorder());

        JLabel allClear = new JLabel("<html><div style='text-align:center'>"
                + "<span style='font-size:13px;color:#16A34A'><b>All clear</b></span><br>"
                + "<span style='color:#64748B'>No expiry or stock alerts</span></div></html>",
                SwingConstants.CENTER);
        allClear.setFont(Theme.font(Font.PLAIN, 13));

        alertHolder.setOpaque(false);
        alertHolder.add(alertScroll, "list");
        alertHolder.add(allClear, "empty");

        JLabel alertTitle = new JLabel("Alerts");
        alertTitle.setFont(Theme.font(Font.BOLD, 15));
        alertTitle.setForeground(Theme.TEXT);
        alertCount.setFont(Theme.font(Font.BOLD, 12));
        alertCount.setForeground(Theme.DANGER);
        JPanel alertHead = new JPanel(new BorderLayout());
        alertHead.setOpaque(false);
        alertHead.add(alertTitle, BorderLayout.WEST);
        alertHead.add(alertCount, BorderLayout.EAST);

        CardPanel alertsCard = new CardPanel(new BorderLayout(0, 10));
        alertsCard.add(alertHead, BorderLayout.NORTH);
        alertsCard.add(alertHolder, BorderLayout.CENTER);

        // Chart card
        CardPanel chartCard = new CardPanel("Expiry overview", chart);

        JPanel side = new JPanel(new BorderLayout(0, 18));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(330, 0));
        side.add(alertsCard, BorderLayout.CENTER);
        side.add(chartCard, BorderLayout.SOUTH);
        sidebar = side;
        return side;
    }

    /** Narrower sidebar on narrow windows; compact chart on short windows. */
    private void applyResponsiveLayout() {
        int width = sidebar.getPreferredSize().width;
        int wanted = getWidth() < 1320 ? 290 : 330;
        if (width != wanted) {
            sidebar.setPreferredSize(new Dimension(wanted, 0));
            sidebar.revalidate();
        }
        chart.setCompact(getHeight() < 820);
    }

    private JPanel buildStatusBar() {
        statusMessage.setFont(Theme.font(Font.BOLD, 12));

        JLabel info = new JLabel("Ctrl+N Add  \u00B7  Ctrl+F Search  \u00B7  Enter Edit  \u00B7  "
                + "Del Delete  \u00B7  F5 Refresh      Data file: " + manager.getDataFile().getFileName());
        info.setFont(Theme.font(Font.PLAIN, 12));
        info.setForeground(Theme.MUTED);
        info.setToolTipText(manager.getDataFile().toString());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(7, 24, 7, 24)));
        bar.add(statusMessage, BorderLayout.WEST);
        bar.add(info, BorderLayout.EAST);
        return bar;
    }

    private void configureTable() {
        table.setRowSorter(sorter);
        // Most urgent first: sort by "Days left", smallest (most expired) at the top.
        sorter.setSortKeys(List.of(new RowSorter.SortKey(COL_DAYS, SortOrder.ASCENDING)));

        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.SURFACE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.TEXT);

        // Renderers: Number covers Integer, Long and BigDecimal; Object covers the rest.
        CellRenderer cells = new CellRenderer();
        table.setDefaultRenderer(Object.class, cells);
        table.setDefaultRenderer(Number.class, cells);
        StatusPillRenderer pills = new StatusPillRenderer();
        table.getColumnModel().getColumn(COL_EXPIRY_STATUS).setCellRenderer(pills);
        table.getColumnModel().getColumn(COL_STOCK).setCellRenderer(pills);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            table.getColumnModel().getColumn(i).setMinWidth(COLUMN_MIN_WIDTHS[i]);
            table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }

        // Header: flat, grey, with a sort arrow on the sorted column.
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int column) {
                String text = value == null ? "" : value.toString();
                List<? extends RowSorter.SortKey> keys = t.getRowSorter().getSortKeys();
                if (!keys.isEmpty() && keys.get(0).getColumn() == t.convertColumnIndexToModel(column)) {
                    text += keys.get(0).getSortOrder() == SortOrder.ASCENDING ? "  \u2191" : "  \u2193";
                }
                super.getTableCellRendererComponent(t, text, sel, focus, row, column);
                setFont(Theme.font(Font.BOLD, 12));
                setForeground(Theme.MUTED);
                setBackground(new Color(0xF8FAFC));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                Class<?> type = COLUMN_TYPES[t.convertColumnIndexToModel(column)];
                setHorizontalAlignment(Number.class.isAssignableFrom(type)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> updateButtons());

        // Double-click a row to edit it
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
                    safe(InventoryGUI.this::editSelected);
                }
            }
        });
    }

    /** Keyboard shortcuts. */
    private void bindShortcuts() {
        JRootPane rootPane = getRootPane();
        bind(rootPane, JComponent.WHEN_IN_FOCUSED_WINDOW, "control N", this::addMedicine);
        bind(rootPane, JComponent.WHEN_IN_FOCUSED_WINDOW, "control F", () -> {
            search.requestFocusInWindow();
            search.selectAll();
        });
        bind(rootPane, JComponent.WHEN_IN_FOCUSED_WINDOW, "F5", () -> {
            refresh();
            showMessage("Refreshed", Theme.MUTED);
        });
        bind(rootPane, JComponent.WHEN_IN_FOCUSED_WINDOW, "control E", this::editSelected);
        bind(table, JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT, "ENTER", this::editSelected);
        bind(table, JComponent.WHEN_FOCUSED, "DELETE", this::deleteSelected);
    }

    private void bind(JComponent component, int condition, String key, Task task) {
        InputMap inputs = component.getInputMap(condition);
        inputs.put(KeyStroke.getKeyStroke(key), key);
        component.getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                safe(task);
            }
        });
    }

    // =========================================================================
    // Actions
    // =========================================================================

    /** Runs an action and shows any exception as an error dialog. */
    private void safe(Task task) {
        try {
            task.run();
        } catch (Exception e) {
            error(e);
        }
    }

    private void addMedicine() {
        MedicineFormDialog dialog = new MedicineFormDialog(this, "Add medicine", null,
                manager.nextId(), manager.categories(), manager::addMedicine);
        dialog.setVisible(true);                 // waits here until the dialog closes
        Medicine added = dialog.getResult();
        if (added != null) {
            refresh();
            reveal(added.getId());
            showSaved("Added " + added.getDetails());
        }
    }

    private void editSelected() {
        Medicine old = selected();
        MedicineFormDialog dialog = new MedicineFormDialog(this, "Edit medicine", old, null,
                manager.categories(), m -> manager.updateMedicine(old.getId(), m));
        dialog.setVisible(true);
        Medicine updated = dialog.getResult();
        if (updated != null) {
            refresh();
            reveal(updated.getId());
            showSaved("Updated " + updated.getDetails());
        }
    }

    /** Receive new units or dispense (remove) units for the selected batch. */
    private void adjustStock() throws Exception {
        Medicine m = selected();

        JRadioButton receive = new JRadioButton("Receive stock (add units)", true);
        JRadioButton dispense = new JRadioButton("Dispense / remove units");
        ButtonGroup group = new ButtonGroup();
        group.add(receive);
        group.add(dispense);
        JSpinner amount = new JSpinner(new SpinnerNumberModel(10, 1, 1_000_000, 1));
        amount.setFont(Theme.font(Font.PLAIN, 14));

        JLabel heading = new JLabel("<html><b>" + m.getDetails() + "</b><br>"
                + "Currently in stock: " + m.getQuantity() + " units</html>");
        heading.setFont(Theme.font(Font.PLAIN, 13));
        JPanel amountRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        amountRow.add(new JLabel("Units:  "));
        amountRow.add(amount);

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(heading);
        panel.add(receive);
        panel.add(dispense);
        panel.add(amountRow);

        int choice = JOptionPane.showConfirmDialog(this, panel, "Adjust stock",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        amount.commitEdit();                     // accept a number typed into the spinner
        int units = (Integer) amount.getValue();
        int change = receive.isSelected() ? units : -units;

        manager.adjustStock(m.getId(), change);  // throws if removing more than in stock
        refresh();
        reveal(m.getId());
        showSaved((change > 0 ? "Received " : "Dispensed ") + units + " units of "
                + m.getDetails() + " \u2192 now " + manager.find(m.getId()).getQuantity() + " in stock");
    }

    private void deleteSelected() throws IOException {
        Medicine m = selected();
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + m.getDetails() + "?\nThis removes the batch from the inventory file.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            manager.deleteMedicine(m.getId());
            refresh();
            showSaved("Deleted " + m.getDetails());
        }
    }

    /** Saves every batch, most urgent first, to a CSV file chosen by the user. */
    private void exportReport() throws IOException {
        File documents = new File(System.getProperty("user.home"), "Documents");
        File folder = documents.isDirectory() ? documents : new File(System.getProperty("user.home"));

        JFileChooser chooser = new JFileChooser(folder);
        chooser.setDialogTitle("Export inventory report");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(folder, "inventory_report_" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = chooser.getSelectedFile().toPath();
        if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = file.resolveSibling(file.getFileName() + ".csv");
        }
        if (Files.exists(file) && JOptionPane.showConfirmDialog(this,
                file.getFileName() + " already exists. Replace it?", "Replace file",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        LocalDate today = LocalDate.now();
        List<Medicine> rows = new ArrayList<>(manager.all());
        rows.sort(Comparator.comparingLong(m -> m.getDaysRemaining(today)));
        exporter.export(rows, today, file);
        showSaved("Report exported to " + file.getFileName());

        int open = JOptionPane.showConfirmDialog(this,
                "Report saved:\n" + file + "\n\nOpen it now?", "Export complete",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file.toFile());
        }
    }

    /** Clicking an alert selects that batch in the table. */
    private void showAlertInTable(String alert) {
        Medicine m = medicineForAlert(alert);
        if (m != null) {
            reveal(m.getId());
        }
    }

    private void setFilter(String status) {
        filter.setSelectedItem(status);
        refresh();
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /** The medicine in the selected row, or an exception if nothing is selected. */
    private Medicine selected() {
        String id = selectedIdOrNull();
        if (id == null) {
            throw new InvalidMedicineException("Select a medicine in the table first");
        }
        return manager.find(id);
    }

    /** ID in the selected row (works when the table is sorted), or null. */
    private String selectedIdOrNull() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return (String) model.getValueAt(table.convertRowIndexToModel(viewRow), COL_ID);
    }

    /** Selects the row with this ID and scrolls to it. Returns false if it is not shown. */
    private boolean selectId(String id) {
        for (int r = 0; r < model.getRowCount(); r++) {
            if (id.equals(model.getValueAt(r, COL_ID))) {
                int viewRow = table.convertRowIndexToView(r);
                if (viewRow >= 0) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                    table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                    return true;
                }
            }
        }
        return false;
    }

    /** Selects a batch; clears the search and filter first if they hide it. */
    private void reveal(String id) {
        if (!selectId(id)) {
            search.setText("");
            filter.setSelectedItem(FILTER_ALL);
            refresh();
            selectId(id);
        }
    }

    /** Finds the medicine an alert refers to ("Name (Batch): Type"). */
    private Medicine medicineForAlert(String alert) {
        if (alert == null || alert.lastIndexOf(": ") < 0) {
            return null;
        }
        String details = alert.substring(0, alert.lastIndexOf(": "));
        for (Medicine m : manager.all()) {
            if (m.getDetails().equals(details)) {
                return m;
            }
        }
        return null;
    }

    /** Extra text under an alert, e.g. "12 days left" or "4 units left". */
    private String alertDetail(String alert) {
        Medicine m = medicineForAlert(alert);
        if (m == null) {
            return "";
        }
        if (alert.endsWith(Medicine.STOCK_LOW)) {
            return m.getQuantity() + (m.getQuantity() == 1 ? " unit left" : " units left");
        }
        long days = m.getDaysRemaining(LocalDate.now());
        if (days < 0) {
            return (-days) + (days == -1 ? " day ago" : " days ago");
        }
        if (days == 0) {
            return "expires today";
        }
        return days + (days == 1 ? " day left" : " days left");
    }

    /** Sort order for alerts: expired first, then expiring soon, then low stock. */
    private static int severity(String alert) {
        if (alert.endsWith(Medicine.STATUS_EXPIRED)) {
            return 0;
        }
        if (alert.endsWith(Medicine.STATUS_EXPIRING_SOON)) {
            return 1;
        }
        return 2;
    }

    private static String money(BigDecimal value) {
        return String.format(Locale.ENGLISH, "%,.2f", value);
    }

    private void updateButtons() {
        boolean hasSelection = table.getSelectedRow() >= 0;
        editButton.setEnabled(hasSelection);
        stockButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }

    private void showSaved(String message) {
        showMessage("Saved:  " + message + "   \u00B7   " + LocalTime.now().format(CLOCK),
                Theme.SUCCESS);
    }

    private void showMessage(String message, Color color) {
        statusMessage.setForeground(color);
        statusMessage.setText(message);
        messageTimer.restart();
    }

    /** Shows an error dialog (and a red status-bar message). */
    private void error(Exception e) {
        String message = e.getMessage() == null ? e.toString() : e.getMessage();
        if (e instanceof IOException) {
            message = "Could not save or read the data file: " + message;
        }
        showMessage("Error:  " + message, Theme.DANGER);
        JOptionPane.showMessageDialog(this, message, "Input or storage error",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Recalculates everything on screen: cards, chart, table (with the current search
     * and filter) and alerts. The selected row is kept if it is still shown.
     */
    private void refresh() {
        refreshing = true;
        try {
            LocalDate today = LocalDate.now();
            String keepId = selectedIdOrNull();
            List<Medicine> all = manager.all();
            InventoryStats stats = new InventoryStats(all, today);
            String status = (String) filter.getSelectedItem();

            // 1. Header date and dashboard cards
            dateLabel.setText(LONG_DATE.format(today));
            totalCard.setValue(String.valueOf(stats.getTotal()));
            totalCard.setCaption(String.format(Locale.ENGLISH, "%,d units in stock", stats.getTotalUnits()));
            expiredCard.setValue(String.valueOf(stats.getExpired()));
            expiredCard.setCaption("Value at risk: " + money(stats.getExpiredValue()));
            soonCard.setValue(String.valueOf(stats.getExpiringSoon()));
            soonCard.setCaption("Within " + Medicine.EXPIRY_WARNING_DAYS + " days");
            lowCard.setValue(String.valueOf(stats.getLowStock()));
            lowCard.setCaption("Fewer than " + Medicine.LOW_STOCK_THRESHOLD + " units");
            valueCard.setValue(money(stats.getTotalValue()));
            valueCard.setCaption("Unit price \u00D7 quantity");

            totalCard.setSelected(FILTER_ALL.equals(status));
            expiredCard.setSelected(Medicine.STATUS_EXPIRED.equals(status));
            soonCard.setSelected(Medicine.STATUS_EXPIRING_SOON.equals(status));
            lowCard.setSelected(Medicine.STOCK_LOW.equals(status));

            chart.setCounts(stats.getExpired(), stats.getExpiringSoon(), stats.getNotNearExpiry());

            // 2. Table rows matching the search text and filter
            model.setRowCount(0);
            List<Medicine> shown = manager.searchMedicine(search.getText(), status, today);
            for (Medicine m : shown) {
                model.addRow(new Object[]{
                        m.getId(),
                        m.getName(),
                        m.getCategory(),
                        m.getBatchNumber(),
                        m.getQuantity(),
                        m.getPrice(),
                        m.getExpiryDate(),
                        m.getDaysRemaining(today),
                        m.expiryStatus(today),
                        m.stockStatus()});
            }
            tableInfo.setText("Showing " + shown.size() + " of " + all.size() + " batches");
            if (keepId != null) {
                selectId(keepId);
            }

            // 3. Alerts from every AlertService, worst first (the sort is stable)
            List<String> alerts = new ArrayList<>(manager.alerts(today));
            alerts.sort(Comparator.comparingInt(InventoryGUI::severity));
            alertModel.clear();
            for (String a : alerts) {
                alertModel.addElement(a);
            }
            alertCount.setText(alerts.isEmpty() ? "" : alerts.size() + " need attention");
            alertCards.show(alertHolder, alerts.isEmpty() ? "empty" : "list");
        } finally {
            refreshing = false;
        }
        updateButtons();
    }
}
