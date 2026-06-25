package berkahjaya.ui;

import berkahjaya.dao.CustomerDAO;
import berkahjaya.model.Customer;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;

public class CustomerPanel extends JPanel {

    private final CustomerDAO dao = new CustomerDAO();
    private JTextField tfId, tfNama, tfAlamat, tfTelepon, tfSearch;
    private JTable table; private DefaultTableModel tableModel;
    private JButton btnSimpan, btnUpdate, btnHapus, btnBatal;

    public CustomerPanel() {
        setBackground(UIHelper.C_BG);
        setLayout(new BorderLayout());
        build(); loadTable();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(14,0));
        content.setBackground(UIHelper.C_BG);
        content.setBorder(new EmptyBorder(16,16,16,16));

        // ── LEFT FORM ────────────────────────────────────────
        JPanel formCard = UIHelper.whiteCard();
        formCard.setPreferredSize(new Dimension(290,0));
        formCard.add(UIHelper.sectionBar("👥  Form Data Customer"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIHelper.C_WHITE);
        form.setBorder(new EmptyBorder(16,16,16,16));
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1;

        tfId      = UIHelper.tf(15); tfId.setEditable(false); tfId.setBackground(new Color(245,247,252));
        tfNama    = UIHelper.tf(15);
        tfAlamat  = UIHelper.tf(15);
        tfTelepon = UIHelper.tf(15);

        UIHelper.addField(form, g, 0, "ID CUSTOMER (Auto)", tfId);
        UIHelper.addField(form, g, 1, "NAMA CUSTOMER *", tfNama);
        UIHelper.addField(form, g, 2, "ALAMAT", tfAlamat);
        UIHelper.addField(form, g, 3, "NO. TELEPON", tfTelepon);

        JPanel btnGrid = new JPanel(new GridLayout(2,2,8,8));
        btnGrid.setOpaque(false); btnGrid.setBorder(new EmptyBorder(14,0,0,0));
        btnSimpan = UIHelper.btnGreen("💾 Simpan");
        btnUpdate = UIHelper.btnBlue ("✏ Update");
        btnHapus  = UIHelper.btnRed  ("🗑 Hapus");
        btnBatal  = UIHelper.btnGray ("↩ Batal");
        btnUpdate.setEnabled(false); btnHapus.setEnabled(false);
        btnGrid.add(btnSimpan); btnGrid.add(btnUpdate);
        btnGrid.add(btnHapus);  btnGrid.add(btnBatal);
        g.gridy=8; g.gridx=0; g.gridwidth=2; g.insets=new Insets(14,0,0,0);
        form.add(btnGrid, g);
        formCard.add(form, BorderLayout.CENTER);

        // ── RIGHT TABLE ───────────────────────────────────────
        JPanel tableCard = UIHelper.whiteCard();
        tableCard.add(UIHelper.sectionBar("📋  Daftar Customer"), BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new BorderLayout(8,0));
        searchBar.setBackground(new Color(248,250,254));
        searchBar.setBorder(new CompoundBorder(
            new MatteBorder(0,0,1,0, UIHelper.C_BORDER),
            new EmptyBorder(10,14,10,14)));
        tfSearch = UIHelper.tf(20);
        JButton btnRefresh = UIHelper.btnBlue("🔄  Refresh");
        JLabel searchLbl = new JLabel("🔍  Cari Customer:");
        searchLbl.setFont(UIHelper.F_LABEL); searchLbl.setForeground(UIHelper.C_TEXT_MUTED);
        searchBar.add(searchLbl, BorderLayout.WEST);
        searchBar.add(tfSearch,  BorderLayout.CENTER);
        searchBar.add(btnRefresh,BorderLayout.EAST);

        String[] cols = {"ID Customer","Nama Customer","Alamat","No. Telepon"};
        tableModel = new DefaultTableModel(cols,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);

        JPanel tableBody = new JPanel(new BorderLayout());
        tableBody.add(searchBar, BorderLayout.NORTH);
        tableBody.add(new JScrollPane(table){{{setBorder(null);}}}, BorderLayout.CENTER);
        tableCard.add(tableBody, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT,12,6));
        statusBar.setBackground(new Color(248,250,254));
        statusBar.setBorder(new MatteBorder(1,0,0,0,UIHelper.C_BORDER));
        JLabel sl = new JLabel("Klik baris tabel untuk edit / hapus");
        sl.setFont(new Font("Tahoma",Font.ITALIC,11)); sl.setForeground(UIHelper.C_TEXT_MUTED);
        statusBar.add(sl); tableCard.add(statusBar, BorderLayout.SOUTH);

        content.add(formCard,  BorderLayout.WEST);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnSimpan.addActionListener(e->doInsert());
        btnUpdate.addActionListener(e->doUpdate());
        btnHapus .addActionListener(e->doDelete());
        btnBatal .addActionListener(e->resetForm());
        btnRefresh.addActionListener(e->loadTable());
        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()!=-1) fillForm();
        });
        tfSearch.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override public void keyReleased(java.awt.event.KeyEvent e){doSearch();}
        });
    }

    private void loadTable() {
        try { tableModel.setRowCount(0);
            for(Customer c:dao.getAll())
                tableModel.addRow(new Object[]{c.getIdCustomer(),c.getNamaCustomer(),c.getAlamat(),c.getTelepon()});
        } catch(SQLException ex){err(ex.getMessage());}
    }
    private void doInsert() {
        if(!validate()) return;
        try { Customer c=fromForm(); c.setIdCustomer(dao.generateNextId());
            dao.insert(c); ok("Customer berhasil disimpan!"); resetForm(); loadTable();
        } catch(SQLException ex){err(ex.getMessage());}
    }
    private void doUpdate() {
        if(!validate()) return;
        try { dao.update(fromForm()); ok("Data berhasil diperbarui!"); resetForm(); loadTable(); }
        catch(SQLException ex){err(ex.getMessage());}
    }
    private void doDelete() {
        String id=tfId.getText(); if(id.isEmpty()) return;
        if(JOptionPane.showConfirmDialog(this,"Hapus customer "+id+"?","Konfirmasi",
            JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION) return;
        try{ dao.delete(id); ok("Customer berhasil dihapus!"); resetForm(); loadTable(); }
        catch(SQLException ex){err("Gagal: "+ex.getMessage());}
    }
    private void fillForm() {
        int r=table.getSelectedRow();
        tfId.setText(tableModel.getValueAt(r,0).toString());
        tfNama.setText(tableModel.getValueAt(r,1).toString());
        tfAlamat.setText(tableModel.getValueAt(r,2)!=null?tableModel.getValueAt(r,2).toString():"");
        tfTelepon.setText(tableModel.getValueAt(r,3)!=null?tableModel.getValueAt(r,3).toString():"");
        btnSimpan.setEnabled(false); btnUpdate.setEnabled(true); btnHapus.setEnabled(true);
    }
    private void doSearch() {
        String q=tfSearch.getText().toLowerCase().trim();
        try { tableModel.setRowCount(0);
            for(Customer c:dao.getAll())
                if(c.getNamaCustomer().toLowerCase().contains(q)||c.getIdCustomer().toLowerCase().contains(q))
                    tableModel.addRow(new Object[]{c.getIdCustomer(),c.getNamaCustomer(),c.getAlamat(),c.getTelepon()});
        } catch(SQLException ex){err(ex.getMessage());}
    }
    private Customer fromForm(){
        return new Customer(tfId.getText().trim(),tfNama.getText().trim(),tfAlamat.getText().trim(),tfTelepon.getText().trim());
    }
    private boolean validate(){
        if(tfNama.getText().trim().isEmpty()){err("Nama customer wajib!");return false;} return true;
    }
    private void resetForm(){
        tfId.setText("");tfNama.setText("");tfAlamat.setText("");tfTelepon.setText("");tfSearch.setText("");
        btnSimpan.setEnabled(true);btnUpdate.setEnabled(false);btnHapus.setEnabled(false);
        table.clearSelection();loadTable();
    }
    private void ok(String m){JOptionPane.showMessageDialog(this,"✅  "+m,"Sukses",JOptionPane.INFORMATION_MESSAGE);}
    private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
