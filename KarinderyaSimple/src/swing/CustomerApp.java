package swing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CustomerApp {

    // ===== KARINDERYA COLOR PALETTE =====
    private static final Color BROWN =
            new Color(101, 77, 62);

    private static final Color TAN =
            new Color(233, 197, 162);

    private static final Color DARK_TAN =
            new Color(193, 134, 82);

    private static final Color PAGE_BG =
            new Color(250, 248, 245);

    private static final Color WHITE =
            Color.WHITE;

    public static void main(String[] args) {
        WelcomeFrame window = new WelcomeFrame();
        window.setVisible(true);
    }

    // ===== BUTTON DESIGN =====
    private static void styleButton(JButton button) {

        button.setBackground(TAN);
        button.setForeground(BROWN);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBorder(
            BorderFactory.createEmptyBorder(9, 18, 9, 18)
        );

        button.getModel().addChangeListener(e -> {

            if (button.getModel().isPressed()
                    && button.getModel().isArmed()) {
                button.setBackground(DARK_TAN);
            } else {
                button.setBackground(TAN);
            }
        });
    }

    // ===== PAYMENT METHOD =====
    static String askPayment(Component parent, double total) {

        final String[] result = {null};

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(parent),
            "Payment Method",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setSize(380, 250);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(WHITE);

        // Main panel
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(WHITE);
        panel.setBorder(
            BorderFactory.createEmptyBorder(22, 25, 15, 25)
        );

        JLabel heading = new JLabel("Payment Method");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(BROWN);

        JLabel totalLabel = new JLabel(
            "Total: " + String.format("%.2f", total)
        );
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setForeground(BROWN);

        JLabel promptLabel = new JLabel(
            "Choose your preferred payment method."
        );
        promptLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        promptLabel.setForeground(BROWN);

        JLabel warningLabel = new JLabel(
            "Warning: No returning of orders."
        );
        warningLabel.setFont(
            new Font("SansSerif", Font.ITALIC, 11)
        );
        warningLabel.setForeground(new Color(200, 30, 30));

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        promptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(12));
        panel.add(totalLabel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(promptLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(warningLabel);

        // Payment buttons
        JButton cashButton = new JButton("Cash");
        JButton onlineButton = new JButton("Online Payment");
        JButton cancelButton = new JButton("Cancel");

        styleButton(cashButton);
        styleButton(onlineButton);
        styleButton(cancelButton);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 8, 10)
        );
        buttonPanel.setBackground(WHITE);

        buttonPanel.add(cashButton);
        buttonPanel.add(onlineButton);
        buttonPanel.add(cancelButton);

        cashButton.addActionListener(e -> {
            result[0] = "Cash";
            dialog.dispose();
        });

        onlineButton.addActionListener(e -> {
            result[0] = "Online Payment";
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> {
            dialog.dispose();
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setResizable(false);
        dialog.setVisible(true);

        return result[0];
    }

    // ===== RECEIPT =====
    static void showReceipt(Component parent,
        DefaultTableModel model,
        int orderId,
        String method,
        double total) {

        StringBuilder sb = new StringBuilder();

        sb.append("        ALEJUNE'S KARINDERYA\n");
        sb.append(new java.util.Date()).append("\n");
        sb.append("------------------------------------\n");

        for (int i = 0; i < model.getRowCount(); i++) {

            String dish = model.getValueAt(i, 1).toString();

            if (dish.length() > 18) {
                dish = dish.substring(0, 18);
            }

            String qty = model.getValueAt(i, 2).toString();

            double sub = Double.parseDouble(
                model.getValueAt(i, 4).toString()
            );

            sb.append(
                String.format("%-18s x%-3s %9.2f%n",
                    dish, qty, sub)
            );
        }

        sb.append("------------------------------------\n");

        sb.append(
            String.format("%-24s %9.2f%n", "TOTAL", total)
        );

        sb.append(
            String.format("%-24s %9s%n",
                "Payment method", method)
        );

        sb.append("------------------------------------\n");
        sb.append("     Thank you! Come again!\n");

        // Receipt window
        JDialog receipt = new JDialog(
            SwingUtilities.getWindowAncestor(parent),
            "Order Receipt",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        receipt.setSize(420, 440);
        receipt.setLocationRelativeTo(parent);
        receipt.setLayout(new BorderLayout(10, 10));
        receipt.getContentPane().setBackground(WHITE);

        JTextArea area = new JTextArea(sb.toString());

        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setForeground(BROWN);
        area.setBackground(WHITE);
        area.setEditable(false);
        area.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 5, 12)
        );

        JButton closeButton = new JButton("Close");
        styleButton(closeButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(WHITE);
        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(5, 10, 15, 10)
        );

        bottomPanel.add(closeButton);

        closeButton.addActionListener(e -> receipt.dispose());

        receipt.add(scrollPane, BorderLayout.CENTER);
        receipt.add(bottomPanel, BorderLayout.SOUTH);

        receipt.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
        );

        receipt.setResizable(false);
        receipt.setVisible(true);
    }
}
