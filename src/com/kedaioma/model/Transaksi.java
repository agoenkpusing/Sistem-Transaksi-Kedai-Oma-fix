package com.kedaioma.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Header transaksi penjualan (tabel transaksi) beserta daftar detailnya. */
public class Transaksi {
    private String idTransaksi;
    private LocalDate tanggal;
    private long total;
    private String metode;
    private int idPengguna;
    private String namaKasir;
    private final List<DetailTransaksi> detail = new ArrayList<>();

    public String getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(String idTransaksi) { this.idTransaksi = idTransaksi; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public String getNamaKasir() { return namaKasir; }
    public void setNamaKasir(String namaKasir) { this.namaKasir = namaKasir; }
    public List<DetailTransaksi> getDetail() { return detail; }
}
