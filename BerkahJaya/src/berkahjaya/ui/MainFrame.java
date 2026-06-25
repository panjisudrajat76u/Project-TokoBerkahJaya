package berkahjaya.ui;

import berkahjaya.model.User;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;

/**
 * MainFrame — layout bergaya kasir profesional:
 *   [Sidebar navy] | [Content area dengan top-bar]
 */
public class MainFrame extends JFrame {

    private final User      user;
    private       JPanel    contentArea;
    private       JLabel    lblClock, lblPageTitle;
    private       JButton   activeBtn;

    // panel instances (lazy)
    private DashboardPanel  dashPanel;
    private BarangPanel     barangPanel;
    private CustomerPanel   custPanel;
    private TransaksiPanel  trxPanel;
    private LaporanPanel    lapPanel;

    public MainFrame(User user) {
        this.user = user;
        setTitle("Toko Berkah Jaya — Sistem Kasir");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 680);
        setMinimumSize(new Dimension(980, 580));
        setLocationRelativeTo(null);
        build();
        showPage("Dashboard");
        startClock();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UIHelper.C_BG);
        main.add(buildTopBar(), BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UIHelper.C_BG);
        main.add(contentArea, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
    }

    // ── SIDEBAR ─────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0,0, UIHelper.C_NAVY,
                    0, getHeight(), new Color(15,30,60)));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(210, 0));

        // Logo
        JPanel logo = new JPanel(new BorderLayout());
        logo.setOpaque(false);
        logo.setBorder(new EmptyBorder(18, 16, 18, 16));
        JLabel icoLbl = new JLabel("🏪  BERKAH JAYA");
        icoLbl.setFont(new Font("Tahoma", Font.BOLD, 15));
        icoLbl.setForeground(Color.WHITE);
        logo.add(icoLbl, BorderLayout.WEST);
        logo.setMaximumSize(new Dimension(210, 60));
        sidebar.add(logo);

        // Divider
        sidebar.add(hline());

        // Menu label
        sidebar.add(menuSection("MENU UTAMA"));

        // Menu buttons
        sidebar.add(menuBtn("🏠  Dashboard",  "Dashboard"));
        sidebar.add(menuBtn("📦  Data Barang",  "Barang"));
        sidebar.add(menuBtn("👥  Data Customer","Customer"));
        sidebar.add(menuBtn("🛒  Transaksi",    "Transaksi"));
        sidebar.add(menuBtn("📊  Laporan",      "Laporan"));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(hline());

        // User info at bottom
        JPanel userBox = new JPanel(new BorderLayout(10,0));
        userBox.setOpaque(false);
        userBox.setBorder(new EmptyBorder(12,14,14,14));
        userBox.setMaximumSize(new Dimension(210, 60));

        JLabel avatar = new JLabel("👤");
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JPanel uInfo = new JPanel(new GridLayout(2,1));
        uInfo.setOpaque(false);
        JLabel uName = new JLabel(user.getNamaLengkap());
        uName.setFont(new Font("Tahoma", Font.BOLD, 12));
        uName.setForeground(Color.WHITE);
        JLabel uLevel = new JLabel(user.getLevel());
        uLevel.setFont(UIHelper.F_SMALL);
        uLevel.setForeground(UIHelper.C_GOLD);
        uInfo.add(uName); uInfo.add(uLevel);

        JButton btnOut = new JButton("⏻");
        btnOut.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        btnOut.setForeground(new Color(200,80,80));
        btnOut.setOpaque(false); btnOut.setBorderPainted(false);
        btnOut.setFocusPainted(false); btnOut.setContentAreaFilled(false);
        btnOut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnOut.setToolTipText("Keluar");
        btnOut.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar?",
                "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) { dispose(); new LoginForm().setVisible(true); }
        });

        userBox.add(avatar, BorderLayout.WEST);
        userBox.add(uInfo, BorderLayout.CENTER);
        userBox.add(btnOut, BorderLayout.EAST);
        sidebar.add(userBox);

        return sidebar;
    }

    private JButton menuBtn(String text, String page) {
        JButton b = new JButton(text);
        b.setFont(UIHelper.F_SIDEBAR);
        b.setForeground(UIHelper.C_SIDEBAR_TXT);
        b.setBackground(new Color(0,0,0,0));
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(12, 22, 12, 16));
        b.setMaximumSize(new Dimension(210, 46));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (b != activeBtn) b.setForeground(Color.WHITE);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (b != activeBtn) b.setForeground(UIHelper.C_SIDEBAR_TXT);
            }
        });

        b.addActionListener(e -> {
            if (activeBtn != null) {
                activeBtn.setForeground(UIHelper.C_SIDEBAR_TXT);
                activeBtn.setOpaque(false);
                activeBtn.setContentAreaFilled(false);
            }
            b.setForeground(UIHelper.C_SIDEBAR_ACT);
            b.setOpaque(true);
            b.setContentAreaFilled(true);
            b.setBackground(UIHelper.C_NAVY_LT);
            activeBtn = b;
            showPage(page);
        });

        return b;
    }

    private Component menuSection(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Tahoma", Font.BOLD, 10));
        l.setForeground(new Color(100, 130, 175));
        l.setBorder(new EmptyBorder(14, 22, 6, 16));
        l.setAlignmentX(0f);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false); p.setMaximumSize(new Dimension(210, 36));
        p.add(l);
        return p;
    }

    private Component hline() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(255,255,255,30));
        s.setBackground(new Color(255,255,255,30));
        s.setMaximumSize(new Dimension(210, 1));
        return s;
    }

    // ── TOP BAR ─────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UIHelper.C_BLUE);
        bar.setBorder(new EmptyBorder(0, 20, 0, 20));
        bar.setPreferredSize(new Dimension(0, 52));

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblPageTitle.setForeground(Color.WHITE);

        lblClock = new JLabel();
        lblClock.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblClock.setForeground(new Color(190, 215, 255));

        bar.add(lblPageTitle, BorderLayout.WEST);
        bar.add(lblClock,     BorderLayout.EAST);
        return bar;
    }

    // ── PAGE SWITCHING ───────────────────────────────────────
    private void showPage(String page) {
        lblPageTitle.setText(page);
        contentArea.removeAll();
        switch (page) {
            case "Dashboard"  -> { if (dashPanel  == null) dashPanel  = new DashboardPanel(user);  contentArea.add(dashPanel); }
            case "Barang"     -> { if (barangPanel == null) barangPanel = new BarangPanel();        contentArea.add(barangPanel); }
            case "Customer"   -> { if (custPanel   == null) custPanel   = new CustomerPanel();      contentArea.add(custPanel); }
            case "Transaksi"  -> { trxPanel = new TransaksiPanel(user); contentArea.add(trxPanel); }
            case "Laporan"    -> { lapPanel = new LaporanPanel();       contentArea.add(lapPanel); }
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void startClock() {
        new Timer(1000, e -> {
            String now = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy   HH:mm:ss",
                new java.util.Locale("id","ID")));
            lblClock.setText(now + "  ");
        }).start();
    }
}
