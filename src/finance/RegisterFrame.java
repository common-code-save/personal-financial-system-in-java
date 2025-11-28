package finance;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {

    private JTextField txtFullName, txtUsername, txtEmail;
    private JPasswordField txtPassword;

    public RegisterFrame() {
        setIconImage(Toolkit.getDefaultToolkit().getImage("C:/finance/image/oip.png"));

        setTitle("Register New User");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ========== BACKGROUND PANEL ==========
        JPanel background = new JPanel() {
            Image bg = new ImageIcon("C:/finance/image/image4.jpg").getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        background.setLayout(new GridBagLayout());
        add(background, BorderLayout.CENTER);

        // ========== GLASS CARD ==========
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(380, 380));
        card.setBackground(new Color(255, 255, 255, 220));
        card.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel lblTitle = new JLabel("Create Your Account");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        card.add(lblTitle, gbc);

        // Full Name
        gbc.gridy = 1;
        txtFullName = new JTextField(18);
        card.add(labeledField("Full Name:", txtFullName), gbc);

        // Username
        gbc.gridy = 2;
        txtUsername = new JTextField(18);
        card.add(labeledField("Username:", txtUsername), gbc);

        // Email
        gbc.gridy = 3;
        txtEmail = new JTextField(18);
        card.add(labeledField("Email:", txtEmail), gbc);

        // Password
        gbc.gridy = 4;
        txtPassword = new JPasswordField(18);
        card.add(labeledField("Password:", txtPassword), gbc);

        // REGISTER BUTTON
        gbc.gridy = 5;
        JButton btnRegister = new JButton("Register");
        btnRegister.setPreferredSize(new Dimension(140, 35));
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnRegister.setBackground(new Color(52, 152, 219));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // hover animation
        btnRegister.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnRegister.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnRegister.setBackground(new Color(52, 152, 219));
            }
        });

        btnRegister.addActionListener(e -> performRegister());
        card.add(btnRegister, gbc);

        background.add(card);

        setVisible(true);
    }

    // Label + Field
    private JPanel labeledField(String labelText, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(Color.BLACK);

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    // ===== REGISTER LOGIC =====
    private void performRegister() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        // Check empty fields
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields are required!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate email format (.com only)
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.com$")) {
            JOptionPane.showMessageDialog(this,
                    "Email must be a valid .com address!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {

            // Check if username is already registered
            try (PreparedStatement checkUser = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Users WHERE Username=?")) {
                checkUser.setString(1, username);
                ResultSet rsUser = checkUser.executeQuery();
                if (rsUser.next() && rsUser.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Username is already taken!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Check if email is already registered
            try (PreparedStatement checkEmail = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Users WHERE Email=?")) {
                checkEmail.setString(1, email);
                ResultSet rsEmail = checkEmail.executeQuery();
                if (rsEmail.next() && rsEmail.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Email is already registered!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Insert new user
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Users (Username, Password, FullName, Email) VALUES (?, ?, ?, ?)")) {

                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, fullName);
                ps.setString(4, email);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Account created successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage(),
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
