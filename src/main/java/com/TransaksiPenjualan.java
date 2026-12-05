package com;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiPenjualan {

    public static void prosesPenjualan(Pelanggan pelanggan, ProdukBakery produk, int jumlah) {
        if (produk.getStok() < jumlah) {
            System.out.println("[TRANSAKSI GAGAL] Stok " + produk.getNamaProduk() + " tidak mencukupi!");
            return;
        }

        produk.setStok(produk.getStok() - jumlah);
        double totalHarga = produk.getHarga() * jumlah;

        System.out.println("\n===========================================");
        System.out.println("        STRUK TRANSAKSI PENJUALAN         ");
        System.out.println("===========================================");
        System.out.println("Pelanggan  : " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + ")");
        System.out.println("Produk     : " + produk.getNamaProduk());
        System.out.println("Jumlah Beli: " + jumlah);
        System.out.println("Total Bayar: Rp " + totalHarga);
        System.out.println("Status     : Transaksi Berhasil!");
        System.out.println("===========================================");

        try (FileWriter writer = new FileWriter("log_transaksi.txt", true)) {
            String log = "Pelanggan: " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + 
                         ") | Membeli: " + produk.getNamaProduk() + " (" + jumlah + " pcs) | Total: Rp " + totalHarga + "\n";
            writer.write(log);
            System.out.println("-> [FILE I/O] Struk transaksi berhasil dicatat ke 'log_transaksi.txt'");
        } catch (IOException e) {
            System.out.println("[ERROR FILE I/O] Gagal mencatat log transaksi: " + e.getMessage());
        }
    }
}