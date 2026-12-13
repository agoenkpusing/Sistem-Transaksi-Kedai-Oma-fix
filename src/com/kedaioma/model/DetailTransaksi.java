package com.kedaioma.model;

/** Satu baris item pada transaksi (tabel detail_transaksi). */
public class DetailTransaksi {
    private int idMenu;
    private int jumlah;
    private int hargaSatuan;

    public DetailTransaksi() {
    }

    public DetailTransaksi(int idMenu, int jumlah, int hargaSatuan) {
        this.idMenu = idMenu;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public int getIdMenu() { return idMenu; }
    public void setIdMenu(int idMenu) { this.idMenu = idMenu; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public int getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(int hargaSatuan) { this.hargaSatuan = hargaSatuan; }
    public int getSubtotal() { return jumlah * hargaSatuan; }
}
