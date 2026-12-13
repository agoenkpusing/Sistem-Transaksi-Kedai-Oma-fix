package com.kedaioma.model;

/** Hasil rekap penjualan untuk satu periode (harian atau bulanan). */
public class RingkasanPenjualan {
    private final String periode;
    private final int jumlah;
    private final long total;

    public RingkasanPenjualan(String periode, int jumlah, long total) {
        this.periode = periode;
        this.jumlah = jumlah;
        this.total = total;
    }

    public String getPeriode() { return periode; }
    public int getJumlah() { return jumlah; }
    public long getTotal() { return total; }
}
