package berkahjaya.ui;

import berkahjaya.dao.*;
import berkahjaya.model.*;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BarangPanel extends JPanel {

    private final BarangDAO   barangDAO   = new BarangDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();

    private JTextField  tfId, tfNama, tfSatuan, tfHarga, tfStok, tfSearch;
    private JComboBox<Kategori> cbKategori;
    private JTable      table;
    private DefaultTableModel tableModel;
    private JButton     btnSimpan, btnUpdate, btnHapus, btnBatal;
    private List<Kategori> listKategori;

    public BarangPanel() {
        setBackground(UIHelper.C_BG);
        setLayout(new BorderLayout());
        build();
        loadKategori();
        loadTable();
    }

    private void build() {
        setLayout(new BorderLayout(0,0));

        JPanel content = new JPanel(new BorderLayout(14, 0));
        content.setBackground(UIHelper.C_BG);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        // ── LEFT FORM ────────────────────────────────────────
        JPanel formCard = UIHelper.whiteCard();
        formCard.setPreferredSize(new Dimension(290, 0));

        formCard.add(UIHelper.sectionBar("📦  Form Data Barang"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIHelper.C_WHITE);
        form.setBorder(new EmptyBorder(16, 16, 16, 16));

        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1;

        tfId     = UIHelper.tf(15); tfId.setEditable(false);
        tfId.setBackground(new Color(245,247,252));
        tfNama   = UIHelper.tf(15);
        tfSatuan = UIHelper.tf(15);
        tfHarga  = UIHelper.tf(15);
        tfStok   = UIHelper.tf(15);
        cbKategori = new JComboBox<>();
        cbKategori.setFont(UIHelper.F_FIELD);
        cbKategori.setBorder(new LineBorder(UIHelper.C_BORDER,1));

        UIHelper.addField(form, g, 0, "ID BARANG (Auto)", tfId);
        UIHelper.addField(form, g, 1, "NAMA BARANG *", tfNama);
        UIHelper.addField(form, g, 2, "KATEGORI *", cbKategori);
        UIHelper.addField(form, g, 3, "SATUAN *", tfSatuan);
        UIHelper.addField(form, g, 4, "HARGA JUAL (Rp) *", tfHarga);
        UIHelper.addField(form, g, 5, "STOK *", tfStok);

        // Buttons
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnGrid.setBorder(new EmptyBorder(14, 0, 0, 0));

        btnSimpan = UIHelper.btnGreen("💾 Simpan");
        btnUpdate = UIHelper.btnBlue ("✏ Update");
        btnHapus  = UIHelper.btnRed  ("🗑 Hapus");
        btnBatal  = UIHelper.btnGray ("↩ Batal");
        btnUpdate.setEnabled(false); btnHapus.setEnabled(false);

        btnGrid.add(btnSimpan); btnGrid.add(btnUpdate);
        btnGrid.add(btnHapus);  btnGrid.add(btnBatal);

        g.gridy=12; g.gridx=0; g.gridwidth=2; g.insets=new Insets(14,0,0,0);
        form.add(btnGrid, g);

        formCard.add(form, BorderLayout.CENTER);

        // ── RIGHT TABLE ───────────────────────────────────────
        JPanel tableCard = UIHelper.whiteCard();
        tableCard.add(UIHelper.sectionBar("📋  Daftar Barang"), BorderLayout.NORTH);

        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout(8,0));
        searchBar.setBackground(new Color(248,250,254));
        searchBar.setBorder(new CompoundBorder(
            new MatteBorder(0,0,1,0, UIHelper.C_BORDER),
            new EmptyBorder(10,14,10,14)));
        tfSearch = UIHelper.tf(20);
        tfSearch.setPreferredSize(new Dimension(200, 32));
        JButton btnRefresh = UIHelper.btnBlue("🔄  Refresh");
        JLabel searchLbl = new JLabel("🔍  Cari Barang:");
        searchLbl.setFont(UIHelper.F_LABEL);
        searchLbl.setForeground(UIHelper.C_TEXT_MUTED);
        searchBar.add(searchLbl,  BorderLayout.WEST);
        searchBar.add(tfSearch,   BorderLayout.CENTER);
        searchBar.add(btnRefresh, BorderLayout.EAST);

        String[] cols = {"ID Barang","Nama Barang","Kategori","Satuan","Harga Jual","Stok"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c){ return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setCellRenderer(new StokRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);

        JPanel tableBody = new JPanel(new BorderLayout());
        tableBody.add(searchBar, BorderLayout.NORTH);
        tableBody.add(sp,        BorderLayout.CENTER);
        tableCard.add(tableBody, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        statusBar.setBackground(new Color(248, 250, 254));
        statusBar.setBorder(new MatteBorder(1,0,0,0, UIHelper.C_BORDER));
        JLabel statusLbl = new JLabel("Klik baris tabel untuk edit / hapus data");
        statusLbl.setFont(new Font("Tahoma", Font.ITALIC, 11));
        statusLbl.setForeground(UIHelper.C_TEXT_MUTED);
        statusBar.add(statusLbl);
        tableCard.add(statusBar, BorderLayout.SOUTH);

        content.add(formCard,  BorderLayout.WEST);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        // ── Events ───────────────────────────────────────────
        btnSimpan.addActionListener(e -> doInsert());
        btnUpdate.addActionListener(e -> doUpdate());
        btnHapus .addActionListener(e -> doDelete());
        btnBatal .addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> loadTable());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow()!=-1) fillForm();
        });
        tfSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e){ doSearch(); }
        });
    }

    private void loadKategori() {
        try {
            listKategori = kategoriDAO.getAll();
            cbKategori.removeAllItems();
            for (Kategori k : listKategori) cbKategori.addItem(k);
        } catch (SQLException ex) { err(ex.getMessage()); }
    }

    private void loadTable() {
        try {
            tableModel.setRowCount(0);
            for (Barang b : barangDAO.getAll()) {
                tableModel.addRow(new Object[]{
                    b.getIdBarang(), b.getNamaBarang(), b.getNamaKategori(),
                    b.getSatuan(), UIHelper.rupiah(b.getHargaJual()), b.getStok()
                });
            }
        } catch (SQLException ex) { err(ex.getMessage()); }
    }

    private void doInsert() {
        if (!validate()) return;
        try {
            Barang b = fromForm(); b.setIdBarang(barangDAO.generateNextId());
            barangDAO.insert(b);
            ok("Data barang berhasil disimpan!"); resetForm(); loadTable();
        } catch (SQLException ex) { err(ex.getMessage()); }
    }
    private void doUpdate() {
        if (!validate()) return;
        try { barangDAO.update(fromForm()); ok("Data berhasil diperbarui!"); resetForm(); loadTable(); }
        catch (SQLException ex) { err(ex.getMessage()); }
    }
    private void doDelete() {
        String id = tfId.getText(); if (id.isEmpty()) return;
        if (JOptionPane.showConfirmDialog(this, "Hapus barang "+id+"?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try { barangDAO.delete(id); ok("Data berhasil dihapus!"); resetForm(); loadTable(); }
        catch (SQLException ex) { err("Gagal hapus: "+ex.getMessage()); }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        String id = tableModel.getValueAt(row,0).toString();
        try {
            Barang b = barangDAO.getById(id); if (b==null) return;
            tfId.setText(b.getIdBarang()); tfNama.setText(b.getNamaBarang());
            tfSatuan.setText(b.getSatuan());
            tfHarga.setText(String.valueOf((long)b.getHargaJual()));
            tfStok.setText(String.valueOf(b.getStok()));
            for (int i=0;i<cbKategori.getItemCount();i++)
                if (cbKategori.getItemAt(i).getIdKategori()==b.getIdKategori()){ cbKategori.setSelectedIndex(i); break; }
            btnSimpan.setEnabled(false); btnUpdate.setEnabled(true); btnHapus.setEnabled(true);
        } catch (SQLException ex) { err(ex.getMessage()); }
    }
    private void doSearch() {
        String q = tfSearch.getText().toLowerCase().trim();
        try { tableModel.setRowCount(0);
            for (Barang b : barangDAO.getAll())
                if (b.getNamaBarang().toLowerCase().contains(q)||b.getIdBarang().toLowerCase().contains(q))
                    tableModel.addRow(new Object[]{b.getIdBarang(),b.getNamaBarang(),b.getNamaKategori(),
                        b.getSatuan(),UIHelper.rupiah(b.getHargaJual()),b.getStok()});
        } catch (SQLException ex) { err(ex.getMessage()); }
    }
    private Barang fromForm() {
        Barang b = new Barang();
        b.setIdBarang(tfId.getText().trim()); b.setNamaBarang(tfNama.getText().trim());
        b.setIdKategori(((Kategori)cbKategori.getSelectedItem()).getIdKategori());
        b.setSatuan(tfSatuan.getText().trim());
        b.setHargaJual(Double.parseDouble(tfHarga.getText().trim().replace(",",".")));
        b.setStok(Integer.parseInt(tfStok.getText().trim())); return b;
    }
    private boolean validate() {
        if (tfNama.getText().trim().isEmpty()){ err("Nama barang wajib!"); return false; }
        if (cbKategori.getSelectedItem()==null){ err("Pilih kategori!"); return false; }
        if (tfSatuan.getText().trim().isEmpty()){ err("Satuan wajib!"); return false; }
        try { Double.parseDouble(tfHarga.getText().trim()); } catch(NumberFormatException e){ err("Harga harus angka!"); return false; }
        try { Integer.parseInt(tfStok.getText().trim()); } catch(NumberFormatException e){ err("Stok harus angka!"); return false; }
        return true;
    }
    private void resetForm() {
        tfId.setText(""); tfNama.setText(""); tfSatuan.setText(""); tfHarga.setText("");
        tfStok.setText(""); tfSearch.setText("");
        if(cbKategori.getItemCount()>0) cbKategori.setSelectedIndex(0);
        btnSimpan.setEnabled(true); btnUpdate.setEnabled(false); btnHapus.setEnabled(false);
        table.clearSelection(); loadTable();
    }
    private void ok(String m){ JOptionPane.showMessageDialog(this,"✅  "+m,"Sukses",JOptionPane.INFORMATION_MESSAGE); }
    private void err(String m){ JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }

    // Stok renderer — merah jika ≤ 5
    static class StokRenderer extends DefaultTableCellRenderer {
        StokRenderer(){ setHorizontalAlignment(CENTER); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col){
            super.getTableCellRendererComponent(t,v,sel,foc,row,col);
            int stok = v instanceof Integer?(Integer)v:0;
            if(!sel){
                setBackground(stok<=5?new Color(255,235,235):row%2==0?UIHelper.C_WHITE:UIHelper.C_ROW_ALT);
                setForeground(stok<=5?UIHelper.C_RED:UIHelper.C_TEXT);
            }
            setFont(new Font("Tahoma",Font.BOLD,12));
            setBorder(new EmptyBorder(0,8,0,8));
            return this;
        }
    }
}
