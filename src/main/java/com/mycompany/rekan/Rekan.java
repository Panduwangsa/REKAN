package com.mycompany.rekan;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.Parent;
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
        primaryStage.setWidth(420);
        primaryStage.setHeight(320);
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
                primaryStage.setTitle("REKAN - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setWidth(880);
                primaryStage.setHeight(580);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, "Login Gagal", "Username atau password salah! Gunakan 'admin' dan '1234'.");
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/rekan/DashboardView.fxml"));
            Parent root = loader.load();
            DashboardController controller = loader.getController();

            controller.initData(sistemRekan, "admin", () -> {
                primaryStage.setTitle("REKAN - Login Petugas");
                primaryStage.setScene(sceneLogin);
                primaryStage.setResizable(false);
                primaryStage.setWidth(420);
                primaryStage.setHeight(320);
                primaryStage.centerOnScreen();
            });

            return new Scene(root, 880, 580);
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, "Error FXML", "Gagal memuat DashboardView.fxml: " + e.getMessage());
            return new Scene(new VBox(new Label("Gagal memuat FXML.")), 400, 200);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}