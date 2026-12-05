package com;

import java.io.Serializable;

public abstract class ProdukBakery implements Serializable, DapatDipesan, DapatDiskon {
    private static final long serialVersionUID = 1L;
    
    protected String namaProduk;
    protected double harga;
    protected int stok;

    public ProdukBakery(String namaProduk, double harga, int stok) {
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.stok = stok;
    }

    public String getNamaProduk() { return namaProduk; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public abstract void tampilkanDetail();

    public String getInfoTeks() {
        return String.format("%s | Harga: Rp %.0f | Stok: %d", this.namaProduk, this.harga, this.stok);
    }
}