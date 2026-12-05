package com;

public class Roti extends ProdukBakery {
    private String varian;

    public Roti(String namaProduk, double harga, int stok, String varian) {
        super(namaProduk, harga, stok);
        this.varian = varian;
    }

    public String getVarian() {
        return varian;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Roti: " + namaProduk + " | Varian: " + varian + " | Harga: Rp " + harga + " | Stok: " + stok);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Roti]      %s | Varian: %s | Harga: Rp %.0f | Stok: %d",
                this.namaProduk, this.varian, this.harga, this.stok);
    }

    @Override
    public void prosesPesanan(int jumlah) {
        System.out.println("Memesan roti " + namaProduk + " sejumlah " + jumlah);
    }

    @Override
    public void terapkanDiskon(double persentase) {
        this.harga = this.harga - (this.harga * (persentase / 100));
        System.out.println("Diskon diterapkan pada " + namaProduk + ". Harga baru: Rp " + harga);
    }
}