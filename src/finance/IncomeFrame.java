package finance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class IncomeFrame extends JFrame {

    private JTable table;
    private JTextField txtCategory, txtAmount, txtDate, txtDesc;
    private DefaultTableModel model;

    public IncomeFrame() {
        setTitle("Income Management");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ================= INPUT PANEL =================
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Income Details"));

        inputPanel.add(new JLabel("Category:"));
        txtCategory = new JTextField();
        inputPanel.add(txtCategory);

        inputPanel.add(new JLabel("Amount (ETB):"));
        txtAmount = new JTextField();
        inputPanel.add(txtAmount);

        inputPanel.add(new JLabel("Date (yyyy-MM-dd):"));
        txtDate = new JTextField();
        inputPanel.add(txtDate);

        inputPanel.add(new JLabel("Description (Optional):"));
        txtDesc = new JTextField();
        inputPanel.add(txtDesc);

        // ================= BUTTON PANEL =================
        JButton btnAdd = new JButton("Add Income");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addIncome());

        JButton btnUpdate = new JButton("Update Selected");
        btnUpdate.setBackground(new Color(52, 152, 219));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.addActionListener(e -> updateIncome());

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> deleteIncome());

        JButton btnClear = new JButton("Clear Fields");
        btnClear.addActionListener(e -> clearFields());

        JButton btnRefresh = new JButton("Refresh Table");
        btnRefresh.addActionListener(e -> loadAllIncome());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnRefresh);

        // ================= TABLE =================
        String[] columns = {"ID", "Category", "Amount (ETB)", "Date", "Description"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Auto-fill fields when row is clicked
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtCategory.setText(model.getValueAt(row, 1).toString());
                    txtAmount.setText(model.getValueAt(row, 2).toString());
                    txtDate.setText(model.getValueAt(row, 3).toString());
                    txtDesc.setText(model.getValueAt(row, 4) != null ? model.getValueAt(row, 4).toString() : "");
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ================= LAYOUT =================
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadAllIncome();
        setVisible(true);
    }

    // ================= VALIDATION =================
    private boolean validateInput() {
        if (txtCategory.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category is required!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtAmount.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Amount is required!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtDate.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Date is required!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(txtAmount.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a valid number!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!txtDate.getText().trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Date must be in format: yyyy-MM-dd", "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    // ================= SMART DUPLICATE WARNING (Does NOT block) =================
    private boolean hasSimilarIncome(String category, double amount, Date date, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM Income WHERE UserID = ? AND Category = ? AND Amount = ? AND [Date] = ?";
        if (excludeId != null) sql += " AND ID <> ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, LoginFrame.getCurrentUser().getId());
            ps.setString(2, category.trim());
            ps.setDouble(3, amount);
            ps.setDate(4, date);
            if (excludeId != null) ps.setInt(5, excludeId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error checking similar records: " + ex.getMessage());
        }
        return false;
    }

    // ================= ADD INCOME =================
    private void addIncome() {
        if (!validateInput()) return;

        String category = txtCategory.getText().trim();
        double amount = Double.parseDouble(txtAmount.getText().trim());
        Date sqlDate = Date.valueOf(txtDate.getText().trim());

        // Smart warning only
        if (hasSimilarIncome(category, amount, sqlDate, null)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html><b>Similar income already exists!</b><br><br>" +
                "Category: " + category + "<br>" +
                "Amount: " + amount + " ETB<br>" +
                "Date: " + sqlDate + "<br><br>" +
                "Do you still want to add this income?</html>",
                "Possible Duplicate Entry",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO Income (UserID, Category, Amount, [Date], Description) VALUES (?, ?, ?, ?, ?)")) {

            ps.setInt(1, LoginFrame.getCurrentUser().getId());
            ps.setString(2, category);
            ps.setDouble(3, amount);
            ps.setDate(4, sqlDate);
            ps.setString(5, txtDesc.getText().trim().isEmpty() ? null : txtDesc.getText().trim());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Income added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadAllIncome();
            clearFields();
            

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to add income: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= UPDATE INCOME =================
    private void updateIncome() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to update!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateInput()) return;

        int id = (Integer) model.getValueAt(row, 0);
        String category = txtCategory.getText().trim();
        double amount = Double.parseDouble(txtAmount.getText().trim());
        Date sqlDate = Date.valueOf(txtDate.getText().trim());

        if (hasSimilarIncome(category, amount, sqlDate, id)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Another income with same Category, Amount, and Date exists.\nThis may cause confusion.\n\nContinue updating?",
                "Similar Record Exists", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE Income SET Category=?, Amount=?, [Date]=?, Description=? WHERE ID=? AND UserID=?")) {

            ps.setString(1, category);
            ps.setDouble(2, amount);
            ps.setDate(3, sqlDate);
            ps.setString(4, txtDesc.getText().trim().isEmpty() ? null : txtDesc.getText().trim());
            ps.setInt(5, id);
            ps.setInt(6, LoginFrame.getCurrentUser().getId());

            int updated = ps.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Income updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllIncome();
                clearFields();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage());
        }
    }

    // ================= DELETE INCOME =================
    private void deleteIncome() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this income record?\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Income WHERE ID=? AND UserID=?")) {

            ps.setInt(1, (Integer) model.getValueAt(row, 0));
            ps.setInt(2, LoginFrame.getCurrentUser().getId());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Income deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadAllIncome();
            clearFields();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }

    // ================= LOAD ALL INCOME =================
    private void loadAllIncome() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT ID, Category, Amount, [Date], Description FROM Income WHERE UserID=? ORDER BY [Date] DESC")) {

            ps.setInt(1, LoginFrame.getCurrentUser().getId());
            ResultSet rs = ps.executeQuery();

            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("ID"),
                        rs.getString("Category"),
                        rs.getDouble("Amount"),
                        rs.getDate("Date"),
                        rs.getString("Description")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load data: " + ex.getMessage());
        }
    }

    // ================= CLEAR FIELDS =================
    private void clearFields() {
        txtCategory.setText("");
        txtAmount.setText("");
        txtDate.setText("");
        txtDesc.setText("");
        table.clearSelection();
    }

    // Optional: Call this from your main menu
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new IncomeFrame());
    }
}