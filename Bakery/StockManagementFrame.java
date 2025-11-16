package Bakery;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StockManagementFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JButton btnBack, btnRefresh;

    // ---------- DB DETAILS ----------
    private final String DB_URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private final String DB_USER = "SYSTEM";
    private final String DB_PASS = "root";

    public StockManagementFrame() {
        setTitle("📦 Stock Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ----------- TITLE BAR -----------
        JLabel title = new JLabel("📦 Stock Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(title, BorderLayout.NORTH);

        // ----------- TABLE MODEL -----------
        model = new DefaultTableModel(new String[]{"Item ID", "Name", "Category", "Price", "Stock", "Added Date"}, 0);
        table = new JTable(model);

        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // ----------- BOTTOM PANEL -----------
        JPanel bottom = new JPanel();
        bottom.setLayout(new FlowLayout(FlowLayout.RIGHT));

        btnRefresh = new JButton("🔄 Refresh");
        stylizeButton(btnRefresh);

        btnBack = new JButton("⬅ Back");
        stylizeButton(btnBack);

        bottom.add(btnRefresh);
        bottom.add(btnBack);

        add(bottom, BorderLayout.SOUTH);

        // ---------- BUTTON ACTIONS ----------
        btnRefresh.addActionListener(e -> loadStockData());

        btnBack.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });

        // ---------- LOAD DATA INITIALLY ----------
        loadStockData();

        // ----------- FADE-IN ANIMATION -----------
        fadeIn();
    }

    // ---------- LOAD DATA FROM DATABASE ----------
    private void loadStockData() {
        model.setRowCount(0); // clear old rows

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "SELECT ITEM_ID, ITEM_NAME, ITEM_CATEGORY, PRICE, STOCK, ADDED_DATE FROM bakery_items";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("ITEM_ID"),
                        rs.getString("ITEM_NAME"),
                        rs.getString("ITEM_CATEGORY"),
                        rs.getDouble("PRICE"),
                        rs.getInt("STOCK"),
                        rs.getDate("ADDED_DATE")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // ---------- BUTTON STYLE ----------
    private void stylizeButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // hover animation
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(41, 128, 185));
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(52, 152, 219));
            }
        });
    }

    // ---------- FADE-IN EFFECT ----------
    private void fadeIn() {
        try {
            for (float i = 0f; i <= 1f; i += 0.05f) {
                setOpacity(i);
                Thread.sleep(15);
            }
        } catch (Exception ignored) {}
    }

    // ---------- MAIN FOR TEST ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StockManagementFrame().setVisible(true));
    }
}
