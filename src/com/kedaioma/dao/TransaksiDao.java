package com.kedaioma.dao;

import com.kedaioma.model.DetailTransaksi;
import com.kedaioma.model.Transaksi;
import com.kedaioma.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Akses data transaksi penjualan (tabel transaksi dan detail_transaksi). */
public class TransaksiDao {

    /**
     * Menyimpan header dan seluruh detail dalam satu transaksi basis data.
     * Bila ada langkah yang gagal, seluruh perubahan dibatalkan (rollback).
     */
    public void simpan(Transaksi t) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idPengguna = t.getIdPengguna() > 0 ? t.getIdPengguna() : cariIdPengguna(conn, t.getNamaKasir());
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO transaksi "
                        + "(id_transaksi, tanggal, total, metode_pembayaran, id_pengguna) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, t.getIdTransaksi());
                    ps.setDate(2, java.sql.Date.valueOf(t.getTanggal()));
                    ps.setLong(3, t.getTotal());
                    ps.setString(4, t.getMetode());
                    ps.setInt(5, idPengguna);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO detail_transaksi "
                        + "(id_transaksi, id_menu, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)")) {
                    for (DetailTransaksi d : t.getDetail()) {
                        ps.setString(1, t.getIdTransaksi());
                        ps.setInt(2, d.getIdMenu());
                        ps.setInt(3, d.getJumlah());
                        ps.setInt(4, d.getHargaSatuan());
                        ps.setInt(5, d.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DaoException("Transaksi gagal disimpan:\n" + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new DaoException("Koneksi database bermasalah:\n" + e.getMessage(), e);
        }
    }

    private int cariIdPengguna(Connection conn, String kasir) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_pengguna FROM pengguna WHERE nama_lengkap = ? OR username = ? LIMIT 1")) {
            ps.setString(1, kasir);
            ps.setString(2, kasir);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new SQLException("Nama kasir tidak ditemukan di tabel pengguna.");
                return rs.getInt(1);
            }
        }
    }

    /**
     * Riwayat transaksi, terbaru lebih dulu. Parameter kosong ("") berarti tidak disaring.
     * Tanggal berformat yyyy-MM-dd.
     */
    public List<Transaksi> riwayat(String cari, String dari, String sampai) {
        String sql = "SELECT t.id_transaksi, DATE_FORMAT(t.tanggal,'%Y-%m-%d') AS tanggal, "
                + "COALESCE(p.nama_lengkap,'-') AS kasir, t.total, t.metode_pembayaran "
                + "FROM transaksi t LEFT JOIN pengguna p ON p.id_pengguna=t.id_pengguna "
                + "WHERE (?='' OR t.id_transaksi LIKE ? OR p.nama_lengkap LIKE ?) "
                + "AND (?='' OR DATE(t.tanggal)>=?) AND (?='' OR DATE(t.tanggal)<=?) "
                + "ORDER BY t.tanggal DESC";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String[] nilai = { cari, "%" + cari + "%", "%" + cari + "%", dari, dari, sampai, sampai };
            for (int i = 0; i < nilai.length; i++)
                ps.setString(i + 1, nilai[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setIdTransaksi(rs.getString("id_transaksi"));
                    t.setTanggal(LocalDate.parse(rs.getString("tanggal")));
                    t.setNamaKasir(rs.getString("kasir"));
                    t.setTotal(rs.getLong("total"));
                    t.setMetode(rs.getString("metode_pembayaran"));
                    hasil.add(t);
                }
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
        return hasil;
    }
}
