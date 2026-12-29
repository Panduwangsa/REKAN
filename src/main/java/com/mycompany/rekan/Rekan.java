package com.mycompany.rekan;

import com.mycompany.rekan.controller.DashboardController;
import com.mycompany.rekan.controller.LoginController;
import com.mycompany.rekan.model.*;
import com.mycompany.rekan.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Kelas utama (Bootstrapper) aplikasi desktop JavaFX REKAN.
 * Bertugas menginisialisasi Model, memuat View FXML, dan menyuntikkan dependensi ke Controller.
 *
 * @author Muhammad Pandu Wangsa
 * @version 2.0
 */
public class Rekan extends Application {
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private SistemRental sistemRekan;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.sistemRekan = new SistemRental("Sistem REKAN Unila");
        this.sistemRekan.bukaSistem();

        try {
            boolean berhasilMuat = sistemRekan.muatDataDariFile();
            if (!berhasilMuat) {
                muatDataBawaan();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data lama (" + e.getMessage() + "). Memuat data bawaan.");
            muatDataBawaan();
        }

        primaryStage.setOnCloseRequest(event -> {
            try {
                sistemRekan.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                        "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void muatDataBawaan() {
        sistemRekan.tambahPelanggan(new Pelanggan("320111", "M Pandu Wangsa"));
        sistemRekan.tambahPelanggan(new Pelanggan("320222", "Mayang Sari"));
        sistemRekan.tambahKendaraan(new Mobil("BE 1111 XX", "Toyota Avanza", 2022, 350000, 7));
        sistemRekan.tambahKendaraan(new Motor("BE 2222 YY", "Yamaha NMAX", 2021, 150000, "Matic"));
        sistemRekan.tambahKendaraan(new SepedaListrik("BE 3333 ZZ", "Uwinfly D8P", 2023, 50000, 800));
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("REKAN - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(sistemRekan, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 960, 660);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("REKAN - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(840);
            primaryStage.setMinHeight(560);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}