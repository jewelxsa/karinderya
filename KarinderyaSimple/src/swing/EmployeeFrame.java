package swing;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// Employee window: see orders, items bought, and manage (add / edit / delete) the menu.
public class EmployeeFrame extends JFrame {

    private static final Color BROWN = new Color(101, 77, 62);
    private static final Color TAN = new Color(233, 197, 162);
    private static final Color DARK_TAN = new Color(193, 134, 82);

    private DefaultTableModel ordersModel =
        new DefaultTableModel(new String[] {"Order #", "Customer", "Date/Time", "Total"}, 0);
    private JTable ordersTable = new JTable(ordersModel);

    private DefaultTableModel itemsModel = new DefaultTableModel(
        new String[] {"Order #", "Customer", "Date/Time", "Dish", "Qty", "Price", "Subtotal"}, 0);
    private JTable itemsTable = new JTable(itemsModel);

    private DefaultTableModel menuModel = new DefaultTableModel(
        new String[] {"ID", "Name", "Category", "Image", "Price", "Stock"}, 0);
    private JTable menuTable = new JTable(menuModel);

    // Tan button with rounded corners (same look as the login button)
    private static class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setBackground(TAN);
            setForeground(Color.BLACK);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setPreferredSize(new Dimension(150, 38));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            // darker tan while pressed
            getModel().addChangeListener(e ->
                setBackground(getModel().isPressed() ? DARK_TAN : TAN));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g);
        }
    }

    public EmployeeFrame(String username) {
        setTitle("- Karinderya - Employee");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setUndecorated(true);   // removes the Windows title bar

        ordersTable.setDefaultEditor(Object.class, null);   // read-only tables
        itemsTable.setDefaultEditor(Object.class, null);
        menuTable.setDefaultEditor(Object.class, null);

        styleTable(ordersTable, new int[] {80, 180, 220, 100});
        styleTable(itemsTable, new int[] {80, 160, 180, 200, 60, 90, 100});
        styleTable(menuTable, new int[] {50, 230, 120, 200, 80, 80});

        // ---------- TOP BAR ----------
        JLabel title = new JLabel("- KARINDERYA");
        title.setFont(new Font("Impact", Font.PLAIN, 28));
        title.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Hello, " + username + "   ");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JButton logoutButton = new RoundedButton("Log out");
        logoutButton.setPreferredSize(new Dimension(110, 36));
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        right.setOpaque(false);
        right.add(userLabel);
        right.add(logoutButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BROWN);
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        // ---------- TABS ----------
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("Orders", makeOrdersTab());
        tabs.addTab("Items Bought", makeItemsTab());
        tabs.addTab("Manage Menu", makeMenuTab());

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);   // new title bar

        loadOrders();
        loadItems();
        loadMenu();
    }

    // Same table design for all tables
    private void styleTable(JTable table, int[] widths) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setGridColor(new Color(225, 225, 225));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(TAN);
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setBackground(BROWN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, center);   // center all text

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // Puts a table and a row of buttons in a white panel
    private JPanel makePanel(JTable table, JButton... buttons) {
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonRow.setBackground(Color.WHITE);
        for (JButton b : buttons) {
            buttonRow.add(b);
        }

        JPanel panel = new JPanel(new BorderLayout(6, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonRow, BorderLayout.SOUTH);
        return panel;
    }

    // ---------- Orders tab ----------
    private JPanel makeOrdersTab() {
        JButton refreshButton = new RoundedButton("Refresh");
        JButton itemsButton = new RoundedButton("View items");

        refreshButton.addActionListener(e -> {
            loadOrders();
            loadItems();
            loadMenu();   // stock goes down when customers order
        });
        itemsButton.addActionListener(e -> viewItems());

        return makePanel(ordersTable, refreshButton, itemsButton);
    }

    private void loadOrders() {
        ordersModel.setRowCount(0);
        try {
            Connection con = Db.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT order_id, customer_name, order_date, total FROM orders ORDER BY order_id DESC");
            while (rs.next()) {
                ordersModel.addRow(new Object[] {
                    rs.getInt("order_id"), rs.getString("customer_name"),
                    rs.getTimestamp("order_date"),
                    String.format("%.2f", rs.getDouble("total"))});
            }
            rs.close();
            st.close();
            con.close();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // One row of the receipt: text on the left, amount on the right
    private JPanel receiptRow(String left, String right, Font font) {
        JLabel leftLabel = new JLabel(left);
        leftLabel.setFont(font);
        JLabel rightLabel = new JLabel(right);
        rightLabel.setFont(font);

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.add(leftLabel, BorderLayout.WEST);
        row.add(rightLabel, BorderLayout.EAST);
        return row;
    }

    // Shows the items of the selected order as a receipt card
    private void viewItems() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return;
        }
        int orderId = Integer.parseInt(ordersModel.getValueAt(row, 0).toString());
        String customer = ordersModel.getValueAt(row, 1).toString();
        String dateTime = ordersModel.getValueAt(row, 2).toString();
        String total = ordersModel.getValueAt(row, 3).toString();

        // list of items
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);
        list.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        Font plain = new Font("SansSerif", Font.PLAIN, 16);
        try {
            Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT menu.name, order_items.qty, order_items.price "
                + "FROM order_items LEFT JOIN menu ON menu.id = order_items.menu_id "
                + "WHERE order_items.order_id = ?");
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                if (name == null) {
                    name = "(deleted dish)";
                }
                int qty = rs.getInt("qty");
                double subtotal = qty * rs.getDouble("price");
                list.add(receiptRow(name + "  x" + qty, String.format("%.2f", subtotal), plain));
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception ex) {
            showError(ex);
            return;
        }

        // header: order number, customer name, date
        JLabel headerTitle = new JLabel("ORDER #" + orderId);
        headerTitle.setFont(new Font("Impact", Font.PLAIN, 30));
        headerTitle.setForeground(Color.WHITE);
        JLabel headerCustomer = new JLabel("Customer: " + customer);
        headerCustomer.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerCustomer.setForeground(Color.WHITE);
        JLabel headerDate = new JLabel(dateTime);
        headerDate.setFont(new Font("SansSerif", Font.PLAIN, 14));
        headerDate.setForeground(Color.WHITE);

        JPanel header = new JPanel(new GridLayout(0, 1));
        header.setBackground(BROWN);
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));
        header.add(headerTitle);
        header.add(headerCustomer);
        header.add(headerDate);

        // total + close button
        JPanel totalRow = receiptRow("TOTAL", total, new Font("SansSerif", Font.BOLD, 20));
        totalRow.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 25, 0, 25),
            BorderFactory.createMatteBorder(2, 0, 0, 0, BROWN)));

        JDialog dialog = new JDialog(this, "Order #" + orderId, true);

        JButton closeButton = new RoundedButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        footer.setBackground(Color.WHITE);
        footer.add(closeButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.add(totalRow, BorderLayout.NORTH);
        bottom.add(footer, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setSize(420, 540);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ---------- Items Bought tab ----------
    private JPanel makeItemsTab() {
        JButton refreshButton = new RoundedButton("Refresh");
        refreshButton.addActionListener(e -> loadItems());
        return makePanel(itemsTable, refreshButton);
    }

    // Every item bought, one row each (not grouped by order)
    private void loadItems() {
        itemsModel.setRowCount(0);
        try {
            Connection con = Db.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT order_items.order_id, orders.customer_name, orders.order_date, "
                + "menu.name, order_items.qty, order_items.price "
                + "FROM order_items "
                + "JOIN orders ON orders.order_id = order_items.order_id "
                + "LEFT JOIN menu ON menu.id = order_items.menu_id "
                + "ORDER BY order_items.order_id DESC, order_items.item_id");
            while (rs.next()) {
                String name = rs.getString("name");
                if (name == null) {
                    name = "(deleted dish)";
                }
                int qty = rs.getInt("qty");
                double price = rs.getDouble("price");
                itemsModel.addRow(new Object[] {
                    rs.getInt("order_id"), rs.getString("customer_name"),
                    rs.getTimestamp("order_date"), name, qty,
                    String.format("%.2f", price), String.format("%.2f", qty * price)});
            }
            rs.close();
            st.close();
            con.close();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // ---------- Manage Menu tab ----------
    private JPanel makeMenuTab() {
        JButton addButton = new RoundedButton("Add dish");
        JButton editButton = new RoundedButton("Edit selected");
        JButton deleteButton = new RoundedButton("Delete selected");

        addButton.addActionListener(e -> addDish());
        editButton.addActionListener(e -> editDish());
        deleteButton.addActionListener(e -> deleteDish());

        return makePanel(menuTable, addButton, editButton, deleteButton);
    }

    private void loadMenu() {
        menuModel.setRowCount(0);
        try {
            Connection con = Db.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT id, name, category, image, price, stock FROM menu ORDER BY id");
            while (rs.next()) {
                menuModel.addRow(new Object[] {
                    rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                    rs.getString("image"), String.format("%.2f", rs.getDouble("price")),
                    rs.getInt("stock")});
            }
            rs.close();
            st.close();
            con.close();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Shows a small form. Returns the typed values, or null if cancelled.
    // The values come back as: name, category, image, price, stock
    private String[] askDishDetails(String title, String name, String category,
                                    String image, String price, String stock) {
        JTextField nameField = new JTextField(name);
        JComboBox<String> categoryBox =
            new JComboBox<String>(new String[] {"Meat", "Vegetables", "Fried Dish", "Soup"});
        categoryBox.setSelectedItem(category);
        JTextField imageField = new JTextField(image);
        JTextField priceField = new JTextField(price);
        JTextField stockField = new JTextField(stock);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Category"));
        form.add(categoryBox);
        form.add(new JLabel("Image file name"));
        form.add(imageField);
        form.add(new JLabel("Price"));
        form.add(priceField);
        form.add(new JLabel("Stock (servings)"));
        form.add(stockField);

        int answer = JOptionPane.showConfirmDialog(this, form, title,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[] {nameField.getText().trim(),
            categoryBox.getSelectedItem().toString(),
            imageField.getText().trim(), priceField.getText().trim(),
            stockField.getText().trim()};
    }

    private void addDish() {
        String[] v = askDishDetails("Add dish", "", "Meat", "", "0", "20");
        if (v == null) {
            return;
        }
        try {
            double price = Double.parseDouble(v[3]);
            int stock = Integer.parseInt(v[4]);
            if (stock < 0) {
                JOptionPane.showMessageDialog(this, "Stock cannot be negative.");
                return;
            }
            Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO menu (name, category, image, price, stock) VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, v[0]);
            ps.setString(2, v[1]);
            ps.setString(3, v[2]);
            ps.setDouble(4, price);
            ps.setInt(5, stock);
            ps.executeUpdate();
            ps.close();
            con.close();
            loadMenu();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and stock must be numbers.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void editDish() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a dish first.");
            return;
        }
        int id = Integer.parseInt(menuModel.getValueAt(row, 0).toString());
        String[] v = askDishDetails("Edit dish #" + id,
            menuModel.getValueAt(row, 1).toString(),
            menuModel.getValueAt(row, 2).toString(),
            String.valueOf(menuModel.getValueAt(row, 3)),
            menuModel.getValueAt(row, 4).toString(),
            menuModel.getValueAt(row, 5).toString());
        if (v == null) {
            return;
        }
        try {
            double price = Double.parseDouble(v[3]);
            int stock = Integer.parseInt(v[4]);
            if (stock < 0) {
                JOptionPane.showMessageDialog(this, "Stock cannot be negative.");
                return;
            }
            Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE menu SET name = ?, category = ?, image = ?, price = ?, stock = ? WHERE id = ?");
            ps.setString(1, v[0]);
            ps.setString(2, v[1]);
            ps.setString(3, v[2]);
            ps.setDouble(4, price);
            ps.setInt(5, stock);
            ps.setInt(6, id);
            ps.executeUpdate();
            ps.close();
            con.close();
            loadMenu();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and stock must be numbers.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteDish() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a dish first.");
            return;
        }
        int id = Integer.parseInt(menuModel.getValueAt(row, 0).toString());
        int answer = JOptionPane.showConfirmDialog(this, "Delete this dish?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM menu WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
            con.close();
            loadMenu();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
            "Database error", JOptionPane.ERROR_MESSAGE);
    }
}