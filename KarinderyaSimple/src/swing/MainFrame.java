package swing;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Customer window: pick dishes by category and place an order.
public class MainFrame extends JFrame {

    private static final int DISHES_PER_PAGE = 2;
    private static final int PIC_WIDTH = 240;
    private static final int PIC_HEIGHT = 170;

    // COLOR PALETTE
    private static final Color BROWN = new Color(101, 77, 62);
    private static final Color TAN = new Color(233, 197, 162);
    private static final Color DARK_TAN = new Color(193, 134, 82);
    private static final Color PAGE_BG = new Color(250, 248, 245);
    private static final Color WHITE = Color.WHITE;

    private final JTabbedPane tabs = new JTabbedPane();
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private final JLabel totalLabel = new JLabel("Total: 0.00");
    private String customerName = "Walk-in";

    private final HashMap<Integer, Integer> stockMap = new HashMap<Integer, Integer>();
    private final HashMap<Integer, JLabel> stockLabels = new HashMap<Integer, JLabel>();
    private final HashMap<Integer, JSpinner> spinners = new HashMap<Integer, JSpinner>();
    private final HashMap<Integer, JButton> addButtons = new HashMap<Integer, JButton>();

    // Reusable button styling
    private void styleButton(JButton button) {
        button.setBackground(TAN);
        button.setForeground(BROWN);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.getModel().addChangeListener(e -> {
            ButtonModel model = (ButtonModel) e.getSource();

            if (model.isPressed() && model.isArmed()) {
                button.setBackground(DARK_TAN);
            } else {
                button.setBackground(TAN);
            }
        });
    }

    private static class DishItem {
        final int id;
        final String name;
        final String image;
        final double price;
        final int stock;
        final String ingredients;
        final String allergens;

        DishItem(int id, String name, String image, double price, int stock,
                 String ingredients, String allergens) {
            this.id = id;
            this.name = name;
            this.image = image;
            this.price = price;
            this.stock = stock;
            this.ingredients = ingredients;
            this.allergens = allergens;
        }
    }

    public MainFrame() {
        setTitle("- Karinderya - Order");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setUndecorated(true);

        getContentPane().setBackground(PAGE_BG);

        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.setBackground(WHITE);
        tabs.setForeground(BROWN);

        add(tabs, BorderLayout.CENTER);
        add(makeOrderPanel(), BorderLayout.EAST);
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);

        loadMenu();
    }

    public MainFrame(String username) {
        this();
        this.customerName = username;
        setTitle("- Karinderya - Order - " + username);
    }

    // ---------- ORDER PANEL ----------
    private JPanel makeOrderPanel() {
        JLabel heading = new JLabel("Your Order");
        heading.setFont(new Font("Serif", Font.BOLD, 24));
        heading.setForeground(BROWN);

        cartModel = new DefaultTableModel(
                new Object[]{"Id", "Dish", "Qty", "Price", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);
        cartTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cartTable.setRowHeight(28);
        cartTable.setBackground(WHITE);
        cartTable.setForeground(BROWN);
        cartTable.setSelectionBackground(TAN);
        cartTable.setSelectionForeground(BROWN);
        cartTable.setGridColor(TAN);
        cartTable.setFillsViewportHeight(true);

        cartTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 14));
        cartTable.getTableHeader().setBackground(TAN);
        cartTable.getTableHeader().setForeground(BROWN);
        cartTable.getTableHeader().setReorderingAllowed(false);

        cartTable.removeColumn(cartTable.getColumnModel().getColumn(0));

        JButton removeButton = new JButton("Remove selected");
        removeButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        styleButton(removeButton);
        removeButton.addActionListener(e -> removeSelected());

        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        styleButton(clearButton);
        clearButton.addActionListener(e -> resetOrder());

        JButton confirmButton = new JButton("Confirm Order");
        confirmButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        styleButton(confirmButton);
        confirmButton.addActionListener(e -> confirmOrder());

        JButton logoutButton = new JButton("Log out");
        logoutButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        styleButton(logoutButton);
        logoutButton.addActionListener(e -> {
            dispose();
            new WelcomeFrame().setVisible(true);
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(WHITE);
        top.add(heading, BorderLayout.WEST);
        top.add(logoutButton, BorderLayout.EAST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(WHITE);
        buttons.add(removeButton);
        buttons.add(clearButton);

        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        totalLabel.setForeground(BROWN);

        JPanel bottom = new JPanel(new GridLayout(0, 1, 6, 6));
        bottom.setBackground(WHITE);
        bottom.add(totalLabel);
        bottom.add(buttons);
        bottom.add(confirmButton);

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.getViewport().setBackground(WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(TAN));

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, TAN),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        panel.setPreferredSize(new Dimension(380, 0));
        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ---------- LOAD MENU ----------
    private void loadMenu() {
        tabs.removeAll();
        stockMap.clear();
        stockLabels.clear();
        spinners.clear();
        addButtons.clear();

        String[] categories = {"Meat", "Vegetables", "Fried Dish", "Soup"};

        String sql = "SELECT id, name, image, price, stock, ingredients, allergens "
                   + "FROM menu WHERE category = ? ORDER BY id";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (String category : categories) {
                List<DishItem> items = new ArrayList<DishItem>();
                ps.setString(1, category);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(new DishItem(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("image"),
                                rs.getDouble("price"),
                                rs.getInt("stock"),
                                rs.getString("ingredients"),
                                rs.getString("allergens")
                        ));
                    }
                }

                tabs.addTab(category, makeCategoryPagePanel(items));
            }

        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.toString();
            JOptionPane.showMessageDialog(this, msg,
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }

        refreshStock();
    }

    // ---------- PAGER BUTTON (Previous, Next and the page tabs) ----------
    private JButton makePagerButton(String text) {
        final JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(DARK_TAN);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        // a little darker while it is being pressed
        b.getModel().addChangeListener(e -> {
            ButtonModel model = (ButtonModel) e.getSource();
            if (model.isPressed() && model.isArmed()) {
                b.setBackground(new Color(160, 108, 62));
            } else {
                b.setBackground(DARK_TAN);
            }
        });
        return b;
    }

    // ---------- CATEGORY PAGE ----------
    private JPanel makeCategoryPagePanel(final List<DishItem> items) {
        final int[] pageIndex = {0};

        final int totalPages = Math.max(1,
                (int) Math.ceil((double) items.size() / DISHES_PER_PAGE));

        final JPanel grid = new JPanel(
                new GridLayout(DISHES_PER_PAGE, 1, 12, 12));
        grid.setBackground(PAGE_BG);
        grid.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));

        final JButton prevButton = makePagerButton("Previous");
        final JButton nextButton = makePagerButton("Next");

        // the page tabs: 1  2  3 ...
        final JPanel numberPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 6, 0));
        numberPanel.setOpaque(false);

        final Runnable[] render = new Runnable[1];

        render[0] = new Runnable() {
            @Override
            public void run() {
                // the 2 dishes of this page
                grid.removeAll();

                int start = pageIndex[0] * DISHES_PER_PAGE;
                int end = Math.min(start + DISHES_PER_PAGE, items.size());

                for (int idx = start; idx < end; idx++) {
                    DishItem dish = items.get(idx);

                    grid.add(makeCard(
                            dish.id,
                            dish.name,
                            dish.image,
                            dish.price,
                            dish.stock,
                            dish.ingredients,
                            dish.allergens
                    ));
                }

                for (int k = end - start; k < DISHES_PER_PAGE; k++) {
                    JPanel emptySlot = new JPanel();
                    emptySlot.setOpaque(false);
                    grid.add(emptySlot);
                }

                // one tab button per page, the current page has a brown outline
                numberPanel.removeAll();
                for (int p = 0; p < totalPages; p++) {
                    final int target = p;
                    JButton tab = makePagerButton(String.valueOf(p + 1));

                    if (p == pageIndex[0]) {
                        tab.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BROWN, 2),
                                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
                    } else {
                        tab.setBorder(
                                BorderFactory.createEmptyBorder(6, 12, 6, 12));
                    }

                    tab.addActionListener(e -> {
                        pageIndex[0] = target;
                        render[0].run();
                    });
                    numberPanel.add(tab);
                }

                // first / last page: the button stays dark tan, its text fades
                Color faded = new Color(240, 222, 200);
                prevButton.setForeground(pageIndex[0] > 0 ? WHITE : faded);
                nextButton.setForeground(
                        pageIndex[0] < totalPages - 1 ? WHITE : faded);

                refreshStock();
                grid.revalidate();
                grid.repaint();
                numberPanel.revalidate();
                numberPanel.repaint();
            }
        };

        prevButton.addActionListener(e -> {
            if (pageIndex[0] > 0) {
                pageIndex[0]--;
                render[0].run();
            }
        });

        nextButton.addActionListener(e -> {
            if (pageIndex[0] < totalPages - 1) {
                pageIndex[0]++;
                render[0].run();
            }
        });

        JPanel navBar = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 16, 6));
        navBar.setBackground(PAGE_BG);
        navBar.add(prevButton);
        navBar.add(numberPanel);
        navBar.add(nextButton);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(PAGE_BG);
        container.add(grid, BorderLayout.CENTER);
        container.add(navBar, BorderLayout.SOUTH);

        render[0].run();
        return container;
    }

    // ---------- IMAGE SCALING ----------
    private ImageIcon exactImageIcon(File file, int width, int height) {
        ImageIcon rawIcon = new ImageIcon(file.getPath());
        Image scaled = rawIcon.getImage().getScaledInstance(
                width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    // ---------- DISH CARD ----------
    private JPanel makeCard(final int id, final String name, String image,
                            final double price, final int stock,
                            String ingredients, String allergens) {

        JPanel card = new JPanel(new BorderLayout(16, 8));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TAN, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        Dimension picSize = new Dimension(PIC_WIDTH, PIC_HEIGHT);

        JLabel picture = new JLabel("No image", SwingConstants.CENTER);
        picture.setFont(new Font("SansSerif", Font.PLAIN, 14));
        picture.setForeground(BROWN);
        picture.setPreferredSize(picSize);
        picture.setMinimumSize(picSize);
        picture.setMaximumSize(picSize);
        picture.setBorder(BorderFactory.createLineBorder(TAN));

        if (image != null && !image.trim().isEmpty()) {
            File file = new File(
                    "C:\\Users\\User\\Downloads\\KarinderyaSimple (1)\\KarinderyaSimple\\images",
                    image.trim());

            if (file.exists() && file.isFile()) {
                picture.setText("");
                picture.setIcon(exactImageIcon(file, PIC_WIDTH, PIC_HEIGHT));
            } else {
                System.out.println("Missing image file for '" + name
                        + "': " + file.getAbsolutePath());
            }
        }

        String ingText = (ingredients == null || ingredients.trim().isEmpty())
                ? "None listed" : ingredients.trim();

        String algText = (allergens == null || allergens.trim().isEmpty()
                || allergens.trim().equalsIgnoreCase("NULL"))
                ? "None" : allergens.trim();

        JLabel nameLabel = new JLabel(
                name + "  -  " + String.format("%.2f", price));
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameLabel.setForeground(BROWN);

        JTextArea ingArea = new JTextArea("Ingredients: " + ingText);
        ingArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        ingArea.setForeground(BROWN);
        ingArea.setLineWrap(true);
        ingArea.setWrapStyleWord(true);
        ingArea.setEditable(false);
        ingArea.setFocusable(false);
        ingArea.setOpaque(false);
        ingArea.setBorder(null);

        JTextArea algArea = new JTextArea("Allergens: " + algText);
        algArea.setFont(new Font("SansSerif", Font.BOLD, 14));
        algArea.setForeground(BROWN);
        algArea.setLineWrap(true);
        algArea.setWrapStyleWord(true);
        algArea.setEditable(false);
        algArea.setFocusable(false);
        algArea.setOpaque(false);
        algArea.setBorder(null);

        JLabel stockLabel = new JLabel("Available: " + stock);
        stockLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        stockLabel.setForeground(BROWN);

        final JSpinner qtySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 50, 1));
        qtySpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));

        ((JSpinner.DefaultEditor) qtySpinner.getEditor())
                .getTextField().setColumns(3);

        JButton addButton = new JButton("Add to order");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        styleButton(addButton);

        addButton.addActionListener(e -> {
            int qty = (Integer) qtySpinner.getValue();
            addToCart(id, name, qty, price);
        });

        stockMap.put(id, stock);
        stockLabels.put(id, stockLabel);
        spinners.put(id, qtySpinner);
        addButtons.put(id, addButton);

        JPanel detailsTop = new JPanel();
        detailsTop.setLayout(new BoxLayout(detailsTop, BoxLayout.Y_AXIS));
        detailsTop.setOpaque(false);

        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ingArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        algArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailsTop.add(nameLabel);
        detailsTop.add(Box.createVerticalStrut(4));
        detailsTop.add(ingArea);
        detailsTop.add(Box.createVerticalStrut(4));
        detailsTop.add(algArea);
        detailsTop.add(Box.createVerticalStrut(6));
        detailsTop.add(stockLabel);

        JLabel qtyLabel = new JLabel("Qty:");
        qtyLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        qtyLabel.setForeground(BROWN);

        JPanel actionRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionRow.setOpaque(false);
        actionRow.add(qtyLabel);
        actionRow.add(qtySpinner);
        actionRow.add(addButton);

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setOpaque(false);
        rightPanel.add(detailsTop, BorderLayout.CENTER);
        rightPanel.add(actionRow, BorderLayout.SOUTH);

        JPanel leftWrapper = new JPanel(new GridBagLayout());
        leftWrapper.setOpaque(false);
        leftWrapper.add(picture);

        card.add(leftWrapper, BorderLayout.WEST);
        card.add(rightPanel, BorderLayout.CENTER);

        return card;
    }

    // ---------- REAL-TIME STOCK ----------
    private void refreshStock() {
        for (int id : stockMap.keySet()) {
            int left = Math.max(0, stockMap.get(id) - cartQty(id));

            JLabel label = stockLabels.get(id);

            if (label == null) {
                continue;
            }

            if (left == 0) {
                label.setText("SOLD OUT");
            } else {
                label.setText("Available: " + left);
            }

            if (left <= 5) {
                label.setForeground(DARK_TAN);
            } else {
                label.setForeground(BROWN);
            }

            JSpinner spinner = spinners.get(id);

            if (spinner != null) {
                SpinnerNumberModel model =
                        (SpinnerNumberModel) spinner.getModel();

                int max = Math.max(left, 1);
                model.setMaximum(max);

                if ((Integer) model.getValue() > max) {
                    model.setValue(max);
                }

                spinner.setEnabled(left > 0);
            }

            JButton addBtn = addButtons.get(id);

            if (addBtn != null) {
                addBtn.setEnabled(left > 0);
            }
        }
    }

    // ---------- CART QUANTITY ----------
    private int cartQty(int id) {
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            int rowId = Integer.parseInt(
                    cartModel.getValueAt(i, 0).toString());

            if (rowId == id) {
                return Integer.parseInt(
                        cartModel.getValueAt(i, 2).toString());
            }
        }

        return 0;
    }

    // ---------- ADD TO CART ----------
    private void addToCart(int id, String name, int qty, double price) {
        int inCart = cartQty(id);
        int stock = stockMap.get(id);

        if (inCart + qty > stock) {
            JOptionPane.showMessageDialog(this,
                    "Only " + (stock - inCart)
                    + " more serving(s) of " + name + " available.");
            return;
        }

        if (inCart > 0) {
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int rowId = Integer.parseInt(
                        cartModel.getValueAt(i, 0).toString());

                if (rowId == id) {
                    int newQty = inCart + qty;
                    cartModel.setValueAt(newQty, i, 2);
                    cartModel.setValueAt(newQty * price, i, 4);
                    break;
                }
            }
        } else {
            cartModel.addRow(
                    new Object[]{id, name, qty, price, qty * price});
        }

        updateTotal();
    }

    // ---------- REMOVE SELECTED ----------
    private void removeSelected() {
        int row = cartTable.getSelectedRow();

        if (row >= 0) {
            cartModel.removeRow(row);
            updateTotal();
        }
    }

    // ---------- UPDATE TOTAL ----------
    private void updateTotal() {
        double total = 0;

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total += Double.parseDouble(
                    cartModel.getValueAt(i, 4).toString());
        }

        totalLabel.setText("Total: " + String.format("%.2f", total));
        refreshStock();
    }

    // ---------- RESET ORDER ----------
    private void resetOrder() {
        cartModel.setRowCount(0);
        cartTable.clearSelection();
        updateTotal();
    }

    // ---------- RESET SCREEN ----------
    private void resetScreen() {
        resetOrder();
        loadMenu();

        if (tabs.getTabCount() > 0) {
            tabs.setSelectedIndex(0);
        }
    }

    // ---------- UNDO DATABASE CHANGES ----------
    private void undo(Connection con) {
        try {
            if (con != null) {
                con.rollback();
            }
        } catch (Exception ignore) {
        }
    }

    // ---------- CONFIRM ORDER ----------
    private void confirmOrder() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Your order is empty.");
            return;
        }

        double total = 0;

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total += Double.parseDouble(
                    cartModel.getValueAt(i, 4).toString());
        }

        String method = CustomerApp.askPayment(this, total);

        if (method == null) {
            return;
        }

        String insertOrderSql =
                "INSERT INTO orders (customer_name, total, payment_method) VALUES (?, ?, ?)";

        String insertItemSql =
                "INSERT INTO order_items (order_id, menu_id, qty, price) VALUES (?, ?, ?, ?)";

        String updateStockSql =
                "UPDATE menu SET stock = stock - ? WHERE id = ? AND stock >= ?";

        Connection con = null;

        try {
            con = Db.getConnection();
            con.setAutoCommit(false);

            int orderId;

            try (PreparedStatement ps = con.prepareStatement(
                    insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, customerName);
                ps.setDouble(2, total);
                ps.setString(3, method);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Failed to retrieve generated order ID.");
                    }

                    orderId = keys.getInt(1);
                }
            }

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int menuId = Integer.parseInt(
                        cartModel.getValueAt(i, 0).toString());

                int qty = Integer.parseInt(
                        cartModel.getValueAt(i, 2).toString());

                double price = Double.parseDouble(
                        cartModel.getValueAt(i, 3).toString());

                try (PreparedStatement item =
                        con.prepareStatement(insertItemSql)) {

                    item.setInt(1, orderId);
                    item.setInt(2, menuId);
                    item.setInt(3, qty);
                    item.setDouble(4, price);
                    item.executeUpdate();
                }

                int changed;

                try (PreparedStatement stockPs =
                        con.prepareStatement(updateStockSql)) {

                    stockPs.setInt(1, qty);
                    stockPs.setInt(2, menuId);
                    stockPs.setInt(3, qty);
                    changed = stockPs.executeUpdate();
                }

                if (changed == 0) {
                    throw new IllegalStateException(
                            "Sorry, not enough stock of "
                            + cartModel.getValueAt(i, 1) + ".");
                }
            }

            con.commit();

            CustomerApp.showReceipt(
                    this, cartModel, orderId, method, total);

            resetScreen();

        } catch (IllegalStateException ex) {
            undo(con);
            JOptionPane.showMessageDialog(this, ex.getMessage());
            loadMenu();

        } catch (Exception ex) {
            undo(con);

            String msg = ex.getMessage() != null
                    ? ex.getMessage() : ex.toString();

            JOptionPane.showMessageDialog(this, msg,
                    "Database error", JOptionPane.ERROR_MESSAGE);

        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignore) {
                }
            }
        }
    }
}