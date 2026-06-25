package berkahjaya.dao;

import berkahjaya.model.Barang;
import berkahjaya.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {

    public List<Barang> getAll() throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori = k.id_kategori " +
                     "ORDER BY b.id_barang";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Barang b = mapRow(rs);
                b.setNamaKategori(rs.getString("nama_kategori"));
                list.add(b);
            }
        }
        return list;
    }

    public Barang getById(String id) throws SQLException {
        String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                     "JOIN tb_kategori k ON b.id_kategori = k.id_kategori " +
                     "WHERE b.id_barang = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Barang b = mapRow(rs);
                    b.setNamaKategori(rs.getString("nama_kategori"));
                    return b;
                }
            }
        }
        return null;
    }

    public boolean isIdExists(String id) throws SQLException {
        String sql = "SELECT 1 FROM tb_barang WHERE id_barang = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String generateNextId() throws SQLException {
        String sql = "SELECT id_barang FROM tb_barang ORDER BY id_barang DESC LIMIT 1";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                String last = rs.getString("id_barang"); // e.g. "BRG008"
                int num = Integer.parseInt(last.substring(3)) + 1;
                return String.format("BRG%03d", num);
            }
        }
        return "BRG001";
    }

    public void insert(Barang b) throws SQLException {
        String sql = "INSERT INTO tb_barang(id_barang,id_kategori,nama_barang,satuan,harga_jual,stok) " +
                     "VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, b.getIdBarang());
            ps.setInt   (2, b.getIdKategori());
            ps.setString(3, b.getNamaBarang());
            ps.setString(4, b.getSatuan());
            ps.setDouble(5, b.getHargaJual());
            ps.setInt   (6, b.getStok());
            ps.executeUpdate();
        }
    }

    public void update(Barang b) throws SQLException {
        String sql = "UPDATE tb_barang SET id_kategori=?,nama_barang=?,satuan=?,harga_jual=?,stok=? " +
                     "WHERE id_barang=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt   (1, b.getIdKategori());
            ps.setString(2, b.getNamaBarang());
            ps.setString(3, b.getSatuan());
            ps.setDouble(4, b.getHargaJual());
            ps.setInt   (5, b.getStok());
            ps.setString(6, b.getIdBarang());
            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM tb_barang WHERE id_barang=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    public void kurangiStok(String idBarang, int jumlah, Connection conn) throws SQLException {
        String sql = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, jumlah);
            ps.setString(2, idBarang);
            ps.executeUpdate();
        }
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        Barang b = new Barang();
        b.setIdBarang  (rs.getString("id_barang"));
        b.setIdKategori(rs.getInt("id_kategori"));
        b.setNamaBarang(rs.getString("nama_barang"));
        b.setSatuan    (rs.getString("satuan"));
        b.setHargaJual (rs.getDouble("harga_jual"));
        b.setStok      (rs.getInt("stok"));
        return b;
    }
}
