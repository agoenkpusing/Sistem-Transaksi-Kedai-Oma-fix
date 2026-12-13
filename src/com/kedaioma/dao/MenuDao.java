package com.kedaioma.dao;

import com.kedaioma.model.Menu;
import com.kedaioma.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses data tabel menu. */
public class MenuDao {

    private static final String KOLOM = "SELECT id_menu, nama_menu, kategori, jenis_menu, harga FROM menu ";

    /** Seluruh menu, diurutkan berdasarkan ID (untuk halaman Admin). */
    public List<Menu> semua() {
        return ambil(KOLOM + "ORDER BY id_menu");
    }

    /** Seluruh menu, diurutkan berdasarkan nama (untuk halaman kasir). */
    public List<Menu> semuaUrutNama() {
        return ambil(KOLOM + "ORDER BY nama_menu");
    }

    private List<Menu> ambil(String sql) {
        List<Menu> hasil = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Menu m = new Menu();
                m.setIdMenu(rs.getInt("id_menu"));
                m.setNamaMenu(rs.getString("nama_menu"));
                m.setKategori(rs.getString("kategori"));
                m.setJenisMenu(rs.getString("jenis_menu"));
                m.setHarga(rs.getInt("harga"));
                hasil.add(m);
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
        return hasil;
    }

    public void tambah(Menu m) {
        String sql = "INSERT INTO menu (nama_menu, kategori, jenis_menu, harga) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu());
            ps.setString(2, m.getKategori());
            ps.setString(3, m.getJenisMenu());
            ps.setInt(4, m.getHarga());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    public void ubah(Menu m) {
        String sql = "UPDATE menu SET nama_menu=?, kategori=?, jenis_menu=?, harga=? WHERE id_menu=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu());
            ps.setString(2, m.getKategori());
            ps.setString(3, m.getJenisMenu());
            ps.setInt(4, m.getHarga());
            ps.setInt(5, m.getIdMenu());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    public void hapus(int idMenu) {
        String sql = "DELETE FROM menu WHERE id_menu=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMenu);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }
}
