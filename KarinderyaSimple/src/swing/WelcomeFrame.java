package swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class WelcomeFrame extends JFrame {

    private static final int RADIUS = 30;   // change this for more or less rounded corners

    public WelcomeFrame() {
        setTitle("- Karinderya - Welcome");
        setSize(1100, 700);
        setUndecorated(true);   // removes the Windows title bar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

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

        // ---------- RIGHT SIDE (text + button) ----------
        JLabel title = new JLabel("WELCOME");
        title.setFont(new Font("Comic Sans MS", Font.PLAIN, 70));
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Karinderya Ordering System");
        tagline.setFont(new Font("Comic Sans MS", Font.PLAIN, 25));   // fixed spelling
        tagline.setAlignmentX(CENTER_ALIGNMENT);
        
        
        // Button that paints its own rounded background
        JButton explore = new JButton("LOG-IN TO ORDER") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
                super.paintComponent(g);   // draws the text
            }
        };
        explore.setBackground(new Color(233, 197, 162));
        explore.setForeground(Color.BLACK);
        explore.setPreferredSize(new Dimension(300, 40));
        explore.setMaximumSize(new Dimension(300, 40));
        explore.setFocusPainted(false);
        explore.setBorderPainted(false);       // remove the square border
        explore.setContentAreaFilled(false);   // we paint the background ourselves
        explore.setOpaque(false);

        explore.getModel().addChangeListener(e -> {
            if (explore.getModel().isPressed()) {
                explore.setBackground(new Color(193, 134, 82));   // darker while pressed
            } else {
                explore.setBackground(new Color(233, 197, 162));   // normal color
            }
        });

        explore.setAlignmentX(CENTER_ALIGNMENT);
        explore.addActionListener(e -> {
            new ULoginFrame().setVisible(true);   // open the next screen
            dispose();
        });

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(tagline);
        content.add(Box.createVerticalStrut(30));
        content.add(explore);

        // this panel keeps the content centered inside the right side
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(255, 255, 255));
        rightPanel.setPreferredSize(new Dimension(450, 0));
        rightPanel.add(content);

        // ---------- PUT THEM TOGETHER ----------
        setLayout(new BorderLayout());
        add(leftPanel, BorderLayout.CENTER);   // takes the remaining space
        add(rightPanel, BorderLayout.EAST);    // text on the right
        add(new TitleBar(this, "- Karinderya"), BorderLayout.NORTH);   // new title bar
    }
}