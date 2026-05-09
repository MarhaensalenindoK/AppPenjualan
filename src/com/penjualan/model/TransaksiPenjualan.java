package com.penjualan.model;

import java.util.ArrayList;
import java.util.List;

public class TransaksiPenjualan {
    private int    id;
    private String nomorTransaksi;
    private String tanggal;
    private int    idKonsumen;
    private String namaKonsumen;
    private double totalHarga;
    private String keterangan;
    private List<DetailTransaksi> details;

    public TransaksiPenjualan() {
        details = new ArrayList<>();
    }

    public TransaksiPenjualan(int id, String nomorTransaksi, String tanggal,
                               int idKonsumen, String namaKonsumen,
                               double totalHarga, String keterangan) {
        this.id              = id;
        this.nomorTransaksi  = nomorTransaksi;
        this.tanggal         = tanggal;
        this.idKonsumen      = idKonsumen;
        this.namaKonsumen    = namaKonsumen;
        this.totalHarga      = totalHarga;
        this.keterangan      = keterangan;
        this.details         = new ArrayList<>();
    }

    public int    getId()             { return id; }
    public String getNomorTransaksi() { return nomorTransaksi; }
    public String getTanggal()        { return tanggal; }
    public int    getIdKonsumen()     { return idKonsumen; }
    public String getNamaKonsumen()   { return namaKonsumen; }
    public double getTotalHarga()     { return totalHarga; }
    public String getKeterangan()     { return keterangan; }
    public List<DetailTransaksi> getDetails() { return details; }

    public void setId(int id)                         { this.id             = id; }
    public void setNomorTransaksi(String n)           { this.nomorTransaksi = n; }
    public void setTanggal(String t)                  { this.tanggal        = t; }
    public void setIdKonsumen(int i)                  { this.idKonsumen     = i; }
    public void setNamaKonsumen(String n)             { this.namaKonsumen   = n; }
    public void setTotalHarga(double t)               { this.totalHarga     = t; }
    public void setKeterangan(String k)               { this.keterangan     = k; }
    public void setDetails(List<DetailTransaksi> d)   { this.details        = d; }

    public void addDetail(DetailTransaksi d) { details.add(d); }

    public double hitungTotal() {
        double total = 0;
        for (DetailTransaksi d : details) total += d.getSubtotal();
        totalHarga = total;
        return total;
    }
}
