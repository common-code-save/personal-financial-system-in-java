package finance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

// ---------------------------------------------------------------------
// MAIN DASHBOARD (Modern UI) - Full Integrated Version
// ---------------------------------------------------------------------
public class MainDashboard extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel cardPanel = new JPanel(cardLayout);

    public MainDashboard() {

        setTitle("Finance Tracker — Modern UI");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setIconImage(new ImageIcon("C:/finance/image/oip.png").getImage());

        ModernBackground bg = new ModernBackground("C:/finance/image/image4.jpg");
        bg.setLayout(new BorderLayout());

        // ---------------- HEADER ----------------
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(1100, 80));

        JLabel lblTitle = new JLabel("  Welcome to Personal Finance Tracker!", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.CENTER);

        // --------------- NAVIGATION BAR ---------------
        JPanel nav = new JPanel();
        nav.setPreferredSize(new Dimension(230, 650));
        nav.setOpaque(false);
        nav.setLayout(new GridLayout(10, 1, 10, 10));
        nav.setBorder(BorderFactory.createEmptyBorder(30, 15, 30, 15));

        JLabel lblNav = new JLabel("Navigation", JLabel.CENTER);
        lblNav.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblNav.setForeground(Color.WHITE);

        ModernButton btnIncome = new ModernButton("Income Management");
        ModernButton btnExpense = new ModernButton("Expense Management");
        ModernButton btnReport = new ModernButton("Financial Reports");
        ModernButton btnLogout = new ModernButton("Logout");

        nav.add(lblNav);
        nav.add(btnIncome);
        nav.add(btnExpense);
        nav.add(btnReport);
        nav.add(btnLogout);

        // ---------------- CARD PANELS ----------------
        cardPanel.setOpaque(false);
        cardPanel.add(new IncomePanel(), "Income");
        cardPanel.add(new ExpensePanel(), "Expense");
        cardPanel.add(new ReportPanel(), "Report");

        cardLayout.show(cardPanel, "Income");

        // NAV BUTTON ACTIONS
        btnIncome.addActionListener(e -> cardLayout.show(cardPanel, "Income"));
        btnExpense.addActionListener(e -> cardLayout.show(cardPanel, "Expense"));
        btnReport.addActionListener(e -> cardLayout.show(cardPanel, "Report"));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                dispose();
                new LoginFrame();
            }
        });

        // ADD TO FRAME
        bg.add(header, BorderLayout.NORTH);
        bg.add(nav, BorderLayout.WEST);
        bg.add(cardPanel, BorderLayout.CENTER);

        add(bg);
        setVisible(true);
    }

    // ---------------------------------------------------------------------
    // MODERN BACKGROUND PANEL
    // ---------------------------------------------------------------------
    static class ModernBackground extends JPanel {
        Image bg;

        public ModernBackground(String path) {
            bg = new ImageIcon(path).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        }
    }

    // ---------------------------------------------------------------------
    // MODERN BUTTON
    // ---------------------------------------------------------------------
    class ModernButton extends JButton {

        private Color color = new Color(0, 122, 255);
        private Color hover = new Color(80, 150, 255);
        private Color press = new Color(50, 100, 200);

        public ModernButton(String text) {
            super(text);

            setFocusable(false);
            setForeground(Color.WHITE);
            setBackground(color);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { color = hover; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e) { color = new Color(0,122,255); repaint(); }
                public void mousePressed(java.awt.event.MouseEvent e) { color = press; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            super.paintComponent(g);
        }
    }

    // ---------------------------------------------------------------------
    // ROUNDED TEXT FIELD
    // ---------------------------------------------------------------------
    class ModernField extends JTextField {

        public ModernField() {
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            setForeground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(255,255,255,200));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(200,200,200));
            g2.drawRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        }
    }

    // ---------------------------------------------------------------------
    // GLASS PANEL (TRANSLUCENT CONTAINER)
    // ---------------------------------------------------------------------
    class GlassPanel extends JPanel {
        public GlassPanel() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(255,255,255,120));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g);
        }
    }

    // ---------------------------------------------------------------------
    // INCOME PANEL (Modern UI)  -- fully integrated with duplicate check
    // ---------------------------------------------------------------------
    class IncomePanel extends JPanel {

        JTable table;
        DefaultTableModel model;

        ModernField fSource = new ModernField();
        ModernField fAmount = new ModernField();
        ModernField fDate = new ModernField();
        ModernField fDesc = new ModernField();

        public IncomePanel() {

            setLayout(new BorderLayout());
            setOpaque(false);

            GlassPanel box = new GlassPanel();
            box.setLayout(new GridLayout(5,2,10,10));

            JLabel lSource = whiteLabel("Source:");
            JLabel lAmt = whiteLabel("Amount:");
            JLabel lDate = whiteLabel("Date (yyyy-MM-dd):");
            JLabel lDesc = whiteLabel("Description:");

            box.add(lSource); box.add(fSource);
            box.add(lAmt);    box.add(fAmount);
            box.add(lDate);   box.add(fDate);
            box.add(lDesc);   box.add(fDesc);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btns.setOpaque(false);

            ModernButton add = new ModernButton("Add");
            ModernButton upd = new ModernButton("Update");
            ModernButton del = new ModernButton("Delete");
            ModernButton sea = new ModernButton("Search");

            btns.add(add); btns.add(upd); btns.add(del); btns.add(sea);

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(box, BorderLayout.CENTER);
            top.add(btns, BorderLayout.SOUTH);

            table = new JTable();
            model = new DefaultTableModel(new String[]{"ID","Source","Amount","Date","Description"}, 0);
            table.setModel(model);
            styleTable(table);

            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    int row = table.getSelectedRow();
                    fSource.setText(model.getValueAt(row, 1).toString());
                    fAmount.setText(model.getValueAt(row, 2).toString());
                    fDate.setText(model.getValueAt(row, 3).toString());
                    fDesc.setText(model.getValueAt(row, 4).toString());
                }
            });

            add(top, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);

            loadIncome();

            add.addActionListener(e -> addIncome());
            upd.addActionListener(e -> updateIncome());
            del.addActionListener(e -> deleteIncome());
            sea.addActionListener(e -> searchIncome());
        }

        private void styleTable(JTable t) {
            t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            t.setRowHeight(28);
            t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            t.getTableHeader().setBackground(new Color(255,255,255));
            t.getTableHeader().setForeground(Color.BLACK);
            t.setForeground(Color.BLACK);
        }

        private void loadIncome() {
            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT * FROM Income WHERE UserID=? ORDER BY Date DESC")) {

                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ResultSet rs = ps.executeQuery();
                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("ID"),
                            rs.getString("Source"),
                            rs.getDouble("Amount"),
                            rs.getString("Date"),
                            rs.getString("Description")
                    });
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        private boolean validateInput() {
            if (fSource.getText().trim().isEmpty() ||
                fAmount.getText().trim().isEmpty() ||
                fDate.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Source, Amount, and Date are required.");
                return false;
            }
            return true;
        }

        private void addIncome() {
            if (!validateInput()) return;

            try (Connection c = DBConnection.getConnection()) {

                try (PreparedStatement check = c.prepareStatement(
                        "SELECT COUNT(*) FROM Income WHERE UserID=? AND Source=? AND Amount=? AND Date=?")) {
                    check.setInt(1, LoginFrame.getCurrentUser().getId());
                    check.setString(2, fSource.getText().trim());
                    check.setDouble(3, Double.parseDouble(fAmount.getText().trim()));
                    check.setString(4, fDate.getText().trim());

                    ResultSet rs = check.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "This income record already exists.");
                        return;
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Income (UserID,Source,Amount,Date,Description) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, LoginFrame.getCurrentUser().getId());
                    ps.setString(2, fSource.getText().trim());
                    ps.setDouble(3, Double.parseDouble(fAmount.getText().trim()));
                    ps.setString(4, fDate.getText().trim());
                    ps.setString(5, fDesc.getText().trim());
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Income added.");
                    loadIncome();
                    clearFields();
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        
        private void updateIncome() {
    int sel = table.getSelectedRow();
    if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a record to update."); return; }
    if (!validateInput()) return;

    int id = (int) model.getValueAt(sel, 0);

    try (Connection c = DBConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(
                 "UPDATE Income SET Source=?, Amount=?, Date=?, Description=? WHERE ID=? AND UserID=?")) {

        ps.setString(1, fSource.getText().trim());
        ps.setDouble(2, Double.parseDouble(fAmount.getText().trim()));
        ps.setString(3, fDate.getText().trim());
        ps.setString(4, fDesc.getText().trim());
        ps.setInt(5, id);
        ps.setInt(6, LoginFrame.getCurrentUser().getId());

        ps.executeUpdate();
        JOptionPane.showMessageDialog(this, "Income updated.");
        loadIncome();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
}

        private void deleteIncome() {
            int sel = table.getSelectedRow();
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a record to delete."); return; }

            int id = (int) model.getValueAt(sel, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure to delete this income?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "DELETE FROM Income WHERE ID=? AND UserID=?")) {
                ps.setInt(1, id);
                ps.setInt(2, LoginFrame.getCurrentUser().getId());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Income deleted.");
                loadIncome();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        private void searchIncome() {
            String keyword = JOptionPane.showInputDialog(this, "Enter keyword (source or description):");
            if (keyword == null) return;

            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT ID,Source,Amount,Date,Description FROM Income " +
                                 "WHERE UserID=? AND (Source LIKE ? OR Description LIKE ?) ORDER BY Date DESC")) {
                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ps.setString(2, "%" + keyword + "%");
                ps.setString(3, "%" + keyword + "%");

                ResultSet rs = ps.executeQuery();
                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("ID"),
                            rs.getString("Source"),
                            rs.getDouble("Amount"),
                            rs.getString("Date"),
                            rs.getString("Description")
                    });
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        private void clearFields() {
            fSource.setText("");
            fAmount.setText("");
            fDate.setText("");
            fDesc.setText("");
        }
    }

    // ---------------------------------------------------------------------
    // EXPENSE PANEL (Modern UI) - fully integrated with duplicate check
    // ---------------------------------------------------------------------
    class ExpensePanel extends JPanel {

        JTable table;
        DefaultTableModel model;
        ModernField fCategory = new ModernField();
        ModernField fAmount = new ModernField();
        ModernField fDate = new ModernField();
        ModernField fDesc = new ModernField();

        public ExpensePanel() {
            setLayout(new BorderLayout());
            setOpaque(false);

            GlassPanel box = new GlassPanel();
            box.setLayout(new GridLayout(5,2,10,10));

            JLabel lCat = whiteLabel("Category:");
            JLabel lAmt = whiteLabel("Amount:");
            JLabel lDate = whiteLabel("Date (yyyy-MM-dd):");
            JLabel lDesc = whiteLabel("Description:");

            box.add(lCat); box.add(fCategory);
            box.add(lAmt); box.add(fAmount);
            box.add(lDate); box.add(fDate);
            box.add(lDesc); box.add(fDesc);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btns.setOpaque(false);

            ModernButton add = new ModernButton("Add");
            ModernButton upd = new ModernButton("Update");
            ModernButton del = new ModernButton("Delete");
            ModernButton sea = new ModernButton("Search");

            btns.add(add); btns.add(upd); btns.add(del); btns.add(sea);

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(box, BorderLayout.CENTER);
            top.add(btns, BorderLayout.SOUTH);

            table = new JTable();
            model = new DefaultTableModel(new String[]{"ID","Category","Amount","Date","Description"}, 0);
            table.setModel(model);
            styleTable(table);

            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    int row = table.getSelectedRow();
                    fCategory.setText(model.getValueAt(row, 1).toString());
                    fAmount.setText(model.getValueAt(row, 2).toString());
                    fDate.setText(model.getValueAt(row, 3).toString());
                    fDesc.setText(model.getValueAt(row, 4).toString());
                }
            });

            add(top, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);

            loadExpenses();

            add.addActionListener(e -> addExpense());
            upd.addActionListener(e -> updateExpense());
            del.addActionListener(e -> deleteExpense());
            sea.addActionListener(e -> searchExpense());
        }

        private void styleTable(JTable t) {
            t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            t.setRowHeight(28);
            t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            t.getTableHeader().setBackground(new Color(255,255,255));
            t.getTableHeader().setForeground(Color.BLACK);
            t.setForeground(Color.BLACK);
        }

        private void loadExpenses() {
            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT ID,Category,Amount,Date,Description FROM Expense WHERE UserID=? ORDER BY Date DESC")) {

                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ResultSet rs = ps.executeQuery();
                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("ID"),
                            rs.getString("Category"),
                            rs.getDouble("Amount"),
                            rs.getString("Date"),
                            rs.getString("Description")
                    });
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        private boolean validateInput() {
            if (fCategory.getText().trim().isEmpty() ||
                fAmount.getText().trim().isEmpty() ||
                fDate.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Category, Amount, and Date are required.");
                return false;
            }
            return true;
        }

        private void addExpense() {
            if (!validateInput()) return;

            try (Connection c = DBConnection.getConnection()) {
                // ----- Duplicate check -----
                try (PreparedStatement check = c.prepareStatement(
                        "SELECT COUNT(*) FROM Expense WHERE UserID=? AND Category=? AND Amount=? AND Date=?")) {
                    check.setInt(1, LoginFrame.getCurrentUser().getId());
                    check.setString(2, fCategory.getText().trim());
                    check.setDouble(3, Double.parseDouble(fAmount.getText().trim()));
                    check.setString(4, fDate.getText().trim());

                    ResultSet rs = check.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "This expense record already exists.");
                        return;
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Expense (UserID,Category,Amount,Date,Description) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, LoginFrame.getCurrentUser().getId());
                    ps.setString(2, fCategory.getText().trim());
                    ps.setDouble(3, Double.parseDouble(fAmount.getText().trim()));
                    ps.setString(4, fDate.getText().trim());
                    ps.setString(5, fDesc.getText().trim());
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Expense added.");
                    loadExpenses();
                    clearFields();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        private void updateExpense() {
            int sel = table.getSelectedRow();
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a record to update."); return; }
            if (!validateInput()) return;

            int id = (int) model.getValueAt(sel, 0);

            try (Connection c = DBConnection.getConnection()) {
                // Duplicate check excluding current record
                try (PreparedStatement check = c.prepareStatement(
                        "SELECT COUNT(*) FROM Expense WHERE UserID=? AND Category=? AND Amount=? AND Date=? AND ID<>?")) {
                    check.setInt(1, LoginFrame.getCurrentUser().getId());
                    check.setString(2, fCategory.getText().trim());
                    check.setDouble(3, Double.parseDouble(fAmount.getText().trim()));
                    check.setString(4, fDate.getText().trim());
                    check.setInt(5, id);

                    ResultSet rs = check.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "Another record with same details exists.");
                        return;
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Expense SET Category=?, Amount=?, Date=?, Description=? WHERE ID=? AND UserID=?")) {
                    ps.setString(1, fCategory.getText().trim());
                    ps.setDouble(2, Double.parseDouble(fAmount.getText().trim()));
                    ps.setString(3, fDate.getText().trim());
                    ps.setString(4, fDesc.getText().trim());
                    ps.setInt(5, id);
                    ps.setInt(6, LoginFrame.getCurrentUser().getId());

                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Expense updated.");
                    loadExpenses();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        private void deleteExpense() {
            int sel = table.getSelectedRow();
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Select a record to delete."); return; }

            int id = (int) model.getValueAt(sel, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure to delete this expense?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "DELETE FROM Expense WHERE ID=? AND UserID=?")) {
                ps.setInt(1, id);
                ps.setInt(2, LoginFrame.getCurrentUser().getId());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Expense deleted.");
                loadExpenses();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }

        private void searchExpense() {
            String keyword = JOptionPane.showInputDialog(this, "Enter keyword (category or description):");
            if (keyword == null) return;

            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT ID,Category,Amount,Date,Description FROM Expense " +
                                 "WHERE UserID=? AND (Category LIKE ? OR Description LIKE ?) ORDER BY Date DESC")) {
                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ps.setString(2, "%" + keyword + "%");
                ps.setString(3, "%" + keyword + "%");

                ResultSet rs = ps.executeQuery();
                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("ID"),
                            rs.getString("Category"),
                            rs.getDouble("Amount"),
                            rs.getString("Date"),
                            rs.getString("Description")
                    });
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        private void clearFields() {
            fCategory.setText("");
            fAmount.setText("");
            fDate.setText("");
            fDesc.setText("");
        }
    }

    // ---------------------------------------------------------------------
    // HELPER TO CREATE WHITE LABELS
    // ---------------------------------------------------------------------
    private JLabel whiteLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    /// ---------------------------------------------------------------------
// REPORT PANEL - Modern, Clean, Professional & Always Up-to-Date
// ---------------------------------------------------------------------
class ReportPanel extends JPanel {
    private JLabel lblTotalIncome, lblTotalExpense, lblBalance;
    private DefaultTableModel recentModel;
    private JTable recentTable;

    public ReportPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // =============== SUMMARY CARD ===============
        GlassPanel summaryCard = new GlassPanel();
        summaryCard.setLayout(new GridLayout(3, 1, 10, 10));
        summaryCard.setPreferredSize(new Dimension(650, 180));
        summaryCard.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        lblTotalIncome = createSummaryLabel("Total Income: 0.00 ETB", new Color(39, 174, 96));
        lblTotalExpense = createSummaryLabel("Total Expense: 0.00 ETB", new Color(231, 76, 60));
        lblBalance = createSummaryLabel("Balance: 0.00 ETB", new Color(52, 152, 219));

        lblTotalIncome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotalExpense.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBalance.setFont(new Font("Segoe UI", Font.BOLD, 28));

        summaryCard.add(lblTotalIncome);
        summaryCard.add(lblTotalExpense);
        summaryCard.add(lblBalance);

        // =============== TITLE ===============
        JLabel title = new JLabel("Financial Overview", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(summaryCard, BorderLayout.CENTER);

        // =============== RECENT TRANSACTIONS TABLE ===============
        recentModel = new DefaultTableModel(new String[]{"Type", "Description", "Amount (ETB)", "Date"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        recentTable = new JTable(recentModel);
        styleTable(recentTable);

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // =============== FINAL LAYOUT ===============
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Load data immediately
        loadReport();
    }

    // Create beautiful colored summary labels
    private JLabel createSummaryLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setHorizontalAlignment(JLabel.CENTER);
        return label;
    }

    // Style the recent transactions table
    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        table.setRowHeight(35);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(new Color(44, 62, 80));
        table.getTableHeader().setReorderingAllowed(false);

        // Alternate row colors
        table.setDefaultRenderer(Object.class, (tbl, value, isSelected, hasFocus, row, col) -> {
            JLabel cell = new JLabel(value != null ? value.toString() : "");
            cell.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            cell.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            cell.setOpaque(true);

            if (isSelected) {
                cell.setBackground(new Color(52, 152, 219));
                cell.setForeground(Color.WHITE);
            } else {
                cell.setBackground(row % 2 == 0 ? new Color(245, 247, 250) : Color.WHITE);
                cell.setForeground(col == 0 && "Expense".equals(value) ? new Color(231, 76, 60) : new Color(39, 174, 96));
            }
            return cell;
        });
    }

    // =============== MAIN DATA LOADER - CLEAN & FAST ===============
    public void loadReport() {
        double totalIncome = 0.0;
        double totalExpense = 0.0;

        try (Connection conn = DBConnection.getConnection()) {

            // === Total Income ===
            String sqlIncome = "SELECT COALESCE(SUM(Amount), 0) FROM Income WHERE UserID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlIncome)) {
                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalIncome = rs.getDouble(1);
            }

            // === Total Expense ===
            String sqlExpense = "SELECT COALESCE(SUM(Amount), 0) FROM Expense WHERE UserID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlExpense)) {
                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalExpense = rs.getDouble(1);
            }

            // === Recent 15 Transactions (Mixed Income + Expense) ===
            String recentSQL = """
                SELECT * FROM (
                    SELECT 'Income' AS Type, Source AS Description, Amount, Date FROM Income WHERE UserID = ?
                    UNION ALL
                    SELECT 'Expense' AS Type, Category AS Description, Amount, Date FROM Expense WHERE UserID = ?
                ) AS Combined
                ORDER BY Date DESC, Type
                LIMIT 15
                """;

            recentModel.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(recentSQL)) {
                ps.setInt(1, LoginFrame.getCurrentUser().getId());
                ps.setInt(2, LoginFrame.getCurrentUser().getId());
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    String type = rs.getString("Type");
                    String desc = rs.getString("Description");
                    double amount = rs.getDouble("Amount");
                    String date = rs.getDate("Date").toString();

                    recentModel.addRow(new Object[]{
                        type.equals("Income") ? " Income" : " Expense",
                        desc,
                        String.format("%.2f", amount),
                        date
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Failed to load report: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        // === Update Labels with Color Logic ===
        lblTotalIncome.setText(" Total Income: " + String.format("%,.2f", totalIncome) + " ETB");
        lblTotalExpense.setText(" Total Expense: " + String.format("%,.2f", totalExpense) + " ETB");

        double balance = totalIncome - totalExpense;
        lblBalance.setText(" Balance: " + String.format("%,.2f", balance) + " ETB");

        // Color code balance
        if (balance >= 0) {
            lblBalance.setForeground(new Color(39, 174, 96)); // Green
        } else {
            lblBalance.setForeground(new Color(231, 76, 60)); // Red
        }
    }
}

} 