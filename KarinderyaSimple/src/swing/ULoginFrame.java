package swing;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

// Login window for employees.
public class ULoginFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JLabel messageLabel = new JLabel(" ");

    private static final int RADIUS = 20;   // change this for more or less rounded corners

    // Rounded outline for the text fields
    private static class RoundedBorder extends AbstractBorder {
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.GRAY);
            g2.drawRoundRect(x, y, w - 1, h - 1, RADIUS, RADIUS);
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(5, 12, 5, 12);   // space between the border and the text
        }
    }

    public ULoginFrame() {
        setTitle("- Karinderya - Login");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);   // removes the Windows title bar

        // ---------- LEFT SIDE (image only) ----------
        JPanel leftPanel = new JPanel() {
            private final Image bg = new ImageIcon("images/logo.png").getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bg.getWidth(null) > 0) {                       // only if the image was found
                    g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        leftPanel.setBackground(new Color(10, 131, 10));           // shows if the image is missing

        // ---------- RIGHT SIDE (login form) ----------
        JLabel title = new JLabel("LOG-IN");
        title.setFont(new Font("Impact", Font.BOLD, 40));

        JLabel userLabel = new JLabel("Username");
        JLabel passLabel = new JLabel("Password");

        usernameField.setPreferredSize(new Dimension(300, 40));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setBorder(new RoundedBorder());

        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setBorder(new RoundedBorder());

        // Button that paints its own rounded background
        JButton loginButton = new JButton("Login") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
                super.paintComponent(g);   // draws the text
            }
        };
        loginButton.setBackground(new Color(233, 197, 162));
        loginButton.setForeground(Color.BLACK);
        loginButton.setPreferredSize(new Dimension(300, 40));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);       // remove the square border
        loginButton.setContentAreaFilled(false);   // we paint the background ourselves
        loginButton.setOpaque(false);

        loginButton.getModel().addChangeListener(e -> {
            if (loginButton.getModel().isPressed()) {
                loginButton.setBackground(new Color(193, 134, 82));   // darker while pressed
            } else {
                loginButton.setBackground(new Color(233, 197, 162));   // normal color
            }
        });

        messageLabel.setForeground(Color.RED);
        
        // Link to the registration screen
        JButton registerLink = new JButton("No account? Register here");
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setFocusPainted(false);
        registerLink.setForeground(new Color(101, 77, 62));
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerLink.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        // When the button is clicked, run checkLogin()
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkLogin();
            }
        });

        // stack everything top to bottom, aligned to the left
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(30));
        form.add(userLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(15));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(20));
        form.add(loginButton);
        form.add(Box.createVerticalStrut(10));
        form.add(messageLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(registerLink);

        // this panel keeps the form centered inside the right side
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setPreferredSize(new Dimension(450, 0));
        rightPanel.add(form);

        // ---------- PUT THEM TOGETHER ----------
        setLayout(new BorderLayout());
        add(leftPanel, BorderLayout.CENTER);   // takes the remaining space
        add(rightPanel, BorderLayout.EAST);    // login form on the right
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);   // new title bar

        getRootPane().setDefaultButton(loginButton);   // Enter key = click Login
        setLocationRelativeTo(null);
    }

    // Looks for the username and password in the "users" table
    private void checkLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/karinderya", "root", "");
            PreparedStatement ps = con.prepareStatement(
                "SELECT username FROM users WHERE username = ? AND password = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // correct login: close this window, open the employee window
                dispose();
                new MainFrame(username).setVisible(true);
            } else {
                messageLabel.setText("Wrong username or password.");
            }

            rs.close();
            ps.close();
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}