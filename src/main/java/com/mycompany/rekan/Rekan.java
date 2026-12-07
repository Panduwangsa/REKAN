package com.mycompany.rekan;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Rekan extends Application {

    private SistemRental sistemRekan;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarKendaraan;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        sistemRekan = new SistemRental("Sistem REKAN Unila");
        sistemRekan.bukaSistem();
        if (!sistemRekan.muatDataDariFile()) {
            sistemRekan.tambahPelanggan(new Pelanggan("320111", "M Pandu Wangsa"));
            sistemRekan.tambahPelanggan(new Pelanggan("320222", "Mayang Sari"));
            try {
                sistemRekan.tambahKendaraan(new Mobil("BE 1111 XX", "Toyota Avanza", 2022, 350000, 7));
                sistemRekan.tambahKendaraan(new Motor("BE 2222 YY", "Yamaha NMAX", 2021, 150000, "Matic"));
                sistemRekan.tambahKendaraan(new SepedaListrik("BE 3333 ZZ", "Uwinfly D8P", 2023, 50000, 800));
            } catch (Exception e) {
                System.out.println("Gagal memuat data awal.");
            }
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("REKAN - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            sistemRekan.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("RENTAL KENDARAAN (REKAN)");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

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
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("REKAN - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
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
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
            btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
            btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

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

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("REKAN DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);
        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);
        Button btnLihatPelanggan = new Button("Lihat Pelanggan");
        btnLihatPelanggan.setMaxWidth(Double.MAX_VALUE);
        Button btnLogTransaksi = new Button("Riwayat Transaksi");
        btnLogTransaksi.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar kendaraan untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, btnLihatPelanggan,btnLogTransaksi, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Kendaraan Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridKendaraan = new GridPane();
        gridKendaraan.setHgap(10);
        gridKendaraan.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Mobil", "Motor", "Sepeda Listrik");
        cbJenis.setValue("Mobil");
        cbJenis.setPrefWidth(220);

        TextField tfPlat = new TextField();
        tfPlat.setPromptText("Contoh: BE 4444 AA");
        tfPlat.setPrefWidth(220);

        TextField tfMerk = new TextField();
        tfMerk.setPromptText("Contoh: Honda Brio");
        tfMerk.setPrefWidth(220);

        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Contoh: 2024");

        TextField tfBiaya = new TextField();
        tfBiaya.setPromptText("Contoh: 300000");

        Label lblKhusus = new Label("Jumlah Kursi:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 5");

        Button btnTambah = new Button("Tambah Kendaraan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridKendaraan.add(new Label("Jenis Kendaraan:"), 0, 0);
        gridKendaraan.add(cbJenis, 1, 0);
        gridKendaraan.add(new Label("Plat Nomor:"), 0, 1);
        gridKendaraan.add(tfPlat, 1, 1);
        gridKendaraan.add(new Label("Merk:"), 0, 2);
        gridKendaraan.add(tfMerk, 1, 2);
        gridKendaraan.add(new Label("Tahun Keluaran:"), 0, 3);
        gridKendaraan.add(tfTahun, 1, 3);
        gridKendaraan.add(new Label("Biaya Sewa / Hari:"), 0, 4);
        gridKendaraan.add(tfBiaya, 1, 4);
        gridKendaraan.add(lblKhusus, 0, 5);
        gridKendaraan.add(tfKhusus, 1, 5);
        gridKendaraan.add(btnTambah, 1, 6);
        Label lblSewaHeader = new Label("Transaksi Sewa Kendaraan");
        lblSewaHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        HBox barSewa = new HBox(10);
        barSewa.setAlignment(Pos.CENTER_LEFT);

        TextField tfNikSewa = new TextField();
        tfNikSewa.setPromptText("NIK (misal: 320111)");
        tfNikSewa.setPrefWidth(140);

        TextField tfPlatSewa = new TextField();
        tfPlatSewa.setPromptText("Plat (misal: BE 1111 XX)");
        tfPlatSewa.setPrefWidth(150);

        TextField tfDurasiSewa = new TextField();
        tfDurasiSewa.setPromptText("Hari");
        tfDurasiSewa.setPrefWidth(60);

        Button btnSewa = new Button("Proses Sewa");
        btnSewa.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");

        barSewa.getChildren().addAll(tfNikSewa, tfPlatSewa, tfDurasiSewa, btnSewa);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik merk atau plat nomor untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Kendaraan:"), tfCari);

        taDaftarKendaraan = new TextArea();
        taDaftarKendaraan.setEditable(false);
        taDaftarKendaraan.setPrefRowCount(8);
        taDaftarKendaraan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarKendaraan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridKendaraan, lblSewaHeader, barSewa, barCari, taDaftarKendaraan);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Mobil".equals(jenis)) {
                lblKhusus.setText("Jumlah Kursi:");
                tfKhusus.setPromptText("Contoh: 5");
            } else if ("Motor".equals(jenis)) {
                lblKhusus.setText("Jenis Transmisi:");
                tfKhusus.setPromptText("Contoh: Matic");
            } else {
                lblKhusus.setText("Kapasitas Baterai (Wh):");
                tfKhusus.setPromptText("Contoh: 800");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String plat = tfPlat.getText().trim();
                String merk = tfMerk.getText().trim();
                int tahun = Integer.parseInt(tfTahun.getText().trim());
                int biaya = Integer.parseInt(tfBiaya.getText().trim());

                if (plat.isEmpty() || merk.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Mobil".equals(jenis)) {
                    int kursi = Integer.parseInt(tfKhusus.getText().trim());
                    sistemRekan.tambahKendaraan(new Mobil(plat, merk, tahun, biaya, kursi));
                } else if ("Motor".equals(jenis)) {
                    String transmisi = tfKhusus.getText().trim();
                    sistemRekan.tambahKendaraan(new Motor(plat, merk, tahun, biaya, transmisi));
                } else {
                    int baterai = Integer.parseInt(tfKhusus.getText().trim());
                    sistemRekan.tambahKendaraan(new SepedaListrik(plat, merk, tahun, biaya, baterai));
                }

                tfPlat.clear();
                tfMerk.clear();
                tfTahun.clear();
                tfBiaya.clear();
                tfKhusus.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Sukses: Kendaraan \"" + merk + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Tahun, biaya, kursi, dan baterai harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });
        
        btnSewa.setOnAction(event -> {
            try {
                String nik = tfNikSewa.getText().trim();
                String plat = tfPlatSewa.getText().trim();
                int durasi = Integer.parseInt(tfDurasiSewa.getText().trim());

                Pelanggan p = sistemRekan.getPelanggan(nik);
                Kendaraan k = sistemRekan.cariKendaraanByPlat(plat);

                if (p == null) {
                    lblStatusBar.setText("Gagal: NIK pelanggan tidak terdaftar!");
                    return;
                }
                if (k == null) {
                    lblStatusBar.setText("Gagal: Plat nomor kendaraan tidak ditemukan!");
                    return;
                }
                if (k.getStatusDipinjam()) {
                    lblStatusBar.setText("Gagal: Kendaraan " + plat + " sedang dipinjam!");
                    return;
                }

                TransaksiSewa.prosesSewa(p, k, durasi);
                tfNikSewa.clear();
                tfPlatSewa.clear();
                tfDurasiSewa.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Sukses: " + k.getMerk() + " disewa oleh " + p.getNama() + " (" + durasi + " hari).");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Durasi sewa harus berupa angka!");
            }
        });

        btnSimpanFile.setOnAction(event -> {
            sistemRekan.simpanDataKeFile();
            lblStatusBar.setText("Data kendaraan & pelanggan berhasil disimpan ke data_rekan.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanKendaraan();
            lblStatusBar.setText("Daftar kendaraan berhasil dimuat ulang.");
        });
        
        btnLihatPelanggan.setOnAction(event -> {
            taDaftarKendaraan.setText(sistemRekan.getSemuaPelangganTeks());
            lblStatusBar.setText("Menampilkan daftar seluruh pelanggan terdaftar (" + sistemRekan.getJumlahPelanggan() + " orang).");
        });
        
        btnLogTransaksi.setOnAction(event -> {
            taDaftarKendaraan.setText(sistemRekan.getLogTransaksiTeks());
            lblStatusBar.setText("Menampilkan riwayat transaksi dari log_transaksi.txt.");
        });

        btnLogout.setOnAction(event -> {
            sistemRekan.simpanDataKeFile();
            primaryStage.setTitle("REKAN - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarKendaraan.setText(sistemRekan.cariKendaraanLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan kendaraan baru ke garasi.");
        });
        btnTambah.setOnMouseExited(event ->
            btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarKendaraan.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar kendaraan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 900, 660);
    }

    private void perbaruiTampilanKendaraan() {
        taDaftarKendaraan.setText(sistemRekan.getSemuaKendaraanTeks());
        lblStatistik.setText(
            "Sistem: " + sistemRekan.getNamaSistem() + "\n"
            + "Total Kendaraan : " + sistemRekan.getJumlahKendaraan() + "\n"
            + "Total Pelanggan : " + sistemRekan.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}