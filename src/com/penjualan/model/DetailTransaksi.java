package com.penjualan.model;

public class DetailTransaksi {
    private int    id;
    private int    idTransaksi;
    private int    idBarang;
    private String kodeBarang;
    private String namaBarang;
    private int    jumlah;
    private double hargaSatuan;
    private double subtotal;

    public DetailTransaksi() {}

    public DetailTransaksi(int id, int idTransaksi, int idBarang,
                           String kodeBarang, String namaBarang,
                           int jumlah, double hargaSatuan) {
        this.id           = id;
        this.idTransaksi  = idTransaksi;
        this.idBarang     = idBarang;
        this.kodeBarang   = kodeBarang;
        this.namaBarang   = namaBarang;
        this.jumlah       = jumlah;
        this.hargaSatuan  = hargaSatuan;
        this.subtotal     = jumlah * hargaSatuan;
    }

    public int    getId()          { return id; }
    public int    getIdTransaksi() { return idTransaksi; }
    public int    getIdBarang()    { return idBarang; }
    public String getKodeBarang()  { return kodeBarang; }
    public String getNamaBarang()  { return namaBarang; }
    public int    getJumlah()      { return jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }
    public double getSubtotal()    { return subtotal; }

    public void setId(int id)               { this.id          = id; }
    public void setIdTransaksi(int i)       { this.idTransaksi = i; }
    public void setIdBarang(int i)          { this.idBarang    = i; }
    public void setKodeBarang(String k)     { this.kodeBarang  = k; }
    public void setNamaBarang(String n)     { this.namaBarang  = n; }
    public void setJumlah(int j)            { this.jumlah      = j; hitungSubtotal(); }
    public void setHargaSatuan(double h)    { this.hargaSatuan = h; hitungSubtotal(); }
    public void setSubtotal(double s)       { this.subtotal    = s; }

    private void hitungSubtotal() { this.subtotal = jumlah * hargaSatuan; }
}
