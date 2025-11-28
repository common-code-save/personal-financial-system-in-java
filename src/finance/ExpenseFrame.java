package finance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class ExpenseFrame extends JFrame {
    private JTable table;
    private JTextField txtCategory, txtAmount, txtDate, txtDesc;
    private DefaultTableModel model;

    public ExpenseFrame() {
        setTitle("Expense Management (CRUD)");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ==== INPUT PANEL ====
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Expense"));

        inputPanel.add(new JLabel("Category:"));
        txtCategory = new JTextField();
        inputPanel.add(txtCategory);

        inputPanel.add(new JLabel("Amount (ETB):"));
        txtAmount = new JTextField();
        inputPanel.add(txtAmount);

        inputPanel.add(new JLabel("Date (yyyy-MM-dd):"));
        txtDate = new JTextField();
        inputPanel.add(txtDate);

        inputPanel.add(new JLabel("Description:"));
        txtDesc = new JTextField();
        inputPanel.add(txtDesc);

        // ==== BUTTON PANEL ====
        JButton btnAdd = new JButton("Add");
        btnAdd.addActionListener(e -> addExpense());

        JButton btnUpdate = new JButton("Update");
        btnUpdate.addActionListener(e -> updateExpense());

        JButton btnDelete = new JButton("Delete");
        btnDelete.addActionListener(e -> deleteExpense());

        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> searchExpense());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);

        // ==== TABLE ====
        model = new DefaultTableModel(new String[]{"ID", "Category", "Amount", "Date", "Description"}, 0);
        table = new JTable(model);

        // Auto-fill form when clicking a row
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    txtCategory.setText(model.getValueAt(r, 1).toString());
                    txtAmount.setText(model.getValueAt(r, 2).toString());
                    txtDate.setText(model.getValueAt(r, 3).toString());
                    txtDesc.setText(model.getValueAt(r, 4).toString());
                }
            }
        });

        loadAllExpenses();

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout());
        north.add(inputPanel, BorderLayout.CENTER);
        north.add(buttonPanel, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        setVisible(true);
    }

    // ========= VALIDATION =========
    private boolean validateInput() {
        if (txtCategory.getText().trim().isEmpty() ||
            txtAmount.getText().trim().isEmpty() ||
            txtDate.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Category, Amount, and Date are required.");
            return false;
        }

        try {
            Double.parseDouble(txtAmount.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a number.");
            return false;
        }

        String date = txtDate.getText().trim();
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Date must be in format yyyy-MM-dd");
            return false;
        }

        return true;
    }

    // ========= ADD =========
    private void addExpense() {
        if (!validateInput()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO Expense (UserID, Category, Amount, [Date], Description) VALUES (?, ?, ?, ?, ?)")) {

            ps.setInt(1, LoginFrame.getCurrentUser().getId());
            ps.setString(2, txtCategory.getText().trim());
            ps.setDouble(3, Double.parseDouble(txtAmount.getText().trim()));
            ps.setDate(4, java.sql.Date.valueOf(txtDate.getText().trim()));
            ps.setString(5, txtDesc.getText().trim());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Expense added.");
            loadAllExpenses();
            clearFields();
            

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Add failed: " + ex.getMessage());
        }
    }

    // ========= UPDATE =========
    private void updateExpense() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to update.");
            return;
        }

        if (!validateInput()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE Expense SET Category=?, Amount=?, [Date]=?, Description=? WHERE ID=? AND UserID=?")) {

            ps.setString(1, txtCategory.getText().trim());
            ps.setDouble(2, Double.parseDouble(txtAmount.getText().trim()));
            ps.setDate(3, java.sql.Date.valueOf(txtDate.getText().trim()));  // FIXED
            ps.setString(4, txtDesc.getText().trim());
            ps.setInt(5, (Integer) model.getValueAt(row, 0));
            ps.setInt(6, LoginFrame.getCurrentUser().getId());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Expense updated.");
            loadAllExpenses();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage());
        }
    }

    // ========= DELETE =========
    private void deleteExpense() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Delete this record?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM Expense WHERE ID=? AND UserID=?")) {

            ps.setInt(1, (Integer) model.getValueAt(row, 0));
            ps.setInt(2, LoginFrame.getCurrentUser().getId());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted.");
            loadAllExpenses();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }

    // ========= SEARCH =========
    private void searchExpense() {
        String search = JOptionPane.showInputDialog(this, "Search category:");
        if (search == null || search.trim().isEmpty()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT ID, Category, Amount, [Date], Description FROM Expense WHERE UserID=? AND Category LIKE ?")) {

            ps.setInt(1, LoginFrame.getCurrentUser().getId());
            ps.setString(2, "%" + search.trim() + "%");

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

            if (model.getRowCount() == 0)
                JOptionPane.showMessageDialog(this, "No results found.");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search failed: " + ex.getMessage());
        }
    }

    // ========= LOAD ALL =========
    private void loadAllExpenses() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT ID, Category, Amount, [Date], Description FROM Expense WHERE UserID=? ORDER BY [Date] DESC")) {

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
            JOptionPane.showMessageDialog(this, "Load failed: " + ex.getMessage());
        }
    }

    // ========= CLEAR =========
    private void clearFields() {
        txtCategory.setText("");
        txtAmount.setText("");
        txtDate.setText("");
        txtDesc.setText("");
    }
}
