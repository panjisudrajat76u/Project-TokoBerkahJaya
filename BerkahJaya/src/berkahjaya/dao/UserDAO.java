package berkahjaya.dao;

import berkahjaya.model.User;
import berkahjaya.util.DBConnection;

import java.sql.*;

public class UserDAO {

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM tb_user WHERE username = ? AND password = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setIdUser     (rs.getInt("id_user"));
                    u.setUsername   (rs.getString("username"));
                    u.setNamaLengkap(rs.getString("nama_lengkap"));
                    u.setLevel      (rs.getString("level"));
                    return u;
                }
            }
        }
        return null;
    }
}
