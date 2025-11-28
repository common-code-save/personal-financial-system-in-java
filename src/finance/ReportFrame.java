package finance;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import static javax.swing.WindowConstants.DISPOSE_ON_CLOSE;

public class ReportFrame extends JFrame {

    private JTextArea reportArea;

    public ReportFrame() {
        setTitle("Financial Reports & Summary");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setBorder(BorderFactory.createTitledBorder("Monthly Balance Summary"));

        JScrollPane scroll = new JScrollPane(reportArea);
        add(scroll);

        loadReport();  // initial load

        setVisible(true);
    }

    // Public method for dynamic updates
    public void loadReport() {
        try (Connection conn = DBConnection.getConnection()) {
            int userId = LoginFrame.getCurrentUser().getId();

            double totalIncome = 0;
            double totalExpense = 0;

            // Total Income
            String sqlIncome = "SELECT COALESCE(SUM(Amount),0) FROM Income WHERE UserID=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlIncome)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalIncome = rs.getDouble(1);
            }

            // Total Expense
            String sqlExpense = "SELECT COALESCE(SUM(Amount),0) FROM Expense WHERE UserID=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlExpense)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalExpense = rs.getDouble(1);
            }

            // Display report
            reportArea.setText(String.format(
                "======= FINANCE SUMMARY =======%n" +
                "User: %s%n" +
                "Total Income   : %.2f ETB%n" +
                "Total Expenses : %.2f ETB%n" +
                "-------------------------------%n" +
                "BALANCE        : %.2f ETB%n",
                LoginFrame.getCurrentUser().getFullName(),
                totalIncome,
                totalExpense,
                totalIncome - totalExpense
            ));

        } catch (Exception e) {
            reportArea.setText("Error loading report: " + e.getMessage());
        }
    }
}
