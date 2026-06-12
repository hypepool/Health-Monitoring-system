package Utilities;

import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RegistrationForm extends JFrame {

    private JTextField txtUsername, txtEmail, txtMobile, txtBloodGroup, txtAge;
    private JPasswordField txtPassword, txtConfirmPassword;
    private JComboBox<String> genderComboBox;
    private JPanel conditionsPanel;
    private JTextField medicalHistoryField;
    private JButton btnRegister, btnCancel;
    private JCheckBox showPasswordCheckBox;

    public RegistrationForm() {
        setTitle("Register");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("Register for Health Monitoring System");
        lblTitle.setBounds(30, 20, 400, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 144, 255));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTitle);

        // Username
        JLabel lblUsername = new JLabel("Name:");
        lblUsername.setBounds(50, 70, 100, 25);
        panel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(180, 70, 250, 30);
        panel.add(txtUsername);

        // Age
        JLabel lblAge = new JLabel("Age:");
        lblAge.setBounds(50, 110, 100, 25);
        panel.add(lblAge);

        txtAge = new JTextField();
        txtAge.setBounds(180, 110, 250, 30);
        panel.add(txtAge);

        // Gender
        JLabel lblGender = new JLabel("Gender:");
        lblGender.setBounds(50, 150, 100, 25);
        panel.add(lblGender);

        genderComboBox = new JComboBox<>(new String[] { "Male", "Female", "Other" });
        genderComboBox.setBounds(180, 150, 250, 30);
        panel.add(genderComboBox);

        // Email
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(50, 190, 100, 25);
        panel.add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(180, 190, 250, 30);
        panel.add(txtEmail);

        // Mobile
        JLabel lblMobile = new JLabel("Mobile Number:");
        lblMobile.setBounds(50, 230, 120, 25);
        panel.add(lblMobile);

        txtMobile = new JTextField();
        txtMobile.setBounds(180, 230, 250, 30);
        panel.add(txtMobile);

        // Blood Group
        JLabel lblBloodGroup = new JLabel("Blood Group:");
        lblBloodGroup.setBounds(50, 270, 120, 25);
        panel.add(lblBloodGroup);

        txtBloodGroup = new JTextField();
        txtBloodGroup.setBounds(180, 270, 250, 30);
        panel.add(txtBloodGroup);

        // Rest of the registration form code...

        // Medical History
        JLabel lblMedicalHistory = new JLabel("Medical History:");
        lblMedicalHistory.setBounds(50, 310, 120, 25);
        panel.add(lblMedicalHistory);

        medicalHistoryField = new JTextField("Select medical conditions");
        medicalHistoryField.setBounds(180, 310, 250, 30);
        medicalHistoryField.setToolTipText("Click to select medical conditions");
        medicalHistoryField.setEditable(false);
        medicalHistoryField.setForeground(Color.GRAY);
        medicalHistoryField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
                optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                String[] predefinedConditions = {
                        "Diabetes", "Hypertension", "Heart Disease",
                        "Asthma", "Arthritis", "Cancer", "Alergy",
                        "Thyroid Disorder", "None"
                };

                for (String condition : predefinedConditions) {
                    JCheckBox cb = new JCheckBox(condition);
                    optionsPanel.add(cb);
                }

                JTextField customConditionField = new JTextField("Enter custom condition");
                customConditionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                customConditionField.addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        if (customConditionField.getText().equals("Enter custom condition")) {
                            customConditionField.setText("");
                        }
                    }
                });

                JButton addCustomButton = new JButton("Add Custom");
                addCustomButton.addActionListener(event -> {
                    String customCondition = customConditionField.getText().trim();
                    if (!customCondition.isEmpty() && !customCondition.equals("Enter custom condition")) {
                        JCheckBox customCheckBox = new JCheckBox(customCondition, true);
                        optionsPanel.add(customCheckBox);
                        optionsPanel.revalidate();
                        optionsPanel.repaint();
                        customConditionField.setText("");
                    }
                });

                optionsPanel.add(customConditionField);
                optionsPanel.add(addCustomButton);

                JScrollPane scrollPane = new JScrollPane(optionsPanel);
                scrollPane.setPreferredSize(new Dimension(250, 200));

                int result = JOptionPane.showConfirmDialog(
                        panel, scrollPane, "Select Medical Conditions", JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    List<String> selectedConditions = new ArrayList<>();
                    for (Component comp : optionsPanel.getComponents()) {
                        if (comp instanceof JCheckBox) {
                            JCheckBox checkbox = (JCheckBox) comp;
                            if (checkbox.isSelected()) {
                                selectedConditions.add(checkbox.getText());
                            }
                        }
                    }
                    String selectedConditionsText = String.join(", ", selectedConditions);
                    medicalHistoryField.setText(selectedConditionsText);
                }
            }
        });

        panel.add(medicalHistoryField);

        // Password
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(50, 350, 100, 25);
        panel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(180, 350, 250, 30);
        panel.add(txtPassword);

        // Confirm Password
        JLabel lblConfirmPassword = new JLabel("Confirm Password:");
        lblConfirmPassword.setBounds(50, 390, 120, 25);
        panel.add(lblConfirmPassword);

        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setBounds(180, 390, 250, 30);
        panel.add(txtConfirmPassword);

        // Show Password
        showPasswordCheckBox = new JCheckBox("Show Passwords");
        showPasswordCheckBox.setBounds(180, 430, 200, 25);
        panel.add(showPasswordCheckBox);

        // Register Button
        btnRegister = new JButton("Register");
        btnRegister.setBounds(100, 470, 120, 40);
        btnRegister.setBackground(new Color(52, 152, 219));
        btnRegister.setForeground(Color.BLACK);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.setFocusPainted(false);
        btnRegister.setBorderPainted(false);
        panel.add(btnRegister);

        // Cancel Button
        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(250, 470, 120, 40);
        btnCancel.setBackground(new Color(255, 0, 0));
        btnCancel.setForeground(Color.BLACK);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.setFocusPainted(false);
        btnCancel.setBorderPainted(false);
        panel.add(btnCancel);

        add(panel);

        // Event Listeners
        showPasswordCheckBox.addActionListener(e -> {
            char echoChar = showPasswordCheckBox.isSelected() ? (char) 0 : '*';
            txtPassword.setEchoChar(echoChar);
            txtConfirmPassword.setEchoChar(echoChar);
        });

        btnRegister.addActionListener(e -> registerUser());

        btnCancel.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });

        setVisible(true);
    }

    private boolean isStrongPassword(String password) {
        // Check length between 4-50 characters
        if (password.length() < 4 || password.length() > 50) {
            return false;
        }

        // Optional additional strength checks
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c))
                hasUppercase = true;
            if (Character.isLowerCase(c))
                hasLowercase = true;
            if (Character.isDigit(c))
                hasDigit = true;
            if (!Character.isLetterOrDigit(c))
                hasSpecialChar = true;
        }

        // Require at least 3 of 4 complexity requirements
        int complexityCount = 0;
        if (hasUppercase)
            complexityCount++;
        if (hasLowercase)
            complexityCount++;
        if (hasDigit)
            complexityCount++;
        if (hasSpecialChar)
            complexityCount++;

        return complexityCount >= 3;
    }

    private void registerUser() {
        // Validate and collect user inputs
        String username = txtUsername.getText();
        String age = txtAge.getText();
        String gender = (String) genderComboBox.getSelectedItem();
        String email = txtEmail.getText();
        String mobile = txtMobile.getText();
        String bloodGroup = txtBloodGroup.getText();
        String medicalHistory = medicalHistoryField.getText(); // Get medical history from the field
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());

        // Validation checks
        if (username.isEmpty() || age.isEmpty() || gender.isEmpty() ||
                email.isEmpty() || mobile.isEmpty() || bloodGroup.isEmpty() ||
                medicalHistory.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!isStrongPassword(password)) {
            JOptionPane.showMessageDialog(this,
                    "Password must be:\n" +
                            "- Between 4-50 characters\n" +
                            "- Include at least 3 of the following:\n" +
                            "  * Uppercase letter\n" +
                            "  * Lowercase letter\n" +
                            "  * Number\n" +
                            "  * Special character",
                    "Weak Password",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Hash password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        // Database insertion with email uniqueness check
        try (Connection conn = DatabaseConnector.connect()) {
            // Check if email already exists
            try (PreparedStatement checkStmt = conn.prepareStatement(
                    "SELECT COUNT(*) FROM users WHERE email = ?")) {
                checkStmt.setString(1, email);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Email is already registered. Please use a different email.",
                                "Registration Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            // Insert new user
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO users (name, age, gender, email, mobile, blood_group, medical_history, password) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                pstmt.setString(1, username);
                pstmt.setString(2, age);
                pstmt.setString(3, gender);
                pstmt.setString(4, email);
                pstmt.setString(5, mobile);
                pstmt.setString(6, bloodGroup);
                pstmt.setString(7, medicalHistory);
                pstmt.setString(8, hashedPassword);
                pstmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Registration successful! Please log in.");
            this.dispose();
            new LoginForm().setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegistrationForm());
    }
}