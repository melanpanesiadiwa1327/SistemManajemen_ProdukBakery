package com;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TokoBakery toko = new TokoBakery("Le Delice Bakery");

        toko.bukaToko();
        toko.muatDataDariFile();

        if (toko.getJumlahProduk() == 0) {
            System.out.println("-> Inisialisasi data bawaan toko...");
            toko.tambahProduk(new Roti("Roti Tawar Gandum", 15000, 10, "GandumUtuh"));
            toko.tambahProduk(new Donat("Donat Coklat Mesis", 8000, 15, "Coklat Ceres"));
            toko.tambahProduk(new Croissant("Croissant Butter", 22000, 5, "Butter Original"));
            toko.tambahProduk(new Kue("Kue Black Forest", 150000, 2, "Coklat Cherry"));

            toko.tambahPelanggan(new Pelanggan("P001", "Budi Santoso"));
            toko.tambahPelanggan(new Pelanggan("P002", "Siti Aminah"));
        }

        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n=== MENU UTAMA TOKO BAKERY ===");
            System.out.println("1. Tambah Produk Baru");
            System.out.println("2. Lihat Daftar Produk");
            System.out.println("3. Cari Produk (Demo Custom Exception)");
            System.out.println("4. Manajemen Pelanggan (Demo HashMap)");
            System.out.println("5. Transaksi Penjualan (Demo Association & Log Teks)");
            System.out.println("6. Lihat Log Transaksi (.txt)");
            System.out.println("7. Simpan Data Ke File (.dat)");
            System.out.println("8. Keluar");
            System.out.print("Pilih menu (1-8): ");

            int pilihan = scanner.nextInt();
            scanner.nextLine();

            switch (pilihan) {
                case 1:
                    System.out.println("\n--- TAMBAH PRODUK BARU ---");
                    System.out.print("Nama Produk: ");
                    String nama = scanner.nextLine();
                    System.out.print("Harga: ");
                    double harga = scanner.nextDouble();
                    System.out.print("Stok: ");
                    int stok = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Varian Roti: ");
                    String varian = scanner.nextLine();

                    toko.tambahProduk(new Roti(nama, harga, stok, varian));
                    break;

                case 2:
                    toko.lihatSemuaProduk();
                    break;

                case 3:
                    System.out.println("\n--- CARI PRODUK ---");
                    System.out.print("Masukkan nama produk yang dicari: ");
                    String kataKunci = scanner.nextLine();
                    try {
                        toko.cariProduk(kataKunci);
                    } catch (ProdukTidakDitemukanException e) {
                        System.out.println("[HANDLED EXCEPTION] " + e.getMessage());
                    }
                    break;

                case 4:
                    System.out.println("\n--- MANAJEMEN PELANGGAN ---");
                    System.out.println("1. Tambah Pelanggan Baru");
                    System.out.println("2. Lihat Semua Pelanggan");
                    System.out.print("Pilih: ");
                    int subPilih = scanner.nextInt();
                    scanner.nextLine();

                    if (subPilih == 1) {
                        System.out.print("ID Pelanggan: ");
                        String id = scanner.nextLine();
                        System.out.print("Nama Pelanggan: ");
                        String namaP = scanner.nextLine();
                        toko.tambahPelanggan(new Pelanggan(id, namaP));
                    } else if (subPilih == 2) {
                        toko.lihatSemuaPelanggan();
                    }
                    break;

                case 5:
                    System.out.println("\n--- TRANSAKSI PENJUALAN ---");
                    System.out.print("Masukkan ID Pelanggan: ");
                    String idPel = scanner.nextLine();
                    Pelanggan p = toko.getPelanggan(idPel);

                    if (p == null) {
                        System.out.println("[ERROR] Pelanggan dengan ID tersebut tidak ditemukan!");
                        break;
                    }

                    toko.lihatSemuaProduk();
                    System.out.print("Pilih nomor produk (1-" + toko.getJumlahProduk() + "): ");
                    int noProduk = scanner.nextInt();
                    System.out.print("Jumlah Beli: ");
                    int jml = scanner.nextInt();
                    scanner.nextLine();

                    if (noProduk > 0 && noProduk <= toko.getJumlahProduk()) {
                        ProdukBakery prod = toko.getProdukInt(noProduk - 1);
                        TransaksiPenjualan.prosesPenjualan(p, prod, jml);
                    } else {
                        System.out.println("[ERROR] Nomor produk tidak valid!");
                    }
                    break;

                case 6:
                    toko.bacaLogTransaksi();
                    break;

                case 7:
                    toko.simpanDataKeFile();
                    break;

                case 8:
                    System.out.println("\nMenyimpan data secara otomatis sebelum keluar...");
                    toko.simpanDataKeFile();
                    System.out.println("Terima kasih telah menggunakan Sistem Toko Bakery!");
                    berjalan = false;
                    break;

                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
        scanner.close();
    }
}