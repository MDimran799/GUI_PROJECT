package Bakery;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageItemsFrame extends JFrame {

    private static final String DB_DRIVER = "oracle.jdbc.driver.OracleDriver";
    private static final String DB_URL    = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String DB_USER   = "system";
    private static final String DB_PASS   = "root";

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField tfName, tfCategory, tfPrice, tfStock;
    private JButton btnAdd, btnRefresh, btnClear, btnBack;
    private JPanel formPanel;

    public ManageItemsFrame() {
        super("Manage Items - Sweet Crust Bakery");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(null);
        setResizable(false);

        JLabel header = new JLabel("Manage Items");
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setBounds(20, 12, 400, 40);
        add(header);

        btnBack = new JButton("← Back");
        btnBack.setBounds(980, 12, 90, 36);
        styleSmallButton(btnBack);
        btnBack.addActionListener(e -> dispose());
        add(btnBack);

        String[] cols = {"ID", "Name", "Category", "Price (₹)", "Stock"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column != 0;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 70, 760, 560);
        sp.setBorder(BorderFactory.createLineBorder(new Color(200, 190, 180)));
        add(sp);

        formPanel = new JPanel(null);
        formPanel.setBounds(800, 70, 280, 560);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 180, 150), 2),
                new EmptyBorder(12, 12, 12, 12)
        ));
        formPanel.setBackground(new Color(255,255,255,230));
        add(formPanel);

        JLabel formTitle = new JLabel("Add New Item");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setBounds(14, 8, 260, 28);
        formPanel.add(formTitle);

        int y = 50;
        tfName = labeledTextField(formPanel, "Item Name", 14, y);
        y += 70;
        tfCategory = labeledTextField(formPanel, "Category", 14, y);
        y += 70;
        tfPrice = labeledTextField(formPanel, "Price (₹)", 14, y);
        y += 70;
        tfStock = labeledTextField(formPanel, "Stock", 14, y);
        y += 80;

        btnAdd = new JButton("Add & Save");
        btnAdd.setBounds(20, y, 240, 40);
        stylePrimaryButton(btnAdd);
        formPanel.add(btnAdd);

        btnAdd.addActionListener(e -> onAddItem());

        btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(20, y + 52, 110, 36);
        styleSmallNeutral(btnRefresh);
        formPanel.add(btnRefresh);

        btnClear = new JButton("Clear");
        btnClear.setBounds(150, y + 52, 110, 36);
        styleSmallNeutral(btnClear);
        formPanel.add(btnClear);

        btnRefresh.addActionListener(e -> loadItemsFromDB());
        btnClear.addActionListener(e -> clearForm());

        addHoverZoom(btnAdd);
        addHoverZoom(btnRefresh);
        addHoverZoom(btnClear);
        addHoverZoom(btnBack);

        SwingUtilities.invokeLater(this::loadItemsFromDB);

        slideInFormPanel();
        setVisible(true);
    }

    private JTextField labeledTextField(JPanel parent, String label, int x, int y) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setBounds(x, y, 250, 22);
        parent.add(l);

        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBounds(x, y + 26, 250, 30);
        parent.add(tf);

        return tf;
    }

    // ---------- LOAD ITEMS ----------
    private void loadItemsFromDB() {
        tableModel.setRowCount(0);

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = con.prepareStatement(
                     "SELECT ITEM_ID, ITEM_NAME, ITEM_CATEGORY, PRICE, STOCK FROM bakery_items ORDER BY ITEM_ID")) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("ITEM_ID"),
                        rs.getString("ITEM_NAME"),
                        rs.getString("ITEM_CATEGORY"),
                        rs.getDouble("PRICE"),
                        rs.getInt("STOCK")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- ADD ITEM ----------
    private void onAddItem() {
        String name = tfName.getText().trim();
        String category = tfCategory.getText().trim();
        String priceText = tfPrice.getText().trim();
        String stockText = tfStock.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.");
            return;
        }

        double price;
        int stock;

        try { price = Double.parseDouble(priceText); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid price."); return; }

        try { stock = Integer.parseInt(stockText); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid stock."); return; }

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO bakery_items (ITEM_NAME, ITEM_CATEGORY, PRICE, STOCK, ADDED_DATE) VALUES (?, ?, ?, ?, SYSDATE)")) {

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setInt(4, stock);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item added successfully! ✔");

            clearForm();
            loadItemsFromDB();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }

    private void clearForm() {
        tfName.setText("");
        tfCategory.setText("");
        tfPrice.setText("");
        tfStock.setText("");
    }

    private void stylePrimaryButton(JButton b) {
        b.setBackground(new Color(200, 130, 50));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleSmallNeutral(JButton b) {
        b.setBackground(new Color(220, 220, 220));
        b.setForeground(Color.DARK_GRAY);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void styleSmallButton(JButton b) {
        b.setBackground(new Color(200, 120, 80));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void addHoverZoom(JButton b) {
        Font base = b.getFont();
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                b.setFont(base.deriveFont(base.getSize() + 2f));
            }
            @Override public void mouseExited(MouseEvent e) {
                b.setFont(base);
            }
        });
    }

    private void slideInFormPanel() {
        final int startX = getWidth();
        final int targetX = formPanel.getX();
        final int y = formPanel.getY();
        final int step = 20;

        formPanel.setLocation(startX, y);

        Timer t = new Timer(10, null);
        t.addActionListener(new ActionListener() {
            int x = startX;
            @Override
            public void actionPerformed(ActionEvent e) {
                x -= step;
                if (x <= targetX) {
                    x = targetX;
                    formPanel.setLocation(x, y);
                    ((Timer)e.getSource()).stop();
                } else {
                    formPanel.setLocation(x, y);
                }
            }
        });

        t.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManageItemsFrame());
    }
}
