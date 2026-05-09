package com.penjualan.model;

public class Barang {
    private int    id;
    private String kodeBarang;
    private String namaBarang;
    private double hargaBeli;
    private double hargaJual;
    private int    stok;
    private int    idDistributor;
    private String namaDistributor;

    public Barang() {}

    public Barang(int id, String kodeBarang, String namaBarang,
                  double hargaBeli, double hargaJual, int stok,
                  int idDistributor, String namaDistributor) {
        this.id              = id;
        this.kodeBarang      = kodeBarang;
        this.namaBarang      = namaBarang;
        this.hargaBeli       = hargaBeli;
        this.hargaJual       = hargaJual;
        this.stok            = stok;
        this.idDistributor   = idDistributor;
        this.namaDistributor = namaDistributor;
    }

    public int    getId()              { return id; }
    public String getKodeBarang()      { return kodeBarang; }
    public String getNamaBarang()      { return namaBarang; }
    public double getHargaBeli()       { return hargaBeli; }
    public double getHargaJual()       { return hargaJual; }
    public int    getStok()            { return stok; }
    public int    getIdDistributor()   { return idDistributor; }
    public String getNamaDistributor() { return namaDistributor; }

    public void setId(int id)                         { this.id              = id; }
    public void setKodeBarang(String k)               { this.kodeBarang      = k; }
    public void setNamaBarang(String n)               { this.namaBarang      = n; }
    public void setHargaBeli(double h)                { this.hargaBeli       = h; }
    public void setHargaJual(double h)                { this.hargaJual       = h; }
    public void setStok(int s)                        { this.stok            = s; }
    public void setIdDistributor(int i)               { this.idDistributor   = i; }
    public void setNamaDistributor(String n)          { this.namaDistributor = n; }

    @Override
    public String toString() { return kodeBarang + " - " + namaBarang; }
}
