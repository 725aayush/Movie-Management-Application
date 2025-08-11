import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class HomePage extends JFrame {

    public HomePage() {
        setTitle("Home Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        // Gradient background panel
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(72, 61, 139);
                Color color2 = new Color(123, 104, 238);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Top panel for logo and login button
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel logoLabel = new JLabel("MOVIEZZ");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        logoLabel.setForeground(Color.WHITE);
        topPanel.add(logoLabel, BorderLayout.WEST);

        JButton loginButton = createStyledButton("Login");
        loginButton.addActionListener(e -> {
            new LoginPage();
            dispose();
        });
        topPanel.add(loginButton, BorderLayout.EAST);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center content area
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Add sections: My Movies and Explore More
        contentPanel.add(createSection("My Movies", new String[]{"Watchlist", "Watched Movies"},
                new ActionListener[]{
                        e -> { new WatchList(); dispose(); },
                        e -> { new WatchedList(); dispose(); }
                }));

        contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer

        contentPanel.add(createSection("Explore More", new String[]{"Recommended Movies", "Top Rated Movies"},
                new ActionListener[]{
                        e -> { new MovieRecommendation(); dispose(); },
                        e -> { new MovieListGUI(); dispose(); }
                }));

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createSection(String title, String[] buttons, ActionListener[] actions) {
        JPanel sectionPanel = new JPanel();
        sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
        sectionPanel.setOpaque(false);
        sectionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel sectionLabel = new JLabel(title);
        sectionLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        sectionLabel.setForeground(Color.WHITE);
        sectionPanel.add(sectionLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(1, buttons.length, 10, 10));
        buttonPanel.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            JButton button = createStyledButton(buttons[i]);
            button.addActionListener(actions[i]);
            buttonPanel.add(button);
        }

        sectionPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer
        sectionPanel.add(buttonPanel);
        return sectionPanel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(95, 158, 160));
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(95, 158, 160));
            }
        });
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HomePage::new);
    }
}
