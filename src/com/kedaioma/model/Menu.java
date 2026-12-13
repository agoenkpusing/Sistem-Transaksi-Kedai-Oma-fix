package com.kedaioma.model;

/** Data menu makanan/minuman (tabel menu). */
public class Menu {
    private int idMenu;
    private String namaMenu;
    private String kategori;
    private String jenisMenu;
    private int harga;

    public int getIdMenu() { return idMenu; }
    public void setIdMenu(int idMenu) { this.idMenu = idMenu; }
    public String getNamaMenu() { return namaMenu; }
    public void setNamaMenu(String namaMenu) { this.namaMenu = namaMenu; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public String getJenisMenu() { return jenisMenu; }
    public void setJenisMenu(String jenisMenu) { this.jenisMenu = jenisMenu; }
    public int getHarga() { return harga; }
    public void setHarga(int harga) { this.harga = harga; }
}
