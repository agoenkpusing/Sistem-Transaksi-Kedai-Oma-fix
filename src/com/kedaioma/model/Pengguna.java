package com.kedaioma.model;

/** Data akun pengguna (tabel pengguna). */
public class Pengguna {
    public static final String ADMIN = "admin";
    public static final String KASIR = "kasir";
    public static final String OWNER = "owner";

    private int idPengguna;
    private String namaLengkap;
    private String username;
    private String passwordHash;
    private String peran;

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }

    public boolean isAdmin() { return ADMIN.equalsIgnoreCase(peran); }
    public boolean isKasir() { return KASIR.equalsIgnoreCase(peran); }
    /** Peran pemilik boleh ditulis "owner" atau "pemilik". */
    public boolean isOwner() { return OWNER.equalsIgnoreCase(peran) || "pemilik".equalsIgnoreCase(peran); }
}
