package swing;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;
import javax.swing.border.AbstractBorder;

// Registration window for new employees.
// Registration window for new employees.
public class EmRegisterFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JPasswordField confirmField = new JPasswordField();
    private JTextField addressField = new JTextField();
    private JTextField contactField = new JTextField();
    private JComboBox<String> positionBox =
        new JComboBox<String>(new String[] {"Manager", "Cashier", "Assistant"});
    private JLabel messageLabel = new JLabel(" ");

    private static final int RADIUS = 20;   // roundness of the corners
    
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

    public EmRegisterFrame() {
        setTitle("- Karinderya - Employee Register");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);   // removes the Windows title bar

        JLabel title = new JLabel("REGISTER");
        title.setFont(new Font("Impact", Font.BOLD, 36));

        // same size and rounded border for all the text fields
        JTextField[] fields = { usernameField, passwordField, confirmField,
                                addressField, contactField };
        for (JTextField f : fields) {
            f.setPreferredSize(new Dimension(300, 36));
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            f.setBorder(new RoundedBorder());
        }
        positionBox.setPreferredSize(new Dimension(300, 36));
        positionBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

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
        registerButton.setBackground(new Color(233, 197, 162));
        registerButton.setForeground(Color.BLACK);
        registerButton.setPreferredSize(new Dimension(300, 40));
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setOpaque(false);

        registerButton.getModel().addChangeListener(e -> {
            if (registerButton.getModel().isPressed()) {
                registerButton.setBackground(new Color(193, 134, 82));   // darker while pressed
            } else {
                registerButton.setBackground(new Color(233, 197, 162));  // normal color
            }
        });

        registerButton.addActionListener(e -> registerEmployee());

        // Link back to the employee login window
        JButton backLink = new JButton("Back to employee login");
        backLink.setBorderPainted(false);
        backLink.setContentAreaFilled(false);
        backLink.setFocusPainted(false);
        backLink.setForeground(new Color(101, 77, 62));
        backLink.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        messageLabel.setForeground(Color.RED);

        // stack everything top to bottom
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
        addField(form, "Position", positionBox);
        form.add(Box.createVerticalStrut(7));
        form.add(registerButton);
        form.add(Box.createVerticalStrut(3));
        form.add(backLink);
        form.add(messageLabel);
        

        // align everything to the left
        for (Component c : form.getComponents()) {
            ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        // this panel fills the whole window and keeps the form centered
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(form);
        
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);   // new title bar
        
        add(centerPanel);
        getRootPane().setDefaultButton(registerButton);   // Enter key = click Register
        setLocationRelativeTo(null);
    }

    // Adds a label, a field, and a small gap to the form
    private void addField(JPanel form, String labelText, JComponent field) {
        form.add(new JLabel(labelText));
        form.add(Box.createVerticalStrut(3));
        form.add(field);
        form.add(Box.createVerticalStrut(8));
    }

    // Checks the input, then adds the new employee to the "employee" table
    private void registerEmployee() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String address = addressField.getText().trim();
        String contact = contactField.getText().trim();
        String position = positionBox.getSelectedItem().toString();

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
        if (!contact.matches("[0-9]{11}")) {   // digits only, 11 long (like 09123456789)
            messageLabel.setText("Contact number must be 11 digits.");
            return;
        }

        try {
            Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO employee (username, password, address, contact_number, job_position) "
                + "VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, address);
            ps.setString(4, contact);
            ps.setString(5, position);
            ps.executeUpdate();
            ps.close();
            con.close();

            JOptionPane.showMessageDialog(this, "Employee account created! You can now log in.");
            new LoginFrame().setVisible(true);
            dispose();

        } catch (SQLIntegrityConstraintViolationException ex) {
            messageLabel.setText("Username already exists.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}