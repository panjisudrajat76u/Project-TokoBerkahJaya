package berkahjaya.ui;

import berkahjaya.dao.*;
import berkahjaya.model.*;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final User user;

    public DashboardPanel(User u) {
        this.user = u;
        setBackground(UIHelper.C_BG);
        setLayout(new BorderLayout(0, 0));
        build();
    }

    private void build() {
        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setBackground(UIHelper.C_BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        // ── Stat cards row 1 (counts) ────────────────────────
        int totalBarang=0, totalCustomer=0, totalTrx=0;
        double totalPendapatan=0, stokRendah=0;
        List<Penjualan> recentTrx = new ArrayList<>();

        try {
            totalBarang     = new BarangDAO().getAll().size();
            totalCustomer   = new CustomerDAO().getAll().size();
            List<Penjualan> all = new PenjualanDAO().getLaporan();
            totalTrx        = all.size();
            totalPendapatan = new PenjualanDAO().getTotalPendapatan();
            // recent 6
            for (int i=0; i<Math.min(6, all.size()); i++) recentTrx.add(all.get(i));
            // stok rendah
            stokRendah = new BarangDAO().getAll().stream().filter(b->b.getStok()<=5).count();
        } catch (SQLException ex) { /* ignore for ui */ }

        JPanel row1 = new JPanel(new GridLayout(1, 4, 14, 0));
        row1.setOpaque(false); row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row1.add(UIHelper.statCard("📦", String.valueOf(totalBarang),   "Semua Produk",           UIHelper.C_BLUE_LT));
        row1.add(UIHelper.statCard("👥", String.valueOf(totalCustomer), "Total Customer",          UIHelper.C_GREEN));
        row1.add(UIHelper.statCard("🛒", String.valueOf(totalTrx),      "Semua Trx. Penjualan",   UIHelper.C_ORANGE));
        row1.add(UIHelper.statCard("⚠", String.valueOf((int)stokRendah),"Produk Stok Menipis",    UIHelper.C_RED));
        content.add(row1);
        content.add(Box.createVerticalStrut(14));

        // ── Stat cards row 2 (revenue) ────────────────────────
        JPanel row2 = new JPanel(new GridLayout(1, 2, 14, 0));
        row2.setOpaque(false); row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row2.add(UIHelper.statCard("💰", UIHelper.rupiah(totalPendapatan), "Total Semua Penjualan", UIHelper.C_NAVY));
        row2.add(UIHelper.statCard("📅", UIHelper.rupiah(todayRevenue(recentTrx)), "Penjualan Hari Ini", UIHelper.C_TEAL));
        content.add(row2);
        content.add(Box.createVerticalStrut(20));

        // ── Bottom: tables ────────────────────────────────────
        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.setOpaque(false); tables.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        tables.add(buildRecentTrxTable(recentTrx));
        tables.add(buildInfoCard());
        content.add(tables);

        return content;
    }

    private double todayRevenue(List<Penjualan> list) {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        return list.stream()
            .filter(p -> new SimpleDateFormat("yyyy-MM-dd").format(p.getTglTransaksi()).equals(today))
            .mapToDouble(Penjualan::getTotalBayar).sum();
    }

    private JPanel buildRecentTrxTable(List<Penjualan> list) {
        JPanel card = UIHelper.whiteCard();
        card.add(UIHelper.sectionBar("📋  Transaksi Terakhir"), BorderLayout.NORTH);

        String[] cols = {"Tanggal","Customer","Barang","Total"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c){ return false; }
        };
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yy");
        for (Penjualan p : list) {
            m.addRow(new Object[]{
                sdf.format(p.getTglTransaksi()),
                p.getNamaCustomer(),
                p.getNamaBarang(),
                UIHelper.rupiah(p.getTotalBayar())
            });
        }
        if (list.isEmpty()) m.addRow(new Object[]{"—","Belum ada transaksi","",""}); 

        JTable t = new JTable(m);
        UIHelper.styleTable(t);
        t.getColumnModel().getColumn(3).setCellRenderer(new RightRenderer());
        card.add(new JScrollPane(t), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildInfoCard() {
        JPanel card = UIHelper.whiteCard();
        card.add(UIHelper.sectionBar("ℹ️  Informasi Sistem"), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(UIHelper.C_WHITE);
        body.setBorder(new EmptyBorder(16,16,16,16));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(7,4,7,4);

        String today = LocalDate.now().format(
            DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id","ID")));

        addInfoRow(body, g, 0, "Operator",  user.getNamaLengkap());
        addInfoRow(body, g, 1, "Level",     user.getLevel());
        addInfoRow(body, g, 2, "Tanggal",   today);
        addInfoRow(body, g, 3, "Versi App","1.0.0");
        addInfoRow(body, g, 4, "Database", "db_berkahjaya");

        JPanel tips = new JPanel();
        tips.setLayout(new BoxLayout(tips, BoxLayout.Y_AXIS));
        tips.setBackground(new Color(240, 248, 255));
        tips.setBorder(new CompoundBorder(
            new MatteBorder(1,0,0,0, UIHelper.C_BORDER),
            new EmptyBorder(12,16,12,16)));
        String[] tipTxt = {
            "💡 Transaksi otomatis kurangi stok",
            "💡 Cek tab Laporan untuk export CSV",
            "💡 Stok ≤ 5 unit = peringatan merah"
        };
        for (String tp : tipTxt) {
            JLabel tl = new JLabel(tp);
            tl.setFont(new Font("Tahoma", Font.ITALIC, 11));
            tl.setForeground(UIHelper.C_TEXT_MUTED);
            tl.setBorder(new EmptyBorder(2,0,2,0));
            tips.add(tl);
        }

        card.add(body,  BorderLayout.CENTER);
        card.add(tips,  BorderLayout.SOUTH);
        return card;
    }

    private void addInfoRow(JPanel p, GridBagConstraints g, int row, String k, String v) {
        g.gridx=0; g.gridy=row; g.weightx=0;
        JLabel lk = new JLabel(k+":");
        lk.setFont(new Font("Tahoma", Font.BOLD, 12));
        lk.setForeground(UIHelper.C_TEXT_MUTED);
        p.add(lk, g);
        g.gridx=1; g.weightx=1;
        JLabel lv = new JLabel(v);
        lv.setFont(new Font("Tahoma", Font.BOLD, 12));
        lv.setForeground(UIHelper.C_NAVY);
        p.add(lv, g);
    }

    static class RightRenderer extends DefaultTableCellRenderer {
        RightRenderer(){ setHorizontalAlignment(RIGHT); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col){
            super.getTableCellRendererComponent(t,v,sel,foc,row,col);
            setBorder(new EmptyBorder(0,8,0,10));
            if(!sel) setBackground(row%2==0?UIHelper.C_WHITE:UIHelper.C_ROW_ALT);
            setForeground(UIHelper.C_GREEN);
            setFont(new Font("Tahoma",Font.BOLD,12));
            return this;
        }
    }
}
