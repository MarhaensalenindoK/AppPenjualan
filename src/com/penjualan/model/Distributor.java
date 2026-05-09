package com.penjualan.model;

public class Distributor {
    private int id;
    private String nama;
    private String telepon;
    private String alamat;
    private String email;

    public Distributor() {}

    public Distributor(int id, String nama, String telepon, String alamat, String email) {
        this.id      = id;
        this.nama    = nama;
        this.telepon = telepon;
        this.alamat  = alamat;
        this.email   = email;
    }

    public int    getId()      { return id; }
    public String getNama()    { return nama; }
    public String getTelepon() { return telepon; }
    public String getAlamat()  { return alamat; }
    public String getEmail()   { return email; }

    public void setId(int id)           { this.id      = id; }
    public void setNama(String nama)    { this.nama    = nama; }
    public void setTelepon(String t)    { this.telepon = t; }
    public void setAlamat(String a)     { this.alamat  = a; }
    public void setEmail(String e)      { this.email   = e; }

    @Override
    public String toString() { return nama; }
}
