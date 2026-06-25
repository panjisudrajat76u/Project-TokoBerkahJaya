package berkahjaya.ui;

import berkahjaya.dao.PenjualanDAO;
import berkahjaya.model.Penjualan;
import berkahjaya.util.UIHelper;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class LaporanPanel extends JPanel {

    private final PenjualanDAO dao = new PenjualanDAO();
    private JTable table; private DefaultTableModel tableModel;
    private JTextField tfDari, tfSampai;
    private JLabel lblTotal, lblJumlah;

    public LaporanPanel() {
        setBackground(UIHelper.C_BG);
        setLayout(new BorderLayout());
        build(); load();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(0,14));
        content.setBackground(UIHelper.C_BG);
        content.setBorder(new EmptyBorder(16,16,16,16));

        // ── Top: filter + summary ─────────────────────────────
        JPanel top = new JPanel(new BorderLayout(0,10));
        top.setOpaque(false);

        // Filter card
        JPanel filterCard = UIHelper.whiteCard();
        filterCard.add(UIHelper.sectionBar("🔍  Filter Laporan"), BorderLayout.NORTH);

        JPanel filterBody = new JPanel(new FlowLayout(FlowLayout.LEFT,12,12));
        filterBody.setBackground(UIHelper.C_WHITE);
        tfDari   = UIHelper.tf(12); tfDari.setPreferredSize(new Dimension(130,32));
        tfSampai = UIHelper.tf(12); tfSampai.setPreferredSize(new Dimension(130,32));
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        tfDari.setText("2000-01-01"); tfSampai.setText(today);

        JButton btnFilter  = UIHelper.btnBlue  ("🔍  Filter");
        JButton btnReset   = UIHelper.btnGray   ("🔄  Semua");
        JButton btnExport  = UIHelper.btnGreen  ("📥  Export CSV");

        filterBody.add(lbl("Dari:")); filterBody.add(tfDari);
        filterBody.add(lbl("s/d:")); filterBody.add(tfSampai);
        filterBody.add(btnFilter); filterBody.add(btnReset);
        filterBody.add(Box.createHorizontalStrut(24));
        filterBody.add(btnExport);
        filterCard.add(filterBody, BorderLayout.CENTER);

        // Summary cards
        JPanel sumRow = new JPanel(new GridLayout(1,2,12,0));
        sumRow.setOpaque(false);
        lblJumlah = new JLabel("—", SwingConstants.CENTER);
        lblJumlah.setFont(new Font("Tahoma",Font.BOLD,22)); lblJumlah.setForeground(Color.WHITE);
        lblTotal  = new JLabel("—", SwingConstants.CENTER);
        lblTotal.setFont(new Font("Tahoma",Font.BOLD,22)); lblTotal.setForeground(Color.WHITE);
        sumRow.add(summaryCard("🛒  Total Transaksi", lblJumlah, UIHelper.C_BLUE_LT));
        sumRow.add(summaryCard("💰  Total Pendapatan", lblTotal,  UIHelper.C_GREEN));

        top.add(filterCard, BorderLayout.CENTER);
        top.add(sumRow,     BorderLayout.EAST);
        ((JPanel)top.getComponent(1)).setPreferredSize(new Dimension(340,0));

        // ── Table card ────────────────────────────────────────
        JPanel tableCard = UIHelper.whiteCard();
        tableCard.add(UIHelper.sectionBar("📋  Riwayat Transaksi Penjualan"), BorderLayout.NORTH);

        String[] cols = {"No","ID","Tanggal","Customer","Barang","Harga Satuan","Jumlah","Total Bayar","Kasir"};
        tableModel = new DefaultTableModel(cols,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        // right-align money cols
        DefaultTableCellRenderer right = new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,
                    boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                setHorizontalAlignment(RIGHT); setBorder(new EmptyBorder(0,8,0,12));
                if(!sel){setBackground(row%2==0?UIHelper.C_WHITE:UIHelper.C_ROW_ALT);}
                setForeground(UIHelper.C_GREEN); setFont(new Font("Tahoma",Font.BOLD,12)); return this;
            }
        };
        table.getColumnModel().getColumn(5).setCellRenderer(right);
        table.getColumnModel().getColumn(7).setCellRenderer(right);
        // col widths
        int[] ws={40,55,90,140,160,110,60,130,120};
        for(int i=0;i<ws.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(ws[i]);

        tableCard.add(new JScrollPane(table){{{setBorder(null);}}}, BorderLayout.CENTER);

        content.add(top,       BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        // ── Events ───────────────────────────────────────────
        btnFilter.addActionListener(e -> {
            String d=tfDari.getText().trim(), s=tfSampai.getText().trim();
            if(!d.matches("\\d{4}-\\d{2}-\\d{2}")||!s.matches("\\d{4}-\\d{2}-\\d{2}")){
                JOptionPane.showMessageDialog(this,"Format tanggal: yyyy-MM-dd","Format Salah",JOptionPane.WARNING_MESSAGE); return;
            }
            try { populate(dao.getLaporanByFilter(d,s)); } catch(SQLException ex){ err(ex.getMessage()); }
        });
        btnReset.addActionListener(e -> load());
        btnExport.addActionListener(e -> exportCSV());
    }

    private JPanel summaryCard(String title, JLabel valueLabel, Color bg) {
        JPanel p = new JPanel(new GridLayout(2,1,0,4));
        p.setBackground(bg);
        p.setBorder(new EmptyBorder(14,20,14,20));
        JLabel tl=new JLabel(title, SwingConstants.CENTER);
        tl.setFont(new Font("Tahoma",Font.BOLD,13)); tl.setForeground(new Color(255,255,255,200));
        p.add(tl); p.add(valueLabel); return p;
    }

    private JLabel lbl(String t){JLabel l=new JLabel(t);l.setFont(UIHelper.F_LABEL);l.setForeground(UIHelper.C_TEXT_MUTED);return l;}

    private void load(){
        try{ populate(dao.getLaporan()); } catch(SQLException ex){ err(ex.getMessage()); }
    }

    private void populate(List<Penjualan> list){
        tableModel.setRowCount(0);
        SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yyyy");
        double grand=0; int no=1;
        for(Penjualan p:list){
            tableModel.addRow(new Object[]{no++,p.getIdJual(),sdf.format(p.getTglTransaksi()),
                p.getNamaCustomer(),p.getNamaBarang(),
                UIHelper.rupiah(p.getHargaJual()),p.getJumlahBeli(),
                UIHelper.rupiah(p.getTotalBayar()),p.getNamaUser()});
            grand+=p.getTotalBayar();
        }
        lblJumlah.setText(String.valueOf(list.size())+" trx");
        lblTotal.setText(UIHelper.rupiah(grand));
    }

    private void exportCSV(){
        if(tableModel.getRowCount()==0){
            JOptionPane.showMessageDialog(this,"Tidak ada data!","Info",JOptionPane.INFORMATION_MESSAGE); return;
        }
        JFileChooser fc=new JFileChooser();
        fc.setSelectedFile(new java.io.File("laporan_penjualan.csv"));
        if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        try(java.io.PrintWriter pw=new java.io.PrintWriter(fc.getSelectedFile(),"UTF-8")){
            StringBuilder h=new StringBuilder();
            for(int i=0;i<tableModel.getColumnCount();i++){
                h.append("\"").append(tableModel.getColumnName(i)).append("\"");
                if(i<tableModel.getColumnCount()-1)h.append(",");
            }
            pw.println(h);
            for(int r=0;r<tableModel.getRowCount();r++){
                StringBuilder row=new StringBuilder();
                for(int c=0;c<tableModel.getColumnCount();c++){
                    Object v=tableModel.getValueAt(r,c);
                    row.append("\"").append(v!=null?v.toString():"").append("\"");
                    if(c<tableModel.getColumnCount()-1)row.append(",");
                }
                pw.println(row);
            }
            JOptionPane.showMessageDialog(this,"✅  CSV berhasil disimpan!\n"+fc.getSelectedFile().getAbsolutePath(),
                "Export OK",JOptionPane.INFORMATION_MESSAGE);
        } catch(Exception ex){ err("Gagal ekspor: "+ex.getMessage()); }
    }

    private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
