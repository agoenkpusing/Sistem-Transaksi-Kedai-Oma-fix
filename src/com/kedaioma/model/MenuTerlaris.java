package com.kedaioma.model;

/** Satu baris peringkat menu terlaris. */
public class MenuTerlaris {
    private final String namaMenu;
    private final int terjual;
    private final long pendapatan;

    public MenuTerlaris(String namaMenu, int terjual, long pendapatan) {
        this.namaMenu = namaMenu;
        this.terjual = terjual;
        this.pendapatan = pendapatan;
    }

    public String getNamaMenu() { return namaMenu; }
    public int getTerjual() { return terjual; }
    public long getPendapatan() { return pendapatan; }
}
