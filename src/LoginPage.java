import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginPage extends JFrame {

    public LoginPage() {
        // Set the title of the frame
        setTitle("Login Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600); // Set the size of the frame
        setLocationRelativeTo(null); // Center the frame

        // Create a panel to hold all components
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null); // Use null layout for absolute positioning
        mainPanel.setBackground(Color.WHITE);

        // Logo at the top left
        JLabel logoLabel = new JLabel(new ImageIcon("img/profile.png"));
        logoLabel.setBounds(10, 10, 100, 100); // Adjust size and position as needed
        mainPanel.add(logoLabel);

        // Circular image on the left side
        JLabel imageLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon icon = new ImageIcon("img/profile.jpg");
                Image image = icon.getImage();
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setClip(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2d.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                g2d.dispose();
            }
        };
        imageLabel.setBounds(50, 150, 200, 200); // Adjust size and position as needed
        mainPanel.add(imageLabel);

        // Username and password input fields on the right side
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(300, 150, 100, 30);
        mainPanel.add(usernameLabel);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(400, 150, 200, 30);
        mainPanel.add(usernameField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(300, 200, 100, 30);
        mainPanel.add(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(400, 200, 200, 30);
        mainPanel.add(passwordField);

        // Login button below the password field
        JButton loginButton = new JButton("Login");
        loginButton.setBounds(400, 250, 100, 30); // Adjust size and position
        mainPanel.add(loginButton);

        // Sign up link
        JLabel signupLabel = new JLabel("New account?");
        signupLabel.setBounds(300, 300, 100, 30);
        mainPanel.add(signupLabel);

        JButton signupButton = new JButton("Sign Up");
        signupButton.setBounds(400, 300, 100, 30); // Adjust size and position as needed
        signupButton.setForeground(Color.BLUE);
        signupButton.setBorderPainted(false);
        signupButton.setContentAreaFilled(false);
        signupButton.setFocusPainted(false);
        signupButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Action listener to redirect to Sign Up page
        signupButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Navigate to sign-up page
                new SignupPage();  // Create and show the signup page
                dispose();  // Close the login page
            }
        });

        mainPanel.add(signupButton);

        // Add action listener to the login button
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                // Validate input
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Both fields are required!");
                    return;
                }

                // Authenticate the user
                if (authenticateUser(username, password)) {
                    // Successful login, redirect to the homepage
                    JOptionPane.showMessageDialog(null, "Login Successful!");
                    new HomePage();  // Assuming you have a HomePage class
                    dispose();  // Close the login page
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid username or password.");
                }
            }
        });

        // Add the main panel to the frame
        add(mainPanel);
        setVisible(true);
    }

    // Method to authenticate user by checking the database
    private boolean authenticateUser(String username, String password) {
        String sql = "SELECT * FROM user WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            return rs.next();  // Return true if a match is found
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}
