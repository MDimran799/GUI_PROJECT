package Bakery;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class SalesReportFrame extends JFrame implements ActionListener {

    JLabel lblTitle, lblDate, lblMonth, lblDailyTotal, lblMonthlyTotal;
    JTextField txtDate;
    JComboBox<String> cmbMonth, cmbYear;
    JButton btnDaily, btnMonthly, btnBack;
    JTable reportTable;
    DefaultTableModel modelSales;

    final String URL = "jdbc:oracle:thin:@localhost:1521:xe";
    final String USER = "system";
    final String PASS = "root";

    public SalesReportFrame() {

        setTitle("📊 Sales Report - Sweet Crust Bakery");
        setSize(1500, 900);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);

        // Back Button
        btnBack = new JButton("← Back");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnBack.setBounds(30, 30, 150, 40);
        btnBack.setBackground(new Color(70, 70, 70));
        btnBack.setForeground(Color.WHITE);
        btnBack.addActionListener(this);
        add(btnBack);

        // Title
        lblTitle = new JLabel("📊 Sales Report Dashboard", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 38));
        lblTitle.setBounds(0, 20, 1500, 60);
        add(lblTitle);

        // Daily Sales Section
        lblDate = new JLabel("Select Date (dd-MM-yyyy):");
        lblDate.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblDate.setBounds(60, 120, 350, 40);
        add(lblDate);

        txtDate = new JTextField(new SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date()));
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        txtDate.setBounds(350, 120, 200, 40);
        add(txtDate);

        btnDaily = new JButton("View Daily Sales");
        btnDaily.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnDaily.setBounds(570, 120, 220, 40);
        btnDaily.setBackground(new Color(0, 102, 204));
        btnDaily.setForeground(Color.WHITE);
        btnDaily.addActionListener(this);
        add(btnDaily);

        lblDailyTotal = new JLabel("Total: ₹0.00 | Orders: 0");
        lblDailyTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblDailyTotal.setBounds(820, 120, 500, 40);
        lblDailyTotal.setForeground(new Color(0, 120, 0));
        add(lblDailyTotal);

        // Monthly Sales Section
        lblMonth = new JLabel("Select Month & Year:");
        lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblMonth.setBounds(60, 180, 300, 40);
        add(lblMonth);

        cmbMonth = new JComboBox<>(new String[]{
                "01 - January", "02 - February", "03 - March", "04 - April",
                "05 - May", "06 - June", "07 - July", "08 - August",
                "09 - September", "10 - October", "11 - November", "12 - December"
        });
        cmbMonth.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        cmbMonth.setBounds(300, 180, 200, 40);
        add(cmbMonth);

        cmbYear = new JComboBox<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i >= 2015; i--) cmbYear.addItem(String.valueOf(i));

        cmbYear.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        cmbYear.setBounds(520, 180, 150, 40);
        add(cmbYear);

        btnMonthly = new JButton("View Monthly Sales");
        btnMonthly.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnMonthly.setBounds(700, 180, 250, 40);
        btnMonthly.setBackground(new Color(153, 102, 51));
        btnMonthly.setForeground(Color.WHITE);
        btnMonthly.addActionListener(this);
        add(btnMonthly);

        lblMonthlyTotal = new JLabel("Total: ₹0.00 | Orders: 0");
        lblMonthlyTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblMonthlyTotal.setBounds(980, 180, 500, 40);
        lblMonthlyTotal.setForeground(new Color(102, 51, 0));
        add(lblMonthlyTotal);

        // Table for sales
        modelSales = new DefaultTableModel(new String[]{
                "Bill ID", "Bill Date", "Item Name", "Qty", "Price", "Total"
        }, 0);

        reportTable = new JTable(modelSales);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        reportTable.setRowHeight(28);

        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBounds(50, 260, 1400, 550);
        add(scroll);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnBack) {
            new AdminDashboard().setVisible(true);
            dispose();
        }

        if (e.getSource() == btnDaily) loadDailySales();
        if (e.getSource() == btnMonthly) loadMonthlySales();
    }

    // DAILY SALES
    private void loadDailySales() {
        String date = txtDate.getText().trim();

        modelSales.setRowCount(0);
        double total = 0;
        int orders = 0;

        String query =
                "SELECT bill_id, bill_date, item_name, quantity, price, total_amount " +
                "FROM bakery_orders WHERE bill_date=?";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSales.addRow(new Object[]{
                        rs.getInt("bill_id"),
                        rs.getString("bill_date"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getDouble("total_amount")
                });
                total += rs.getDouble("total_amount");
                orders++;
            }

            lblDailyTotal.setText("Total: ₹" + total + " | Orders: " + orders);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // MONTHLY SALES
    private void loadMonthlySales() {
        String month = cmbMonth.getSelectedItem().toString().substring(0, 2);
        String year = cmbYear.getSelectedItem().toString();

        modelSales.setRowCount(0);
        double total = 0;
        int orders = 0;

        String query =
                "SELECT bill_id, bill_date, item_name, quantity, price, total_amount " +
                "FROM bakery_orders WHERE SUBSTR(bill_date,4,2)=? AND SUBSTR(bill_date,7,4)=?";

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, month);
            ps.setString(2, year);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSales.addRow(new Object[]{
                        rs.getInt("bill_id"),
                        rs.getString("bill_date"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getDouble("total_amount")
                });

                total += rs.getDouble("total_amount");
                orders++;
            }

            lblMonthlyTotal.setText("Total: ₹" + total + " | Orders: " + orders);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new SalesReportFrame();
    }
}
