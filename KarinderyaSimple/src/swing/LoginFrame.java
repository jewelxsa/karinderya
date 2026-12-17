package swing;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

// Login window for employees.
public class LoginFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JLabel messageLabel = new JLabel(" ");

    private static final int RADIUS = 20;   // roundness of the button corners
    private static final Color TAN = new Color(233, 197, 162);
    private static final Color DARK_TAN = new Color(193, 134, 82);   // button while pressed
    private static final Color BROWN = new Color(101, 77, 62);

    public LoginFrame() {
        setTitle("- - Employee Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);   // removes the Windows title bar

        JLabel title = new JLabel("Karinderya Employee Login", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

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
        loginButton.setBackground(TAN);
        loginButton.setForeground(Color.BLACK);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);       // remove the square border
        loginButton.setContentAreaFilled(false);   // we paint the background ourselves
        loginButton.setOpaque(false);

        loginButton.getModel().addChangeListener(e -> {
            if (loginButton.getModel().isPressed()) {
                loginButton.setBackground(DARK_TAN);   // darker while pressed
            } else {
                loginButton.setBackground(TAN);        // normal color
            }
        });

        messageLabel.setForeground(new Color(255, 160, 160));   // light red, easy to read on brown
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JButton registerLink = new JButton("New employee? Register here");
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setFocusPainted(false);
        registerLink.setForeground(TAN);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerLink.addActionListener(e -> {
            new EmRegisterFrame().setVisible(true);
            dispose();
        });

        // When the button is clicked, run checkLogin()
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkLogin();
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        panel.setBackground(BROWN);
        panel.add(title);
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(messageLabel);
        panel.add(registerLink);

        // bigger text for labels and fields
        Font bigFont = new Font("SansSerif", Font.PLAIN, 18);
        usernameField.setFont(bigFont);
        passwordField.setFont(bigFont);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        for (Component c : panel.getComponents()) {
            if (c instanceof JLabel && c != title && c != messageLabel) {
                c.setFont(bigFont);               // "Username" and "Password" labels
                c.setForeground(Color.WHITE);
            }
        }

        panel.setPreferredSize(new Dimension(500, 410));   // keeps the form this size

        // this panel keeps the form centered in the big window
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(TAN);
        centerPanel.add(panel);
        
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);   // new title bar
        
        add(centerPanel);
        getRootPane().setDefaultButton(loginButton);   // Enter key = click Login
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }

    // Looks for the username and password in the "employee" table
    private void checkLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT username FROM employee WHERE username = ? AND password = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // correct login: close this window, open the employee window
                dispose();
                new EmployeeFrame(username).setVisible(true);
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