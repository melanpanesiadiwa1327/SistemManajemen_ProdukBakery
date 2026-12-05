package com;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    private TokoBakery tokoBakery;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblKasirAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarProduk;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        tokoBakery = new TokoBakery("Le Delice Bakery");
        tokoBakery.bukaToko();
        tokoBakery.muatDataDariFile();

        if (tokoBakery.getJumlahProduk() == 0) {
            tokoBakery.tambahProduk(new Roti("Roti Tawar Gandum", 15000, 10, "Gandum Utuh"));
            tokoBakery.tambahProduk(new Donat("Donat Coklat Mesis", 8000, 15, "Coklat Ceres"));
            tokoBakery.tambahProduk(new Croissant("Croissant Butter", 22000, 5, "Butter Original"));
            tokoBakery.tambahProduk(new Kue("Kue Black Forest", 150000, 2, "Coklat Cherry"));

            tokoBakery.tambahPelanggan(new Pelanggan("P001", "Budi Santoso"));
            tokoBakery.tambahPelanggan(new Pelanggan("P002", "Siti Aminah"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Le Delice Bakery - Login Kasir");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            tokoBakery.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data bakery otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #fffbeb;");

        Label lblJudul = new Label("LE DELICE BAKERY SYSTEM");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #78350f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun kasir (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #92400e;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #d97706; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #fde68a; -fx-text-fill: #78350f;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 430, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblKasirAktif.setText("Kasir: " + user);
                perbaruiTampilanProduk();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Le Delice Bakery - Dashboard Etalase");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(850);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #b45309; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #d97706; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // TOP: Navbar (HBox)
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #78350f;");

        Label lblAppTitle = new Label("LE DELICE BAKERY - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblKasirAktif = new Label("Kasir: -");
        lblKasirAktif.setStyle("-fx-text-fill: #fef3c7; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblKasirAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // LEFT: Sidebar (VBox)
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(215);
        sidebar.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fcd34d; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #78350f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #451a03;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Etalase");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar produk untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #92400e;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // CENTER: Form & Etalase (VBox + GridPane + HBox)
        VBox kontenUtama = new VBox(15);
        kontenUtama.setPadding(new Insets(18));
        kontenUtama.setStyle("-fx-background-color: #ffffff;");

        Label lblFormHeader = new Label("Tambah Produk Bakery Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #78350f;");

        GridPane gridProduk = new GridPane();
        gridProduk.setHgap(10);
        gridProduk.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Roti", "Donat", "Croissant", "Kue");
        cbJenis.setValue("Roti");
        cbJenis.setPrefWidth(220);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Roti Sobek Coklat");
        tfNama.setPrefWidth(220);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 18000");

        TextField tfStok = new TextField();
        tfStok.setPromptText("Contoh: 12");

        Label lblKhusus = new Label("Varian Roti:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: Coklat Keju");

        Button btnTambah = new Button("Tambah Produk");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridProduk.add(new Label("Kategori Produk:"), 0, 0);
        gridProduk.add(cbJenis, 1, 0);
        gridProduk.add(new Label("Nama Produk:"), 0, 1);
        gridProduk.add(tfNama, 1, 1);
        gridProduk.add(new Label("Harga (Rp):"), 0, 2);
        gridProduk.add(tfHarga, 1, 2);
        gridProduk.add(new Label("Stok Awal:"), 0, 3);
        gridProduk.add(tfStok, 1, 3);
        gridProduk.add(lblKhusus, 0, 4);
        gridProduk.add(tfKhusus, 1, 4);
        gridProduk.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama kue/roti untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Produk:"), tfCari);

        taDaftarProduk = new TextArea();
        taDaftarProduk.setEditable(false);
        taDaftarProduk.setPrefRowCount(8);
        taDaftarProduk.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarProduk, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridProduk, barCari, taDaftarProduk);
        rootDashboard.setCenter(kontenUtama);

        // BOTTOM: Status Bar (HBox)
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fcd34d; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #78350f;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // --- EVENT HANDLERS DASHBOARD ---
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Roti".equals(jenis)) {
                lblKhusus.setText("Varian Roti:");
                tfKhusus.setPromptText("Contoh: Coklat Keju");
            } else if ("Donat".equals(jenis)) {
                lblKhusus.setText("Topping Donat:");
                tfKhusus.setPromptText("Contoh: Glaze Matcha");
            } else if ("Croissant".equals(jenis)) {
                lblKhusus.setText("Varian Croissant:");
                tfKhusus.setPromptText("Contoh: Almond Cream");
            } else {
                lblKhusus.setText("Rasa Kue:");
                tfKhusus.setPromptText("Contoh: Red Velvet");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String khusus = tfKhusus.getText().trim();

                if (nama.isEmpty() || tfHarga.getText().trim().isEmpty() || tfStok.getText().trim().isEmpty() || khusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());

                if ("Roti".equals(jenis)) {
                    tokoBakery.tambahProduk(new Roti(nama, harga, stok, khusus));
                } else if ("Donat".equals(jenis)) {
                    tokoBakery.tambahProduk(new Donat(nama, harga, stok, khusus));
                } else if ("Croissant".equals(jenis)) {
                    tokoBakery.tambahProduk(new Croissant(nama, harga, stok, khusus));
                } else {
                    tokoBakery.tambahProduk(new Kue(nama, harga, stok, khusus));
                }

                tfNama.clear();
                tfHarga.clear();
                tfStok.clear();
                tfKhusus.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Sukses: Produk \"" + nama + "\" berhasil ditambahkan ke etalase.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga dan Stok harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            tokoBakery.simpanDataKeFile();
            lblStatusBar.setText("Data produk & pelanggan berhasil disimpan ke data_bakery.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanProduk();
            lblStatusBar.setText("Daftar produk berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            tokoBakery.simpanDataKeFile();
            primaryStage.setTitle("Le Delice Bakery - Login Kasir");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(430);
            primaryStage.setHeight(340);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarProduk.setText(tokoBakery.cariProdukLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan produk baru ke etalase bakery.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarProduk.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Double-click terdeteksi: Daftar produk disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 580);
    }

    private void perbaruiTampilanProduk() {
        taDaftarProduk.setText(tokoBakery.getSemuaProdukTeks());
        lblStatistik.setText(
                "Toko: " + tokoBakery.getNamaToko() + "\n"
                + "Total Produk    : " + tokoBakery.getJumlahProduk() + "\n"
                + "Total Pelanggan : " + tokoBakery.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}