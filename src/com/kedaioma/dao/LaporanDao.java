package com.kedaioma.dao;

import com.kedaioma.model.MenuTerlaris;
import com.kedaioma.model.RingkasanPenjualan;
import com.kedaioma.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Query rekap untuk laporan penjualan (hanya membaca data). */
public class LaporanDao {

    /** Rekap satu hari; null bila tidak ada transaksi pada tanggal tersebut. */
    public RingkasanPenjualan ringkasanHarian(LocalDate tanggal) {
        String sql = "SELECT DATE(tanggal) periode,COUNT(*) jumlah,COALESCE(SUM(total),0) total "
                + "FROM transaksi WHERE DATE(tanggal)=? GROUP BY DATE(tanggal)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new RingkasanPenjualan(rs.getString("periode"), rs.getInt("jumlah"), rs.getLong("total"));
                return null;
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    /** Rekap satu bulan (bulan 1-12); selalu mengembalikan nilai, jumlah 0 bila kosong. */
    public RingkasanPenjualan ringkasanBulanan(int tahun, int bulan) {
        String sql = "SELECT COUNT(*) jumlah,COALESCE(SUM(total),0) total FROM transaksi "
                + "WHERE YEAR(tanggal)=? AND MONTH(tanggal)=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tahun);
            ps.setInt(2, bulan);
            try (ResultSet rs = ps.executeQuery()) {
                int jumlah = 0;
                long total = 0;
                if (rs.next()) {
                    jumlah = rs.getInt("jumlah");
                    total = rs.getLong("total");
                }
                return new RingkasanPenjualan(tahun + "-" + String.format("%02d", bulan), jumlah, total);
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
    }

    /** Menu dengan jumlah terjual tertinggi. */
    public List<MenuTerlaris> menuTerlaris(int batas) {
        String sql = "SELECT m.nama_menu,SUM(d.jumlah) terjual,SUM(d.subtotal) pendapatan "
                + "FROM detail_transaksi d JOIN menu m ON m.id_menu=d.id_menu "
                + "GROUP BY m.id_menu,m.nama_menu ORDER BY terjual DESC LIMIT ?";
        List<MenuTerlaris> hasil = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    hasil.add(new MenuTerlaris(rs.getString("nama_menu"), rs.getInt("terjual"),
                            rs.getLong("pendapatan")));
            }
        } catch (SQLException e) {
            throw new DaoException(e.getMessage(), e);
        }
        return hasil;
    }
}
