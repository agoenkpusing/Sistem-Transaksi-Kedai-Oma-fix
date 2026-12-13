package com.kedaioma.dao;

import com.kedaioma.model.Pengguna;
import com.kedaioma.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel pengguna. Seluruh perintah SQL pengguna berada di sini. */
public class PenggunaDao {

    /** Mencari akun berdasarkan username; null bila tidak ditemukan. */
    public Pengguna cariByUsername(String username) {
        String sql = "SELECT * FROM pengguna WHERE username = ? LIMIT 1";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                ResultSetMetaData md = rs.getMetaData();
                String kolomPassword = cariKolom(md, "password", "password_hash");
                String kolomNama = cariKolom(md, "nama_lengkap", "nama");
                String kolomPeran = cariKolom(md, "peran", "role");
                String kolomId = cariKolom(md, "id_pengguna", "id");
                if (kolomPassword == null || kolomPeran == null)
                    throw new DaoException("Kolom password/password_hash atau peran/role "
                            + "tidak ditemukan pada tabel pengguna.");

                Pengguna p = new Pengguna();
                if (kolomId != null)
                    p.setIdPengguna(rs.getInt(kolomId));
                p.setUsername(username);
                p.setNamaLengkap(kolomNama == null ? username : rs.getString(kolomNama));
                p.setPasswordHash(rs.getString(kolomPassword));
                String peran = rs.getString(kolomPeran);
                p.setPeran(peran == null ? null : peran.trim());
                return p;
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    public List<Pengguna> semua() {
        String sql = "SELECT id_pengguna, nama_lengkap, username, peran FROM pengguna ORDER BY id_pengguna";
        List<Pengguna> hasil = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pengguna p = new Pengguna();
                p.setIdPengguna(rs.getInt("id_pengguna"));
                p.setNamaLengkap(rs.getString("nama_lengkap"));
                p.setUsername(rs.getString("username"));
                p.setPeran(rs.getString("peran"));
                hasil.add(p);
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
        return hasil;
    }

    public void tambah(Pengguna p) {
        String sql = "INSERT INTO pengguna (nama_lengkap, username, peran, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getUsername());
            ps.setString(3, p.getPeran());
            ps.setString(4, p.getPasswordHash());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    /** Mengubah data pengguna; password hanya diganti bila passwordHash terisi. */
    public void ubah(Pengguna p) {
        boolean gantiSandi = p.getPasswordHash() != null && !p.getPasswordHash().isEmpty();
        String sql = gantiSandi
                ? "UPDATE pengguna SET nama_lengkap=?, username=?, peran=?, password_hash=? WHERE id_pengguna=?"
                : "UPDATE pengguna SET nama_lengkap=?, username=?, peran=? WHERE id_pengguna=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, p.getNamaLengkap());
            ps.setString(i++, p.getUsername());
            ps.setString(i++, p.getPeran());
            if (gantiSandi)
                ps.setString(i++, p.getPasswordHash());
            ps.setInt(i, p.getIdPengguna());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    public void hapus(int idPengguna) {
        String sql = "DELETE FROM pengguna WHERE id_pengguna=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    private static String cariKolom(ResultSetMetaData md, String... namaKolom) throws SQLException {
        for (int i = 1; i <= md.getColumnCount(); i++) {
            String label = md.getColumnLabel(i);
            for (String kandidat : namaKolom)
                if (label.equalsIgnoreCase(kandidat))
                    return label;
        }
        return null;
    }
}
