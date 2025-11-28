package finance;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private static User currentUser = null;

    public LoginFrame() {
        setTitle("Personal Finance Tracker - Login");
        setSize(400, 350); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon("C:/finance/image/oip.png").getImage());

        BackgroundPanel bgPanel = new BackgroundPanel("C:/finance/image/image4.jpg");
        bgPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // ===== TITLE =====
        JLabel lblTitle = new JLabel("Personal Finance Tracker", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        bgPanel.add(lblTitle, gbc);

        // ===== USERNAME =====
        gbc.gridwidth = 1; gbc.gridy++;
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setForeground(Color.WHITE);
        bgPanel.add(lblUsername, gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(15);
        bgPanel.add(txtUsername, gbc);

        // ===== PASSWORD =====
        gbc.gridx = 0; gbc.gridy++;
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setForeground(Color.WHITE);
        bgPanel.add(lblPassword, gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        bgPanel.add(txtPassword, gbc);

        // ===== LOGIN BUTTON =====
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> performLogin());
        bgPanel.add(btnLogin, gbc);

        // ===== FORGOT PASSWORD =====
        gbc.gridy++;
        JLabel lblForgot = new JLabel("<HTML><U>Forgot Password?</U></HTML>");
        lblForgot.setForeground(Color.YELLOW);
        lblForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblForgot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleForgotPassword();
            }
        });
        bgPanel.add(lblForgot, gbc);

        // ===== REGISTER BUTTON =====
        gbc.gridy++;
        JButton btnRegister = new JButton("Register New User");
        btnRegister.addActionListener(e -> new RegisterFrame());
        bgPanel.add(btnRegister, gbc);

        add(bgPanel);
        setVisible(true);
    }

    // ===== LOGIN METHOD =====
    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT ID, Username, FullName FROM Users WHERE Username=? AND Password=?")) {

            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                currentUser = new User(rs.getInt("ID"), rs.getString("Username"), rs.getString("FullName"));
                JOptionPane.showMessageDialog(this, "Welcome, " + currentUser.getFullName() + "!");
                dispose();
                new MainDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error! Check .accdb file and JARs.");
            ex.printStackTrace();
        }
    }

    // ===== FORGOT PASSWORD METHOD =====
    private void handleForgotPassword() {
        String email = JOptionPane.showInputDialog(this,
                "Enter your registered email to reset password:", "Forgot Password", JOptionPane.PLAIN_MESSAGE);
        if (email == null || email.trim().isEmpty()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Users WHERE Email = ?")) {

            ps.setString(1, email.trim());
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this,
                        "Password reset instructions have been sent to " + email,
                        "Password Reset", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "This email is not registered in our system.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error checking email: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    // ===== BACKGROUND PANEL =====
    static class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(String path) {
            try {
                backgroundImage = new ImageIcon(path).getImage();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
