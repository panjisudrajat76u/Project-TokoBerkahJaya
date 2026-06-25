package berkahjaya.ui;

import berkahjaya.dao.*;
import berkahjaya.model.*;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

public class TransaksiPanel extends JPanel {

    private final User         user;
    private final BarangDAO    barangDAO    = new BarangDAO();
    private final CustomerDAO  customerDAO  = new CustomerDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    private JComboBox<Customer> cbCustomer;
    private JComboBox<Barang>   cbBarang;
    private JTextField          tfHarga, tfStok, tfJumlah, tfTotal;
    private JButton             btnSimpan, btnBatal;
    private JLabel              lblStatus;

    public TransaksiPanel(User u) {
        this.user = u;
        setBackground(UIHelper.C_BG);
        setLayout(new BorderLayout());
        build();
        loadData();
    }

    private void build() {
        // Center the form card
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIHelper.C_BG);
        wrapper.setBorder(new EmptyBorder(24, 40, 24, 40));

        GridBagConstraints wc = new GridBagConstraints();
        wc.fill=GridBagConstraints.BOTH; wc.weightx=1; wc.weighty=1;

        JPanel card = UIHelper.whiteCard();
        card.setLayout(new BorderLayout());

        // ── Header strip ─────────────────────────────────────
        card.add(UIHelper.sectionBar("🛒  Form Transaksi Penjualan"), BorderLayout.NORTH);

        // ── Form body ─────────────────────────────────────────
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(UIHelper.C_WHITE);
        body.setBorder(new EmptyBorder(24, 32, 24, 32));

        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.insets=new Insets(8,6,8,6);

        // ── Row: Customer ─────────────────────────────────────
        g.gridx=0; g.gridy=0; g.weightx=0;
        body.add(mkLbl("Customer *"), g);
        g.gridx=1; g.weightx=1; g.gridwidth=3;
        cbCustomer = new JComboBox<>();
        cbCustomer.setFont(UIHelper.F_FIELD);
        cbCustomer.setPreferredSize(new Dimension(0,34));
        body.add(cbCustomer, g); g.gridwidth=1;

        // ── Row: Barang ───────────────────────────────────────
        g.gridx=0; g.gridy=1; g.weightx=0;
        body.add(mkLbl("Barang *"), g);
        g.gridx=1; g.weightx=1; g.gridwidth=3;
        cbBarang = new JComboBox<>();
        cbBarang.setFont(UIHelper.F_FIELD);
        cbBarang.setPreferredSize(new Dimension(0,34));
        body.add(cbBarang, g); g.gridwidth=1;

        // ── Row: Harga & Stok ─────────────────────────────────
        g.gridx=0; g.gridy=2; g.weightx=0; body.add(mkLbl("Harga Jual"), g);
        g.gridx=1; g.weightx=0.5;
        tfHarga = UIHelper.tf(12); tfHarga.setEditable(false);
        tfHarga.setBackground(new Color(240,248,255));
        tfHarga.setFont(new Font("Tahoma",Font.BOLD,13));
        tfHarga.setForeground(UIHelper.C_BLUE);
        body.add(tfHarga, g);

        g.gridx=2; g.weightx=0; body.add(mkLbl("  Stok Tersedia"), g);
        g.gridx=3; g.weightx=0.3;
        tfStok = UIHelper.tf(8); tfStok.setEditable(false);
        tfStok.setBackground(new Color(240,255,245));
        tfStok.setFont(new Font("Tahoma",Font.BOLD,13));
        tfStok.setForeground(UIHelper.C_GREEN);
        body.add(tfStok, g);

        // ── Row: Jumlah ───────────────────────────────────────
        g.gridx=0; g.gridy=3; g.weightx=0; body.add(mkLbl("Jumlah Beli *"), g);
        g.gridx=1; g.weightx=0.3; g.gridwidth=1;
        tfJumlah = UIHelper.tf(6);
        tfJumlah.setFont(new Font("Tahoma",Font.BOLD,14));
        tfJumlah.setPreferredSize(new Dimension(0,36));
        body.add(tfJumlah, g);

        // ── Row: Status ───────────────────────────────────────
        g.gridx=0; g.gridy=4; g.gridwidth=4; g.weightx=1;
        lblStatus = new JLabel("  Pilih barang untuk melihat info stok", SwingConstants.LEFT);
        lblStatus.setFont(new Font("Tahoma",Font.ITALIC,12));
        lblStatus.setForeground(UIHelper.C_TEXT_MUTED);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(new Color(248,250,254));
        lblStatus.setBorder(new CompoundBorder(
            new LineBorder(UIHelper.C_BORDER,1),
            new EmptyBorder(8,12,8,12)));
        body.add(lblStatus, g);

        // ── Row: Total ────────────────────────────────────────
        g.gridx=0; g.gridy=5; g.gridwidth=1; g.weightx=0;
        JLabel lTotal = new JLabel("TOTAL BAYAR");
        lTotal.setFont(new Font("Tahoma",Font.BOLD,14)); lTotal.setForeground(UIHelper.C_NAVY);
        body.add(lTotal, g);
        g.gridx=1; g.weightx=1; g.gridwidth=3;
        tfTotal = UIHelper.tf(20); tfTotal.setEditable(false);
        tfTotal.setBackground(UIHelper.C_NAVY); tfTotal.setForeground(Color.WHITE);
        tfTotal.setFont(new Font("Tahoma",Font.BOLD,20));
        tfTotal.setBorder(new EmptyBorder(10,14,10,14));
        body.add(tfTotal, g); g.gridwidth=1;

        // ── Row: Buttons ──────────────────────────────────────
        g.gridx=0; g.gridy=6; g.gridwidth=4; g.weightx=1;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER,16,0));
        btnRow.setOpaque(false); btnRow.setBorder(new EmptyBorder(8,0,0,0));
        btnSimpan = UIHelper.btnGreen("  💾  SIMPAN TRANSAKSI  ");
        btnSimpan.setFont(new Font("Tahoma",Font.BOLD,14));
        btnSimpan.setPreferredSize(new Dimension(220,44));
        btnBatal  = UIHelper.btnRed  ("  ✖  Batal  ");
        btnBatal.setFont(new Font("Tahoma",Font.BOLD,14));
        btnBatal.setPreferredSize(new Dimension(110,44));
        btnRow.add(btnSimpan); btnRow.add(btnBatal);
        body.add(btnRow, g);

        card.add(body, BorderLayout.CENTER);

        // ── Info strip bottom ─────────────────────────────────
        JPanel infoStrip = new JPanel(new FlowLayout(FlowLayout.LEFT,20,8));
        infoStrip.setBackground(new Color(245,248,255));
        infoStrip.setBorder(new MatteBorder(1,0,0,0,UIHelper.C_BORDER));
        String[] tips = {"✓ Harga muncul otomatis saat barang dipilih",
                         "✓ Stok dikurangi otomatis setelah simpan",
                         "✓ Transaksi dibatalkan jika stok tidak cukup"};
        for(String t:tips){
            JLabel tl=new JLabel(t); tl.setFont(new Font("Tahoma",Font.ITALIC,11));
            tl.setForeground(UIHelper.C_TEXT_MUTED); infoStrip.add(tl);
        }
        card.add(infoStrip, BorderLayout.SOUTH);

        wrapper.add(card, wc);
        add(wrapper, BorderLayout.CENTER);

        // ── Events ───────────────────────────────────────────
        cbBarang.addActionListener(e -> {
            Barang b = (Barang) cbBarang.getSelectedItem();
            if (b==null) return;
            tfHarga.setText(UIHelper.rupiah(b.getHargaJual()));
            tfStok.setText(String.valueOf(b.getStok()));
            tfStok.setForeground(b.getStok()>5?UIHelper.C_GREEN:b.getStok()>0?UIHelper.C_ORANGE:UIHelper.C_RED);
            hitungTotal(); updateStatus();
        });

        tfJumlah.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){hitungTotal();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){hitungTotal();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){}
        });

        btnSimpan.addActionListener(e -> doSimpan());
        btnBatal .addActionListener(e -> resetForm());
    }

    private JLabel mkLbl(String t){
        JLabel l=new JLabel(t); l.setFont(new Font("Tahoma",Font.BOLD,12));
        l.setForeground(UIHelper.C_TEXT_MUTED); return l;
    }

    private void loadData() {
        try {
            cbCustomer.removeAllItems();
            for (Customer c : customerDAO.getAll()) cbCustomer.addItem(c);
            cbBarang.removeAllItems();
            List<Barang> bl = barangDAO.getAll();
            for (Barang b : bl) cbBarang.addItem(b);
            if (cbBarang.getItemCount()>0) cbBarang.setSelectedIndex(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,"Gagal muat data: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hitungTotal() {
        try {
            Barang b=(Barang)cbBarang.getSelectedItem();
            if(b==null||tfJumlah.getText().trim().isEmpty()){tfTotal.setText("");return;}
            int jml=Integer.parseInt(tfJumlah.getText().trim());
            tfTotal.setText(UIHelper.rupiah(b.getHargaJual()*jml));
        } catch(NumberFormatException ex){tfTotal.setText("(angka tidak valid)");}
    }

    private void updateStatus() {
        Barang b=(Barang)cbBarang.getSelectedItem(); if(b==null) return;
        if(b.getStok()==0){
            lblStatus.setText("  ❌  STOK HABIS — Transaksi tidak bisa dilakukan!");
            lblStatus.setBackground(new Color(255,235,235)); lblStatus.setForeground(UIHelper.C_RED);
        } else if(b.getStok()<=5){
            lblStatus.setText("  ⚠  Stok menipis! Tersisa "+b.getStok()+" unit");
            lblStatus.setBackground(new Color(255,248,230)); lblStatus.setForeground(UIHelper.C_ORANGE);
        } else {
            lblStatus.setText("  ✓  Stok tersedia: "+b.getStok()+" unit — siap transaksi");
            lblStatus.setBackground(new Color(240,255,245)); lblStatus.setForeground(UIHelper.C_GREEN);
        }
    }

    private void doSimpan() {
        Barang   sb = (Barang)   cbBarang.getSelectedItem();
        Customer sc = (Customer) cbCustomer.getSelectedItem();
        if(sc==null){warn("Pilih customer!"); return;}
        if(sb==null){warn("Pilih barang!"); return;}
        if(tfJumlah.getText().trim().isEmpty()){warn("Masukkan jumlah beli!"); return;}

        int jml;
        try { jml=Integer.parseInt(tfJumlah.getText().trim()); if(jml<=0) throw new NumberFormatException(); }
        catch(NumberFormatException ex){ warn("Jumlah beli harus angka positif!"); return; }

        if(sb.getStok()<=0){
            JOptionPane.showMessageDialog(this,"❌  STOK HABIS!\n\nBarang \""+sb.getNamaBarang()+"\" tidak tersedia.",
                "Stok Habis",JOptionPane.ERROR_MESSAGE); return;
        }
        if(jml>sb.getStok()){
            JOptionPane.showMessageDialog(this,
                "❌  STOK TIDAK MENCUKUPI!\n\n"+
                "Barang        : "+sb.getNamaBarang()+"\n"+
                "Stok tersedia : "+sb.getStok()+" unit\n"+
                "Jumlah minta  : "+jml+" unit\n\n"+
                "Kurangi jumlah atau pilih barang lain.",
                "Stok Tidak Cukup",JOptionPane.WARNING_MESSAGE); return;
        }

        double total=sb.getHargaJual()*jml;
        int cf=JOptionPane.showConfirmDialog(this,
            "KONFIRMASI TRANSAKSI\n\n"+
            "Customer : "+sc.getNamaCustomer()+"\n"+
            "Barang   : "+sb.getNamaBarang()+"\n"+
            "Jumlah   : "+jml+" "+sb.getSatuan()+"\n"+
            "Total    : "+UIHelper.rupiah(total)+"\n\n"+
            "Lanjutkan?","Konfirmasi",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
        if(cf!=JOptionPane.YES_OPTION) return;

        try {
            Penjualan p=new Penjualan(new Date(),sc.getIdCustomer(),sb.getIdBarang(),jml,total,user.getIdUser());
            penjualanDAO.simpanTransaksi(p);
            JOptionPane.showMessageDialog(this,
                "✅  TRANSAKSI BERHASIL!\n\n"+
                "Customer : "+sc.getNamaCustomer()+"\n"+
                "Barang   : "+sb.getNamaBarang()+"\n"+
                "Total    : "+UIHelper.rupiah(total)+"\n"+
                "Sisa Stok: "+(sb.getStok()-jml)+" unit",
                "Berhasil",JOptionPane.INFORMATION_MESSAGE);
            resetForm(); loadData();
        } catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"❌ Transaksi gagal!\n"+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm(){
        if(cbCustomer.getItemCount()>0) cbCustomer.setSelectedIndex(0);
        if(cbBarang.getItemCount()>0) cbBarang.setSelectedIndex(0);
        tfJumlah.setText(""); tfTotal.setText("");
        lblStatus.setText("  Pilih barang untuk melihat info stok");
        lblStatus.setBackground(new Color(248,250,254)); lblStatus.setForeground(UIHelper.C_TEXT_MUTED);
    }
    private void warn(String m){JOptionPane.showMessageDialog(this,"⚠  "+m,"Validasi",JOptionPane.WARNING_MESSAGE);}
}
