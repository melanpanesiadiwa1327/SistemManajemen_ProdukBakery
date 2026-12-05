package com;

public class Donat extends ProdukBakery {
    private String topping;

    public Donat(String namaProduk, double harga, int stok, String topping) {
        super(namaProduk, harga, stok);
        this.topping = topping;
    }

    public String getTopping() {
        return topping;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("Donat: " + namaProduk + " | Topping: " + topping + " | Harga: Rp " + harga + " | Stok: " + stok);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Donat]     %s | Topping: %s | Harga: Rp %.0f | Stok: %d",
                this.namaProduk, this.topping, this.harga, this.stok);
    }

    @Override
    public void prosesPesanan(int jumlah) {
        System.out.println("Memesan donat " + namaProduk + " sejumlah " + jumlah);
    }

    @Override
    public void terapkanDiskon(double persentase) {
        this.harga = this.harga - (this.harga * (persentase / 100));
        System.out.println("Diskon diterapkan pada " + namaProduk + ". Harga baru: Rp " + harga);
    }
}