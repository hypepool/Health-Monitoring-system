package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.border.EmptyBorder;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class UserProfile extends JFrame {
    private final String email;
    private JLabel profilePicLabel;
    private JPanel mainPanel;
    private UserDetails userDetails;
    private static final int PROFILE_PIC_SIZE = 150;
    
    // Fields for user details
    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<String> genderComboBox;
    private JTextField bloodGroupField;
    private JTextField contactField;
    private JTextArea medicalHistoryArea;
    private boolean isEditMode = false;

    public UserProfile(String email) {
        this.email = email;
        this.userDetails = fetchUserDetails();
        
        setupFrame();
        createComponents();
        loadProfilePicture();
        displayUserDetails();
    }

    private void setupFrame() {
        setTitle("User Profile");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    private void createComponents() {
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main Content Panel
        mainPanel = createMainPanel();
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 144, 255));
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Profile Details");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(Color.WHITE);

        // Left Panel for Profile Picture
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(Color.WHITE);
        profilePicLabel = new JLabel();
        profilePicLabel.setPreferredSize(new Dimension(PROFILE_PIC_SIZE, PROFILE_PIC_SIZE));
        profilePicLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));
        leftPanel.add(profilePicLabel, BorderLayout.NORTH);

        JButton changePhotoBtn = new JButton("Change Photo");
        changePhotoBtn.setFocusPainted(false);
        leftPanel.add(changePhotoBtn, BorderLayout.CENTER);

        // Right Panel for User Details
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Initialize form fields
        nameField = createStyledTextField(userDetails.name);
        ageField = createStyledTextField(userDetails.age);
        genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderComboBox.setSelectedItem(userDetails.gender);
        bloodGroupField = createStyledTextField(userDetails.bloodGroup);
        contactField = createStyledTextField(userDetails.contactInfo);
        medicalHistoryArea = new JTextArea(userDetails.medicalHistory);
        medicalHistoryArea.setLineWrap(true);
        medicalHistoryArea.setWrapStyleWord(true);
        
        // Add components to panel
        addFormRow(rightPanel, "Name:", nameField, gbc, 0);
        addFormRow(rightPanel, "Age:", ageField, gbc, 1);
        addFormRow(rightPanel, "Gender:", genderComboBox, gbc, 2);
        addFormRow(rightPanel, "Blood Group:", bloodGroupField, gbc, 3);
        addFormRow(rightPanel, "Contact:", contactField, gbc, 4);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        rightPanel.add(new JLabel("Medical History:"), gbc);
        
        gbc.gridy = 6;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane scrollPane = new JScrollPane(medicalHistoryArea);
        scrollPane.setPreferredSize(new Dimension(300, 100));
        rightPanel.add(scrollPane, gbc);

        // Add panels to main panel
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        setFieldsEditable(false);
        return panel;
    }

    private JTextField createStyledTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return field;
    }

    private void addFormRow(JPanel panel, String labelText, JComponent component, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        panel.add(component, gbc);
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(Color.WHITE);

        JButton editButton = new JButton("Edit Profile");
        JButton saveButton = new JButton("Save Changes");
        saveButton.setEnabled(false);

        editButton.addActionListener(e -> {
            isEditMode = !isEditMode;
            setFieldsEditable(isEditMode);
            editButton.setText(isEditMode ? "Cancel" : "Edit Profile");
            saveButton.setEnabled(isEditMode);
        });

        saveButton.addActionListener(e -> {
            if (saveChanges()) {
                isEditMode = false;
                setFieldsEditable(false);
                editButton.setText("Edit Profile");
                saveButton.setEnabled(false);
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
            }
        });

        footerPanel.add(editButton);
        footerPanel.add(saveButton);

        return footerPanel;
    }

    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        ageField.setEditable(editable);
        genderComboBox.setEnabled(editable);
        bloodGroupField.setEditable(editable);
        contactField.setEditable(editable);
        medicalHistoryArea.setEditable(editable);
    }

    private void loadProfilePicture() {
        try {
            // Try to load profile picture from resources
            ImageIcon profilePic = new ImageIcon(getClass().getResource("/resources/logo.png"));
            if (profilePic.getIconWidth() == -1) {
                // If logo.png not found, try placeholder
                profilePic = new ImageIcon(getClass().getResource("/resources/profile-placeholder.png"));
            }
            
            if (profilePic.getIconWidth() != -1) {
                Image scaledImage = profilePic.getImage().getScaledInstance(
                    PROFILE_PIC_SIZE, PROFILE_PIC_SIZE, Image.SCALE_SMOOTH);
                profilePicLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                // If no images found, create a default avatar
                createDefaultAvatar();
            }
        } catch (Exception e) {
            createDefaultAvatar();
        }
    }

    private void createDefaultAvatar() {
        BufferedImage avatar = new BufferedImage(PROFILE_PIC_SIZE, PROFILE_PIC_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = avatar.createGraphics();
        
        // Draw background
        g2d.setColor(new Color(200, 200, 200));
        g2d.fillRect(0, 0, PROFILE_PIC_SIZE, PROFILE_PIC_SIZE);
        
        // Draw circle
        g2d.setColor(new Color(150, 150, 150));
        g2d.fillOval(PROFILE_PIC_SIZE/4, PROFILE_PIC_SIZE/4, PROFILE_PIC_SIZE/2, PROFILE_PIC_SIZE/2);
        
        g2d.dispose();
        profilePicLabel.setIcon(new ImageIcon(avatar));
    }

    private boolean saveChanges() {
        try (Connection conn = DatabaseConnector.connect()) {
            String sql = "UPDATE users SET name=?, age=?, gender=?, blood_group=?, " +
                        "medical_history=?, mobile=? WHERE email=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, nameField.getText());
            pstmt.setString(2, ageField.getText());
            pstmt.setString(3, (String) genderComboBox.getSelectedItem());
            pstmt.setString(4, bloodGroupField.getText());
            pstmt.setString(5, medicalHistoryArea.getText());
            pstmt.setString(6, contactField.getText());
            pstmt.setString(7, email);

            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error updating profile: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private UserDetails fetchUserDetails() {
        UserDetails details = new UserDetails();
        try (Connection conn = DatabaseConnector.connect()) {
            String sql = "SELECT name, age, gender, blood_group, medical_history, mobile " +
                        "FROM users WHERE email = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                details.name = rs.getString("name");
                details.age = rs.getString("age");
                details.gender = rs.getString("gender");
                details.bloodGroup = rs.getString("blood_group");
                details.medicalHistory = rs.getString("medical_history");
                details.contactInfo = rs.getString("mobile");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error fetching user details: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        return details;
    }

    private static class UserDetails {
        String name = "";
        String age = "";
        String gender = "";
        String bloodGroup = "";
        String medicalHistory = "";
        String contactInfo = "";
    }

    private void displayUserDetails() {
        nameField.setText(userDetails.name);
        ageField.setText(userDetails.age);
        genderComboBox.setSelectedItem(userDetails.gender);
        bloodGroupField.setText(userDetails.bloodGroup);
        contactField.setText(userDetails.contactInfo);
        medicalHistoryArea.setText(userDetails.medicalHistory);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new UserProfile("test@example.com").setVisible(true);
        });
    }
}