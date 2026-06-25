package berkahjaya.util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.*;
import java.util.*;

public class UIHelper {

    // ── Palette (kasir profesional: navy + hijau + accent) ──
    public static final Color C_NAVY       = new Color(22, 43, 80);      // sidebar bg
    public static final Color C_NAVY_LT    = new Color(30, 58, 105);     // sidebar hover
    public static final Color C_BLUE       = new Color(41, 98, 175);     // header bar
    public static final Color C_BLUE_LT    = new Color(52, 120, 210);    // card blue
    public static final Color C_GREEN      = new Color(39, 148, 96);     // card green
    public static final Color C_ORANGE     = new Color(212, 120, 28);    // card orange
    public static final Color C_RED        = new Color(192, 50, 50);     // card red
    public static final Color C_TEAL       = new Color(32, 140, 150);    // card teal
    public static final Color C_PURPLE     = new Color(110, 70, 170);    // card purple
    public static final Color C_GOLD       = new Color(210, 165, 20);    // accent gold
    public static final Color C_BG         = new Color(240, 243, 248);   // page bg
    public static final Color C_WHITE      = Color.WHITE;
    public static final Color C_TEXT       = new Color(28, 35, 50);
    public static final Color C_TEXT_MUTED = new Color(110, 120, 140);
    public static final Color C_BORDER     = new Color(210, 216, 228);
    public static final Color C_ROW_ALT    = new Color(245, 248, 255);
    public static final Color C_SIDEBAR_TXT= new Color(180, 200, 230);
    public static final Color C_SIDEBAR_ACT= new Color(255, 200, 60);    // active menu text

    // ── Fonts ──
    public static final Font F_TITLE   = new Font("Tahoma", Font.BOLD,  20);
    public static final Font F_HEADER  = new Font("Tahoma", Font.BOLD,  13);
    public static final Font F_LABEL   = new Font("Tahoma", Font.PLAIN, 12);
    public static final Font F_FIELD   = new Font("Tahoma", Font.PLAIN, 12);
    public static final Font F_BTN     = new Font("Tahoma", Font.BOLD,  12);
    public static final Font F_TABLE   = new Font("Tahoma", Font.PLAIN, 12);
    public static final Font F_TH      = new Font("Tahoma", Font.BOLD,  12);
    public static final Font F_BIG     = new Font("Tahoma", Font.BOLD,  26);
    public static final Font F_SIDEBAR = new Font("Tahoma", Font.BOLD,  13);
    public static final Font F_SMALL   = new Font("Tahoma", Font.PLAIN, 11);

    // ── Rupiah format ──
    private static final DecimalFormat RUPIAH;
    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale("id","ID"));
        s.setGroupingSeparator('.'); s.setDecimalSeparator(',');
        RUPIAH = new DecimalFormat("#,###", s);
    }
    public static String rupiah(double v) { return "Rp " + RUPIAH.format(v); }

    // ── Factory ──
    public static JButton btn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(fg);
        b.setFont(F_BTN); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(7, 18, 7, 18));
        return b;
    }
    public static JButton btnBlue(String t)   { return btn(t, C_BLUE, C_WHITE); }
    public static JButton btnGreen(String t)  { return btn(t, C_GREEN, C_WHITE); }
    public static JButton btnRed(String t)    { return btn(t, C_RED, C_WHITE); }
    public static JButton btnOrange(String t) { return btn(t, C_ORANGE, C_WHITE); }
    public static JButton btnGray(String t)   { return btn(t, new Color(150,160,175), C_WHITE); }

    public static JTextField tf(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(F_FIELD);
        f.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(6, 9, 6, 9)));
        f.setBackground(C_WHITE);
        return f;
    }

    public static JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setFont(F_LABEL); l.setForeground(C_TEXT); return l;
    }

    // ── Table styling ──
    public static void styleTable(JTable t) {
        t.setFont(F_TABLE); t.setRowHeight(30);
        t.setGridColor(new Color(225, 230, 240));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(210, 230, 255));
        t.setSelectionForeground(C_TEXT);
        t.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader h = t.getTableHeader();
        h.setBackground(C_NAVY); h.setForeground(C_WHITE);
        h.setFont(F_TH);
        h.setPreferredSize(new Dimension(h.getWidth(), 38));
        h.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) setBackground(row%2==0 ? C_WHITE : C_ROW_ALT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setForeground(C_TEXT);
                return this;
            }
        });
    }

    // ── Section title bar (like the blue header bars in screenshot) ──
    public static JPanel sectionBar(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BLUE);
        p.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel l = new JLabel(title);
        l.setFont(F_HEADER); l.setForeground(C_WHITE);
        p.add(l, BorderLayout.WEST);
        return p;
    }

    // ── Rounded card panel ──
    public static JPanel card(Color bg) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
            }
        };
        p.setBackground(bg);
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    // ── Stat card (like the colored cards in screenshot) ──
    public static JPanel statCard(String icon, String number, String label, Color bg) {
        JPanel p = card(bg);
        p.setLayout(new BorderLayout(10, 0));

        JLabel ico = new JLabel(icon, SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        ico.setForeground(new Color(255,255,255,180));
        ico.setPreferredSize(new Dimension(52, 52));

        JPanel txt = new JPanel(new GridLayout(2,1,0,2));
        txt.setOpaque(false);
        JLabel num = new JLabel(number, SwingConstants.RIGHT);
        num.setFont(F_BIG); num.setForeground(C_WHITE);
        JLabel lbl = new JLabel(label, SwingConstants.RIGHT);
        lbl.setFont(F_SMALL); lbl.setForeground(new Color(255,255,255,200));
        txt.add(num); txt.add(lbl);

        p.add(ico, BorderLayout.WEST);
        p.add(txt, BorderLayout.CENTER);
        return p;
    }

    // ── Page bg ──
    public static JPanel pageBg() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        return p;
    }

    // ── White content card with drop shadow feel ──
    public static JPanel whiteCard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, false),
            new EmptyBorder(0, 0, 0, 0)));
        return p;
    }

    // ── Form field with label (vertical) ──
    public static void addField(JPanel form, GridBagConstraints g,
                                int row, String label, JComponent field) {
        g.gridy = row*2; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(8, 0, 2, 0);
        JLabel l = lbl(label);
        l.setFont(new Font("Tahoma", Font.BOLD, 11));
        l.setForeground(C_TEXT_MUTED);
        form.add(l, g);
        g.gridy = row*2+1;
        g.insets = new Insets(0, 0, 4, 0);
        form.add(field, g);
    }
}
