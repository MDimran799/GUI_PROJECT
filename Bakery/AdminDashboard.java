package Bakery;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard extends JFrame implements ActionListener {

    private final JButton btnItems, btnStock, btnReport, btnLogout;
    private final JPanel glassPanel;

    public AdminDashboard() {
        super("Admin Dashboard");

        // Frame basic
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1700, 900);
        setLocationRelativeTo(null);
        setLayout(null);
        setResizable(false);

        // Background
        JLabel bgLabel = createBackgroundLabel("C:\\Users\\mdimr\\eclipse-workspace\\GUI_ Project\\assects\\ChatGPT Image Nov 8, 2025, 11_35_53 AM.png");
        bgLabel.setBounds(0, 0, 1700, 900);
        add(bgLabel);

        // Top navbar
        JPanel navbar = new JPanel(null);
        navbar.setBounds(0, 0, 1700, 80);
        navbar.setOpaque(false);
        bgLabel.add(navbar);

        JLabel lblUser = new JLabel("Welcome, Admin");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lblUser.setBounds(40, 24, 300, 32);
        navbar.add(lblUser);

        JButton navLogout = new JButton("⟲ Logout");
        navLogout.setFont(new Font("Segoe UI", Font.BOLD, 16));
        navLogout.setBounds(1570, 20, 110, 40);
        styleSmallButton(navLogout);
        navLogout.addActionListener(ev -> {
            try { new LoginFrame().setVisible(true); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "LoginFrame not found."); }
            dispose();
        });
        navbar.add(navLogout);

        // Title
        JLabel lblTitle = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        lblTitle.setBounds(0, 100, 1700, 70);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 48));
        bgLabel.add(lblTitle);

        JPanel titleUnderline = new JPanel();
        titleUnderline.setBackground(new Color(255, 220, 170, 180));
        titleUnderline.setBounds(650, 170, 400, 6);
        titleUnderline.setOpaque(true);
        bgLabel.add(titleUnderline);

        // Glass panel
        glassPanel = new JPanel(null);
        glassPanel.setBounds(250, 240, 1200, 500);
        glassPanel.setBackground(new Color(255, 255, 255, 70));
        glassPanel.setBorder(
                new CompoundBorder(
                        BorderFactory.createLineBorder(new Color(255,255,255,160), 2),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                ));
        bgLabel.add(glassPanel);

        // Buttons
        btnItems  = createGlossyButton("🍞  Manage Items");
        btnStock  = createGlossyButton("📥  Stock Management");
        btnReport = createGlossyButton("📊  Sales Report");
        btnLogout = createGlossyButton("↩  Back to Login");

        // 2×2 grid – perfectly centered
        int btnW = 350;
        int btnH = 120;

        int startX = (glassPanel.getWidth() - (btnW * 2 + 80)) / 2;
        int startY = 80;

        btnItems.setBounds(startX, startY, btnW, btnH);
        btnStock.setBounds(startX + btnW + 80, startY, btnW, btnH);

        btnReport.setBounds(startX, startY + btnH + 60, btnW, btnH);
        btnLogout.setBounds(startX + btnW + 80, startY + btnH + 60, btnW, btnH);

        glassPanel.add(btnItems);
        glassPanel.add(btnStock);
        glassPanel.add(btnReport);
        glassPanel.add(btnLogout);

        // Listeners
        btnItems.addActionListener(this);
        btnStock.addActionListener(this);
        btnReport.addActionListener(this);
        btnLogout.addActionListener(this);

        // Animation
        runEntranceAnimation();

        setVisible(true);
    }

    // Background creation
    private JLabel createBackgroundLabel(String imagePath) {
        try {
            ImageIcon bgIcon = new ImageIcon(imagePath);
            Image img = bgIcon.getImage().getScaledInstance(1700, 900, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(img));
        } catch (Exception e) {
            JPanel fallback = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(0,0,new Color(240,230,220),0,getHeight(),new Color(210,180,150));
                    g2.setPaint(gp);
                    g2.fillRect(0,0,getWidth(),getHeight());
                }
            };
            fallback.setPreferredSize(new Dimension(1700,900));
            JLabel holder = new JLabel();
            holder.setLayout(new BorderLayout());
            holder.add(fallback, BorderLayout.CENTER);
            return holder;
        }
    }

    private void styleSmallButton(JButton b) {
        b.setFocusPainted(false);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(200, 90, 60));
        b.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JButton createGlossyButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, new Color(245,215,180),
                        0, getHeight(), new Color(200,145,90));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                GradientPaint shine = new GradientPaint(0,0,new Color(255,255,255,140),
                        0,getHeight()/2,new Color(255,255,255,0));
                g2.setPaint(shine);
                g2.fillRoundRect(0, 0, getWidth(), getHeight()/2, 20, 20);

                g2.setColor(new Color(100,60,30,200));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btn.setForeground(new Color(30,10,0));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(18);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);

        btn.setBorder(new CompoundBorder(new DropShadowBorder(), new EmptyBorder(12,18,12,18)));

        btn.addMouseListener(new MouseAdapter() {
            Font base = btn.getFont();
            Font hover = base.deriveFont(base.getSize() + 3f);

            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setFont(hover);
                ((DropShadowBorder)((CompoundBorder)btn.getBorder()).getOutsideBorder()).setShadowAlpha(120);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setFont(base);
                ((DropShadowBorder)((CompoundBorder)btn.getBorder()).getOutsideBorder()).setShadowAlpha(40);
            }
        });

        return btn;
    }

    private void runEntranceAnimation() {
        Component[] comps = glassPanel.getComponents();
        for (Component c : comps) c.setVisible(false);

        Timer t = new Timer(120, null);
        final int[] idx = {0};
        t.addActionListener(ev -> {
            if (idx[0] < comps.length) {
                comps[idx[0]].setVisible(true);
                idx[0]++;
            } else ((Timer)ev.getSource()).stop();
        });
        t.start();
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();

        try {
            if (src == btnItems)
                new ManageItemsFrame().setVisible(true);
            else if (src == btnStock)
                new StockManagementFrame().setVisible(true);
            else if (src == btnReport)
                new SalesReportFrame().setVisible(true);
            else if (src == btnLogout) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error opening frame:\n" + ex.getMessage(),
                    "Frame Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    static class DropShadowBorder extends AbstractBorder {
        private int size = 8;
        private int shadowAlpha = 40;

        public void setShadowAlpha(int alpha) {
            this.shadowAlpha = alpha;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(0,0,size,size);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            for (int i = 0; i < size; i++) {
                int alpha = (int)(shadowAlpha * (1 - i/(float)size));
                g2.setColor(new Color(0,0,0,alpha));
                g2.drawRoundRect(x+i, y+i, width-1-i*2, height-1-i*2, 20,20);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminDashboard::new);
    }
}
