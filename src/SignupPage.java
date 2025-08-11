import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SignupPage extends JFrame {

    public SignupPage() {
        setTitle("Sign Up Page");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create components
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setBounds(250, 150, 100, 30);
        mainPanel.add(usernameLabel);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(350, 150, 200, 30);
        mainPanel.add(usernameField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(250, 200, 100, 30);
        mainPanel.add(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(350, 200, 200, 30);
        mainPanel.add(passwordField);

        JButton createAccountButton = new JButton("Create Account");
        createAccountButton.setBounds(350, 250, 150, 30);
        mainPanel.add(createAccountButton);

        // Action listener for the "Create Account" button
        createAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "All fields are required!");
                } else {
                    if (createUser(username, password)) {
                        JOptionPane.showMessageDialog(null, "Account created successfully!");
                        new LoginPage(); // Redirect to Login Page
                        dispose(); // Close the Signup Page
                    } else {
                        JOptionPane.showMessageDialog(null, "Error creating account. Try again.");
                    }
                }
            }
        });

        add(mainPanel);
        setVisible(true);
    }

    // Method to insert a new user into the database
    private boolean createUser(String username, String password) {
        String sql = "INSERT INTO user (username, password) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SignupPage());
    }
}
