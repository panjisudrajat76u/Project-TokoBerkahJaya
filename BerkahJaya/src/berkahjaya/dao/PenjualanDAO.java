package berkahjaya.dao;

import berkahjaya.model.Penjualan;
import berkahjaya.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDAO {

    private final BarangDAO barangDAO = new BarangDAO();

    /**
     * Simpan transaksi dengan atomic transaction:
     * 1. INSERT INTO tb_penjualan
     * 2. UPDATE tb_barang SET stok = stok - jumlah
     */
    public void simpanTransaksi(Penjualan p) throws SQLException {
        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            // Cek stok terkini
            String cekStok = "SELECT stok FROM tb_barang WHERE id_barang = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(cekStok)) {
                ps.setString(1, p.getIdBarang());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Barang tidak ditemukan!");
                    int stokTersedia = rs.getInt("stok");
                    if (stokTersedia < p.getJumlahBeli()) {
                        throw new SQLException("Stok tidak mencukupi! Tersedia: " + stokTersedia +
                                               ", Diminta: " + p.getJumlahBeli());
                    }
                    if (stokTersedia <= 0) {
                        throw new SQLException("Stok barang habis!");
                    }
                }
            }

            // INSERT transaksi
            String sqlInsert = "INSERT INTO tb_penjualan(tgl_transaksi,id_customer,id_barang," +
                               "jumlah_beli,total_bayar,id_user) VALUES(?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setDate  (1, new java.sql.Date(p.getTglTransaksi().getTime()));
                ps.setString(2, p.getIdCustomer());
                ps.setString(3, p.getIdBarang());
                ps.setInt   (4, p.getJumlahBeli());
                ps.setDouble(5, p.getTotalBayar());
                ps.setInt   (6, p.getIdUser());
                ps.executeUpdate();
            }

            // UPDATE stok barang
            barangDAO.kurangiStok(p.getIdBarang(), p.getJumlahBeli(), conn);

            conn.commit();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<Penjualan> getLaporan() throws SQLException {
        List<Penjualan> list = new ArrayList<>();
        String sql =
            "SELECT p.*, c.nama_customer, b.nama_barang, b.harga_jual, u.nama_lengkap " +
            "FROM tb_penjualan p " +
            "JOIN tb_customer c ON p.id_customer = c.id_customer " +
            "JOIN tb_barang   b ON p.id_barang   = b.id_barang " +
            "JOIN tb_user     u ON p.id_user     = u.id_user " +
            "ORDER BY p.id_jual DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Penjualan p = new Penjualan();
                p.setIdJual      (rs.getInt("id_jual"));
                p.setTglTransaksi(rs.getDate("tgl_transaksi"));
                p.setIdCustomer  (rs.getString("id_customer"));
                p.setIdBarang    (rs.getString("id_barang"));
                p.setJumlahBeli  (rs.getInt("jumlah_beli"));
                p.setTotalBayar  (rs.getDouble("total_bayar"));
                p.setIdUser      (rs.getInt("id_user"));
                p.setNamaCustomer(rs.getString("nama_customer"));
                p.setNamaBarang  (rs.getString("nama_barang"));
                p.setHargaJual   (rs.getDouble("harga_jual"));
                p.setNamaUser    (rs.getString("nama_lengkap"));
                list.add(p);
            }
        }
        return list;
    }

    public List<Penjualan> getLaporanByFilter(String dari, String sampai) throws SQLException {
        List<Penjualan> list = new ArrayList<>();
        String sql =
            "SELECT p.*, c.nama_customer, b.nama_barang, b.harga_jual, u.nama_lengkap " +
            "FROM tb_penjualan p " +
            "JOIN tb_customer c ON p.id_customer = c.id_customer " +
            "JOIN tb_barang   b ON p.id_barang   = b.id_barang " +
            "JOIN tb_user     u ON p.id_user     = u.id_user " +
            "WHERE p.tgl_transaksi BETWEEN ? AND ? " +
            "ORDER BY p.tgl_transaksi DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, dari);
            ps.setString(2, sampai);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan p = new Penjualan();
                    p.setIdJual      (rs.getInt("id_jual"));
                    p.setTglTransaksi(rs.getDate("tgl_transaksi"));
                    p.setIdCustomer  (rs.getString("id_customer"));
                    p.setIdBarang    (rs.getString("id_barang"));
                    p.setJumlahBeli  (rs.getInt("jumlah_beli"));
                    p.setTotalBayar  (rs.getDouble("total_bayar"));
                    p.setNamaCustomer(rs.getString("nama_customer"));
                    p.setNamaBarang  (rs.getString("nama_barang"));
                    p.setHargaJual   (rs.getDouble("harga_jual"));
                    p.setNamaUser    (rs.getString("nama_lengkap"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    public double getTotalPendapatan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_bayar),0) AS total FROM tb_penjualan";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("total");
        }
        return 0;
    }
}
