package swing;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// A simple modern title bar. Use it instead of the Windows one.
public class TitleBar extends JPanel {

    private static final Color BROWN = new Color(101, 77, 62);
    private Point start;   // where the mouse was pressed (for dragging)

    public TitleBar(JFrame frame, String text) {
        setLayout(new BorderLayout());
        setBackground(BROWN);
        setPreferredSize(new Dimension(0, 36));

        JLabel title = new JLabel(text);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

        JButton minimize = makeButton("\u2013", new Color(130, 100, 82));
        minimize.addActionListener(e -> frame.setState(Frame.ICONIFIED));

        JButton maximize = makeButton("\u25A1", new Color(130, 100, 82));
        maximize.addActionListener(e -> toggleMaximize(frame));

        JButton close = makeButton("\u00D7", new Color(200, 60, 60));
        close.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(minimize);
        buttons.add(maximize);
        buttons.add(close);

        add(title, BorderLayout.WEST);
        add(buttons, BorderLayout.EAST);

        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                start = e.getPoint();
            }
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {   // double-click the bar
                    toggleMaximize(frame);
                }
            }
        });

        // drag the bar to move the window (not while it is maximized)
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (!isMaximized(frame)) {
                    Point p = frame.getLocation();
                    frame.setLocation(p.x + e.getX() - start.x, p.y + e.getY() - start.y);
                }
            }
        });

        // thin brown outline around the whole window
        frame.getRootPane().setBorder(BorderFactory.createLineBorder(BROWN, 2));
    }

    private boolean isMaximized(JFrame frame) {
        return (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
    }

    // maximize, or go back to the normal size
    private void toggleMaximize(JFrame frame) {
        if (isMaximized(frame)) {
            frame.setExtendedState(Frame.NORMAL);
        } else {
            // keeps the Windows taskbar visible
            frame.setMaximizedBounds(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds());
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        }
    }

    // A flat button that changes color when the mouse is over it
    private JButton makeButton(String text, Color hover) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(46, 36));
        b.setForeground(Color.WHITE);
        b.setBackground(BROWN);
        b.setFont(new Font("SansSerif", Font.PLAIN, 20));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
            }
            public void mouseExited(MouseEvent e) {
                b.setBackground(BROWN);
            }
        });
        return b;
    }
}