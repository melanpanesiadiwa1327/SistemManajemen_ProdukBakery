package com;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private TokoBakery tokoBakery;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.tokoBakery = new TokoBakery("Le Delice Bakery");
        this.tokoBakery.bukaToko();
        this.tokoBakery.muatDataDariFile();

        if (tokoBakery.getJumlahProduk() == 0) {
            isiDataDefault();
        }

        // WindowEvent: Mencegah jendela tertutup langsung tanpa konfirmasi
        primaryStage.setOnCloseRequest(event -> {
            event.consume();
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Tutup Aplikasi Le Delice Bakery",
                    "Apakah Anda yakin ingin keluar? Seluruh data akan disimpan otomatis ke data_bakery.dat.");
            if (keluar) {
                tokoBakery.simpanDataKeFile();
                primaryStage.close();
            }
        });

        tampilkanHalamanLogin();
    }

    private void tampilkanHalamanLogin() {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #fffbeb;");

        Label lblJudul = new Label("LE DELICE BAKERY");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #78350f;");

        Label lblSub = new Label("Sistem Manajemen Toko & Kasir (JavaFX + FXML)");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #92400e;");

        TextField tfKasir = new TextField();
        tfKasir.setPromptText("Nama Kasir (min. 3 karakter)");
        tfKasir.setMaxWidth(260);

        PasswordField pfPin = new PasswordField();
        pfPin.setPromptText("PIN Otorisasi (default: 1234)");
        pfPin.setMaxWidth(260);

        Label lblErrorLogin = new Label("");
        lblErrorLogin.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");

        Button btnMasuk = new Button("Masuk ke Dashboard");
        btnMasuk.setStyle("-fx-background-color: #78350f; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");

        Runnable aksiLogin = () -> {
            String kasir = tfKasir.getText().trim();
            String pin = pfPin.getText().trim();

            if (kasir.length() < 3) {
                lblErrorLogin.setText("Nama kasir wajib diisi minimal 3 karakter.");
                return;
            }
            if (!"1234".equals(pin)) {
                lblErrorLogin.setText("PIN salah! Gunakan PIN default: 1234.");
                return;
            }
            bukaDashboardFXML(kasir);
        };

        btnMasuk.setOnAction(e -> aksiLogin.run());
        pfPin.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) aksiLogin.run();
        });

        root.getChildren().addAll(lblJudul, lblSub, tfKasir, pfPin, lblErrorLogin, btnMasuk);

        Scene sceneLogin = new Scene(root, 440, 320);
        primaryStage.setTitle("Login - Le Delice Bakery");
        primaryStage.setScene(sceneLogin);
        primaryStage.show();
    }

    private void bukaDashboardFXML(String namaKasir) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/DashboardView.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(tokoBakery, namaKasir, this::tampilkanHalamanLogin);

            Scene sceneDashboard = new Scene(root, 960, 660);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("Dashboard - " + tokoBakery.getNamaToko());
            primaryStage.setScene(sceneDashboard);
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "DashboardView.fxml tidak dapat dimuat",
                    "Pastikan file DashboardView.fxml berada di folder src/main/resources/com/.\nDetail: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void isiDataDefault() {
        try {
            tokoBakery.tambahProduk(new Roti("Roti Sourdough Gandum", 35000, 10, "Gandum Utuh"));
            tokoBakery.tambahProduk(new Donat("Donat Bomboloni Vanilla", 15000, 20, "Vanilla Custard"));
            tokoBakery.tambahProduk(new Croissant("Croissant Butter", 22000, 15, "French Butter"));
            tokoBakery.tambahProduk(new Kue("Kue Tart Coklat", 180000, 5, "Dark Chocolate"));
            tokoBakery.tambahPelanggan(new Pelanggan("P001", "Andi Pratama", "andi@gmail.com"));
            tokoBakery.tambahPelanggan(new Pelanggan("P002", "Siti Rahma", "siti@unila.ac.id"));
        } catch (Exception e) {
            System.out.println("Gagal mengisi data default: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}