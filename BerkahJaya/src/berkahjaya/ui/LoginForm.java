package berkahjaya.ui;

import berkahjaya.dao.UserDAO;
import berkahjaya.model.User;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

public class LoginForm extends JFrame {

    private JTextField     tfUser;
    private JPasswordField tfPass;
    private JLabel         lblErr;

    public LoginForm() {
        setTitle("Login — Toko Berkah Jaya");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 540);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        setContentPane(root);

        // ── Left: branding panel ─────────────────────────────
        JPanel left = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UIHelper.C_NAVY,
                    getWidth(), getHeight(), UIHelper.C_BLUE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // decorative circles
                g2.setColor(new Color(255,255,255,18));
                g2.fillOval(-60, -60, 260, 260);
                g2.fillOval(getWidth()-120, getHeight()-120, 280, 280);
                g2.dispose();
            }
        };
        left.setOpaque(false);

        JPanel brandBox = new JPanel();
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setOpaque(false);

        JLabel ico = new JLabel("🏪");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        ico.setAlignmentX(0.5f);

        JLabel appName = new JLabel("BERKAH JAYA");
        appName.setFont(new Font("Tahoma", Font.BOLD, 28));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(0.5f);

        JLabel tagline = new JLabel("Sistem Manajemen Toko");
        tagline.setFont(new Font("Tahoma", Font.PLAIN, 14));
        tagline.setForeground(new Color(180, 210, 255));
        tagline.setAlignmentX(0.5f);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255,255,255,60));
        sep.setMaximumSize(new Dimension(180, 1));
        sep.setAlignmentX(0.5f);

        String[] features = {"✓  Manajemen Barang & Stok",
                             "✓  Data Pelanggan",
                             "✓  Transaksi Penjualan",
                             "✓  Laporan & Export CSV"};
        brandBox.add(ico);
        brandBox.add(Box.createVerticalStrut(12));
        brandBox.add(appName);
        brandBox.add(Box.createVerticalStrut(4));
        brandBox.add(tagline);
        brandBox.add(Box.createVerticalStrut(20));
        brandBox.add(sep);
        brandBox.add(Box.createVerticalStrut(20));
        for (String f : features) {
            JLabel fl = new JLabel(f);
            fl.setFont(new Font("Tahoma", Font.PLAIN, 13));
            fl.setForeground(new Color(200, 225, 255));
            fl.setAlignmentX(0.5f);
            brandBox.add(fl);
            brandBox.add(Box.createVerticalStrut(6));
        }

        left.add(brandBox);

        // ── Right: login form ────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UIHelper.C_WHITE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(320, 380));

        JLabel title = new JLabel("Masuk ke Akun Anda");
        title.setFont(new Font("Tahoma", Font.BOLD, 20));
        title.setForeground(UIHelper.C_NAVY);
        title.setAlignmentX(0.5f);

        JLabel sub = new JLabel("Silakan login untuk melanjutkan");
        sub.setFont(UIHelper.F_SMALL);
        sub.setForeground(UIHelper.C_TEXT_MUTED);
        sub.setAlignmentX(0.5f);

        tfUser = UIHelper.tf(20);
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUser.setFont(new Font("Tahoma", Font.PLAIN, 13));

        tfPass = new JPasswordField(20);
        tfPass.setFont(new Font("Tahoma", Font.PLAIN, 13));
        tfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfPass.setBorder(new CompoundBorder(
            new LineBorder(UIHelper.C_BORDER, 1, true),
            new EmptyBorder(6, 9, 6, 9)));

        JButton btnLogin = UIHelper.btnBlue("  MASUK  ");
        btnLogin.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(0.5f);

        lblErr = new JLabel(" ", SwingConstants.CENTER);
        lblErr.setFont(UIHelper.F_SMALL);
        lblErr.setForeground(UIHelper.C_RED);
        lblErr.setAlignmentX(0.5f);

        JLabel hint = new JLabel("Demo: admin / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("Tahoma", Font.ITALIC, 11));
        hint.setForeground(new Color(180,190,205));
        hint.setAlignmentX(0.5f);

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(28));
        form.add(mkLbl("Username"));
        form.add(Box.createVerticalStrut(4));
        form.add(tfUser);
        form.add(Box.createVerticalStrut(14));
        form.add(mkLbl("Password"));
        form.add(Box.createVerticalStrut(4));
        form.add(tfPass);
        form.add(Box.createVerticalStrut(20));
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(10));
        form.add(lblErr);
        form.add(Box.createVerticalStrut(16));
        form.add(hint);

        right.add(form);
        root.add(left);
        root.add(right);

        ActionListener doLogin = e -> login();
        btnLogin.addActionListener(doLogin);
        tfPass.addActionListener(doLogin);
        tfUser.addActionListener(e -> tfPass.requestFocus());
    }

    private JLabel mkLbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Tahoma", Font.BOLD, 12));
        l.setForeground(UIHelper.C_TEXT);
        l.setAlignmentX(0f);
        return l;
    }

    private void login() {
        String u = tfUser.getText().trim();
        String p = new String(tfPass.getPassword());
        if (u.isEmpty() || p.isEmpty()) { lblErr.setText("Username dan password wajib diisi!"); return; }
        try {
            User user = new UserDAO().login(u, p);
            if (user != null) { dispose(); new MainFrame(user).setVisible(true); }
            else { lblErr.setText("Username atau password salah!"); tfPass.setText(""); }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Koneksi database gagal:\n"+ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
