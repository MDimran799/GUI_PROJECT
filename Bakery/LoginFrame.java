package Bakery;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame implements ActionListener {

	// Admin components
	JTextField adminUserField;
	JPasswordField adminPassField;
	JButton adminLoginBtn;

	// Cashier components
	JTextField cashierUserField;
	JPasswordField cashierPassField;
	JButton cashierLoginBtn;

	public LoginFrame() {
		setTitle("Bakery POS - Dual Login");
		setSize(1700, 900);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLayout(null);
		setLocationRelativeTo(null);

		// Background Image
		ImageIcon bgImg = new ImageIcon(
				"C:\\Users\\mdimr\\eclipse-workspace\\GUI_ Project\\assects\\ChatGPT Image Nov 8, 2025, 11_35_53 AM.png");
		Image img = bgImg.getImage().getScaledInstance(1700, 900, Image.SCALE_SMOOTH);
		JLabel bgLabel = new JLabel(new ImageIcon(img));
		bgLabel.setBounds(0, 0, 1700, 900);
		add(bgLabel);

		// Admin Login Panel
		JPanel adminPanel = new JPanel();
		adminPanel.setLayout(null);
		adminPanel.setBackground(new Color(255, 255, 255, 190));
		adminPanel.setBounds(400, 220, 420, 400);
		adminPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 170, 120), 2, true));

		JLabel adminTitle = new JLabel("Admin Login", SwingConstants.CENTER);
		adminTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
		adminTitle.setForeground(new Color(80, 40, 20));
		adminTitle.setBounds(60, 40, 300, 50);
		adminPanel.add(adminTitle);

		JLabel adminUserIcon = new JLabel("👤");
		adminUserIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
		adminUserIcon.setBounds(70, 130, 40, 35);
		adminPanel.add(adminUserIcon);

		adminUserField = new JTextField();
		adminUserField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		adminUserField.setBounds(120, 130, 230, 40);
		adminUserField.setBorder(BorderFactory.createLineBorder(new Color(200, 170, 120), 1, true));
		adminPanel.add(adminUserField);

		JLabel adminPassIcon = new JLabel("🔒");
		adminPassIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
		adminPassIcon.setBounds(70, 200, 40, 35);
		adminPanel.add(adminPassIcon);

		adminPassField = new JPasswordField();
		adminPassField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		adminPassField.setBounds(120, 200, 230, 40);
		adminPassField.setBorder(BorderFactory.createLineBorder(new Color(200, 170, 120), 1, true));
		adminPanel.add(adminPassField);

		adminLoginBtn = new JButton("Login");
		adminLoginBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
		adminLoginBtn.setBackground(new Color(210, 140, 50));
		adminLoginBtn.setForeground(Color.WHITE);
		adminLoginBtn.setBounds(140, 280, 150, 45);
		adminLoginBtn.setFocusPainted(false);
		adminLoginBtn.setBorder(BorderFactory.createEmptyBorder());
		adminLoginBtn.addActionListener(this);
		adminPanel.add(adminLoginBtn);

		// Cashier Login Panel
		JPanel cashierPanel = new JPanel();
		cashierPanel.setLayout(null);
		cashierPanel.setBackground(new Color(255, 255, 255, 190));
		cashierPanel.setBounds(900, 220, 420, 400);
		cashierPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 170, 120), 2, true));

		JLabel cashierTitle = new JLabel("Cashier Login", SwingConstants.CENTER);
		cashierTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
		cashierTitle.setForeground(new Color(80, 40, 20));
		cashierTitle.setBounds(60, 40, 300, 50);
		cashierPanel.add(cashierTitle);

		JLabel cashierUserIcon = new JLabel("💼");
		cashierUserIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
		cashierUserIcon.setBounds(70, 130, 40, 35);
		cashierPanel.add(cashierUserIcon);

		cashierUserField = new JTextField();
		cashierUserField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		cashierUserField.setBounds(120, 130, 230, 40);
		cashierUserField.setBorder(BorderFactory.createLineBorder(new Color(200, 170, 120), 1, true));
		cashierPanel.add(cashierUserField);

		JLabel cashierPassIcon = new JLabel("🔑");
		cashierPassIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
		cashierPassIcon.setBounds(70, 200, 40, 35);
		cashierPanel.add(cashierPassIcon);

		cashierPassField = new JPasswordField();
		cashierPassField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		cashierPassField.setBounds(120, 200, 230, 40);
		cashierPassField.setBorder(BorderFactory.createLineBorder(new Color(200, 170, 120), 1, true));
		cashierPanel.add(cashierPassField);

		cashierLoginBtn = new JButton("Login");
		cashierLoginBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
		cashierLoginBtn.setBackground(new Color(210, 140, 50));
		cashierLoginBtn.setForeground(Color.WHITE);
		cashierLoginBtn.setBounds(140, 280, 150, 45);
		cashierLoginBtn.setFocusPainted(false);
		cashierLoginBtn.setBorder(BorderFactory.createEmptyBorder());
		cashierLoginBtn.addActionListener(this);
		cashierPanel.add(cashierLoginBtn);

		bgLabel.add(adminPanel);
		bgLabel.add(cashierPanel);

		setVisible(true);
	}

	@Override
	public void actionPerformed(ActionEvent ae) {
		try {
			Class.forName("oracle.jdbc.driver.OracleDriver");
			Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "root");

			if (ae.getSource() == adminLoginBtn) {
				String uname = adminUserField.getText();
				String pswd = new String(adminPassField.getPassword());
				PreparedStatement ps = con
						.prepareStatement("SELECT * FROM bakery WHERE USERNAME=? AND PASSWORD=? AND ROLE='admin'");
				ps.setString(1, uname);
				ps.setString(2, pswd);
				ResultSet rs = ps.executeQuery();

				if (rs.next()) {
					JOptionPane.showMessageDialog(null, "Admin Login Successful 🍰");
					AdminDashboard md = new AdminDashboard();
					md.setTitle("Admin Dashboard");
					md.setSize(1700, 900);
					md.setVisible(true);
					md.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
					dispose();
				} else {
					JOptionPane.showMessageDialog(null, "Invalid Admin Credentials!", "Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}

			else if (ae.getSource() == cashierLoginBtn) {
				String uname = cashierUserField.getText();
				String pswd = new String(cashierPassField.getPassword());
				PreparedStatement ps = con
						.prepareStatement("SELECT * FROM bakery WHERE USERNAME=? AND PASSWORD=? AND ROLE='CASHIER'");
				ps.setString(1, uname);
				ps.setString(2, pswd);
				ResultSet rs = ps.executeQuery();

				if (rs.next()) {
					JOptionPane.showMessageDialog(null, "Cashier Login Successful 💵");
					// You can create a new JFrame for Cashier Dashboard if needed
					CashierDashboard2 md = new CashierDashboard2();
					md.setTitle("Cashier Dashboard");
					md.setSize(1700, 900);
					md.setVisible(true);
					md.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
					dispose();
				} else {
					JOptionPane.showMessageDialog(null, "Invalid Cashier Credentials!", "Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}

			con.close();
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(null, "Database Error!");
		}
	}

	public static void main(String[] args) {
		new LoginFrame();
	}
}
