package com;

public class Kue extends ProdukBakery {
    private String rasa;

    public Kue(String namaProduk, double harga, int stok, String rasa) {
        super(namaProduk, harga, stok);
        this.rasa = rasa;
    }

    public String getRasa() {
        return rasa;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Kue: " + namaProduk + " | Rasa: " + rasa + " | Harga: Rp " + harga + " | Stok: " + stok);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Kue]       %s | Rasa: %s | Harga: Rp %.0f | Stok: %d",
                this.namaProduk, this.rasa, this.harga, this.stok);
    }

    @Override
    public void prosesPesanan(int jumlah) {
        System.out.println("Memesan kue " + namaProduk + " sejumlah " + jumlah);
    }

    @Override
    public void terapkanDiskon(double persentase) {
        this.harga = this.harga - (this.harga * (persentase / 100));
        System.out.println("Diskon diterapkan pada " + namaProduk + ". Harga baru: Rp " + harga);
    }
}