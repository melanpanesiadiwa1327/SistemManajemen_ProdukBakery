package com;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class ProdukBakery implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String namaProduk;
    protected double harga;
    protected int stok;

    protected String kategori = "Reguler";
    protected LocalDate tanggalProduksi;
    protected String deskripsi = "-";
    protected boolean tersedia = true;

    public ProdukBakery(String namaProduk, double harga, int stok) {
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.stok = stok;
    }

    public String getNamaProduk() { return namaProduk; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }

    public String getKategori() { return (kategori == null) ? "Reguler" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public LocalDate getTanggalProduksi() { return tanggalProduksi; }
    public void setTanggalProduksi(LocalDate tanggalProduksi) { this.tanggalProduksi = tanggalProduksi; }

    public String getDeskripsi() { return (deskripsi == null || deskripsi.isBlank()) ? "-" : deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    public abstract void tampilkanDetail();
    public abstract String getInfoTeks();
    public abstract void prosesPesanan(int jumlah);
    public abstract void terapkanDiskon(double persentase);

    public String getDetailLengkap() {
        String tgl = (tanggalProduksi != null) ? tanggalProduksi.toString() : "-";
        String status = tersedia ? "Tersedia di etalase" : "Habis / Pre-Order";
        return getInfoTeks()
                + "\nKategori         : " + getKategori()
                + "\nTanggal Produksi : " + tgl
                + "\nStatus           : " + status
                + "\nDeskripsi        : " + getDeskripsi();
    }
}