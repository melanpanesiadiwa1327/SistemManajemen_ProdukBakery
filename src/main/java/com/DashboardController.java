package com;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private TokoBakery tokoBakery;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- TOP & BOTTOM ---
    @FXML private Label lblJudulToko;
    @FXML private Label lblKasirAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- TAB 1: PRODUK ---
    @FXML private ToggleGroup tgJenisProduk;
    @FXML private RadioButton rbRoti;
    @FXML private RadioButton rbDonat;
    @FXML private RadioButton rbCroissant;
    @FXML private RadioButton rbKue;

    @FXML private TextField tfNamaProduk;
    @FXML private Label lblErrorNama;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;
    @FXML private DatePicker dpTanggalProduksi;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taDeskripsi;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariProduk;
    @FXML private ListView<String> lvProduk;

    // --- TAB 2: PELANGGAN ---
    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuMember;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    // --- TAB 3: TRANSAKSI & LOG ---
    @FXML private TextField tfIdPelangganBeli;
    @FXML private ComboBox<String> cbPilihProduk;
    @FXML private TextField tfJumlahBeli;
    @FXML private DatePicker dpTanggalTransaksi;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Best Seller", "Reguler", "Seasonal", "Premium", "Paket Hemat");
        dpTanggalProduksi.setValue(LocalDate.now());
        dpTanggalTransaksi.setValue(LocalDate.now());
    }

    public void initData(TokoBakery toko, String namaKasir, Runnable onLogout) {
        this.tokoBakery = toko;
        this.onLogoutCallback = onLogout;

        lblJudulToko.setText(tokoBakery.getNamaToko().toUpperCase());
        lblKasirAktif.setText("Kasir: " + namaKasir);
        refreshSemuaTampilan();
    }

    // =========================================================================
    // TAB 1: PRODUK (EVENT, VALIDASI, ERROR HANDLING, DIALOG)
    // =========================================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbRoti.isSelected()) {
            lblKhusus.setText("Varian Roti:");
            tfKhusus.setPromptText("Contoh: Coklat Keju");
        } else if (rbDonat.isSelected()) {
            lblKhusus.setText("Topping Donat:");
            tfKhusus.setPromptText("Contoh: Glaze Matcha");
        } else if (rbCroissant.isSelected()) {
            lblKhusus.setText("Isian Croissant:");
            tfKhusus.setPromptText("Contoh: Almond Butter");
        } else {
            lblKhusus.setText("Ukuran/Rasa Kue:");
            tfKhusus.setPromptText("Contoh: Red Velvet");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahProduk".equals(sumber.getId())) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(sumber.getId())) {
            resetFormProduk();
            lblStatusBar.setText("Form produk dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormProduk(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahProduk();
        }
    }

    private void prosesTambahProduk() {
        bersihkanErrorProduk();
        boolean isValid = true;

        String nama = tfNamaProduk.getText().trim();
        String kategori = cbKategori.getValue();
        String teksHarga = tfHarga.getText().trim();
        String teksStok = tfStok.getText().trim();
        LocalDate tglProduksi = dpTanggalProduksi.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        // 1. Validasi Presence & Length
        if (nama.isEmpty()) {
            setErrorField(tfNamaProduk, lblErrorNama, "Nama produk wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaProduk, lblErrorNama, "Nama minimal 3 karakter.");
            isValid = false;
        }

        // 2. Validasi Null Check ComboBox & DatePicker
        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Silakan pilih kategori produk.");
            isValid = false;
        }

        if (tglProduksi == null) {
            dpTanggalProduksi.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal produksi wajib dipilih.");
            isValid = false;
        } else if (tglProduksi.isAfter(LocalDate.now())) {
            dpTanggalProduksi.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal produksi tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            isValid = false;
        }

        if (teksStok.isEmpty()) {
            setErrorField(tfStok, lblErrorStok, "Stok awal wajib diisi.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Atribut khusus wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Produk Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        // Error Handling: NumberFormatException, IllegalArgumentException, Exception
        try {
            double harga = Double.parseDouble(teksHarga);
            int stok = Integer.parseInt(teksStok);

            if (harga <= 0) {
                throw new IllegalArgumentException("Harga produk harus lebih besar dari Rp 0.");
            }
            if (stok < 0) {
                throw new IllegalArgumentException("Stok awal tidak boleh bernilai negatif.");
            }

            ProdukBakery produkBaru;
            if (rbRoti.isSelected()) {
                produkBaru = new Roti(nama, harga, stok, teksKhusus);
            } else if (rbDonat.isSelected()) {
                produkBaru = new Donat(nama, harga, stok, teksKhusus);
            } else if (rbCroissant.isSelected()) {
                produkBaru = new Croissant(nama, harga, stok, teksKhusus);
            } else {
                produkBaru = new Kue(nama, harga, stok, teksKhusus);
            }

            produkBaru.setKategori(kategori);
            produkBaru.setTanggalProduksi(tglProduksi);
            produkBaru.setDeskripsi(taDeskripsi.getText().trim());
            produkBaru.setTersedia(chkTersedia.isSelected());

            tokoBakery.tambahProduk(produkBaru);
            resetFormProduk();
            refreshSemuaTampilan();

            lblStatusBar.setText("Produk \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Produk berhasil ditambahkan ke etalase " + tokoBakery.getNamaToko() + ".");

        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Pastikan harga & stok berupa angka valid.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Harga dan Stok hanya boleh diisi angka.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfHarga, lblErrorHarga, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Produk", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListProduk(tfCariProduk.getText());
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCariProduk.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarProduk(MouseEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        ProdukBakery terpilih = tokoBakery.getProdukInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Produk",
                    terpilih.getNamaProduk(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f)",
                    terpilih.getNamaProduk(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Produk (Exact)", "Pencarian Nama Produk",
                "Masukkan nama lengkap produk:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Nama pencarian tidak boleh kosong.");
                return;
            }
            try {
                ProdukBakery ditemukan = tokoBakery.cariProdukObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Produk Ditemukan",
                        ditemukan.getNamaProduk(), ditemukan.getDetailLengkap());
            } catch (ProdukTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleTerapkanDiskon(ActionEvent event) {
        try {
            int idxList = lvProduk.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu produk pada daftar sebelum memberi diskon.");
            }
            ProdukBakery terpilih = tokoBakery.getProdukInt(indeksTampil.get(idxList));

            List<Double> pilihanDiskon = List.of(5.0, 10.0, 15.0, 20.0, 50.0);
            Optional<Double> hasilDiskon = DialogHelper.tampilkanPilihan(
                    "Terapkan Diskon", "Diskon untuk: " + terpilih.getNamaProduk(),
                    "Pilih persentase diskon (%):", 10.0, pilihanDiskon);

            hasilDiskon.ifPresent(persen -> {
                terpilih.terapkanDiskon(persen);
                refreshSemuaTampilan();
                lblStatusBar.setText("Diskon " + persen + "% diterapkan pada \"" + terpilih.getNamaProduk() + "\".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Diskon Diterapkan",
                        "Harga " + terpilih.getNamaProduk() + " berhasil didiskon sebesar " + persen + "%.");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusProduk(ActionEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih produk yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        ProdukBakery target = tokoBakery.getProdukInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Produk: " + target.getNamaProduk(),
                "Apakah Anda yakin ingin menghapus produk ini secara permanen?");

        if (setuju) {
            tokoBakery.hapusProduk(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Produk \"" + target.getNamaProduk() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data produk berhasil dihapus.");
        }
    }

    // =========================================================================
    // TAB 2: PELANGGAN (VALIDASI REGEX, LENGTH, UNIQUENESS, CHECKBOX)
    // =========================================================================

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmail.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("^P\\d{3}$")) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID harus berformat huruf P diikuti 3 angka (cth: P003).");
            isValid = false;
        } else if (tokoBakery.isIdPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: nama@gmail.com).");
            isValid = false;
        }

        if (!chkSetujuMember.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui syarat keanggotaan bakery.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan syarat member.");
            return;
        }

        tokoBakery.tambahPelanggan(new Pelanggan(id, nama, email));
        resetFormPelanggan();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan ke sistem bakery.");
    }

    // =========================================================================
    // TAB 3: TRANSAKSI & LOG FILE I/O
    // =========================================================================

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        String id = tfIdPelangganBeli.getText().trim().toUpperCase();
        int idxProduk = cbPilihProduk.getSelectionModel().getSelectedIndex();
        String teksJumlah = tfJumlahBeli.getText().trim();
        LocalDate tglTransaksi = dpTanggalTransaksi.getValue();

        if (id.isEmpty() || idxProduk < 0 || teksJumlah.isEmpty() || tglTransaksi == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID pelanggan, produk, jumlah beli, dan tanggal transaksi.");
            return;
        }

        Pelanggan pembeli = tokoBakery.getPelanggan(id);
        if (pembeli == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                    "ID \"" + id + "\" belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu.");
            return;
        }

        try {
            int jumlah = Integer.parseInt(teksJumlah);
            if (jumlah <= 0) {
                throw new IllegalArgumentException("Jumlah pembelian minimal 1 item.");
            }

            ProdukBakery item = tokoBakery.getProdukInt(idxProduk);
            if (!item.isTersedia() || item.getStok() < jumlah) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Stok / Status Tidak Mencukupi",
                        "Produk \"" + item.getNamaProduk() + "\" tidak tersedia atau stok kurang (Sisa: " + item.getStok() + ").");
                return;
            }

            String struk = TransaksiPenjualan.prosesTransaksiGUI(pembeli, item, jumlah, tglTransaksi);
            refreshSemuaTampilan();
            tfJumlahBeli.clear();
            lblStatusBar.setText("Transaksi dicatat untuk " + pembeli.getNamaPelanggan() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi",
                    "Transaksi Berhasil", struk);

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Input",
                    "Kolom jumlah beli harus berupa angka bulat.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Jumlah Tidak Valid", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(tokoBakery.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    // =========================================================================
    // TOOLBAR TOP
    // =========================================================================

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Bakery",
                "Masukkan nama toko baru:", tokoBakery.getNamaToko());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama toko minimal 3 karakter.");
            } else {
                tokoBakery.setNamaToko(namaBaru.trim());
                lblJudulToko.setText(tokoBakery.getNamaToko().toUpperCase());
                lblStatusBar.setText("Nama toko diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        tokoBakery.simpanDataKeFile();
        lblStatusBar.setText("Data berhasil disimpan ke data_bakery.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data produk dan pelanggan telah diserialisasi ke data_bakery.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            tokoBakery.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // =========================================================================
    // HELPER UI & RESET
    // =========================================================================

    private void refreshSemuaTampilan() {
        muatListProduk(tfCariProduk.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : tokoBakery.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " — " + p.getNamaPelanggan() + " (" + p.getEmail() + ")");
        }

        cbPilihProduk.getItems().clear();
        for (ProdukBakery k : tokoBakery.getDaftarProduk()) {
            cbPilihProduk.getItems().add(k.getNamaProduk() + " — Rp " + String.format("%.0f", k.getHarga()) + " (Stok: " + k.getStok() + ")");
        }

        taLogTransaksi.setText(tokoBakery.bacaLogTransaksiTeks());
        lblStatistik.setText("Produk: " + tokoBakery.getJumlahProduk()
                + " | Pelanggan: " + tokoBakery.getJumlahPelanggan());
    }

    private void muatListProduk(String filter) {
        lvProduk.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<ProdukBakery> semua = tokoBakery.getDaftarProduk();

        for (int i = 0; i < semua.size(); i++) {
            ProdukBakery p = semua.get(i);
            if (kunci.isEmpty() || p.getNamaProduk().toLowerCase().contains(kunci)) {
                lvProduk.getItems().add((indeksTampil.size() + 1) + ". " + p.getInfoTeks()
                        + " [" + p.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorProduk() {
        tfNamaProduk.setStyle(""); lblErrorNama.setText("");
        cbKategori.setStyle(""); lblErrorKategori.setText("");
        tfHarga.setStyle(""); lblErrorHarga.setText("");
        tfStok.setStyle(""); lblErrorStok.setText("");
        dpTanggalProduksi.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle(""); lblErrorKhusus.setText("");
    }

    private void resetFormProduk() {
        bersihkanErrorProduk();
        tfNamaProduk.clear();
        cbKategori.setValue(null);
        tfHarga.clear();
        tfStok.clear();
        dpTanggalProduksi.setValue(LocalDate.now());
        tfKhusus.clear();
        taDeskripsi.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle(""); lblErrorIdPelanggan.setText("");
        tfNamaPelanggan.setStyle(""); lblErrorNamaPelanggan.setText("");
        tfEmail.setStyle(""); lblErrorEmail.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmail.clear();
        chkSetujuMember.setSelected(false);
    }
}