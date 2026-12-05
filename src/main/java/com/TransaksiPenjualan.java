package com;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPenjualan {

    public static void prosesTransaksi(Pelanggan pelanggan, ProdukBakery produk, int jumlah) {
        prosesTransaksiGUI(pelanggan, produk, jumlah, LocalDate.now());
    }

    public static void prosesPenjualan(Pelanggan pelanggan, ProdukBakery produk, int jumlah) {
        prosesTransaksiGUI(pelanggan, produk, jumlah, LocalDate.now());
    }

    public static String prosesTransaksiGUI(Pelanggan pelanggan, ProdukBakery produk, int jumlah, LocalDate tanggal) {
        double total = produk.getHarga() * jumlah;
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNamaPelanggan()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Produk    : ").append(produk.getNamaProduk()).append(" x").append(jumlah).append("\n");
        struk.append("Total     : Rp ").append(String.format("%.0f", total)).append("\n");
        struk.append("Tanggal   : ").append(tanggal).append("\n");
        struk.append("Status    : Transaksi berhasil dicatat.");

        produk.prosesPesanan(jumlah);

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tanggal + "] Pelanggan: " + pelanggan.getNamaPelanggan()
                    + " (" + pelanggan.getIdPelanggan() + ") | Produk: " + produk.getNamaProduk()
                    + " x" + jumlah + " | Total: Rp " + String.format("%.0f", total) + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}