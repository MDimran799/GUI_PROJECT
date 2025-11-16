package Bakery;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.FileOutputStream;

// iText imports
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.FontFactory;

public class CashierDashboard2 extends JFrame implements ActionListener {

    JLabel dateLabel, billIdLabel, totalLabel;
    JTable billTable;
    DefaultTableModel tableModel;

    JButton calcBtn, clearBtn, saveBtn, printBtn, btnBack; // <<< BACK BUTTON ADDED

    ArrayList<String> itemNames = new ArrayList<>();
    ArrayList<Double> itemPrices = new ArrayList<>();

    JCheckBox[] items;
    JTextField[] qtyFields;

    public CashierDashboard2() {

        loadItemsFromDatabase(); // Load DB items

        setTitle("Sweet Crust Bakery - Cashier Dashboard");
        setSize(1700, 900);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(255, 245, 230));

        // BACK BUTTON
        btnBack = new JButton("⬅ Back");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnBack.setBackground(new Color(200, 70, 50));
        btnBack.setForeground(Color.WHITE);
        btnBack.setBounds(20, 20, 120, 40);
        btnBack.addActionListener(this);
        add(btnBack);

        // Title
        JLabel title = new JLabel("🍰 Sweet Crust Bakery - Cashier Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(new Color(90, 50, 20));
        title.setBounds(420, 30, 900, 50);
        add(title);

        // Date + Bill ID
        LocalDate date = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        JLabel dateTitle = new JLabel("Date:");
        dateTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dateTitle.setBounds(1150, 40, 60, 30);
        add(dateTitle);

        dateLabel = new JLabel(date.format(formatter));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        dateLabel.setBounds(1220, 40, 120, 30);
        add(dateLabel);

        JLabel billLabel = new JLabel("Bill ID:");
        billLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        billLabel.setBounds(1350, 40, 70, 30);
        add(billLabel);

        billIdLabel = new JLabel(String.valueOf(new Random().nextInt(90000) + 10000));
        billIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        billIdLabel.setBounds(1430, 40, 100, 30);
        add(billIdLabel);

        // Menu
        JLabel menuLabel = new JLabel("Select Items:");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        menuLabel.setForeground(new Color(90, 40, 20));
        menuLabel.setBounds(100, 120, 200, 40);
        add(menuLabel);

        items = new JCheckBox[itemNames.size()];
        qtyFields = new JTextField[itemNames.size()];

        int y = 180;
        for (int i = 0; i < itemNames.size(); i++) {

            items[i] = new JCheckBox(itemNames.get(i) + " (₹" + itemPrices.get(i) + ")");
            items[i].setFont(new Font("Segoe UI", Font.PLAIN, 20));
            items[i].setBackground(new Color(255, 245, 230));
            items[i].setBounds(100, y, 300, 35);
            add(items[i]);

            qtyFields[i] = new JTextField("0");
            qtyFields[i].setFont(new Font("Segoe UI", Font.PLAIN, 18));
            qtyFields[i].setHorizontalAlignment(JTextField.CENTER);
            qtyFields[i].setBounds(420, y, 60, 35);
            add(qtyFields[i]);

            y += 45;
        }

        // Table
        String[] cols = {"Item Name", "Quantity", "Price (₹)", "Total (₹)"};
        tableModel = new DefaultTableModel(cols, 0);

        billTable = new JTable(tableModel);
        billTable.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        billTable.setRowHeight(28);
        billTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));

        JScrollPane sp = new JScrollPane(billTable);
        sp.setBounds(600, 120, 900, 550);
        add(sp);

        totalLabel = new JLabel("Total: ₹0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        totalLabel.setBounds(1150, 700, 400, 60);
        add(totalLabel);

        // Buttons
        calcBtn = new JButton("Generate Bill");
        style(calcBtn, new Color(200, 130, 50), 100, 680, 200, 50);

        clearBtn = new JButton("Clear");
        style(clearBtn, new Color(180, 80, 60), 320, 680, 150, 50);

        saveBtn = new JButton("Save to Database");
        style(saveBtn, new Color(60, 150, 90), 490, 680, 230, 50);

        printBtn = new JButton("Print Bill (PDF)");
        style(printBtn, new Color(90, 110, 200), 740, 680, 230, 50);

        add(calcBtn);
        add(clearBtn);
        add(saveBtn);
        add(printBtn);

        calcBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        saveBtn.addActionListener(this);
        printBtn.addActionListener(this);

        setVisible(true);
    }

    // Styling
    private void style(JButton btn, Color bg, int x, int y, int w, int h) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBounds(x, y, w, h);
    }

    // Load Items
    private void loadItemsFromDatabase() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe", "system", "root");

            String query = "SELECT ITEM_NAME, PRICE FROM bakery_items ORDER BY ITEM_ID";
            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                itemNames.add(rs.getString("ITEM_NAME"));
                itemPrices.add(rs.getDouble("PRICE"));
            }

            con.close();
        } 
        catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "DB Error: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == btnBack) {
            dispose();
            new LoginFrame();  // <<< NAVIGATE BACK
        }

        if (ae.getSource() == calcBtn) {
            tableModel.setRowCount(0);
            double total = 0;

            for (int i = 0; i < items.length; i++) {
                if (items[i].isSelected()) {
                    int qty = Integer.parseInt(qtyFields[i].getText());
                    if (qty > 0) {
                        double amt = qty * itemPrices.get(i);
                        total += amt;

                        tableModel.addRow(new Object[]{
                                itemNames.get(i), qty, itemPrices.get(i), amt
                        });
                    }
                }
            }
            totalLabel.setText("Total: ₹" + String.format("%.2f", total));
        }

        if (ae.getSource() == clearBtn) {
            for (int i = 0; i < items.length; i++) {
                items[i].setSelected(false);
                qtyFields[i].setText("0");
            }
            tableModel.setRowCount(0);
            totalLabel.setText("Total: ₹0.00");
        }

        if (ae.getSource() == saveBtn) {
            saveToDatabase();
        }

        if (ae.getSource() == printBtn) {
            generatePDF();
        }
    }

    private void saveToDatabase() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection(
                    "jdbc:oracle:thin:@localhost:1521:xe", "system", "root");

            String query = "INSERT INTO bakery_orders (bill_id, bill_date, item_name, quantity, price, total_amount) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                ps.setInt(1, Integer.parseInt(billIdLabel.getText()));
                ps.setString(2, dateLabel.getText());
                ps.setString(3, tableModel.getValueAt(i, 0).toString());
                ps.setInt(4, Integer.parseInt(tableModel.getValueAt(i, 1).toString()));
                ps.setDouble(5, Double.parseDouble(tableModel.getValueAt(i, 2).toString()));
                ps.setDouble(6, Double.parseDouble(tableModel.getValueAt(i, 3).toString()));
                ps.addBatch();
            }

            ps.executeBatch();
            con.close();
            JOptionPane.showMessageDialog(this, "Order Saved Successfully!");
        } 
        catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void generatePDF() {
        try {
            String billId = billIdLabel.getText();
            String date = dateLabel.getText();
            String fileName = "Bill_" + billId + "_" + date.replace("-", "_") + ".pdf";

            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            document.add(new Paragraph("Sweet Crust Bakery", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22)));
            document.add(new Paragraph("Bill Details\n\n"));

            PdfPTable table = new PdfPTable(4);
            table.addCell("Item");
            table.addCell("Qty");
            table.addCell("Price");
            table.addCell("Total");

            double total = 0;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                table.addCell(tableModel.getValueAt(i, 0).toString());
                table.addCell(tableModel.getValueAt(i, 1).toString());
                table.addCell(tableModel.getValueAt(i, 2).toString());
                table.addCell(tableModel.getValueAt(i, 3).toString());

                total += Double.parseDouble(tableModel.getValueAt(i, 3).toString());
            }

            document.add(table);
            document.add(new Paragraph("\nGrand Total: ₹" + total));
            document.close();

            JOptionPane.showMessageDialog(this, "PDF created: " + fileName);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new CashierDashboard2();
    }
}
