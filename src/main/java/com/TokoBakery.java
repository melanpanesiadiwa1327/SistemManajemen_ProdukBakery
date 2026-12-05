package com;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class TokoBakery implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaToko;
    private ArrayList<ProdukBakery> daftarProduk;
    private HashMap<String, Pelanggan> dataPelanggan;
    private Dapur dapurUtama;

    public TokoBakery(String namaToko) {
        this.namaToko = namaToko;
        this.daftarProduk = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
        try {
            this.dapurUtama = new Dapur("Dapur Utama Bakery", 4);
        } catch (Exception e) {
            System.out.println("Gagal inisialisasi dapur: " + e.getMessage());
        }
    }

    public void bukaToko() {
        System.out.println("*** Menginisialisasi Sistem " + namaToko + " ***");
        if (dapurUtama != null) {
            dapurUtama.siapkanDapur();
        }
    }

    public void tambahProduk(ProdukBakery produk) {
        daftarProduk.add(produk);
        System.out.println("Sukses! Produk berhasil ditambahkan. (Total Produk: " + daftarProduk.size() + ")");
    }

    public void lihatSemuaProduk() {
        if (daftarProduk.isEmpty()) {
            System.out.println("Belum ada produk tersimpan.");
            return;
        }
        System.out.println("\n=== DAFTAR PRODUK TOKO BAKERY ===");
        for (int i = 0; i < daftarProduk.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarProduk.get(i).tampilkanDetail();
        }
    }

    public void cariProduk(String kataKunci) throws ProdukTidakDitemukanException {
        boolean ditemukan = false;
        for (ProdukBakery p : daftarProduk) {
            if (p.getNamaProduk().equalsIgnoreCase(kataKunci)) {
                System.out.print("Produk Ditemukan: ");
                p.tampilkanDetail();
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            throw new ProdukTidakDitemukanException("Gagal: Produk '" + kataKunci + "' tidak ditemukan di etalase!");
        }
    }

    public ProdukBakery cariProdukObjek(String nama) throws ProdukTidakDitemukanException {
        for (ProdukBakery p : daftarProduk) {
            if (p.getNamaProduk().equalsIgnoreCase(nama.trim())) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Produk dengan nama '" + nama + "' tidak terdaftar di etalase!");
    }

    public void hapusProduk(int index) {
        if (index < 0 || index >= daftarProduk.size()) {
            throw new IndexOutOfBoundsException("Indeks produk tidak valid.");
        }
        daftarProduk.remove(index);
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("Berhasil menambahkan pelanggan!");
    }

    public boolean isIdPelangganTerdaftar(String id) {
        return dataPelanggan.containsKey(id);
    }

    public void lihatSemuaPelanggan() {
        if (dataPelanggan.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }
        System.out.println("\n=== DAFTAR PELANGGAN (HASHMAP) ===");
        for (Pelanggan p : dataPelanggan.values()) {
            p.tampilkanInfo();
        }
    }

    public Pelanggan getPelanggan(String id) {
        return dataPelanggan.get(id);
    }

    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    public ProdukBakery getProdukInt(int index) {
        return daftarProduk.get(index);
    }

    public String getNamaToko() {
        return this.namaToko;
    }

    public void setNamaToko(String namaToko) {
        this.namaToko = namaToko;
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public ArrayList<ProdukBakery> getDaftarProduk() {
        return this.daftarProduk;
    }

    public ArrayList<Pelanggan> getDaftarPelanggan() {
        return new ArrayList<>(this.dataPelanggan.values());
    }

    public String getSemuaProdukTeks() {
        if (daftarProduk.isEmpty()) {
            return "Belum ada produk yang tersimpan di etalase.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarProduk.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarProduk.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariProdukLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaProdukTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (ProdukBakery p : daftarProduk) {
            if (p.getNamaProduk().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(p.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada produk bakery yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    public void simpanDataKeFile() {
        try (FileOutputStream fileKeluar = new FileOutputStream("data_bakery.dat");
             ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar)) {
            mesinPembeku.writeObject(this.daftarProduk);
            mesinPembeku.writeObject(this.dataPelanggan);
            System.out.println("-> [SYSTEM LOG] Seluruh data produk & pelanggan berhasil disimpan (Serialization) ke 'data_bakery.dat'");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        File cekFile = new File("data_bakery.dat");
        if (!cekFile.exists()) {
            System.out.println("-> [SYSTEM LOG] File 'data_bakery.dat' belum ada. Menjalankan data inisialisasi awal.");
            return;
        }
        try (FileInputStream fileMasuk = new FileInputStream(cekFile);
             ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk)) {
            this.daftarProduk = (ArrayList<ProdukBakery>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang (Deserialization) dari 'data_bakery.dat'");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n=== RIWAYAT LOG TRANSAKSI (.TXT) ===");
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            System.out.println("Belum ada log transaksi toko bakery.");
            return;
        }
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membaca file log: " + e.getMessage());
        }
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada log_transaksi.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}