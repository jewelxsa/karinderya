package swing;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

// Registration window for new employees (same design as the login window).
public class RegisterFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JPasswordField confirmField = new JPasswordField();
    private JTextField addressField = new JTextField();
    private JTextField contactField = new JTextField();
    private JLabel messageLabel = new JLabel(" ");

    private static final int RADIUS = 20;   // same radius as the login window

    // Adds a small label on top of a field to the form
    private void addField(JPanel form, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        form.add(label);
        form.add(Box.createVerticalStrut(3));
        form.add(field);
        form.add(Box.createVerticalStrut(10));
    }
    
    // Same as addField, plus a small gray hint right under the field
    private void addFieldWithHint(JPanel form, String labelText, JTextField field, String hintText) {
        addField(form, labelText, field);                  // label + field + gap
        form.remove(form.getComponentCount() - 1);         // remove that gap so the hint sits close to the field

        JLabel hint = new JLabel(hintText);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(Color.GRAY);

        form.add(Box.createVerticalStrut(2));
        form.add(hint);
        form.add(Box.createVerticalStrut(8));
    }
    
    // Rounded outline for the text fields
    private static class RoundedBorder extends AbstractBorder {
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.GRAY);
            g2.drawRoundRect(x, y, w - 1, h - 1, RADIUS, RADIUS);
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(5, 12, 5, 12);
        }
    }

    public RegisterFrame() {
        setTitle("- Karinderya - Register");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);   // removes the Windows title bar

        // ---------- RIGHT SIDE (registration form) ----------
        JLabel title = new JLabel("REGISTER");
        title.setFont(new Font("Impact", Font.BOLD, 40));

        // same size and rounded border for all fields
        JTextField[] fields = { usernameField, passwordField, confirmField, addressField, contactField };
        for (JTextField f : fields) {
            f.setPreferredSize(new Dimension(300, 40));
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            f.setBorder(new RoundedBorder());
        }

        // Button that paints its own rounded background
        JButton registerButton = new JButton("Register") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
                super.paintComponent(g);
            }
        };
        registerButton.setBackground(new Color(83, 52, 22));
        registerButton.setForeground(Color.WHITE);   // white text on dark brown
        registerButton.setPreferredSize(new Dimension(300, 40));
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setOpaque(false);

        registerButton.getModel().addChangeListener(e -> {
            if (registerButton.getModel().isPressed()) {
                registerButton.setBackground(new Color(101, 77, 62));   // lighter brown while pressed
            } else {
                registerButton.setBackground(new Color(83, 52, 22));    // normal color
            }
        });

        registerButton.addActionListener(e -> registerUser());

        // Link back to the login window
        JButton backLink = new JButton("Already have an account? Log in");
        backLink.setBorderPainted(false);
        backLink.setContentAreaFilled(false);
        backLink.setFocusPainted(false);
        backLink.setForeground(new Color(101, 77, 62));
        backLink.addActionListener(e -> {
            new ULoginFrame().setVisible(true);
            dispose();
        });

        messageLabel.setForeground(Color.RED);

        // stack everything top to bottom, aligned to the left
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(title);
        form.add(Box.createVerticalStrut(15));
        addFieldWithHint(form, "Username", usernameField, "No spaces");
        addFieldWithHint(form, "Password", passwordField, "Needs a capital letter and a special character (!@#$)");
        addField(form, "Confirm Password", confirmField);
        addField(form, "Address", addressField);
        addField(form, "Contact Number", contactField);
        form.add(Box.createVerticalStrut(7));
        form.add(registerButton);
        form.add(Box.createVerticalStrut(3));
        form.add(backLink);
        form.add(messageLabel);

        for (Component c : form.getComponents()) {
            ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        // this panel fills the whole window and keeps the form centered
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(form);

        add(centerPanel);   // show it in the window
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);   // new title bar
        
        getRootPane().setDefaultButton(registerButton);   // Enter key = click Register
        setLocationRelativeTo(null);
    }

    // Checks the input, then adds the new user to the "users" table
    private void registerUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String address = addressField.getText().trim();
        String contact = contactField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || address.isEmpty() || contact.isEmpty()) {
            messageLabel.setText("Please fill in all fields.");
            return;
        }
        if (!username.matches("\\S+")) {
            messageLabel.setText("Username cannot have spaces.");
            return;
        }
        if (!password.matches(".*[A-Z].*")) {
            messageLabel.setText("Password needs a capital letter.");
            return;
        }
        if (!password.matches(".*[^A-Za-z0-9\\s].*")) {
            messageLabel.setText("Password needs a special character.");
            return;
        }
        if (!password.equals(confirm)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }
        // digits only, optionally starting with +, 7 to 15 digits
        if (!contact.matches("\\+?\\d{7,15}")) {
            messageLabel.setText("Enter a valid contact number (digits only).");
            return;
        }

        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/karinderya", "root", "");
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users (username, password, address, contact_number) VALUES (?, ?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, address);
            ps.setString(4, contact);
            ps.executeUpdate();
            ps.close();
            con.close();

            JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
            new ULoginFrame().setVisible(true);
            dispose();

        } catch (SQLIntegrityConstraintViolationException ex) {
            messageLabel.setText("Username already exists.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}