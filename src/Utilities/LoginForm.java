package Utilities;

import org.mindrot.jbcrypt.BCrypt;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPass;
    private JButton btnLogin, btnRegister;
    private JCheckBox showPasswordCheckBox;

    public LoginForm() {
        setTitle("Login - Health Monitoring System");
        setSize(430, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("Welcome to Health Monitoring System");
        lblTitle.setBounds(30, 20, 380, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(30, 144, 255));
        panel.add(lblTitle);

        JLabel lblUsername = new JLabel("Email");
        lblUsername.setBounds(50, 70, 100, 25);
        panel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(150, 70, 180, 30);
        txtUsername.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        panel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(50, 110, 100, 25);
        panel.add(lblPassword);

        txtPass = new JPasswordField();
        txtPass.setBounds(150, 110, 180, 30);
        txtPass.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        panel.add(txtPass);

        showPasswordCheckBox = new JCheckBox("Show Password");
        showPasswordCheckBox.setBounds(150, 145, 180, 25);
        showPasswordCheckBox.setBackground(new Color(240, 248, 255));
        panel.add(showPasswordCheckBox);

        btnLogin = new JButton("Log In");
        btnLogin.setBounds(95, 190, 100, 35);
        btnLogin.setBackground(new Color(125, 249, 255));
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setFocusPainted(false); // Removes the dotted border when focused
        btnLogin.setBorderPainted(false); // Removes the button border

      // Add hover effect
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            btnLogin.setBackground(new Color(115, 239, 245)); // Slightly darker when hovered
       }

        public void mouseExited(java.awt.event.MouseEvent evt) {
            btnLogin.setBackground(new Color(125, 249, 255)); // Original color
        }
     });

        panel.add(btnLogin);

        btnRegister = new JButton("Register");
        btnRegister.setBounds(240, 190, 100, 35);
        btnRegister.setBackground(new Color(255, 153, 102));
        btnRegister.setForeground(Color.BLACK);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.setFocusPainted(false);
        btnRegister.setBorderPainted(false);
        panel.add(btnRegister);
       

        add(panel);

        // Event Listeners
        showPasswordCheckBox.addActionListener(e -> 
            txtPass.setEchoChar(showPasswordCheckBox.isSelected() ? (char) 0 : '*'));

        btnLogin.addActionListener(e -> authenticateUser());

        btnRegister.addActionListener(e -> {
            this.dispose();
            new RegistrationForm().setVisible(true);
        });

        setVisible(true);
    }

    private void authenticateUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPass.getPassword());

        if (!isValidEmail(username)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password cannot be empty!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT password FROM users WHERE email = ?")) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                String storedHashedPassword = rs.getString("password");
                if (BCrypt.checkpw(password, storedHashedPassword)) {
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    this.dispose();
                    new Dashboard(username).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "User not found! Please register.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
            } // end try ResultSet
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
